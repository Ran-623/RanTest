package com.aishop.platform.shop.service;

import com.aishop.platform.common.result.PageResult;
import com.aishop.platform.shop.entity.ShopPublishTask;
import com.aishop.platform.shop.entity.ShopPublishTaskItem;

import java.util.List;

/**
 * 铺货服务接口
 */
public interface PublishService {

    /**
     * 创建铺货任务
     *
     * @param task 铺货任务信息
     * @param items 铺货明细列表
     * @return 任务ID
     */
    Long createTask(ShopPublishTask task, List<ShopPublishTaskItem> items);

    /**
     * 执行铺货任务
     *
     * @param taskId 任务ID
     */
    void executeTask(Long taskId);

    /**
     * 分页查询铺货任务
     *
     * @param current 当前页
     * @param size 每页大小
     * @param tenantId 租户ID
     * @param taskStatus 任务状态（可选）
     * @return 分页结果
     */
    PageResult<ShopPublishTask> pageTasks(long current, long size, Long tenantId, Integer taskStatus);

    /**
     * 查询任务详情
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    ShopPublishTask getTaskDetail(Long taskId);

    /**
     * 查询任务明细列表
     *
     * @param taskId 任务ID
     * @param itemStatus 明细状态（可选）
     * @return 明细列表
     */
    List<ShopPublishTaskItem> listTaskItems(Long taskId, Integer itemStatus);

    /**
     * 重试失败的铺货项
     *
     * @param taskId 任务ID
     * @return 重试数量
     */
    int retryFailedItems(Long taskId);

    /**
     * 取消铺货任务
     *
     * @param taskId 任务ID
     */
    void cancelTask(Long taskId);

    /**
     * 查询店铺下的铺货商品
     *
     * @param storeId 店铺ID
     * @param spuId SPU ID（可选）
     * @return 铺货明细列表
     */
    List<ShopPublishTaskItem> listStoreProducts(Long storeId, Long spuId);
}
