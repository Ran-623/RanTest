package com.aishop.platform.shop.service;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.shop.entity.ShopStore;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 平台店铺 Service
 */
public interface ShopStoreService extends IService<ShopStore> {

    /**
     * 分页查询店铺列表
     *
     * @param current      当前页
     * @param size         每页大小
     * @param tenantId     租户ID
     * @param platformType 平台类型（可选）
     * @param authStatus   授权状态（可选）
     * @return 分页结果
     */
    PageResult<ShopStore> pageList(long current, long size, Long tenantId,
                                   Integer platformType, Integer authStatus);

    /**
     * 查询租户下的所有店铺
     *
     * @param tenantId 租户ID
     * @return 店铺列表
     */
    List<ShopStore> listByTenant(Long tenantId);

    /**
     * 根据平台类型查询店铺
     *
     * @param tenantId     租户ID
     * @param platformType 平台类型
     * @return 店铺列表
     */
    List<ShopStore> listByPlatform(Long tenantId, Integer platformType);

    /**
     * 创建店铺（待授权状态）
     *
     * @param store 店铺信息
     * @return 店铺ID
     */
    Long createStore(ShopStore store);

    /**
     * 更新店铺信息
     *
     * @param store 店铺信息
     */
    void updateStore(ShopStore store);

    /**
     * 更新店铺授权信息
     *
     * @param storeId      店铺ID
     * @param accessToken  访问令牌
     * @param refreshToken 刷新令牌
     * @param expireAt     过期时间
     */
    void updateAuthInfo(Long storeId, String accessToken, String refreshToken,
                        java.time.LocalDateTime expireAt);

    /**
     * 禁用店铺
     *
     * @param storeId 店铺ID
     */
    void disableStore(Long storeId);

    /**
     * 启用店铺
     *
     * @param storeId 店铺ID
     */
    void enableStore(Long storeId);

    /**
     * 删除店铺
     *
     * @param storeId 店铺ID
     */
    void deleteStore(Long storeId);
}
