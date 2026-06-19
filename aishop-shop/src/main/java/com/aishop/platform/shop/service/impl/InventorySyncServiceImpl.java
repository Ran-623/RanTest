package com.aishop.platform.shop.service.impl;

import com.aishop.platform.common.exception.BusinessException;
import com.aishop.platform.common.result.ResultCode;
import com.aishop.platform.shop.adapter.PlatformAdapter;
import com.aishop.platform.shop.adapter.PlatformAdapterFactory;
import com.aishop.platform.inventory.entity.InvInventory;
import com.aishop.platform.inventory.mapper.InvInventoryMapper;
import com.aishop.platform.shop.entity.ShopStore;
import com.aishop.platform.shop.entity.ShopStoreProduct;
import com.aishop.platform.shop.mapper.ShopStoreMapper;
import com.aishop.platform.shop.mapper.ShopStoreProductMapper;
import com.aishop.platform.shop.service.InventorySyncService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 库存同步服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventorySyncServiceImpl implements InventorySyncService {

    private final InvInventoryMapper inventoryMapper;
    private final ShopStoreMapper storeMapper;
    private final ShopStoreProductMapper storeProductMapper;
    private final PlatformAdapterFactory adapterFactory;
    private final StringRedisTemplate redisTemplate;

    /** 库存锁前缀 */
    private static final String INVENTORY_LOCK_PREFIX = "lock:inventory:";
    /** 库存锁过期时间（秒） */
    private static final long LOCK_EXPIRE_SECONDS = 10;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SyncResult syncInventoryToStores(Long skuId) {
        log.info("同步库存到所有店铺: skuId={}", skuId);

        // 查询SKU的库存信息
        InvInventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<InvInventory>().eq(InvInventory::getSkuId, skuId)
        );
        if (inventory == null) {
            return new SyncResultImpl(false, 0, "库存信息不存在");
        }

        // 查询所有关联的店铺商品
        List<ShopStoreProduct> storeProducts = storeProductMapper.selectList(
                new LambdaQueryWrapper<ShopStoreProduct>()
                        .eq(ShopStoreProduct::getSkuId, skuId)
                        .eq(ShopStoreProduct::getProductStatus, 1) // 上架状态
        );

        if (storeProducts.isEmpty()) {
            return new SyncResultImpl(true, 0, null);
        }

        int syncedCount = 0;
        for (ShopStoreProduct storeProduct : storeProducts) {
            try {
                syncToStore(inventory, storeProduct);
                syncedCount++;
            } catch (Exception e) {
                log.error("同步库存到店铺失败: skuId={}, storeId={}", skuId, storeProduct.getStoreId(), e);
            }
        }

        log.info("库存同步完成: skuId={}, syncedCount={}", skuId, syncedCount);
        return new SyncResultImpl(true, syncedCount, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SyncResult syncInventoryToStore(Long skuId, Long storeId) {
        log.info("同步库存到指定店铺: skuId={}, storeId={}", skuId, storeId);

        // 查询SKU的库存信息
        InvInventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<InvInventory>().eq(InvInventory::getSkuId, skuId)
        );
        if (inventory == null) {
            return new SyncResultImpl(false, 0, "库存信息不存在");
        }

        // 查询店铺商品
        ShopStoreProduct storeProduct = storeProductMapper.selectOne(
                new LambdaQueryWrapper<ShopStoreProduct>()
                        .eq(ShopStoreProduct::getSkuId, skuId)
                        .eq(ShopStoreProduct::getStoreId, storeId)
        );
        if (storeProduct == null) {
            return new SyncResultImpl(false, 0, "店铺商品不存在");
        }

        try {
            syncToStore(inventory, storeProduct);
            return new SyncResultImpl(true, 1, null);
        } catch (Exception e) {
            log.error("同步库存到店铺失败: skuId={}, storeId={}", skuId, storeId, e);
            return new SyncResultImpl(false, 0, e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchSyncResult batchSyncInventory(List<Long> skuIds) {
        int successCount = 0;
        int failCount = 0;

        for (Long skuId : skuIds) {
            SyncResult result = syncInventoryToStores(skuId);
            if (result.isSuccess()) {
                successCount++;
            } else {
                failCount++;
            }
        }

        return new BatchSyncResultImpl(skuIds.size(), successCount, failCount);
    }

    /**
     * 同步库存到单个店铺
     */
    private void syncToStore(InvInventory inventory, ShopStoreProduct storeProduct) {
        ShopStore store = storeMapper.selectById(storeProduct.getStoreId());
        if (store == null) {
            throw new RuntimeException("店铺不存在");
        }

        // 计算店铺可用库存（根据分配策略）
        int storeAvailable = calculateStoreAvailable(inventory, storeProduct.getStoreId());

        // 调用平台API更新库存
        PlatformAdapter adapter = adapterFactory.getAdapter(store.getPlatformType());
        PlatformAdapter.UpdateInventoryResult result = adapter.updateInventory(
                store.getAccessToken(), storeProduct.getPlatformSkuId(), storeAvailable
        );

        if (result.isSuccess()) {
            // 更新本地店铺商品库存
            storeProduct.setPlatformInventory(storeAvailable);
            storeProduct.setSyncStatus(2); // 已同步
            storeProduct.setLastSyncTime(java.time.LocalDateTime.now());
            storeProductMapper.updateById(storeProduct);

            log.info("同步库存成功: skuId={}, storeId={}, quantity={}",
                    inventory.getSkuId(), storeProduct.getStoreId(), storeAvailable);
        } else {
            // 更新同步失败状态
            storeProduct.setSyncStatus(3); // 同步失败
            storeProduct.setSyncFailReason(result.getFailReason());
            storeProductMapper.updateById(storeProduct);

            throw new RuntimeException("平台更新库存失败: " + result.getFailReason());
        }
    }

    /**
     * 计算店铺可用库存
     */
    private int calculateStoreAvailable(InvInventory inventory, Long storeId) {
        // TODO: 根据库存分配策略计算
        // 简单实现：按比例分配
        int totalAvailable = inventory.getAvailableQty();

        // 查询所有店铺商品数量
        Long storeCount = storeProductMapper.selectCount(
                new LambdaQueryWrapper<ShopStoreProduct>()
                        .eq(ShopStoreProduct::getSkuId, inventory.getSkuId())
                        .eq(ShopStoreProduct::getProductStatus, 1)
        );

        if (storeCount == 0) {
            return 0;
        }

        // 平均分配
        return BigDecimal.valueOf(totalAvailable)
                .divide(BigDecimal.valueOf(storeCount), 0, RoundingMode.FLOOR)
                .intValue();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllocation(Long skuId, Long storeId, int allocQty, int allocMode) {
        // TODO: 实现库存分配更新
        log.info("更新库存分配: skuId={}, storeId={}, allocQty={}, allocMode={}",
                skuId, storeId, allocQty, allocMode);
    }

    @Override
    public List<InventoryAllocation> getAllocations(Long skuId) {
        // TODO: 查询库存分配
        return List.of();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductInventory(Long skuId, Long storeId, int quantity, String orderNo) {
        log.info("扣减库存: skuId={}, storeId={}, quantity={}, orderNo={}", skuId, storeId, quantity, orderNo);

        // 获取分布式锁
        String lockKey = INVENTORY_LOCK_PREFIX + skuId + ":" + storeId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(locked)) {
            log.warn("获取库存锁失败: skuId={}, storeId={}", skuId, storeId);
            return false;
        }

        try {
            // 查询库存
            InvInventory inventory = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<InvInventory>().eq(InvInventory::getSkuId, skuId)
            );
            if (inventory == null) {
                throw new BusinessException(ResultCode.INVENTORY_NOT_ENOUGH, "库存信息不存在");
            }

            // 检查库存是否充足
            if (inventory.getAvailableQty() < quantity) {
                throw new BusinessException(ResultCode.INVENTORY_NOT_ENOUGH, "库存不足");
            }

            // 扣减库存
            int newAvailable = inventory.getAvailableQty() - quantity;
            int newLocked = inventory.getLockedQty() + quantity;

            inventory.setAvailableQty(newAvailable);
            inventory.setLockedQty(newLocked);
            inventoryMapper.updateById(inventory);

            // TODO: 记录库存流水

            log.info("扣减库存成功: skuId={}, storeId={}, quantity={}, newAvailable={}",
                    skuId, storeId, quantity, newAvailable);
            return true;

        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseInventory(Long skuId, Long storeId, int quantity, String orderNo) {
        log.info("释放库存: skuId={}, storeId={}, quantity={}, orderNo={}", skuId, storeId, quantity, orderNo);

        // 获取分布式锁
        String lockKey = INVENTORY_LOCK_PREFIX + skuId + ":" + storeId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(locked)) {
            log.warn("获取库存锁失败: skuId={}, storeId={}", skuId, storeId);
            return false;
        }

        try {
            // 查询库存
            InvInventory inventory = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<InvInventory>().eq(InvInventory::getSkuId, skuId)
            );
            if (inventory == null) {
                throw new BusinessException(ResultCode.INVENTORY_NOT_ENOUGH, "库存信息不存在");
            }

            // 释放库存
            int newAvailable = inventory.getAvailableQty() + quantity;
            int newLocked = inventory.getLockedQty() - quantity;

            inventory.setAvailableQty(newAvailable);
            inventory.setLockedQty(Math.max(0, newLocked));
            inventoryMapper.updateById(inventory);

            // TODO: 记录库存流水

            log.info("释放库存成功: skuId={}, storeId={}, quantity={}, newAvailable={}",
                    skuId, storeId, quantity, newAvailable);
            return true;

        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    public List<InventoryAlert> getAlerts(Long tenantId) {
        List<InventoryAlert> alerts = new ArrayList<>();

        // 查询库存低于安全库存的记录
        List<InvInventory> lowStockList = inventoryMapper.selectList(
                new LambdaQueryWrapper<InvInventory>()
                        .eq(InvInventory::getTenantId, tenantId)
                        .apply("available_qty < safe_stock")
                        .gt(InvInventory::getSafeStock, 0)
        );

        for (InvInventory inventory : lowStockList) {
            InventoryAlertImpl alert = new InventoryAlertImpl();
            alert.setSkuId(inventory.getSkuId());
            alert.setSkuCode(inventory.getSkuId().toString()); // TODO: 查询SKU编码
            alert.setTotalQty(inventory.getTotalQty());
            alert.setAvailableQty(inventory.getAvailableQty());
            alert.setSafeStock(inventory.getSafeStock());

            // 判断预警级别
            if (inventory.getAvailableQty() == 0) {
                alert.setAlertLevel("DANGER");
            } else {
                alert.setAlertLevel("WARNING");
            }

            alerts.add(alert);
        }

        return alerts;
    }

    @Override
    public int getAvailableQuantity(Long skuId) {
        InvInventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<InvInventory>().eq(InvInventory::getSkuId, skuId)
        );
        return inventory != null ? inventory.getAvailableQty() : 0;
    }

    @Override
    public int getStoreAvailableQuantity(Long skuId, Long storeId) {
        // TODO: 根据分配策略计算店铺可用库存
        return getAvailableQuantity(skuId);
    }

    // ========== 内部类实现 ==========

    private static class SyncResultImpl implements SyncResult {
        private final boolean success;
        private final int syncedCount;
        private final String failReason;

        public SyncResultImpl(boolean success, int syncedCount, String failReason) {
            this.success = success;
            this.syncedCount = syncedCount;
            this.failReason = failReason;
        }

        @Override public boolean isSuccess() { return success; }
        @Override public int getSyncedCount() { return syncedCount; }
        @Override public String getFailReason() { return failReason; }
    }

    private static class BatchSyncResultImpl implements BatchSyncResult {
        private final int totalCount;
        private final int successCount;
        private final int failCount;

        public BatchSyncResultImpl(int totalCount, int successCount, int failCount) {
            this.totalCount = totalCount;
            this.successCount = successCount;
            this.failCount = failCount;
        }

        @Override public int getTotalCount() { return totalCount; }
        @Override public int getSuccessCount() { return successCount; }
        @Override public int getFailCount() { return failCount; }
    }

    @lombok.Data
    private static class InventoryAllocationImpl implements InventoryAllocation {
        private Long storeId;
        private String storeName;
        private int allocQty;
        private int usedQty;
        private int availableQty;
    }

    @lombok.Data
    private static class InventoryAlertImpl implements InventoryAlert {
        private Long skuId;
        private String skuCode;
        private int totalQty;
        private int availableQty;
        private int safeStock;
        private String alertLevel;
    }
}
