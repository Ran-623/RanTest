package com.aishop.platform.product.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 标准类目表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prod_category")
public class ProdCategory extends BaseEntity {

    /** 父类目ID（0=一级类目） */
    @TableField("parent_id")
    private Long parentId;

    /** 类目编码 */
    @TableField("cat_code")
    private String catCode;

    /** 类目名称 */
    @TableField("cat_name")
    private String catName;

    /** 层级：1=一级 2=二级 3=三级 */
    @TableField("level")
    private Integer level;

    /** 类目图标 */
    @TableField("icon")
    private String icon;

    /** 排序 */
    @TableField("sort_order")
    private Integer sortOrder;

    /** 状态：0=禁用 1=正常 */
    @TableField("status")
    private Integer status;
}
