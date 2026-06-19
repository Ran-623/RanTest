package com.aishop.platform.system.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    /** 所属租户ID（0=平台级角色） */
    @TableField("tenant_id")
    private Long tenantId;

    /** 角色编码 */
    @TableField("role_code")
    private String roleCode;

    /** 角色名称 */
    @TableField("role_name")
    private String roleName;

    /** 角色类型：1=系统预设 2=自定义 */
    @TableField("role_type")
    private Integer roleType;

    /** 数据权限范围：1=全部 2=本租户 3=本部门 4=仅本人 */
    @TableField("data_scope")
    private Integer dataScope;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 状态：0=禁用 1=正常 */
    @TableField("status")
    private Integer status;
}
