package com.aishop.platform.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 铺货任务表
 */
@Data
@TableName("shop_publish_task")
public class ShopPublishTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 任务编号 */
    @TableField("task_no")
    private String taskNo;

    /** 任务类型：1=铺货 2=更新 3=下架 */
    @TableField("task_type")
    private Integer taskType;

    /** 任务状态：0=待执行 1=执行中 2=已完成 3=部分失败 4=失败 5=已取消 */
    @TableField("task_status")
    private Integer taskStatus;

    /** 总数量 */
    @TableField("total_count")
    private Integer totalCount;

    /** 成功数量 */
    @TableField("success_count")
    private Integer successCount;

    /** 失败数量 */
    @TableField("fail_count")
    private Integer failCount;

    /** 标题策略：1=原样 2=替换 3=模板 4=AI */
    @TableField("title_strategy")
    private Integer titleStrategy;

    /** 标题模板 */
    @TableField("title_template")
    private String titleTemplate;

    /** 价格策略：1=原价 2=加价 3=比例 */
    @TableField("price_strategy")
    private Integer priceStrategy;

    /** 价格值（加价值或比例） */
    @TableField("price_value")
    private BigDecimal priceValue;

    /** 库存策略：1=全部 2=固定 3=比例 */
    @TableField("inventory_strategy")
    private Integer inventoryStrategy;

    /** 库存值 */
    @TableField("inventory_value")
    private Integer inventoryValue;

    /** 创建人ID */
    @TableField("created_by")
    private Long createdBy;

    /** 开始执行时间 */
    @TableField("started_at")
    private LocalDateTime startedAt;

    /** 完成时间 */
    @TableField("finished_at")
    private LocalDateTime finishedAt;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
