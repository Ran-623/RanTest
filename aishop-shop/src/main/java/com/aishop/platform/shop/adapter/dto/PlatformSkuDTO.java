package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

/**
 * 平台SKU DTO
 */
@Data
public class PlatformSkuDTO implements PlatformAdapter.PlatformSku {

    /** 外部SKU编码（商家编码） */
    private String outerId;

    /** 规格描述 */
    private String specDesc;

    /** 价格（单位：分） */
    private long price;

    /** 库存数量 */
    private int stock;

    /** SKU主图 */
    private String mainImage;

    public PlatformSkuDTO() {}

    public PlatformSkuDTO(String outerId, String specDesc, long price, int stock) {
        this.outerId = outerId;
        this.specDesc = specDesc;
        this.price = price;
        this.stock = stock;
    }
}
