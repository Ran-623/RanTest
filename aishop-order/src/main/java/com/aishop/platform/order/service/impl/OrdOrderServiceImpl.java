package com.aishop.platform.order.service.impl;

import com.aishop.platform.common.exception.BusinessException;
import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.ResultCode;
import com.aishop.platform.order.entity.OrdOrder;
import com.aishop.platform.order.mapper.OrdOrderMapper;
import com.aishop.platform.order.service.OrdOrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 订单 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrdOrderServiceImpl extends ServiceImpl<OrdOrderMapper, OrdOrder>
        implements OrdOrderService {

    @Override
    public PageResult<OrdOrder> pageList(long current, long size, Long tenantId,
                                          Long channelId, Integer status) {
        LambdaQueryWrapper<OrdOrder> wrapper = new LambdaQueryWrapper<OrdOrder>()
                .eq(tenantId != null, OrdOrder::getTenantId, tenantId)
                .eq(channelId != null, OrdOrder::getChannelId, channelId)
                .eq(status != null, OrdOrder::getOrderStatus, status)
                .orderByDesc(OrdOrder::getCreatedAt);

        Page<OrdOrder> page = this.page(new Page<>(current, size), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords(), current, size);
    }

    @Override
    public OrdOrder getOrderDetail(Long orderId, Long tenantId) {
        OrdOrder order = this.getById(orderId);
        if (order == null || !order.getTenantId().equals(tenantId)) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long tenantId, String reason) {
        OrdOrder order = this.getById(orderId);
        if (order == null || !order.getTenantId().equals(tenantId)) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        if (order.getOrderStatus() >= 3) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "已发货订单不可取消");
        }
        this.lambdaUpdate()
                .eq(OrdOrder::getId, orderId)
                .set(OrdOrder::getOrderStatus, 9)
                .set(OrdOrder::getCancelReason, reason)
                .set(OrdOrder::getCancelTime, LocalDateTime.now())
                .update();
        log.info("取消订单: orderId={}, reason={}", orderId, reason);
    }
}
