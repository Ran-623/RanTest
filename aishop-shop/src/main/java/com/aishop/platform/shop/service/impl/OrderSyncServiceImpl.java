package com.aishop.platform.shop.service.impl;

import cn.hutool.core.util.IdUtil;
import com.aishop.platform.common.exception.BusinessException;
import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.ResultCode;
import com.aishop.platform.shop.adapter.PlatformAdapter;
import com.aishop.platform.shop.adapter.PlatformAdapterFactory;
import com.aishop.platform.shop.adapter.dto.OrderPullResultDTO;
import com.aishop.platform.shop.adapter.dto.PlatformOrderDTO;
import com.aishop.platform.shop.adapter.dto.PlatformOrderItemDTO;
import com.aishop.platform.shop.adapter.PlatformAdapter.OrderPullResult;
import com.aishop.platform.order.entity.OrdOrder;
import com.aishop.platform.order.mapper.OrdOrderMapper;
import com.aishop.platform.shop.entity.ShopStore;
import com.aishop.platform.shop.entity.ShopStoreProduct;
import com.aishop.platform.shop.mapper.ShopStoreMapper;
import com.aishop.platform.shop.mapper.ShopStoreProductMapper;
import com.aishop.platform.shop.service.OrderSyncService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单同步服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSyncServiceImpl implements OrderSyncService {

    private final ShopStoreMapper storeMapper;
    private final OrdOrderMapper orderMapper;
    private final ShopStoreProductMapper storeProductMapper;
    private final PlatformAdapterFactory adapterFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SyncResult syncOrders(Long storeId, LocalDateTime startTime, LocalDateTime endTime) {
        log.info("开始同步订单: storeId={}, startTime={}, endTime={}", storeId, startTime, endTime);

        ShopStore store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }

        PlatformAdapter adapter = adapterFactory.getAdapter(store.getPlatformType());

        int totalSuccess = 0;
        int totalFail = 0;
        int page = 1;
        int pageSize = 100;
        boolean hasMore = true;

        while (hasMore) {
            try {
                // 拉取平台订单
                OrderPullResult pullResult = adapter.pullOrders(
                        store.getAccessToken(), startTime, endTime, page, pageSize
                );

                if (!pullResult.isSuccess()) {
                    log.error("拉取平台订单失败: storeId={}, reason={}", storeId, pullResult.getFailReason());
                    return new SyncResultImpl(false, 0, totalSuccess, totalFail, pullResult.getFailReason());
                }

                List<PlatformOrderDTO> platformOrders = (List<PlatformOrderDTO>) (List<?>) pullResult.getOrders();
                if (platformOrders == null || platformOrders.isEmpty()) {
                    hasMore = false;
                    break;
                }

                // 处理订单
                ProcessResult processResult = processPlatformOrders(storeId, platformOrders);
                totalSuccess += processResult.getNewCount() + processResult.getUpdateCount();
                totalFail += processResult.getFailCount();

                // 判断是否还有更多数据
                hasMore = platformOrders.size() == pageSize;
                page++;

            } catch (Exception e) {
                log.error("同步订单异常: storeId={}, page={}", storeId, page, e);
                totalFail++;
                hasMore = false;
            }
        }

        log.info("订单同步完成: storeId={}, success={}, fail={}", storeId, totalSuccess, totalFail);
        return new SyncResultImpl(true, totalSuccess + totalFail, totalSuccess, totalFail, null);
    }

    @Override
    public List<PlatformOrderDTO> pullPlatformOrders(Long storeId, LocalDateTime startTime,
                                                     LocalDateTime endTime, int page, int pageSize) {
        ShopStore store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }

        PlatformAdapter adapter = adapterFactory.getAdapter(store.getPlatformType());
        OrderPullResult pullResult = adapter.pullOrders(
                store.getAccessToken(), startTime, endTime, page, pageSize
        );

        if (!pullResult.isSuccess()) {
            throw new BusinessException(ResultCode.STORE_PLATFORM_ERROR, pullResult.getFailReason());
        }

        return (List<PlatformOrderDTO>) (List<?>) pullResult.getOrders();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessResult processPlatformOrders(Long storeId, List<PlatformOrderDTO> platformOrders) {
        int newCount = 0;
        int updateCount = 0;
        int failCount = 0;

        ShopStore store = storeMapper.selectById(storeId);

        for (PlatformOrderDTO platformOrder : platformOrders) {
            try {
                // 检查订单是否已存在
                OrdOrder existingOrder = orderMapper.selectOne(
                        new LambdaQueryWrapper<OrdOrder>()
                                .eq(OrdOrder::getOrderNo, platformOrder.getOrderNo())
                );

                if (existingOrder != null) {
                    // 更新订单状态
                    updateOrderStatus(existingOrder, platformOrder);
                    updateCount++;
                } else {
                    // 创建新订单
                    createOrder(store, platformOrder);
                    newCount++;
                }

            } catch (Exception e) {
                log.error("处理订单失败: orderNo={}", platformOrder.getOrderNo(), e);
                failCount++;
            }
        }

        return new ProcessResultImpl(platformOrders.size(), newCount, updateCount, failCount);
    }

    /**
     * 创建订单
     */
    private void createOrder(ShopStore store, PlatformOrderDTO platformOrder) {
        OrdOrder order = new OrdOrder();
        order.setOrderNo(generateOrderNo());
        order.setTenantId(store.getTenantId());
        order.setStoreId(store.getId());
        order.setPlatformType(store.getPlatformType());
        order.setPlatformOrderNo(platformOrder.getOrderId());
        order.setOrderStatus(mapOrderStatus(platformOrder.getOrderStatus()));
        order.setPayAmount(BigDecimal.valueOf(platformOrder.getPayAmount()).divide(BigDecimal.valueOf(100)));
        order.setBuyerNickname(platformOrder.getBuyerNickname());
        order.setReceiverName(platformOrder.getReceiverName());
        order.setReceiverPhone(platformOrder.getReceiverPhone());
        order.setReceiverAddress(platformOrder.getReceiverAddress());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        orderMapper.insert(order);

        log.info("创建订单成功: orderNo={}, platformOrderNo={}", order.getOrderNo(), platformOrder.getOrderId());
    }

    /**
     * 更新订单状态
     */
    private void updateOrderStatus(OrdOrder existingOrder, PlatformOrderDTO platformOrder) {
        int newStatus = mapOrderStatus(platformOrder.getOrderStatus());
        if (existingOrder.getOrderStatus() != newStatus) {
            existingOrder.setOrderStatus(newStatus);
            existingOrder.setUpdatedAt(LocalDateTime.now());

            // 根据状态更新时间
            if (newStatus == 3) { // 已发货
                existingOrder.setShipTime(LocalDateTime.now());
            } else if (newStatus == 4) { // 已签收
                existingOrder.setReceiveTime(LocalDateTime.now());
            } else if (newStatus == 5) { // 已完成
                existingOrder.setFinishTime(LocalDateTime.now());
            }

            orderMapper.updateById(existingOrder);
            log.info("更新订单状态: orderNo={}, oldStatus={}, newStatus={}",
                    existingOrder.getOrderNo(), existingOrder.getOrderStatus(), newStatus);
        }
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * 映射平台订单状态到中台状态
     */
    private int mapOrderStatus(int platformStatus) {
        // 各平台订单状态映射
        // 0=待确认 1=已确认 2=待发货 3=已发货 4=已签收 5=已完成 9=已取消
        return platformStatus;
    }

    @Override
    public SyncResult syncOrderStatus(String orderNo) {
        OrdOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrdOrder>().eq(OrdOrder::getOrderNo, orderNo)
        );
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "订单不存在");
        }

        ShopStore store = storeMapper.selectById(order.getStoreId());
        PlatformAdapter adapter = adapterFactory.getAdapter(store.getPlatformType());

        // TODO: 调用平台API查询订单状态并更新

        return new SyncResultImpl(true, 1, 1, 0, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShipResult shipOrder(String orderNo, String logisticsCompany, String logisticsNo) {
        log.info("订单发货: orderNo={}, logisticsCompany={}, logisticsNo={}", orderNo, logisticsCompany, logisticsNo);

        OrdOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrdOrder>().eq(OrdOrder::getOrderNo, orderNo)
        );
        if (order == null) {
            return new ShipResultImpl(false, "订单不存在");
        }

        if (order.getOrderStatus() != 2) { // 待发货
            return new ShipResultImpl(false, "订单状态不是待发货");
        }

        ShopStore store = storeMapper.selectById(order.getStoreId());
        PlatformAdapter adapter = adapterFactory.getAdapter(store.getPlatformType());

        // 调用平台API发货
        PlatformAdapter.ShipResult platformResult = adapter.shipOrder(
                store.getAccessToken(), order.getPlatformOrderNo(), logisticsCompany, logisticsNo
        );

        if (!platformResult.isSuccess()) {
            return new ShipResultImpl(false, platformResult.getFailReason());
        }

        // 更新订单状态
        order.setOrderStatus(3); // 已发货
        order.setLogisticsCompany(logisticsCompany);
        order.setLogisticsNo(logisticsNo);
        order.setShipTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单发货成功: orderNo={}", orderNo);
        return new ShipResultImpl(true, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchShipResult batchShip(List<ShipItem> shipItems) {
        List<ShipResult> results = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        for (ShipItem item : shipItems) {
            ShipResult result = shipOrder(item.getOrderNo(), item.getLogisticsCompany(), item.getLogisticsNo());
            results.add(result);

            if (result.isSuccess()) {
                successCount++;
            } else {
                failCount++;
            }
        }

        return new BatchShipResultImpl(shipItems.size(), successCount, failCount, results);
    }

    @Override
    public PageResult<OrdOrder> pageOrders(long current, long size, Long tenantId,
                                           Long storeId, Integer orderStatus,
                                           LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<OrdOrder> wrapper = new LambdaQueryWrapper<OrdOrder>()
                .eq(OrdOrder::getTenantId, tenantId)
                .eq(storeId != null, OrdOrder::getStoreId, storeId)
                .eq(orderStatus != null, OrdOrder::getOrderStatus, orderStatus)
                .ge(startTime != null, OrdOrder::getCreatedAt, startTime)
                .le(endTime != null, OrdOrder::getCreatedAt, endTime)
                .orderByDesc(OrdOrder::getCreatedAt);

        Page<OrdOrder> page = orderMapper.selectPage(new Page<>(current, size), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords(), current, size);
    }

    @Override
    public OrdOrder getOrderDetail(String orderNo) {
        return orderMapper.selectOne(
                new LambdaQueryWrapper<OrdOrder>().eq(OrdOrder::getOrderNo, orderNo)
        );
    }

    @Override
    public List<OrdOrder> getOrderItems(String orderNo) {
        // TODO: 查询订单明细
        return List.of();
    }

    // ========== 内部类实现 ==========

    private static class SyncResultImpl implements SyncResult {
        private final boolean success;
        private final int totalCount;
        private final int successCount;
        private final int failCount;
        private final String failReason;

        public SyncResultImpl(boolean success, int totalCount, int successCount, int failCount, String failReason) {
            this.success = success;
            this.totalCount = totalCount;
            this.successCount = successCount;
            this.failCount = failCount;
            this.failReason = failReason;
        }

        @Override public boolean isSuccess() { return success; }
        @Override public int getTotalCount() { return totalCount; }
        @Override public int getSuccessCount() { return successCount; }
        @Override public int getFailCount() { return failCount; }
        @Override public String getFailReason() { return failReason; }
    }

    private static class ProcessResultImpl implements ProcessResult {
        private final int totalCount;
        private final int newCount;
        private final int updateCount;
        private final int failCount;

        public ProcessResultImpl(int totalCount, int newCount, int updateCount, int failCount) {
            this.totalCount = totalCount;
            this.newCount = newCount;
            this.updateCount = updateCount;
            this.failCount = failCount;
        }

        @Override public int getTotalCount() { return totalCount; }
        @Override public int getNewCount() { return newCount; }
        @Override public int getUpdateCount() { return updateCount; }
        @Override public int getFailCount() { return failCount; }
    }

    private static class ShipResultImpl implements ShipResult {
        private final boolean success;
        private final String failReason;

        public ShipResultImpl(boolean success, String failReason) {
            this.success = success;
            this.failReason = failReason;
        }

        @Override public boolean isSuccess() { return success; }
        @Override public String getFailReason() { return failReason; }
    }

    private static class BatchShipResultImpl implements BatchShipResult {
        private final int totalCount;
        private final int successCount;
        private final int failCount;
        private final List<ShipResult> results;

        public BatchShipResultImpl(int totalCount, int successCount, int failCount, List<ShipResult> results) {
            this.totalCount = totalCount;
            this.successCount = successCount;
            this.failCount = failCount;
            this.results = results;
        }

        @Override public int getTotalCount() { return totalCount; }
        @Override public int getSuccessCount() { return successCount; }
        @Override public int getFailCount() { return failCount; }
        @Override public List<ShipResult> getResults() { return results; }
    }
}
