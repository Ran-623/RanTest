package com.aishop.platform.shop.controller;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.Result;
import com.aishop.platform.shop.entity.ShopStore;
import com.aishop.platform.shop.service.ShopStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 店铺管理 Controller
 */
@RestController
@RequestMapping("/api/shop/store")
@RequiredArgsConstructor
public class ShopStoreController {

    private final ShopStoreService shopStoreService;

    /**
     * 分页查询店铺列表
     */
    @GetMapping("/page")
    public Result<PageResult<ShopStore>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam Long tenantId,
            @RequestParam(required = false) Integer platformType,
            @RequestParam(required = false) Integer authStatus) {
        return Result.ok(shopStoreService.pageList(current, size, tenantId, platformType, authStatus));
    }

    /**
     * 查询租户下的所有店铺
     */
    @GetMapping("/list")
    public Result<List<ShopStore>> list(@RequestParam Long tenantId) {
        return Result.ok(shopStoreService.listByTenant(tenantId));
    }

    /**
     * 根据平台类型查询店铺
     */
    @GetMapping("/list/platform")
    public Result<List<ShopStore>> listByPlatform(
            @RequestParam Long tenantId,
            @RequestParam Integer platformType) {
        return Result.ok(shopStoreService.listByPlatform(tenantId, platformType));
    }

    /**
     * 查询店铺详情
     */
    @GetMapping("/{id}")
    public Result<ShopStore> detail(@PathVariable Long id) {
        return Result.ok(shopStoreService.getById(id));
    }

    /**
     * 创建店铺
     */
    @PostMapping
    public Result<Long> create(@RequestBody @Valid ShopStore store) {
        return Result.ok(shopStoreService.createStore(store));
    }

    /**
     * 更新店铺信息
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ShopStore store) {
        store.setId(id);
        shopStoreService.updateStore(store);
        return Result.ok();
    }

    /**
     * 禁用店铺
     */
    @PutMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Long id) {
        shopStoreService.disableStore(id);
        return Result.ok();
    }

    /**
     * 启用店铺
     */
    @PutMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable Long id) {
        shopStoreService.enableStore(id);
        return Result.ok();
    }

    /**
     * 删除店铺
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        shopStoreService.deleteStore(id);
        return Result.ok();
    }
}
