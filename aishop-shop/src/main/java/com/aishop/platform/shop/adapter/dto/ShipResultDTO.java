package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

/**
 * 发货结果DTO
 */
@Data
public class ShipResultDTO implements PlatformAdapter.ShipResult {

    /** 是否成功 */
    private boolean success;

    /** 失败原因 */
    private String failReason;

    public ShipResultDTO() {}

    public static ShipResultDTO success() {
        ShipResultDTO result = new ShipResultDTO();
        result.setSuccess(true);
        return result;
    }

    public static ShipResultDTO fail(String failReason) {
        ShipResultDTO result = new ShipResultDTO();
        result.setSuccess(false);
        result.setFailReason(failReason);
        return result;
    }
}
