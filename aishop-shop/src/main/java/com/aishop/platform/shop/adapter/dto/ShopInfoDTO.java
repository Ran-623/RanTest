package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

/**
 * 店铺信息DTO
 */
@Data
public class ShopInfoDTO implements PlatformAdapter.ShopInfo {

    /** 店铺ID */
    private String shopId;

    /** 店铺名称 */
    private String shopName;

    public ShopInfoDTO() {}

    public ShopInfoDTO(String shopId, String shopName) {
        this.shopId = shopId;
        this.shopName = shopName;
    }
}
