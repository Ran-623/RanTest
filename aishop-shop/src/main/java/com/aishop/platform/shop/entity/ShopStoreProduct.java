package com.aishop.platform.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店铺商品表（店铺维度的商品映射）
 */
@Data
@TableName("shop_store_product")
public class ShopStoreProduct implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 店铺ID */
    @TableField("store_id")
    private Long storeId;

    /** 本地SPU ID */
    @TableField("spu_id")
    private Long spuId;

    /** 本地SKU ID */
    @TableField("sku_id")
    private Long skuId;

    /** 平台商品ID */
    @TableField("platform_product_id")
    private String platformProductId;

    /** 平台SKU ID */
    @TableField("platform_sku_id")
    private String platformSkuId;

    /** 平台外部商品ID（商家编码） */
    @TableField("platform_outer_id")
    private String platformOuterId;

    /** 平台商品名称 */
    @TableField("platform_product_name")
    private String platformProductName;

    /** 平台售价 */
    @TableField("platform_price")
    private BigDecimal platformPrice;

    /** 平台库存 */
    @TableField("platform_inventory")
    private Integer platformInventory;

    /** 商品状态：0=下架 1=上架 2=审核中 3=违规 */
    @TableField("product_status")
    private Integer productStatus;

    /** 同步状态：0=待同步 1=同步中 2=已同步 3=同步失败 */
    @TableField("sync_status")
    private Integer syncStatus;

    /** 最后同步时间 */
    @TableField("last_sync_time")
    private LocalDateTime lastSyncTime;

    /** 同步失败原因 */
    @TableField("sync_fail_reason")
    private String syncFailReason;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
