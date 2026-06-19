package com.aishop.platform.shop.controller;

import com.aishop.platform.common.result.Result;
import com.aishop.platform.shop.service.InventorySyncService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 库存管理 Controller
 */
@RestController
@RequestMapping("/api/shop/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventorySyncService inventorySyncService;

    /**
     * 同步库存到所有店铺
     */
    @PostMapping("/sync/{skuId}")
    public Result<InventorySyncService.SyncResult> syncToStores(@PathVariable Long skuId) {
        return Result.ok(inventorySyncService.syncInventoryToStores(skuId));
    }

    /**
     * 同步库存到指定店铺
     */
    @PostMapping("/sync/{skuId}/store/{storeId}")
    public Result<InventorySyncService.SyncResult> syncToStore(
            @PathVariable Long skuId,
            @PathVariable Long storeId) {
        return Result.ok(inventorySyncService.syncInventoryToStore(skuId, storeId));
    }

    /**
     * 批量同步库存
     */
    @PostMapping("/sync/batch")
    public Result<InventorySyncService.BatchSyncResult> batchSync(@RequestBody List<Long> skuIds) {
        return Result.ok(inventorySyncService.batchSyncInventory(skuIds));
    }

    /**
     * 更新库存分配
     */
    @PostMapping("/allocation")
    public Result<Void> updateAllocation(@RequestBody AllocationRequest request) {
        inventorySyncService.updateAllocation(
                request.getSkuId(),
                request.getStoreId(),
                request.getAllocQty(),
                request.getAllocMode()
        );
        return Result.ok();
    }

    /**
     * 查询库存分配
     */
    @GetMapping("/allocation/{skuId}")
    public Result<List<InventorySyncService.InventoryAllocation>> getAllocations(@PathVariable Long skuId) {
        return Result.ok(inventorySyncService.getAllocations(skuId));
    }

    /**
     * 扣减库存
     */
    @PostMapping("/deduct")
    public Result<Boolean> deductInventory(@RequestBody DeductRequest request) {
        return Result.ok(inventorySyncService.deductInventory(
                request.getSkuId(),
                request.getStoreId(),
                request.getQuantity(),
                request.getOrderNo()
        ));
    }

    /**
     * 释放库存
     */
    @PostMapping("/release")
    public Result<Boolean> releaseInventory(@RequestBody ReleaseRequest request) {
        return Result.ok(inventorySyncService.releaseInventory(
                request.getSkuId(),
                request.getStoreId(),
                request.getQuantity(),
                request.getOrderNo()
        ));
    }

    /**
     * 查询库存预警
     */
    @GetMapping("/alerts")
    public Result<List<InventorySyncService.InventoryAlert>> getAlerts(@RequestParam Long tenantId) {
        return Result.ok(inventorySyncService.getAlerts(tenantId));
    }

    /**
     * 查询SKU可用库存
     */
    @GetMapping("/available/{skuId}")
    public Result<Integer> getAvailableQuantity(@PathVariable Long skuId) {
        return Result.ok(inventorySyncService.getAvailableQuantity(skuId));
    }

    /**
     * 查询店铺可用库存
     */
    @GetMapping("/available/{skuId}/store/{storeId}")
    public Result<Integer> getStoreAvailableQuantity(
            @PathVariable Long skuId,
            @PathVariable Long storeId) {
        return Result.ok(inventorySyncService.getStoreAvailableQuantity(skuId, storeId));
    }

    // ========== 请求体定义 ==========

    /**
     * 库存分配请求
     */
    @Data
    public static class AllocationRequest {
        /** SKU ID */
        private Long skuId;
        /** 店铺ID */
        private Long storeId;
        /** 分配数量 */
        private Integer allocQty;
        /** 分配模式：1=固定 2=比例 3=动态 */
        private Integer allocMode;
    }

    /**
     * 扣减库存请求
     */
    @Data
    public static class DeductRequest {
        /** SKU ID */
        private Long skuId;
        /** 店铺ID */
        private Long storeId;
        /** 扣减数量 */
        private Integer quantity;
        /** 订单号 */
        private String orderNo;
    }

    /**
     * 释放库存请求
     */
    @Data
    public static class ReleaseRequest {
        /** SKU ID */
        private Long skuId;
        /** 店铺ID */
        private Long storeId;
        /** 释放数量 */
        private Integer quantity;
        /** 订单号 */
        private String orderNo;
    }
}
