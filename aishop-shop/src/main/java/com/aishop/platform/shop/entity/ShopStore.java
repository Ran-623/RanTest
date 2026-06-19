package com.aishop.platform.shop.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 平台店铺表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shop_store")
public class ShopStore extends BaseEntity {

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 店铺名称 */
    @TableField("store_name")
    private String storeName;

    /** 平台类型：1=抖音 2=快手 3=拼多多 4=淘宝 5=视频号 6=京东 */
    @TableField("platform_type")
    private Integer platformType;

    /** 平台店铺ID */
    @TableField("platform_shop_id")
    private String platformShopId;

    /** 平台店铺名称 */
    @TableField("platform_shop_name")
    private String platformShopName;

    /** 授权状态：0=待授权 1=授权中 2=已授权 3=授权过期 4=授权失败 */
    @TableField("auth_status")
    private Integer authStatus;

    /** 访问令牌（加密存储） */
    @TableField("access_token")
    private String accessToken;

    /** 刷新令牌（加密存储） */
    @TableField("refresh_token")
    private String refreshToken;

    /** 令牌过期时间 */
    @TableField("token_expire_at")
    private LocalDateTime tokenExpireAt;

    /** 授权时间 */
    @TableField("auth_time")
    private LocalDateTime authTime;

    /** 店铺分组ID */
    @TableField("store_group_id")
    private Long storeGroupId;

    /** 店铺状态：0=禁用 1=正常 */
    @TableField("store_status")
    private Integer storeStatus;

    /** 店铺配置JSON */
    @TableField("config")
    private String config;

    /** 备注 */
    @TableField("remark")
    private String remark;
}
