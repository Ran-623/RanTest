package com.aishop.platform.inventory.service;

import com.aishop.platform.inventory.entity.InvInventory;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 库存 Service
 */
public interface InvInventoryService extends IService<InvInventory> {

    /**
     * 锁定库存（下单预占）
     *
     * @param skuId       SKU ID
     * @param warehouseId 仓库ID
     * @param quantity    数量
     * @return 是否成功
     */
    boolean lockStock(Long skuId, Long warehouseId, Integer quantity);

    /**
     * 释放库存（取消订单）
     */
    boolean releaseStock(Long skuId, Long warehouseId, Integer quantity);

    /**
     * 查询可用库存
     */
    Integer getAvailableQty(Long skuId, Long warehouseId);
}
