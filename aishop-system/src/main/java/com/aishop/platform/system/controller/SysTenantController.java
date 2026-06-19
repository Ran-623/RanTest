package com.aishop.platform.system.controller;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.Result;
import com.aishop.platform.system.entity.SysTenant;
import com.aishop.platform.system.service.SysTenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 租户管理 Controller
 */
@RestController
@RequestMapping("/api/sys/tenant")
@RequiredArgsConstructor
public class SysTenantController {

    private final SysTenantService sysTenantService;

    /**
     * 分页查询租户列表
     */
    @GetMapping("/page")
    public Result<PageResult<SysTenant>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        return Result.ok(sysTenantService.pageList(current, size, type, status));
    }

    /**
     * 查询租户详情
     */
    @GetMapping("/{id}")
    public Result<SysTenant> detail(@PathVariable Long id) {
        return Result.ok(sysTenantService.getById(id));
    }

    /**
     * 创建租户
     */
    @PostMapping
    public Result<Long> create(@RequestBody @Valid SysTenant tenant) {
        return Result.ok(sysTenantService.createTenant(tenant));
    }

    /**
     * 审核租户
     */
    @PutMapping("/{id}/audit")
    public Result<Void> audit(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String remark) {
        sysTenantService.auditTenant(id, status, remark);
        return Result.ok();
    }
}
