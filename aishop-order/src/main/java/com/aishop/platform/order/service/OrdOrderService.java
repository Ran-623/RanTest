package com.aishop.platform.order.service;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.order.entity.OrdOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 订单 Service
 */
public interface OrdOrderService extends IService<OrdOrder> {

    /**
     * 分页查询订单
     */
    PageResult<OrdOrder> pageList(long current, long size, Long tenantId, Long channelId, Integer status);

    /**
     * 查询订单详情
     */
    OrdOrder getOrderDetail(Long orderId, Long tenantId);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long tenantId, String reason);
}
