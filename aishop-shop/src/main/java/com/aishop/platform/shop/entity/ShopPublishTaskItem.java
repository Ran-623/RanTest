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
 * 铺货任务明细表
 */
@Data
@TableName("shop_publish_task_item")
public class ShopPublishTaskItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 任务ID */
    @TableField("task_id")
    private Long taskId;

    /** SPU ID */
    @TableField("spu_id")
    private Long spuId;

    /** SKU ID */
    @TableField("sku_id")
    private Long skuId;

    /** 目标店铺ID */
    @TableField("store_id")
    private Long storeId;

    /** 状态：0=待处理 1=处理中 2=成功 3=失败 */
    @TableField("item_status")
    private Integer itemStatus;

    /** 平台商品ID */
    @TableField("platform_product_id")
    private String platformProductId;

    /** 平台SKU ID */
    @TableField("platform_sku_id")
    private String platformSkuId;

    /** 发布的标题 */
    @TableField("published_title")
    private String publishedTitle;

    /** 发布的价格 */
    @TableField("published_price")
    private BigDecimal publishedPrice;

    /** 发布的库存 */
    @TableField("published_inventory")
    private Integer publishedInventory;

    /** 失败原因 */
    @TableField("fail_reason")
    private String failReason;

    /** 重试次数 */
    @TableField("retry_count")
    private Integer retryCount;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
