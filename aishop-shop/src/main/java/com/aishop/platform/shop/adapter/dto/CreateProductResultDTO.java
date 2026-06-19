package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

/**
 * 创建商品结果DTO
 */
@Data
public class CreateProductResultDTO implements PlatformAdapter.CreateProductResult {

    /** 是否成功 */
    private boolean success;

    /** 平台商品ID */
    private String productId;

    /** 平台SKU ID */
    private String skuId;

    /** 失败原因 */
    private String failReason;

    public CreateProductResultDTO() {}

    public static CreateProductResultDTO success(String productId, String skuId) {
        CreateProductResultDTO result = new CreateProductResultDTO();
        result.setSuccess(true);
        result.setProductId(productId);
        result.setSkuId(skuId);
        return result;
    }

    public static CreateProductResultDTO fail(String failReason) {
        CreateProductResultDTO result = new CreateProductResultDTO();
        result.setSuccess(false);
        result.setFailReason(failReason);
        return result;
    }
}
