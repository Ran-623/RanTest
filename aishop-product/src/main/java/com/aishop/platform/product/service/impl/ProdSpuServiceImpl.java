package com.aishop.platform.product.service.impl;

import cn.hutool.core.util.StrUtil;
import com.aishop.platform.common.exception.BusinessException;
import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.ResultCode;
import com.aishop.platform.product.entity.ProdSpu;
import com.aishop.platform.product.mapper.ProdSpuMapper;
import com.aishop.platform.product.service.ProdSpuService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * SPU Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProdSpuServiceImpl extends ServiceImpl<ProdSpuMapper, ProdSpu>
        implements ProdSpuService {

    @Override
    public PageResult<ProdSpu> pageList(long current, long size, Long tenantId,
                                         Long categoryId, Integer auditStatus) {
        LambdaQueryWrapper<ProdSpu> wrapper = new LambdaQueryWrapper<ProdSpu>()
                .eq(tenantId != null, ProdSpu::getTenantId, tenantId)
                .eq(categoryId != null, ProdSpu::getCategoryId, categoryId)
                .eq(auditStatus != null, ProdSpu::getAuditStatus, auditStatus)
                .orderByDesc(ProdSpu::getCreatedAt);

        Page<ProdSpu> page = this.page(new Page<>(current, size), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords(), current, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSpu(ProdSpu spu) {
        // 校验SPU编码唯一性
        boolean exists = this.lambdaQuery()
                .eq(ProdSpu::getTenantId, spu.getTenantId())
                .eq(ProdSpu::getSpuCode, spu.getSpuCode())
                .exists();
        if (exists) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXIST, "SPU编码已存在");
        }
        spu.setAuditStatus(0); // 草稿
        spu.setStatus(0);      // 未上架
        this.save(spu);
        log.info("创建SPU: id={}, code={}", spu.getId(), spu.getSpuCode());
        return spu.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit(Long spuId, Long tenantId) {
        ProdSpu spu = this.getById(spuId);
        if (spu == null || !spu.getTenantId().equals(tenantId)) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        if (spu.getAuditStatus() != 0 && spu.getAuditStatus() != 4) {
            throw new BusinessException("当前状态不可提交审核");
        }
        this.lambdaUpdate()
                .eq(ProdSpu::getId, spuId)
                .set(ProdSpu::getAuditStatus, 1) // 待审核
                .update();
        log.info("提交审核: spuId={}", spuId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditSpu(Long spuId, Integer status, String remark, Long auditBy) {
        ProdSpu spu = this.getById(spuId);
        if (spu == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        if (spu.getAuditStatus() != 1 && spu.getAuditStatus() != 2) {
            throw new BusinessException("当前状态不可审核");
        }
        // status: 3=通过, 4=驳回
        this.lambdaUpdate()
                .eq(ProdSpu::getId, spuId)
                .set(ProdSpu::getAuditStatus, status)
                .set(StrUtil.isNotBlank(remark), ProdSpu::getAuditRemark, remark)
                .set(ProdSpu::getAuditBy, auditBy)
                .set(ProdSpu::getAuditAt, LocalDateTime.now())
                .update();
        log.info("审核SPU: spuId={}, status={}", spuId, status);
    }
}
