package com.aishop.platform.shop.controller;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.Result;
import com.aishop.platform.order.entity.OrdOrder;
import com.aishop.platform.shop.service.OrderSyncService;
import com.aishop.platform.shop.service.OrderSyncService.ShipItem;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单管理 Controller
 */
@RestController
@RequestMapping("/api/shop/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderSyncService orderSyncService;

    /**
     * 同步订单
     */
    @PostMapping("/sync")
    public Result<OrderSyncService.SyncResult> syncOrders(
            @RequestParam Long storeId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.ok(orderSyncService.syncOrders(storeId, startTime, endTime));
    }

    /**
     * 订单列表
     */
    @GetMapping("/list")
    public Result<PageResult<OrdOrder>> listOrders(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam Long tenantId,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.ok(orderSyncService.pageOrders(current, size, tenantId, storeId, orderStatus, startTime, endTime));
    }

    /**
     * 订单详情
     */
    @GetMapping("/{orderNo}")
    public Result<OrdOrder> getOrderDetail(@PathVariable String orderNo) {
        return Result.ok(orderSyncService.getOrderDetail(orderNo));
    }

    /**
     * 同步订单状态
     */
    @PostMapping("/{orderNo}/sync-status")
    public Result<OrderSyncService.SyncResult> syncOrderStatus(@PathVariable String orderNo) {
        return Result.ok(orderSyncService.syncOrderStatus(orderNo));
    }

    /**
     * 订单发货
     */
    @PostMapping("/{orderNo}/ship")
    public Result<OrderSyncService.ShipResult> shipOrder(
            @PathVariable String orderNo,
            @RequestBody ShipRequest request) {
        return Result.ok(orderSyncService.shipOrder(orderNo, request.getLogisticsCompany(), request.getLogisticsNo()));
    }

    /**
     * 批量发货
     */
    @PostMapping("/batch-ship")
    public Result<OrderSyncService.BatchShipResult> batchShip(@RequestBody BatchShipRequest request) {
        List<ShipItem> shipItems = request.getItems().stream()
                .map(item -> (ShipItem) new ShipItemImpl(item.getOrderNo(), item.getLogisticsCompany(), item.getLogisticsNo()))
                .toList();
        return Result.ok(orderSyncService.batchShip(shipItems));
    }

    // ========== 请求体定义 ==========

    /**
     * 发货请求
     */
    @Data
    public static class ShipRequest {
        /** 物流公司编码 */
        private String logisticsCompany;
        /** 物流单号 */
        private String logisticsNo;
    }

    /**
     * 批量发货请求
     */
    @Data
    public static class BatchShipRequest {
        /** 发货项列表 */
        private List<ShipItemRequest> items;
    }

    /**
     * 发货项请求
     */
    @Data
    public static class ShipItemRequest {
        /** 订单号 */
        private String orderNo;
        /** 物流公司编码 */
        private String logisticsCompany;
        /** 物流单号 */
        private String logisticsNo;
    }

    /**
     * ShipItem实现
     */
    private static class ShipItemImpl implements ShipItem {
        private final String orderNo;
        private final String logisticsCompany;
        private final String logisticsNo;

        public ShipItemImpl(String orderNo, String logisticsCompany, String logisticsNo) {
            this.orderNo = orderNo;
            this.logisticsCompany = logisticsCompany;
            this.logisticsNo = logisticsNo;
        }

        @Override public String getOrderNo() { return orderNo; }
        @Override public String getLogisticsCompany() { return logisticsCompany; }
        @Override public String getLogisticsNo() { return logisticsNo; }
    }
}
