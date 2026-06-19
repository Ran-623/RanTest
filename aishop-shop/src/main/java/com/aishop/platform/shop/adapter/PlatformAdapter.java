package com.aishop.platform.shop.adapter;

import com.aishop.platform.shop.enums.PlatformType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 平台适配器接口
 * 各平台实现此接口，提供统一的平台对接能力
 */
public interface PlatformAdapter {

    /**
     * 获取平台类型
     */
    PlatformType getPlatformType();

    /**
     * 获取授权URL
     *
     * @param redirectUri 回调地址
     * @param state       状态参数（防CSRF）
     * @return 授权URL
     */
    String getAuthUrl(String redirectUri, String state);

    /**
     * 用auth_code换取access_token
     *
     * @param authCode 授权码
     * @return 授权令牌信息
     */
    AuthToken exchangeToken(String authCode);

    /**
     * 刷新access_token
     *
     * @param refreshToken 刷新令牌
     * @return 新的授权令牌信息
     */
    AuthToken refreshToken(String refreshToken);

    /**
     * 获取店铺信息
     *
     * @param accessToken 访问令牌
     * @return 店铺信息
     */
    ShopInfo getShopInfo(String accessToken);

    /**
     * 创建商品
     *
     * @param accessToken 访问令牌
     * @param product     商品信息
     * @return 创建结果
     */
    CreateProductResult createProduct(String accessToken, PlatformProduct product);

    /**
     * 更新商品
     *
     * @param accessToken      访问令牌
     * @param platformProductId 平台商品ID
     * @param product          商品信息
     * @return 更新结果
     */
    UpdateProductResult updateProduct(String accessToken, String platformProductId, PlatformProduct product);

    /**
     * 更新库存
     *
     * @param accessToken  访问令牌
     * @param platformSkuId 平台SKU ID
     * @param quantity      库存数量
     * @return 更新结果
     */
    UpdateInventoryResult updateInventory(String accessToken, String platformSkuId, int quantity);

    /**
     * 拉取订单
     *
     * @param accessToken 访问令牌
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param page        页码
     * @param pageSize    每页大小
     * @return 订单列表
     */
    OrderPullResult pullOrders(String accessToken, LocalDateTime startTime, LocalDateTime endTime,
                               int page, int pageSize);

    /**
     * 订单发货
     *
     * @param accessToken      访问令牌
     * @param platformOrderId  平台订单ID
     * @param logisticsCompany 物流公司编码
     * @param logisticsNo      物流单号
     * @return 发货结果
     */
    ShipResult shipOrder(String accessToken, String platformOrderId,
                         String logisticsCompany, String logisticsNo);

    /**
     * 授权令牌信息
     */
    interface AuthToken {
        String getAccessToken();
        String getRefreshToken();
        LocalDateTime getExpireAt();
    }

    /**
     * 店铺信息
     */
    interface ShopInfo {
        String getShopId();
        String getShopName();
    }

    /**
     * 商品信息
     */
    interface PlatformProduct {
        String getName();
        String getCategoryId();
        String getMainImage();
        List<String> getImages();
        String getDescription();
        List<PlatformSku> getSkus();
    }

    /**
     * SKU信息
     */
    interface PlatformSku {
        String getOuterId();
        String getSpecDesc();
        long getPrice(); // 单位：分
        int getStock();
        String getMainImage();
    }

    /**
     * 创建商品结果
     */
    interface CreateProductResult {
        boolean isSuccess();
        String getProductId();
        String getSkuId();
        String getFailReason();
    }

    /**
     * 更新商品结果
     */
    interface UpdateProductResult {
        boolean isSuccess();
        String getFailReason();
    }

    /**
     * 更新库存结果
     */
    interface UpdateInventoryResult {
        boolean isSuccess();
        String getFailReason();
    }

    /**
     * 订单拉取结果
     */
    interface OrderPullResult {
        boolean isSuccess();
        List<PlatformOrder> getOrders();
        int getTotal();
        String getFailReason();
    }

    /**
     * 平台订单
     */
    interface PlatformOrder {
        String getOrderId();
        String getOrderNo();
        int getOrderStatus();
        long getPayAmount();
        String getBuyerNickname();
        String getReceiverName();
        String getReceiverPhone();
        String getReceiverAddress();
        List<PlatformOrderItem> getItems();
    }

    /**
     * 平台订单明细
     */
    interface PlatformOrderItem {
        String getProductId();
        String getSkuId();
        String getProductName();
        String getSpecDesc();
        int getQuantity();
        long getUnitPrice();
    }

    /**
     * 发货结果
     */
    interface ShipResult {
        boolean isSuccess();
        String getFailReason();
    }
}
