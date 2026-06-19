package com.aishop.platform.shop.adapter.dto;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 授权令牌DTO
 */
@Data
public class AuthTokenDTO implements PlatformAdapter.AuthToken {

    /** 访问令牌 */
    private String accessToken;

    /** 刷新令牌 */
    private String refreshToken;

    /** 过期时间 */
    private LocalDateTime expireAt;

    /** 平台店铺ID */
    private String shopId;

    /** 平台店铺名称 */
    private String shopName;

    public AuthTokenDTO() {}

    public AuthTokenDTO(String accessToken, String refreshToken, LocalDateTime expireAt) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expireAt = expireAt;
    }

    public AuthTokenDTO(String accessToken, String refreshToken, LocalDateTime expireAt,
                        String shopId, String shopName) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expireAt = expireAt;
        this.shopId = shopId;
        this.shopName = shopName;
    }
}
