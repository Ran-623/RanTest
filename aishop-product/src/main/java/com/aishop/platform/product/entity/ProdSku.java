package com.aishop.platform.product.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * SKU（库存量单位）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prod_sku")
public class ProdSku extends BaseEntity {

    /** 所属租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 所属SPU ID */
    @TableField("spu_id")
    private Long spuId;

    /** SKU编码 */
    @TableField("sku_code")
    private String skuCode;

    /** 商品条码（EAN/UPC） */
    @TableField("barcode")
    private String barcode;

    /** 规格描述（如：红色/XL） */
    @TableField("spec_desc")
    private String specDesc;

    /** 规格属性值（JSON） */
    @TableField("spec_json")
    private String specJson;

    /** 供货价 */
    @TableField("supply_price")
    private BigDecimal supplyPrice;

    /** 市场价（建议零售价） */
    @TableField("market_price")
    private BigDecimal marketPrice;

    /** 成本价 */
    @TableField("cost_price")
    private BigDecimal costPrice;

    /** SKU主图 */
    @TableField("main_image")
    private String mainImage;

    /** 重量（kg） */
    @TableField("weight")
    private BigDecimal weight;

    /** 状态：0=禁用 1=正常 */
    @TableField("status")
    private Integer status;
}
