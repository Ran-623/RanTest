package com.aishop.platform.shop.service.impl;

import cn.hutool.core.util.IdUtil;
import com.aishop.platform.common.exception.BusinessException;
import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.ResultCode;
import com.aishop.platform.shop.adapter.PlatformAdapter;
import com.aishop.platform.shop.adapter.PlatformAdapterFactory;
import com.aishop.platform.shop.adapter.dto.CreateProductResultDTO;
import com.aishop.platform.shop.adapter.dto.PlatformProductDTO;
import com.aishop.platform.shop.adapter.dto.PlatformSkuDTO;
import com.aishop.platform.shop.adapter.PlatformAdapter.CreateProductResult;
import com.aishop.platform.shop.entity.ShopPublishTask;
import com.aishop.platform.shop.entity.ShopPublishTaskItem;
import com.aishop.platform.shop.entity.ShopStore;
import com.aishop.platform.shop.entity.ShopStoreProduct;
import com.aishop.platform.shop.mapper.ShopPublishTaskItemMapper;
import com.aishop.platform.shop.mapper.ShopPublishTaskMapper;
import com.aishop.platform.shop.mapper.ShopStoreMapper;
import com.aishop.platform.shop.mapper.ShopStoreProductMapper;
import com.aishop.platform.shop.service.PublishService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 铺货服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PublishServiceImpl extends ServiceImpl<ShopPublishTaskMapper, ShopPublishTask>
        implements PublishService {

    private final ShopPublishTaskItemMapper taskItemMapper;
    private final ShopStoreMapper storeMapper;
    private final ShopStoreProductMapper storeProductMapper;
    private final PlatformAdapterFactory adapterFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTask(ShopPublishTask task, List<ShopPublishTaskItem> items) {
        // 生成任务编号
        task.setTaskNo("PUB" + IdUtil.getSnowflakeNextIdStr());
        task.setTaskStatus(0); // 待执行
        task.setTotalCount(items.size());
        task.setSuccessCount(0);
        task.setFailCount(0);

        // 保存任务
        this.save(task);

        // 保存任务明细
        for (ShopPublishTaskItem item : items) {
            item.setTaskId(task.getId());
            item.setItemStatus(0); // 待处理
            item.setRetryCount(0);
            taskItemMapper.insert(item);
        }

        log.info("创建铺货任务成功: taskId={}, taskNo={}, itemCount={}",
                task.getId(), task.getTaskNo(), items.size());

        return task.getId();
    }

    @Override
    @Async
    @Transactional(rollbackFor = Exception.class)
    public void executeTask(Long taskId) {
        ShopPublishTask task = this.getById(taskId);
        if (task == null) {
            throw new BusinessException(ResultCode.PUBLISH_TASK_NOT_FOUND);
        }

        if (task.getTaskStatus() != 0) {
            throw new BusinessException(ResultCode.PUBLISH_TASK_RUNNING, "任务状态不是待执行");
        }

        // 更新任务状态为执行中
        this.lambdaUpdate()
                .eq(ShopPublishTask::getId, taskId)
                .set(ShopPublishTask::getTaskStatus, 1)
                .set(ShopPublishTask::getStartedAt, LocalDateTime.now())
                .update();

        log.info("开始执行铺货任务: taskId={}", taskId);

        // 查询待处理的明细
        List<ShopPublishTaskItem> items = taskItemMapper.selectList(
                new LambdaQueryWrapper<ShopPublishTaskItem>()
                        .eq(ShopPublishTaskItem::getTaskId, taskId)
                        .eq(ShopPublishTaskItem::getItemStatus, 0)
        );

        int successCount = 0;
        int failCount = 0;

        for (ShopPublishTaskItem item : items) {
            try {
                // 处理单个铺货项
                processPublishItem(task, item);
                successCount++;
            } catch (Exception e) {
                log.error("铺货处理失败: taskId={}, itemId={}", taskId, item.getId(), e);
                failCount++;

                // 更新明细状态为失败
                item.setItemStatus(3);
                item.setFailReason(e.getMessage());
                taskItemMapper.updateById(item);
            }
        }

        // 更新任务状态
        int finalStatus = failCount == 0 ? 2 : (successCount == 0 ? 4 : 3);
        this.lambdaUpdate()
                .eq(ShopPublishTask::getId, taskId)
                .set(ShopPublishTask::getTaskStatus, finalStatus)
                .set(ShopPublishTask::getSuccessCount, successCount)
                .set(ShopPublishTask::getFailCount, failCount)
                .set(ShopPublishTask::getFinishedAt, LocalDateTime.now())
                .update();

        log.info("铺货任务执行完成: taskId={}, status={}, success={}, fail={}",
                taskId, finalStatus, successCount, failCount);
    }

    /**
     * 处理单个铺货项
     */
    private void processPublishItem(ShopPublishTask task, ShopPublishTaskItem item) {
        // 更新明细状态为处理中
        item.setItemStatus(1);
        taskItemMapper.updateById(item);

        // 获取店铺信息
        ShopStore store = storeMapper.selectById(item.getStoreId());
        if (store == null) {
            throw new RuntimeException("店铺不存在: " + item.getStoreId());
        }

        // 获取平台适配器
        PlatformAdapter adapter = adapterFactory.getAdapter(store.getPlatformType());

        // 构建平台商品信息
        PlatformProductDTO product = buildPlatformProduct(task, item);

        // 调用平台API创建商品
        CreateProductResult result = adapter.createProduct(store.getAccessToken(), product);

        if (result.isSuccess()) {
            // 更新明细状态为成功
            item.setItemStatus(2);
            item.setPlatformProductId(result.getProductId());
            item.setPlatformSkuId(result.getSkuId());
            item.setPublishedTitle(product.getName());
            if (product.getSkus() != null && !product.getSkus().isEmpty()) {
                item.setPublishedPrice(BigDecimal.valueOf(product.getSkus().get(0).getPrice()).divide(BigDecimal.valueOf(100)));
                item.setPublishedInventory(product.getSkus().get(0).getStock());
            }
            taskItemMapper.updateById(item);

            // 保存店铺商品映射
            saveStoreProduct(store, item, result);

            log.info("铺货成功: taskId={}, itemId={}, platformProductId={}",
                    task.getId(), item.getId(), result.getProductId());
        } else {
            throw new RuntimeException("平台创建商品失败: " + result.getFailReason());
        }
    }

    /**
     * 构建平台商品信息
     */
    private PlatformProductDTO buildPlatformProduct(ShopPublishTask task, ShopPublishTaskItem item) {
        PlatformProductDTO product = new PlatformProductDTO();

        // 根据标题策略设置标题
        String title = "商品名称"; // TODO: 从SPU获取实际名称
        if (task.getTitleStrategy() == 3 && task.getTitleTemplate() != null) {
            title = task.getTitleTemplate()
                    .replace("{name}", title)
                    .replace("{sku}", item.getSkuId().toString());
        }
        product.setName(title);

        // 构建SKU信息
        List<PlatformSkuDTO> skus = new ArrayList<>();
        PlatformSkuDTO sku = new PlatformSkuDTO();
        sku.setOuterId(item.getSkuId().toString());

        // 根据价格策略设置价格
        long price = 10000L; // TODO: 从SKU获取实际价格（单位：分）
        if (task.getPriceStrategy() == 2 && task.getPriceValue() != null) {
            // 加价
            price += task.getPriceValue().multiply(BigDecimal.valueOf(100)).longValue();
        } else if (task.getPriceStrategy() == 3 && task.getPriceValue() != null) {
            // 比例加价
            price = BigDecimal.valueOf(price)
                    .multiply(BigDecimal.ONE.add(task.getPriceValue().divide(BigDecimal.valueOf(100))))
                    .longValue();
        }
        sku.setPrice(price);

        // 根据库存策略设置库存
        int stock = 100; // TODO: 从库存获取实际数量
        if (task.getInventoryStrategy() == 2 && task.getInventoryValue() != null) {
            stock = task.getInventoryValue();
        } else if (task.getInventoryStrategy() == 3 && task.getInventoryValue() != null) {
            stock = BigDecimal.valueOf(stock)
                    .multiply(BigDecimal.valueOf(task.getInventoryValue()).divide(BigDecimal.valueOf(100)))
                    .intValue();
        }
        sku.setStock(stock);

        skus.add(sku);
        product.setSkus(skus);

        return product;
    }

    /**
     * 保存店铺商品映射
     */
    private void saveStoreProduct(ShopStore store, ShopPublishTaskItem item,
                                  CreateProductResult result) {
        ShopStoreProduct storeProduct = new ShopStoreProduct();
        storeProduct.setTenantId(store.getTenantId());
        storeProduct.setStoreId(store.getId());
        storeProduct.setSpuId(item.getSpuId());
        storeProduct.setSkuId(item.getSkuId());
        storeProduct.setPlatformProductId(result.getProductId());
        storeProduct.setPlatformSkuId(result.getSkuId());
        storeProduct.setPlatformProductName(item.getPublishedTitle());
        storeProduct.setPlatformPrice(item.getPublishedPrice());
        storeProduct.setPlatformInventory(item.getPublishedInventory());
        storeProduct.setProductStatus(1); // 上架
        storeProduct.setSyncStatus(2); // 已同步
        storeProduct.setLastSyncTime(LocalDateTime.now());
        storeProduct.setCreatedAt(LocalDateTime.now());
        storeProduct.setUpdatedAt(LocalDateTime.now());

        storeProductMapper.insert(storeProduct);
    }

    @Override
    public PageResult<ShopPublishTask> pageTasks(long current, long size, Long tenantId, Integer taskStatus) {
        LambdaQueryWrapper<ShopPublishTask> wrapper = new LambdaQueryWrapper<ShopPublishTask>()
                .eq(ShopPublishTask::getTenantId, tenantId)
                .eq(taskStatus != null, ShopPublishTask::getTaskStatus, taskStatus)
                .orderByDesc(ShopPublishTask::getCreatedAt);

        Page<ShopPublishTask> page = this.page(new Page<>(current, size), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords(), current, size);
    }

    @Override
    public ShopPublishTask getTaskDetail(Long taskId) {
        return this.getById(taskId);
    }

    @Override
    public List<ShopPublishTaskItem> listTaskItems(Long taskId, Integer itemStatus) {
        return taskItemMapper.selectList(
                new LambdaQueryWrapper<ShopPublishTaskItem>()
                        .eq(ShopPublishTaskItem::getTaskId, taskId)
                        .eq(itemStatus != null, ShopPublishTaskItem::getItemStatus, itemStatus)
                        .orderByAsc(ShopPublishTaskItem::getId)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int retryFailedItems(Long taskId) {
        ShopPublishTask task = this.getById(taskId);
        if (task == null) {
            throw new BusinessException(ResultCode.PUBLISH_TASK_NOT_FOUND);
        }

        // 查询失败的明细
        List<ShopPublishTaskItem> failedItems = taskItemMapper.selectList(
                new LambdaQueryWrapper<ShopPublishTaskItem>()
                        .eq(ShopPublishTaskItem::getTaskId, taskId)
                        .eq(ShopPublishTaskItem::getItemStatus, 3)
        );

        if (failedItems.isEmpty()) {
            return 0;
        }

        // 重置失败明细状态
        for (ShopPublishTaskItem item : failedItems) {
            item.setItemStatus(0); // 重置为待处理
            item.setRetryCount(item.getRetryCount() + 1);
            item.setFailReason(null);
            taskItemMapper.updateById(item);
        }

        // 更新任务状态
        this.lambdaUpdate()
                .eq(ShopPublishTask::getId, taskId)
                .set(ShopPublishTask::getTaskStatus, 1) // 执行中
                .set(ShopPublishTask::getFailCount, 0)
                .update();

        // 异步执行任务
        executeTask(taskId);

        log.info("重试铺货失败项: taskId={}, count={}", taskId, failedItems.size());
        return failedItems.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(Long taskId) {
        ShopPublishTask task = this.getById(taskId);
        if (task == null) {
            throw new BusinessException(ResultCode.PUBLISH_TASK_NOT_FOUND);
        }

        if (task.getTaskStatus() == 2 || task.getTaskStatus() == 5) {
            throw new BusinessException("任务已完成或已取消，无法取消");
        }

        // 更新任务状态为已取消
        this.lambdaUpdate()
                .eq(ShopPublishTask::getId, taskId)
                .set(ShopPublishTask::getTaskStatus, 5)
                .set(ShopPublishTask::getFinishedAt, LocalDateTime.now())
                .update();

        // 取消待处理的明细
        List<ShopPublishTaskItem> pendingItems = taskItemMapper.selectList(
                new LambdaQueryWrapper<ShopPublishTaskItem>()
                        .eq(ShopPublishTaskItem::getTaskId, taskId)
                        .eq(ShopPublishTaskItem::getItemStatus, 0)
        );
        for (ShopPublishTaskItem item : pendingItems) {
            item.setItemStatus(5); // 已取消
            taskItemMapper.updateById(item);
        }

        log.info("取消铺货任务: taskId={}", taskId);
    }

    @Override
    public List<ShopPublishTaskItem> listStoreProducts(Long storeId, Long spuId) {
        return taskItemMapper.selectList(
                new LambdaQueryWrapper<ShopPublishTaskItem>()
                        .eq(ShopPublishTaskItem::getStoreId, storeId)
                        .eq(spuId != null, ShopPublishTaskItem::getSpuId, spuId)
                        .eq(ShopPublishTaskItem::getItemStatus, 2) // 成功的
                        .orderByDesc(ShopPublishTaskItem::getCreatedAt)
        );
    }
}
