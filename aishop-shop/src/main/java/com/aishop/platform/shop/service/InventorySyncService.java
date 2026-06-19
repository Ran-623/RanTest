package com.aishop.platform.shop.service;

import java.util.List;

/**
 * 库存同步服务接口
 */
public interface InventorySyncService {

    /**
     * 同步库存到店铺
     *
     * @param skuId SKU ID
     * @return 同步结果
     */
    SyncResult syncInventoryToStores(Long skuId);

    /**
     * 同步库存到指定店铺
     *
     * @param skuId SKU ID
     * @param storeId 店铺ID
     * @return 同步结果
     */
    SyncResult syncInventoryToStore(Long skuId, Long storeId);

    /**
     * 批量同步库存
     *
     * @param skuIds SKU ID列表
     * @return 同步结果
     */
    BatchSyncResult batchSyncInventory(List<Long> skuIds);

    /**
     * 更新库存分配
     *
     * @param skuId SKU ID
     * @param storeId 店铺ID
     * @param allocQty 分配数量
     * @param allocMode 分配模式：1=固定 2=比例 3=动态
     */
    void updateAllocation(Long skuId, Long storeId, int allocQty, int allocMode);

    /**
     * 查询库存分配
     *
     * @param skuId SKU ID
     * @return 分配列表
     */
    List<InventoryAllocation> getAllocations(Long skuId);

    /**
     * 扣减库存（订单使用）
     *
     * @param skuId SKU ID
     * @param storeId 店铺ID
     * @param quantity 扣减数量
     * @param orderNo 订单号
     * @return 是否成功
     */
    boolean deductInventory(Long skuId, Long storeId, int quantity, String orderNo);

    /**
     * 释放库存（取消订单使用）
     *
     * @param skuId SKU ID
     * @param storeId 店铺ID
     * @param quantity 释放数量
     * @param orderNo 订单号
     * @return 是否成功
     */
    boolean releaseInventory(Long skuId, Long storeId, int quantity, String orderNo);

    /**
     * 查询库存预警
     *
     * @param tenantId 租户ID
     * @return 预警列表
     */
    List<InventoryAlert> getAlerts(Long tenantId);

    /**
     * 查询SKU可用库存
     *
     * @param skuId SKU ID
     * @return 可用库存
     */
    int getAvailableQuantity(Long skuId);

    /**
     * 查询店铺可用库存
     *
     * @param skuId SKU ID
     * @param storeId 店铺ID
     * @return 可用库存
     */
    int getStoreAvailableQuantity(Long skuId, Long storeId);

    // ========== 内部类定义 ==========

    /**
     * 同步结果
     */
    interface SyncResult {
        boolean isSuccess();
        int getSyncedCount();
        String getFailReason();
    }

    /**
     * 批量同步结果
     */
    interface BatchSyncResult {
        int getTotalCount();
        int getSuccessCount();
        int getFailCount();
    }

    /**
     * 库存分配
     */
    interface InventoryAllocation {
        Long getStoreId();
        String getStoreName();
        int getAllocQty();
        int getUsedQty();
        int getAvailableQty();
    }

    /**
     * 库存预警
     */
    interface InventoryAlert {
        Long getSkuId();
        String getSkuCode();
        int getTotalQty();
        int getAvailableQty();
        int getSafeStock();
        String getAlertLevel(); // WARNING, DANGER
    }
}
