package com.aishop.platform.shop.job;

import com.aishop.platform.shop.entity.ShopStore;
import com.aishop.platform.shop.enums.AuthStatus;
import com.aishop.platform.shop.mapper.ShopStoreMapper;
import com.aishop.platform.shop.service.OrderSyncService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单同步定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSyncJob {

    private final ShopStoreMapper storeMapper;
    private final OrderSyncService orderSyncService;

    /**
     * 每5分钟同步一次订单
     * 只同步已授权的店铺
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void syncOrders() {
        log.info("开始执行订单同步定时任务");

        // 查询所有已授权的店铺
        List<ShopStore> stores = storeMapper.selectList(
                new LambdaQueryWrapper<ShopStore>()
                        .eq(ShopStore::getAuthStatus, AuthStatus.AUTHORIZED.getCode())
                        .eq(ShopStore::getStoreStatus, 1)
        );

        if (stores.isEmpty()) {
            log.info("没有需要同步的店铺");
            return;
        }

        // 同步最近1小时的订单
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusHours(1);

        int successCount = 0;
        int failCount = 0;

        for (ShopStore store : stores) {
            try {
                log.info("同步店铺订单: storeId={}, storeName={}", store.getId(), store.getStoreName());
                OrderSyncService.SyncResult result = orderSyncService.syncOrders(
                        store.getId(), startTime, endTime
                );

                if (result.isSuccess()) {
                    successCount++;
                    log.info("店铺订单同步成功: storeId={}, success={}, fail={}",
                            store.getId(), result.getSuccessCount(), result.getFailCount());
                } else {
                    failCount++;
                    log.warn("店铺订单同步失败: storeId={}, reason={}",
                            store.getId(), result.getFailReason());
                }

            } catch (Exception e) {
                failCount++;
                log.error("店铺订单同步异常: storeId={}", store.getId(), e);
            }
        }

        log.info("订单同步定时任务完成: total={}, success={}, fail={}",
                stores.size(), successCount, failCount);
    }

    /**
     * 每天凌晨2点同步前一天的订单（全量对账）
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void syncOrdersDaily() {
        log.info("开始执行每日订单全量同步任务");

        // 查询所有已授权的店铺
        List<ShopStore> stores = storeMapper.selectList(
                new LambdaQueryWrapper<ShopStore>()
                        .eq(ShopStore::getAuthStatus, AuthStatus.AUTHORIZED.getCode())
                        .eq(ShopStore::getStoreStatus, 1)
        );

        if (stores.isEmpty()) {
            log.info("没有需要同步的店铺");
            return;
        }

        // 同步前一天的订单
        LocalDateTime endTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startTime = endTime.minusDays(1);

        int successCount = 0;
        int failCount = 0;

        for (ShopStore store : stores) {
            try {
                log.info("每日全量同步店铺订单: storeId={}, storeName={}", store.getId(), store.getStoreName());
                OrderSyncService.SyncResult result = orderSyncService.syncOrders(
                        store.getId(), startTime, endTime
                );

                if (result.isSuccess()) {
                    successCount++;
                    log.info("每日全量同步成功: storeId={}, success={}, fail={}",
                            store.getId(), result.getSuccessCount(), result.getFailCount());
                } else {
                    failCount++;
                    log.warn("每日全量同步失败: storeId={}, reason={}",
                            store.getId(), result.getFailReason());
                }

            } catch (Exception e) {
                failCount++;
                log.error("每日全量同步异常: storeId={}", store.getId(), e);
            }
        }

        log.info("每日订单全量同步任务完成: total={}, success={}, fail={}",
                stores.size(), successCount, failCount);
    }
}
