package com.aishop.platform.product.service;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.product.entity.ProdSpu;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * SPU Service
 */
public interface ProdSpuService extends IService<ProdSpu> {

    /**
     * 分页查询SPU
     */
    PageResult<ProdSpu> pageList(long current, long size, Long tenantId, Long categoryId, Integer auditStatus);

    /**
     * 创建SPU
     */
    Long createSpu(ProdSpu spu);

    /**
     * 提交审核
     */
    void submitAudit(Long spuId, Long tenantId);

    /**
     * 审核SPU
     */
    void auditSpu(Long spuId, Integer status, String remark, Long auditBy);
}
