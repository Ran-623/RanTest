package com.aishop.platform.shop.job;

import com.aishop.platform.shop.entity.ShopStoreProduct;
import com.aishop.platform.shop.mapper.ShopStoreProductMapper;
import com.aishop.platform.shop.service.InventorySyncService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 库存同步定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventorySyncJob {

    private final ShopStoreProductMapper storeProductMapper;
    private final InventorySyncService inventorySyncService;

    /**
     * 每10分钟同步一次库存
     * 只同步上架状态的商品
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void syncInventory() {
        log.info("开始执行库存同步定时任务");

        // 查询所有上架状态的店铺商品
        List<ShopStoreProduct> storeProducts = storeProductMapper.selectList(
                new LambdaQueryWrapper<ShopStoreProduct>()
                        .eq(ShopStoreProduct::getProductStatus, 1)
                        .select(ShopStoreProduct::getSkuId)
                        .groupBy(ShopStoreProduct::getSkuId)
        );

        if (storeProducts.isEmpty()) {
            log.info("没有需要同步库存的商品");
            return;
        }

        // 获取所有需要同步的SKU ID
        List<Long> skuIds = storeProducts.stream()
                .map(ShopStoreProduct::getSkuId)
                .distinct()
                .collect(Collectors.toList());

        log.info("需要同步库存的SKU数量: {}", skuIds.size());

        // 批量同步库存
        InventorySyncService.BatchSyncResult result = inventorySyncService.batchSyncInventory(skuIds);

        log.info("库存同步定时任务完成: total={}, success={}, fail={}",
                result.getTotalCount(), result.getSuccessCount(), result.getFailCount());
    }

    /**
     * 每小时同步一次库存预警检查
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void checkInventoryAlerts() {
        log.info("开始执行库存预警检查任务");

        // TODO: 查询所有租户的库存预警
        // 这里暂时只记录日志，实际应该发送通知

        log.info("库存预警检查任务完成");
    }
}
