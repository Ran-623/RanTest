package com.aishop.platform.order.controller;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.Result;
import com.aishop.platform.order.entity.OrdOrder;
import com.aishop.platform.order.service.OrdOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理 Controller
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrdOrderController {

    private final OrdOrderService ordOrderService;

    /**
     * 分页查询订单
     */
    @GetMapping("/page")
    public Result<PageResult<OrdOrder>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) Long channelId,
            @RequestParam(required = false) Integer status) {
        return Result.ok(ordOrderService.pageList(current, size, tenantId, channelId, status));
    }

    /**
     * 查询订单详情
     */
    @GetMapping("/{id}")
    public Result<OrdOrder> detail(@PathVariable Long id, @RequestParam Long tenantId) {
        return Result.ok(ordOrderService.getOrderDetail(id, tenantId));
    }

    /**
     * 取消订单
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(
            @PathVariable Long id,
            @RequestParam Long tenantId,
            @RequestParam(required = false) String reason) {
        ordOrderService.cancelOrder(id, tenantId, reason);
        return Result.ok();
    }
}
