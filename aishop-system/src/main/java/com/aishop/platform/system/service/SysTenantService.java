package com.aishop.platform.system.service;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.system.entity.SysTenant;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 租户 Service
 */
public interface SysTenantService extends IService<SysTenant> {

    /**
     * 分页查询租户
     *
     * @param current 当前页
     * @param size    每页大小
     * @param type    租户类型（可选）
     * @param status  状态（可选）
     * @return 分页结果
     */
    PageResult<SysTenant> pageList(long current, long size, Integer type, Integer status);

    /**
     * 创建租户
     *
     * @param tenant 租户信息
     * @return 租户ID
     */
    Long createTenant(SysTenant tenant);

    /**
     * 审核租户
     *
     * @param tenantId 租户ID
     * @param status   审核结果：1=通过 2=驳回
     * @param remark   审核备注
     */
    void auditTenant(Long tenantId, Integer status, String remark);
}
