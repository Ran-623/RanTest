package com.aishop.platform.inventory.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inv_inventory")
public class InvInventory extends BaseEntity {

    /** SKU ID */
    @TableField("sku_id")
    private Long skuId;

    /** 仓库ID */
    @TableField("warehouse_id")
    private Long warehouseId;

    /** 供应商租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 总库存 */
    @TableField("total_qty")
    private Integer totalQty;

    /** 锁定库存（预占） */
    @TableField("locked_qty")
    private Integer lockedQty;

    /** 可用库存 */
    @TableField("available_qty")
    private Integer availableQty;

    /** 安全库存阈值 */
    @TableField("safe_stock")
    private Integer safeStock;
}
