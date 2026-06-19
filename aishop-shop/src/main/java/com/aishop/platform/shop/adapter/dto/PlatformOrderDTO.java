package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 平台订单DTO
 */
@Data
public class PlatformOrderDTO implements PlatformAdapter.PlatformOrder {

    /** 平台订单ID */
    private String orderId;

    /** 订单号 */
    private String orderNo;

    /** 订单状态 */
    private int orderStatus;

    /** 实付金额（单位：分） */
    private long payAmount;

    /** 买家昵称 */
    private String buyerNickname;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    /** 订单明细 */
    private List<PlatformOrderItemDTO> items = new ArrayList<>();

    public PlatformOrderDTO() {}

    @Override
    @SuppressWarnings("unchecked")
    public List<PlatformAdapter.PlatformOrderItem> getItems() {
        return (List<PlatformAdapter.PlatformOrderItem>) (List<?>) items;
    }
}
