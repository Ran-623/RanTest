package com.aishop.platform.product.controller;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.Result;
import com.aishop.platform.product.entity.ProdSpu;
import com.aishop.platform.product.service.ProdSpuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * SPU 管理 Controller
 */
@RestController
@RequestMapping("/api/prod/spu")
@RequiredArgsConstructor
public class ProdSpuController {

    private final ProdSpuService prodSpuService;

    /**
     * 分页查询SPU列表
     */
    @GetMapping("/page")
    public Result<PageResult<ProdSpu>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer auditStatus) {
        return Result.ok(prodSpuService.pageList(current, size, tenantId, categoryId, auditStatus));
    }

    /**
     * 查询SPU详情
     */
    @GetMapping("/{id}")
    public Result<ProdSpu> detail(@PathVariable Long id) {
        return Result.ok(prodSpuService.getById(id));
    }

    /**
     * 创建SPU
     */
    @PostMapping
    public Result<Long> create(@RequestBody @Valid ProdSpu spu) {
        return Result.ok(prodSpuService.createSpu(spu));
    }

    /**
     * 提交审核
     */
    @PutMapping("/{id}/submit-audit")
    public Result<Void> submitAudit(@PathVariable Long id, @RequestParam Long tenantId) {
        prodSpuService.submitAudit(id, tenantId);
        return Result.ok();
    }

    /**
     * 审核SPU
     */
    @PutMapping("/{id}/audit")
    public Result<Void> audit(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String remark,
            @RequestParam Long auditBy) {
        prodSpuService.auditSpu(id, status, remark, auditBy);
        return Result.ok();
    }
}
