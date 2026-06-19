package com.aishop.platform.shop.job;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import com.aishop.platform.shop.adapter.PlatformAdapterFactory;
import com.aishop.platform.shop.entity.ShopStore;
import com.aishop.platform.shop.enums.AuthStatus;
import com.aishop.platform.shop.mapper.ShopStoreMapper;
import com.aishop.platform.shop.service.ShopStoreService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 授权令牌刷新定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenRefreshJob {

    private final ShopStoreMapper storeMapper;
    private final ShopStoreService storeService;
    private final PlatformAdapterFactory adapterFactory;

    /**
     * 每小时检查并刷新即将过期的令牌
     * 提前24小时刷新，避免令牌过期导致同步失败
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void refreshTokens() {
        log.info("开始执行令牌刷新定时任务");

        // 查询即将过期的店铺（24小时内过期）
        LocalDateTime expireThreshold = LocalDateTime.now().plusHours(24);

        List<ShopStore> stores = storeMapper.selectList(
                new LambdaQueryWrapper<ShopStore>()
                        .eq(ShopStore::getAuthStatus, AuthStatus.AUTHORIZED.getCode())
                        .eq(ShopStore::getStoreStatus, 1)
                        .isNotNull(ShopStore::getRefreshToken)
                        .le(ShopStore::getTokenExpireAt, expireThreshold)
        );

        if (stores.isEmpty()) {
            log.info("没有需要刷新令牌的店铺");
            return;
        }

        log.info("需要刷新令牌的店铺数量: {}", stores.size());

        int successCount = 0;
        int failCount = 0;

        for (ShopStore store : stores) {
            try {
                refreshStoreToken(store);
                successCount++;
            } catch (Exception e) {
                failCount++;
                log.error("刷新令牌失败: storeId={}, storeName={}", store.getId(), store.getStoreName(), e);
            }
        }

        log.info("令牌刷新定时任务完成: total={}, success={}, fail={}",
                stores.size(), successCount, failCount);
    }

    /**
     * 刷新单个店铺的令牌
     */
    private void refreshStoreToken(ShopStore store) {
        log.info("刷新店铺令牌: storeId={}, storeName={}, platform={}",
                store.getId(), store.getStoreName(), store.getPlatformType());

        // 获取平台适配器
        PlatformAdapter adapter = adapterFactory.getAdapter(store.getPlatformType());

        // 刷新令牌
        PlatformAdapter.AuthToken newToken = adapter.refreshToken(store.getRefreshToken());

        // 更新店铺授权信息
        storeService.updateAuthInfo(
                store.getId(),
                newToken.getAccessToken(),
                newToken.getRefreshToken(),
                newToken.getExpireAt()
        );

        log.info("刷新店铺令牌成功: storeId={}, newExpireAt={}",
                store.getId(), newToken.getExpireAt());
    }

    /**
     * 每天凌晨3点检查授权过期的店铺
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void checkExpiredTokens() {
        log.info("开始执行授权过期检查任务");

        // 查询已过期的店铺
        List<ShopStore> expiredStores = storeMapper.selectList(
                new LambdaQueryWrapper<ShopStore>()
                        .eq(ShopStore::getAuthStatus, AuthStatus.AUTHORIZED.getCode())
                        .eq(ShopStore::getStoreStatus, 1)
                        .lt(ShopStore::getTokenExpireAt, LocalDateTime.now())
        );

        if (expiredStores.isEmpty()) {
            log.info("没有授权过期的店铺");
            return;
        }

        log.info("授权过期的店铺数量: {}", expiredStores.size());

        for (ShopStore store : expiredStores) {
            try {
                // 更新店铺授权状态为过期
                storeService.updateAuthInfo(
                        store.getId(),
                        null, null, null
                );

                // 更新授权状态为过期
                store.setAuthStatus(AuthStatus.EXPIRED.getCode());
                storeMapper.updateById(store);

                log.warn("店铺授权已过期: storeId={}, storeName={}",
                        store.getId(), store.getStoreName());

                // TODO: 发送授权过期通知

            } catch (Exception e) {
                log.error("处理授权过期店铺失败: storeId={}", store.getId(), e);
            }
        }

        log.info("授权过期检查任务完成");
    }
}
