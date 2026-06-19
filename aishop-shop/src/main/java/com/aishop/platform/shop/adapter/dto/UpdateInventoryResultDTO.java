package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

/**
 * 更新库存结果DTO
 */
@Data
public class UpdateInventoryResultDTO implements PlatformAdapter.UpdateInventoryResult {

    /** 是否成功 */
    private boolean success;

    /** 失败原因 */
    private String failReason;

    public UpdateInventoryResultDTO() {}

    public static UpdateInventoryResultDTO success() {
        UpdateInventoryResultDTO result = new UpdateInventoryResultDTO();
        result.setSuccess(true);
        return result;
    }

    public static UpdateInventoryResultDTO fail(String failReason) {
        UpdateInventoryResultDTO result = new UpdateInventoryResultDTO();
        result.setSuccess(false);
        result.setFailReason(failReason);
        return result;
    }
}
