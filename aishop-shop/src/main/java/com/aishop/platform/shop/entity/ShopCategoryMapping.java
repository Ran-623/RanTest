package com.aishop.platform.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台类目映射表
 */
@Data
@TableName("shop_category_mapping")
public class ShopCategoryMapping implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 平台类型 */
    @TableField("platform_type")
    private Integer platformType;

    /** 平台类目ID */
    @TableField("platform_category_id")
    private String platformCategoryId;

    /** 平台类目名称 */
    @TableField("platform_category_name")
    private String platformCategoryName;

    /** 平台父类目ID */
    @TableField("platform_parent_id")
    private String platformParentId;

    /** 本地类目ID */
    @TableField("local_category_id")
    private Long localCategoryId;

    /** 映射状态：0=禁用 1=正常 */
    @TableField("mapping_status")
    private Integer mappingStatus;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
