package com.aishop.platform.inventory.mapper;

import com.aishop.platform.inventory.entity.InvInventory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 库存 Mapper
 */
@Mapper
public interface InvInventoryMapper extends BaseMapper<InvInventory> {

    /**
     * CAS 扣减库存（乐观锁）
     *
     * @param skuId       SKU ID
     * @param warehouseId 仓库ID
     * @param quantity    扣减数量
     * @return 影响行数
     */
    @Update("UPDATE inv_inventory SET " +
            "locked_qty = locked_qty + #{quantity}, " +
            "available_qty = available_qty - #{quantity}, " +
            "version = version + 1 " +
            "WHERE sku_id = #{skuId} AND warehouse_id = #{warehouseId} " +
            "AND available_qty >= #{quantity} AND deleted = 0")
    int lockStock(@Param("skuId") Long skuId,
                  @Param("warehouseId") Long warehouseId,
                  @Param("quantity") Integer quantity);

    /**
     * 释放预占库存
     */
    @Update("UPDATE inv_inventory SET " +
            "locked_qty = locked_qty - #{quantity}, " +
            "available_qty = available_qty + #{quantity}, " +
            "version = version + 1 " +
            "WHERE sku_id = #{skuId} AND warehouse_id = #{warehouseId} " +
            "AND locked_qty >= #{quantity} AND deleted = 0")
    int releaseStock(@Param("skuId") Long skuId,
                     @Param("warehouseId") Long warehouseId,
                     @Param("quantity") Integer quantity);
}
