package com.aishop.platform.shop.adapter.impl;

import com.aishop.platform.shop.adapter.PlatformAdapter;
import com.aishop.platform.shop.adapter.dto.*;
import com.aishop.platform.shop.enums.PlatformType;
import com.aishop.platform.shop.http.HttpClient;
import com.aishop.platform.shop.http.HttpResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 抖音小店适配器
 *
 * 文档参考：https://op.jinritemai.com/docs/api-docs
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DouyinAdapter implements PlatformAdapter {

    /** 抖音开放平台API基础地址 */
    private static final String API_BASE = "https://openapi-fxg.jinritemai.com";

    private final HttpClient httpClient;

    @Value("${platform.douyin.app-id:}")
    private String appId;

    @Value("${platform.douyin.app-secret:}")
    private String appSecret;

    @Value("${platform.douyin.callback-url:}")
    private String callbackUrl;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.DOUYIN;
    }

    @Override
    public String getAuthUrl(String redirectUri, String state) {
        // 抖音授权URL
        // 文档：https://op.jinritemai.com/docs/guide-docs/10/22
        String encodedRedirectUri = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
        return String.format(
            "%s/oauth2/authorize?app_id=%s&redirect_uri=%s&state=%s&scope=shop.product,shop.order",
            API_BASE, appId, encodedRedirectUri, state
        );
    }

    @Override
    public AuthToken exchangeToken(String authCode) {
        log.info("抖音授权码换取access_token: authCode={}", authCode);

        try {
            // 调用抖音API换取token
            // POST https://developer.toutiao.com/api/apps/v2/token
            // 参数：appid, secret, grant_type=client_credential

            Map<String, String> body = new HashMap<>();
            body.put("appid", appId);
            body.put("secret", appSecret);
            body.put("grant_type", "client_credential");

            HttpResult result = httpClient.postJson(
                "https://developer.toutiao.com/api/apps/v2/token",
                Map.of("Content-Type", "application/json"),
                body
            );

            if (!result.isSuccess()) {
                throw new RuntimeException("HTTP请求失败: " + result.getErrorMessage());
            }

            // 解析响应
            Map<String, Object> response = httpClient.parseJson(result.getBody(), Map.class);
            Integer errNo = (Integer) response.get("err_no");
            if (errNo != null && errNo != 0) {
                throw new RuntimeException("抖音API错误: " + response.get("err_tips"));
            }

            Map<String, Object> data = (Map<String, Object>) response.get("data");
            String accessToken = (String) data.get("access_token");
            Long expiresIn = (Long) data.get("expires_in");

            AuthTokenDTO token = new AuthTokenDTO();
            token.setAccessToken(accessToken);
            token.setRefreshToken(null); // 抖音小程序没有refresh_token
            token.setExpireAt(LocalDateTime.now().plusSeconds(expiresIn));

            log.info("抖音授权成功: accessToken={}, expireAt={}", token.getAccessToken(), token.getExpireAt());
            return token;

        } catch (Exception e) {
            log.error("抖音授权失败: authCode={}", authCode, e);
            throw new RuntimeException("抖音授权失败: " + e.getMessage(), e);
        }
    }

    @Override
    public AuthToken refreshToken(String refreshToken) {
        log.info("刷新抖音access_token: refreshToken={}", refreshToken);

        try {
            // 调用抖音API刷新token
            // POST /oauth2/refresh_token
            // 参数：app_id, app_secret, refresh_token, grant_type=refresh_token

            // TODO: 实现实际的HTTP调用

            // 模拟返回
            AuthTokenDTO token = new AuthTokenDTO();
            token.setAccessToken("refreshed_access_token_" + refreshToken);
            token.setRefreshToken("new_refresh_token_" + refreshToken);
            token.setExpireAt(LocalDateTime.now().plusDays(30));

            log.info("抖音token刷新成功");
            return token;

        } catch (Exception e) {
            log.error("抖音token刷新失败: refreshToken={}", refreshToken, e);
            throw new RuntimeException("抖音token刷新失败: " + e.getMessage(), e);
        }
    }

    @Override
    public ShopInfo getShopInfo(String accessToken) {
        log.info("获取抖音店铺信息: accessToken={}", accessToken);

        try {
            // 调用抖音API获取店铺信息
            // GET /shop/information

            // TODO: 实现实际的HTTP调用

            // 模拟返回
            ShopInfoDTO shopInfo = new ShopInfoDTO();
            shopInfo.setShopId("douyin_shop_123");
            shopInfo.setShopName("抖音测试店铺");

            log.info("获取抖音店铺信息成功: shopId={}", shopInfo.getShopId());
            return shopInfo;

        } catch (Exception e) {
            log.error("获取抖音店铺信息失败", e);
            throw new RuntimeException("获取抖音店铺信息失败: " + e.getMessage(), e);
        }
    }

    @Override
    public CreateProductResult createProduct(String accessToken, PlatformProduct product) {
        log.info("抖音创建商品: productName={}", product.getName());

        try {
            // 调用抖音API创建商品
            // POST /product/add
            // 参数：product_name, category_id, images, skus, etc.

            // TODO: 实现实际的HTTP调用
            // 1. 转换商品数据为抖音格式
            // 2. 调用抖音API
            // 3. 解析返回结果

            // 模拟返回
            CreateProductResultDTO result = CreateProductResultDTO.success(
                "douyin_product_" + System.currentTimeMillis(),
                "douyin_sku_" + System.currentTimeMillis()
            );

            log.info("抖音创建商品成功: productId={}", result.getProductId());
            return result;

        } catch (Exception e) {
            log.error("抖音创建商品失败: productName={}", product.getName(), e);
            return CreateProductResultDTO.fail("抖音创建商品失败: " + e.getMessage());
        }
    }

    @Override
    public UpdateProductResult updateProduct(String accessToken, String platformProductId, PlatformProduct product) {
        log.info("抖音更新商品: platformProductId={}, productName={}", platformProductId, product.getName());

        try {
            // 调用抖音API更新商品
            // POST /product/edit
            // 参数：product_id, product_name, images, skus, etc.

            // TODO: 实现实际的HTTP调用

            log.info("抖音更新商品成功: platformProductId={}", platformProductId);
            return UpdateProductResultDTO.success();

        } catch (Exception e) {
            log.error("抖音更新商品失败: platformProductId={}", platformProductId, e);
            return UpdateProductResultDTO.fail("抖音更新商品失败: " + e.getMessage());
        }
    }

    @Override
    public UpdateInventoryResult updateInventory(String accessToken, String platformSkuId, int quantity) {
        log.info("抖音更新库存: platformSkuId={}, quantity={}", platformSkuId, quantity);

        try {
            // 调用抖音API更新库存
            // POST /stock/sync
            // 参数：sku_id, stock_num

            // TODO: 实现实际的HTTP调用

            log.info("抖音更新库存成功: platformSkuId={}, quantity={}", platformSkuId, quantity);
            return UpdateInventoryResultDTO.success();

        } catch (Exception e) {
            log.error("抖音更新库存失败: platformSkuId={}", platformSkuId, e);
            return UpdateInventoryResultDTO.fail("抖音更新库存失败: " + e.getMessage());
        }
    }

    @Override
    public OrderPullResult pullOrders(String accessToken, LocalDateTime startTime, LocalDateTime endTime,
                                      int page, int pageSize) {
        log.info("抖音拉取订单: startTime={}, endTime={}, page={}, pageSize={}", startTime, endTime, page, pageSize);

        try {
            // 调用抖音API拉取订单
            // GET /order/searchList
            // 参数：start_time, end_time, page, page_size, order_status

            // TODO: 实现实际的HTTP调用

            // 模拟返回
            OrderPullResultDTO result = OrderPullResultDTO.success(List.of(), 0);

            log.info("抖音拉取订单成功: total={}", result.getTotal());
            return result;

        } catch (Exception e) {
            log.error("抖音拉取订单失败", e);
            return OrderPullResultDTO.fail("抖音拉取订单失败: " + e.getMessage());
        }
    }

    @Override
    public ShipResult shipOrder(String accessToken, String platformOrderId,
                                String logisticsCompany, String logisticsNo) {
        log.info("抖音订单发货: platformOrderId={}, logisticsCompany={}, logisticsNo={}",
                platformOrderId, logisticsCompany, logisticsNo);

        try {
            // 调用抖音API订单发货
            // POST /order/logisticsAdd
            // 参数：order_id, logistics_id, logistics_code

            // TODO: 实现实际的HTTP调用
            // 1. 映射物流公司编码为抖音编码
            // 2. 调用抖音API
            // 3. 解析返回结果

            log.info("抖音订单发货成功: platformOrderId={}", platformOrderId);
            return ShipResultDTO.success();

        } catch (Exception e) {
            log.error("抖音订单发货失败: platformOrderId={}", platformOrderId, e);
            return ShipResultDTO.fail("抖音订单发货失败: " + e.getMessage());
        }
    }
}
