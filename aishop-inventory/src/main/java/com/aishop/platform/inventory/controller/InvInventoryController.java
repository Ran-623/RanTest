package com.aishop.platform.inventory.controller;

import com.aishop.platform.common.result.Result;
import com.aishop.platform.inventory.service.InvInventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 库存管理 Controller
 */
@RestController
@RequestMapping("/api/inv/inventory")
@RequiredArgsConstructor
public class InvInventoryController {

    private final InvInventoryService invInventoryService;

    /**
     * 查询可用库存
     */
    @GetMapping("/available")
    public Result<Integer> getAvailable(
            @RequestParam Long skuId,
            @RequestParam Long warehouseId) {
        return Result.ok(invInventoryService.getAvailableQty(skuId, warehouseId));
    }

    /**
     * 锁定库存（预占）
     */
    @PostMapping("/lock")
    public Result<Boolean> lockStock(
            @RequestParam Long skuId,
            @RequestParam Long warehouseId,
            @RequestParam Integer quantity) {
        return Result.ok(invInventoryService.lockStock(skuId, warehouseId, quantity));
    }

    /**
     * 释放库存
     */
    @PostMapping("/release")
    public Result<Boolean> releaseStock(
            @RequestParam Long skuId,
            @RequestParam Long warehouseId,
            @RequestParam Integer quantity) {
        return Result.ok(invInventoryService.releaseStock(skuId, warehouseId, quantity));
    }
}
