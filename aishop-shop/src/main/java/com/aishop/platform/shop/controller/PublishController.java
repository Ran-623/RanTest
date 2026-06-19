package com.aishop.platform.shop.controller;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.Result;
import com.aishop.platform.shop.entity.ShopPublishTask;
import com.aishop.platform.shop.entity.ShopPublishTaskItem;
import com.aishop.platform.shop.service.PublishService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 铺货管理 Controller
 */
@RestController
@RequestMapping("/api/shop/publish")
@RequiredArgsConstructor
public class PublishController {

    private final PublishService publishService;

    /**
     * 创建铺货任务
     */
    @PostMapping("/task")
    public Result<Long> createTask(@RequestBody CreateTaskRequest request) {
        // 构建任务
        ShopPublishTask task = new ShopPublishTask();
        task.setTenantId(request.getTenantId());
        task.setTaskType(request.getTaskType());
        task.setTitleStrategy(request.getTitleStrategy());
        task.setTitleTemplate(request.getTitleTemplate());
        task.setPriceStrategy(request.getPriceStrategy());
        task.setPriceValue(request.getPriceValue());
        task.setInventoryStrategy(request.getInventoryStrategy());
        task.setInventoryValue(request.getInventoryValue());
        task.setCreatedBy(request.getOperatorId());

        // 构建明细
        List<ShopPublishTaskItem> items = request.getItems().stream()
                .map(item -> {
                    ShopPublishTaskItem taskItem = new ShopPublishTaskItem();
                    taskItem.setSpuId(item.getSpuId());
                    taskItem.setSkuId(item.getSkuId());
                    taskItem.setStoreId(item.getStoreId());
                    return taskItem;
                })
                .toList();

        Long taskId = publishService.createTask(task, items);
        return Result.ok(taskId);
    }

    /**
     * 执行铺货任务
     */
    @PostMapping("/task/{taskId}/execute")
    public Result<Void> executeTask(@PathVariable Long taskId) {
        publishService.executeTask(taskId);
        return Result.ok();
    }

    /**
     * 铺货任务列表
     */
    @GetMapping("/task/list")
    public Result<PageResult<ShopPublishTask>> listTasks(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam Long tenantId,
            @RequestParam(required = false) Integer taskStatus) {
        return Result.ok(publishService.pageTasks(current, size, tenantId, taskStatus));
    }

    /**
     * 铺货任务详情
     */
    @GetMapping("/task/{taskId}")
    public Result<ShopPublishTask> getTaskDetail(@PathVariable Long taskId) {
        return Result.ok(publishService.getTaskDetail(taskId));
    }

    /**
     * 铺货任务明细列表
     */
    @GetMapping("/task/{taskId}/items")
    public Result<List<ShopPublishTaskItem>> listTaskItems(
            @PathVariable Long taskId,
            @RequestParam(required = false) Integer itemStatus) {
        return Result.ok(publishService.listTaskItems(taskId, itemStatus));
    }

    /**
     * 重试失败项
     */
    @PostMapping("/task/{taskId}/retry")
    public Result<Integer> retryFailedItems(@PathVariable Long taskId) {
        return Result.ok(publishService.retryFailedItems(taskId));
    }

    /**
     * 取消任务
     */
    @PostMapping("/task/{taskId}/cancel")
    public Result<Void> cancelTask(@PathVariable Long taskId) {
        publishService.cancelTask(taskId);
        return Result.ok();
    }

    /**
     * 查询店铺铺货商品
     */
    @GetMapping("/store/{storeId}/products")
    public Result<List<ShopPublishTaskItem>> listStoreProducts(
            @PathVariable Long storeId,
            @RequestParam(required = false) Long spuId) {
        return Result.ok(publishService.listStoreProducts(storeId, spuId));
    }

    // ========== 请求体定义 ==========

    /**
     * 创建铺货任务请求
     */
    @Data
    public static class CreateTaskRequest {
        /** 租户ID */
        private Long tenantId;
        /** 操作人ID */
        private Long operatorId;
        /** 任务类型：1=铺货 2=更新 3=下架 */
        private Integer taskType = 1;
        /** 标题策略：1=原样 2=替换 3=模板 4=AI */
        private Integer titleStrategy = 1;
        /** 标题模板 */
        private String titleTemplate;
        /** 价格策略：1=原价 2=加价 3=比例 */
        private Integer priceStrategy = 1;
        /** 价格值 */
        private BigDecimal priceValue;
        /** 库存策略：1=全部 2=固定 3=比例 */
        private Integer inventoryStrategy = 1;
        /** 库存值 */
        private Integer inventoryValue;
        /** 铺货明细 */
        private List<CreateTaskItemRequest> items;
    }

    /**
     * 创建铺货任务明细请求
     */
    @Data
    public static class CreateTaskItemRequest {
        /** SPU ID */
        private Long spuId;
        /** SKU ID */
        private Long skuId;
        /** 目标店铺ID */
        private Long storeId;
    }
}
