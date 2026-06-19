package com.aishop.platform.order.entity;

import com.aishop.platform.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单主表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_order")
public class OrdOrder extends BaseEntity {

    /** 供应商租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /** 店铺ID（店群系统） */
    @TableField("store_id")
    private Long storeId;

    /** 渠道ID（原有系统） */
    @TableField("channel_id")
    private Long channelId;

    /** 中台订单号 */
    @TableField("order_no")
    private String orderNo;

    /** 平台订单号（店群系统） */
    @TableField("platform_order_no")
    private String platformOrderNo;

    /** 平台类型（店群系统） */
    @TableField("platform_type")
    private Integer platformType;

    /** 渠道端订单号（原有系统） */
    @TableField("channel_order_no")
    private String channelOrderNo;

    /** 父订单号（拆单场景） */
    @TableField("parent_order_no")
    private String parentOrderNo;

    /** 订单类型：1=普通 2=预售 3=团购 */
    @TableField("order_type")
    private Integer orderType;

    /** 订单状态：0=待确认 1=已确认 2=待发货 3=已发货 4=已签收 5=已完成 9=已取消 */
    @TableField("order_status")
    private Integer orderStatus;

    /** 实付金额 */
    @TableField("pay_amount")
    private BigDecimal payAmount;

    /** 商品总金额 */
    @TableField("goods_amount")
    private BigDecimal goodsAmount;

    /** 运费 */
    @TableField("freight_amount")
    private BigDecimal freightAmount;

    /** 优惠金额 */
    @TableField("discount_amount")
    private BigDecimal discountAmount;

    /** 买家昵称 */
    @TableField("buyer_nickname")
    private String buyerNickname;

    /** 收货人姓名 */
    @TableField("receiver_name")
    private String receiverName;

    /** 收货人电话 */
    @TableField("receiver_phone")
    private String receiverPhone;

    /** 收货地址 */
    @TableField("receiver_address")
    private String receiverAddress;

    /** 省 */
    @TableField("receiver_province")
    private String receiverProvince;

    /** 市 */
    @TableField("receiver_city")
    private String receiverCity;

    /** 区 */
    @TableField("receiver_district")
    private String receiverDistrict;

    /** 买家备注 */
    @TableField("buyer_remark")
    private String buyerRemark;

    /** 卖家备注 */
    @TableField("seller_remark")
    private String sellerRemark;

    /** 支付时间 */
    @TableField("pay_time")
    private LocalDateTime payTime;

    /** 发货时间 */
    @TableField("ship_time")
    private LocalDateTime shipTime;

    /** 签收时间 */
    @TableField("receive_time")
    private LocalDateTime receiveTime;

    /** 完成时间 */
    @TableField("finish_time")
    private LocalDateTime finishTime;

    /** 取消时间 */
    @TableField("cancel_time")
    private LocalDateTime cancelTime;

    /** 取消原因 */
    @TableField("cancel_reason")
    private String cancelReason;

    /** 物流公司（店群系统） */
    @TableField("logistics_company")
    private String logisticsCompany;

    /** 物流单号（店群系统） */
    @TableField("logistics_no")
    private String logisticsNo;
}
