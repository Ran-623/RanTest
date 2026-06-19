package com.aishop.platform.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 授权状态枚举
 */
@Getter
@AllArgsConstructor
public enum AuthStatus {

    PENDING(0, "待授权"),
    AUTHORIZING(1, "授权中"),
    AUTHORIZED(2, "已授权"),
    EXPIRED(3, "授权过期"),
    FAILED(4, "授权失败");

    private final int code;
    private final String name;
}
