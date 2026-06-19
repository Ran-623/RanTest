package com.aishop.platform.shop.service.impl;

import com.aishop.platform.common.exception.BusinessException;
import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.common.result.ResultCode;
import com.aishop.platform.shop.entity.ShopStore;
import com.aishop.platform.shop.mapper.ShopStoreMapper;
import com.aishop.platform.shop.service.ShopStoreService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 平台店铺 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShopStoreServiceImpl extends ServiceImpl<ShopStoreMapper, ShopStore>
        implements ShopStoreService {

    @Override
    public PageResult<ShopStore> pageList(long current, long size, Long tenantId,
                                          Integer platformType, Integer authStatus) {
        LambdaQueryWrapper<ShopStore> wrapper = new LambdaQueryWrapper<ShopStore>()
                .eq(ShopStore::getTenantId, tenantId)
                .eq(platformType != null, ShopStore::getPlatformType, platformType)
                .eq(authStatus != null, ShopStore::getAuthStatus, authStatus)
                .orderByDesc(ShopStore::getCreatedAt);

        Page<ShopStore> page = this.page(new Page<>(current, size), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords(), current, size);
    }

    @Override
    public List<ShopStore> listByTenant(Long tenantId) {
        return this.lambdaQuery()
                .eq(ShopStore::getTenantId, tenantId)
                .eq(ShopStore::getDeleted, 0)
                .orderByDesc(ShopStore::getCreatedAt)
                .list();
    }

    @Override
    public List<ShopStore> listByPlatform(Long tenantId, Integer platformType) {
        return this.lambdaQuery()
                .eq(ShopStore::getTenantId, tenantId)
                .eq(ShopStore::getPlatformType, platformType)
                .eq(ShopStore::getDeleted, 0)
                .orderByDesc(ShopStore::getCreatedAt)
                .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createStore(ShopStore store) {
        // 校验店铺名称唯一性（同一租户下）
        boolean exists = this.lambdaQuery()
                .eq(ShopStore::getTenantId, store.getTenantId())
                .eq(ShopStore::getStoreName, store.getStoreName())
                .eq(ShopStore::getDeleted, 0)
                .exists();
        if (exists) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXIST, "店铺名称已存在");
        }

        // 设置初始状态
        store.setAuthStatus(0); // 待授权
        store.setStoreStatus(1); // 正常
        this.save(store);
        log.info("创建店铺成功: id={}, name={}, platform={}",
                store.getId(), store.getStoreName(), store.getPlatformType());
        return store.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStore(ShopStore store) {
        ShopStore existing = this.getById(store.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST, "店铺不存在");
        }

        // 如果修改了名称，校验唯一性
        if (store.getStoreName() != null && !store.getStoreName().equals(existing.getStoreName())) {
            boolean exists = this.lambdaQuery()
                    .eq(ShopStore::getTenantId, existing.getTenantId())
                    .eq(ShopStore::getStoreName, store.getStoreName())
                    .ne(ShopStore::getId, store.getId())
                    .eq(ShopStore::getDeleted, 0)
                    .exists();
            if (exists) {
                throw new BusinessException(ResultCode.DATA_ALREADY_EXIST, "店铺名称已存在");
            }
        }

        this.updateById(store);
        log.info("更新店铺成功: id={}", store.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAuthInfo(Long storeId, String accessToken, String refreshToken,
                               LocalDateTime expireAt) {
        ShopStore store = this.getById(storeId);
        if (store == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST, "店铺不存在");
        }

        this.lambdaUpdate()
                .eq(ShopStore::getId, storeId)
                .set(ShopStore::getAccessToken, accessToken)
                .set(ShopStore::getRefreshToken, refreshToken)
                .set(ShopStore::getTokenExpireAt, expireAt)
                .set(ShopStore::getAuthStatus, 2) // 已授权
                .set(ShopStore::getAuthTime, LocalDateTime.now())
                .update();

        log.info("更新店铺授权信息成功: id={}", storeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableStore(Long storeId) {
        ShopStore store = this.getById(storeId);
        if (store == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST, "店铺不存在");
        }

        this.lambdaUpdate()
                .eq(ShopStore::getId, storeId)
                .set(ShopStore::getStoreStatus, 0) // 禁用
                .update();

        log.info("禁用店铺成功: id={}", storeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableStore(Long storeId) {
        ShopStore store = this.getById(storeId);
        if (store == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST, "店铺不存在");
        }

        this.lambdaUpdate()
                .eq(ShopStore::getId, storeId)
                .set(ShopStore::getStoreStatus, 1) // 正常
                .update();

        log.info("启用店铺成功: id={}", storeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStore(Long storeId) {
        ShopStore store = this.getById(storeId);
        if (store == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST, "店铺不存在");
        }

        // 逻辑删除
        this.removeById(storeId);
        log.info("删除店铺成功: id={}", storeId);
    }
}
