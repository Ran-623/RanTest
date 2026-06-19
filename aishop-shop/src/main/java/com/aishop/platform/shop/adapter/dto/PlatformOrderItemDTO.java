package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

/**
 * 平台订单明细DTO
 */
@Data
public class PlatformOrderItemDTO implements PlatformAdapter.PlatformOrderItem {

    /** 平台商品ID */
    private String productId;

    /** 平台SKU ID */
    private String skuId;

    /** 商品名称 */
    private String productName;

    /** 规格描述 */
    private String specDesc;

    /** 购买数量 */
    private int quantity;

    /** 成交单价（单位：分） */
    private long unitPrice;

    public PlatformOrderItemDTO() {}
}
