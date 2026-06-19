package com.aishop.platform.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 店铺状态枚举
 */
@Getter
@AllArgsConstructor
public enum StoreStatus {

    DISABLED(0, "禁用"),
    NORMAL(1, "正常");

    private final int code;
    private final String name;
}
