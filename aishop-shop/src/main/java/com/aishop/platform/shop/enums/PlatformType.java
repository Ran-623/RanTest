package com.aishop.platform.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 平台类型枚举
 */
@Getter
@AllArgsConstructor
public enum PlatformType {

    DOUYIN(1, "抖音小店"),
    KUAISHOU(2, "快手小店"),
    PINDUODUO(3, "拼多多"),
    TAOBAO(4, "淘宝"),
    SHIPINHAO(5, "视频号小店"),
    JINGDONG(6, "京东");

    private final int code;
    private final String name;

    /**
     * 根据code获取枚举
     */
    public static PlatformType getByCode(int code) {
        for (PlatformType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的平台类型: " + code);
    }
}
