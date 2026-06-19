package com.aishop.platform.product.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * SPU（标准商品单元）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prod_spu")
public class ProdSpu extends BaseEntity {

    /** 所属租户ID（供应商） */
    @TableField("tenant_id")
    private Long tenantId;

    /** SPU编码 */
    @TableField("spu_code")
    private String spuCode;

    /** 商品名称 */
    @TableField("spu_name")
    private String spuName;

    /** 末级类目ID */
    @TableField("category_id")
    private Long categoryId;

    /** 品牌 */
    @TableField("brand")
    private String brand;

    /** 主图URL */
    @TableField("main_image")
    private String mainImage;

    /** 图片列表（JSON数组） */
    @TableField("images")
    private String images;

    /** 商品详情（富文本） */
    @TableField("description")
    private String description;

    /** 重量（kg） */
    @TableField("weight")
    private BigDecimal weight;

    /** 体积（m³） */
    @TableField("volume")
    private BigDecimal volume;

    /** 审核状态：0=草稿 1=待审核 2=审核中 3=已通过 4=已驳回 */
    @TableField("audit_status")
    private Integer auditStatus;

    /** 审核备注 */
    @TableField("audit_remark")
    private String auditRemark;

    /** 审核人ID */
    @TableField("audit_by")
    private Long auditBy;

    /** 审核时间 */
    @TableField("audit_at")
    private LocalDateTime auditAt;

    /** 商品状态：0=未上架 1=已上架 2=已下架 */
    @TableField("status")
    private Integer status;
}
