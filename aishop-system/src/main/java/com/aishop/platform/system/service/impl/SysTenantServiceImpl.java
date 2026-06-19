package com.aishop.platform.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.aishop.platform.common.exception.BusinessException;
import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.ResultCode;
import com.aishop.platform.system.entity.SysTenant;
import com.aishop.platform.system.mapper.SysTenantMapper;
import com.aishop.platform.system.service.SysTenantService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 租户 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysTenantServiceImpl extends ServiceImpl<SysTenantMapper, SysTenant>
        implements SysTenantService {

    @Override
    public PageResult<SysTenant> pageList(long current, long size, Integer type, Integer status) {
        LambdaQueryWrapper<SysTenant> wrapper = new LambdaQueryWrapper<SysTenant>()
                .eq(type != null, SysTenant::getTenantType, type)
                .eq(status != null, SysTenant::getStatus, status)
                .orderByDesc(SysTenant::getCreatedAt);

        Page<SysTenant> page = this.page(new Page<>(current, size), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords(), current, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTenant(SysTenant tenant) {
        // 校验编码唯一性
        boolean exists = this.lambdaQuery()
                .eq(SysTenant::getTenantCode, tenant.getTenantCode())
                .exists();
        if (exists) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXIST, "租户编码已存在");
        }
        tenant.setStatus(0); // 待审核
        this.save(tenant);
        log.info("创建租户成功: id={}, code={}", tenant.getId(), tenant.getTenantCode());
        return tenant.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditTenant(Long tenantId, Integer status, String remark) {
        SysTenant tenant = this.getById(tenantId);
        if (tenant == null) {
            throw new BusinessException(ResultCode.TENANT_NOT_FOUND);
        }
        if (tenant.getStatus() != 0) {
            throw new BusinessException("该租户已审核，不可重复操作");
        }
        this.lambdaUpdate()
                .eq(SysTenant::getId, tenantId)
                .set(SysTenant::getStatus, status)
                .set(StrUtil.isNotBlank(remark), SysTenant::getAuditRemark, remark)
                .update();
        log.info("审核租户: id={}, status={}, remark={}", tenantId, status, remark);
    }
}
