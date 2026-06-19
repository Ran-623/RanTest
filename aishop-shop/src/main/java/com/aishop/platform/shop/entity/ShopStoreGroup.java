package com.aishop.platform.shop.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 店铺分组表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shop_store_group")
public class ShopStoreGroup extends BaseEntity {

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 分组名称 */
    @TableField("group_name")
    private String groupName;

    /** 分组类型：1=按平台 2=按运营团队 3=自定义 */
    @TableField("group_type")
    private Integer groupType;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 排序 */
    @TableField("sort_order")
    private Integer sortOrder;
}
