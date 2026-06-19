package com.aishop.platform.inventory.service.impl;

import com.aishop.platform.inventory.entity.InvInventory;
import com.aishop.platform.inventory.mapper.InvInventoryMapper;
import com.aishop.platform.inventory.service.InvInventoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 库存 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvInventoryServiceImpl extends ServiceImpl<InvInventoryMapper, InvInventory>
        implements InvInventoryService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockStock(Long skuId, Long warehouseId, Integer quantity) {
        int rows = baseMapper.lockStock(skuId, warehouseId, quantity);
        if (rows > 0) {
            log.info("库存锁定成功: skuId={}, whId={}, qty={}", skuId, warehouseId, quantity);
            return true;
        }
        log.warn("库存锁定失败(库存不足): skuId={}, whId={}, qty={}", skuId, warehouseId, quantity);
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseStock(Long skuId, Long warehouseId, Integer quantity) {
        int rows = baseMapper.releaseStock(skuId, warehouseId, quantity);
        if (rows > 0) {
            log.info("库存释放成功: skuId={}, whId={}, qty={}", skuId, warehouseId, quantity);
            return true;
        }
        log.warn("库存释放失败: skuId={}, whId={}, qty={}", skuId, warehouseId, quantity);
        return false;
    }

    @Override
    public Integer getAvailableQty(Long skuId, Long warehouseId) {
        InvInventory inv = this.lambdaQuery()
                .eq(InvInventory::getSkuId, skuId)
                .eq(InvInventory::getWarehouseId, warehouseId)
                .one();
        return inv != null ? inv.getAvailableQty() : 0;
    }
}
