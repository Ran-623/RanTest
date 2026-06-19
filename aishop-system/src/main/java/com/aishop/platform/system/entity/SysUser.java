package com.aishop.platform.system.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /** 所属租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 登录用户名 */
    @TableField("username")
    private String username;

    /** 登录密码（BCrypt加密） */
    @TableField("password")
    private String password;

    /** 真实姓名 */
    @TableField("real_name")
    private String realName;

    /** 手机号 */
    @TableField("phone")
    private String phone;

    /** 邮箱 */
    @TableField("email")
    private String email;

    /** 头像URL */
    @TableField("avatar")
    private String avatar;

    /** 状态：0=禁用 1=正常 2=锁定 */
    @TableField("status")
    private Integer status;

    /** 最后登录时间 */
    @TableField("last_login_at")
    private LocalDateTime lastLoginAt;

    /** 最后登录IP */
    @TableField("last_login_ip")
    private String lastLoginIp;
}
