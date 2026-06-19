package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

/**
 * 更新商品结果DTO
 */
@Data
public class UpdateProductResultDTO implements PlatformAdapter.UpdateProductResult {

    /** 是否成功 */
    private boolean success;

    /** 失败原因 */
    private String failReason;

    public UpdateProductResultDTO() {}

    public static UpdateProductResultDTO success() {
        UpdateProductResultDTO result = new UpdateProductResultDTO();
        result.setSuccess(true);
        return result;
    }

    public static UpdateProductResultDTO fail(String failReason) {
        UpdateProductResultDTO result = new UpdateProductResultDTO();
        result.setSuccess(false);
        result.setFailReason(failReason);
        return result;
    }
}
