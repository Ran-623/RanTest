package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单拉取结果DTO
 */
@Data
public class OrderPullResultDTO implements PlatformAdapter.OrderPullResult {

    /** 是否成功 */
    private boolean success;

    /** 订单列表 */
    private List<PlatformOrderDTO> orders = new ArrayList<>();

    /** 总数量 */
    private int total;

    /** 失败原因 */
    private String failReason;

    public OrderPullResultDTO() {}

    public static OrderPullResultDTO success(List<PlatformOrderDTO> orders, int total) {
        OrderPullResultDTO result = new OrderPullResultDTO();
        result.setSuccess(true);
        result.setOrders(orders);
        result.setTotal(total);
        return result;
    }

    public static OrderPullResultDTO fail(String failReason) {
        OrderPullResultDTO result = new OrderPullResultDTO();
        result.setSuccess(false);
        result.setFailReason(failReason);
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<PlatformAdapter.PlatformOrder> getOrders() {
        return (List<PlatformAdapter.PlatformOrder>) (List<?>) orders;
    }
}
