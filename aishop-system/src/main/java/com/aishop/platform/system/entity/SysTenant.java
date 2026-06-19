package com.aishop.platform.system.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 租户表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant")
public class SysTenant extends BaseEntity {

    /** 租户编码 */
    @TableField("tenant_code")
    private String tenantCode;

    /** 租户名称 */
    @TableField("tenant_name")
    private String tenantName;

    /** 租户类型：1=供应商 2=渠道商 */
    @TableField("tenant_type")
    private Integer tenantType;

    /** 联系人姓名 */
    @TableField("contact_name")
    private String contactName;

    /** 联系人电话 */
    @TableField("contact_phone")
    private String contactPhone;

    /** 联系人邮箱 */
    @TableField("contact_email")
    private String contactEmail;

    /** 营业执照号 */
    @TableField("license_no")
    private String licenseNo;

    /** 营业执照图片URL */
    @TableField("license_img")
    private String licenseImg;

    /** 状态：0=待审核 1=正常 2=禁用 3=注销 */
    @TableField("status")
    private Integer status;

    /** 审核备注 */
    @TableField("audit_remark")
    private String auditRemark;

    /** 租户到期时间 */
    @TableField("expire_at")
    private LocalDateTime expireAt;
}
