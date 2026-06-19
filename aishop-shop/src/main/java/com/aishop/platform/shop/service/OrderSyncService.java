package com.aishop.platform.shop.service;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.order.entity.OrdOrder;
import com.aishop.platform.shop.adapter.dto.PlatformOrderDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单同步服务接口
 */
public interface OrderSyncService {

    /**
     * 同步店铺订单
     *
     * @param storeId 店铺ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 同步结果
     */
    SyncResult syncOrders(Long storeId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 拉取平台订单
     *
     * @param storeId 店铺ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param page 页码
     * @param pageSize 每页大小
     * @return 订单列表
     */
    List<PlatformOrderDTO> pullPlatformOrders(Long storeId, LocalDateTime startTime,
                                              LocalDateTime endTime, int page, int pageSize);

    /**
     * 处理平台订单（转换并保存到本地）
     *
     * @param storeId 店铺ID
     * @param platformOrders 平台订单列表
     * @return 处理结果
     */
    ProcessResult processPlatformOrders(Long storeId, List<PlatformOrderDTO> platformOrders);

    /**
     * 同步订单状态
     *
     * @param orderNo 订单号
     * @return 同步结果
     */
    SyncResult syncOrderStatus(String orderNo);

    /**
     * 订单发货
     *
     * @param orderNo 订单号
     * @param logisticsCompany 物流公司编码
     * @param logisticsNo 物流单号
     * @return 发货结果
     */
    ShipResult shipOrder(String orderNo, String logisticsCompany, String logisticsNo);

    /**
     * 批量发货
     *
     * @param shipItems 发货项列表
     * @return 批量发货结果
     */
    BatchShipResult batchShip(List<ShipItem> shipItems);

    /**
     * 分页查询订单
     *
     * @param current 当前页
     * @param size 每页大小
     * @param tenantId 租户ID
     * @param storeId 店铺ID（可选）
     * @param orderStatus 订单状态（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 分页结果
     */
    PageResult<OrdOrder> pageOrders(long current, long size, Long tenantId,
                                    Long storeId, Integer orderStatus,
                                    LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    OrdOrder getOrderDetail(String orderNo);

    /**
     * 查询订单明细
     *
     * @param orderNo 订单号
     * @return 订单明细列表
     */
    List<OrdOrder> getOrderItems(String orderNo);

    // ========== 内部类定义 ==========

    /**
     * 同步结果
     */
    interface SyncResult {
        boolean isSuccess();
        int getTotalCount();
        int getSuccessCount();
        int getFailCount();
        String getFailReason();
    }

    /**
     * 处理结果
     */
    interface ProcessResult {
        int getTotalCount();
        int getNewCount();
        int getUpdateCount();
        int getFailCount();
    }

    /**
     * 发货结果
     */
    interface ShipResult {
        boolean isSuccess();
        String getFailReason();
    }

    /**
     * 批量发货结果
     */
    interface BatchShipResult {
        int getTotalCount();
        int getSuccessCount();
        int getFailCount();
        List<ShipResult> getResults();
    }

    /**
     * 发货项
     */
    interface ShipItem {
        String getOrderNo();
        String getLogisticsCompany();
        String getLogisticsNo();
    }
}
