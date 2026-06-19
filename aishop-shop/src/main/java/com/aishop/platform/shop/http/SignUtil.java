package com.aishop.platform.shop.http;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * 签名工具类
 * 支持各平台API签名算法
 */
public class SignUtil {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String MD5 = "MD5";

    /**
     * MD5签名（拼多多、淘宝等）
     *
     * @param params 参数（按key排序）
     * @param secret 密钥
     * @return 签名结果
     */
    public static String md5Sign(Map<String, String> params, String secret) {
        // 1. 按key排序
        TreeMap<String, String> sortedParams = new TreeMap<>(params);

        // 2. 拼接字符串
        StringBuilder sb = new StringBuilder();
        sb.append(secret);
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                sb.append(entry.getKey()).append(entry.getValue());
            }
        }
        sb.append(secret);

        // 3. MD5签名
        return md5(sb.toString()).toUpperCase();
    }

    /**
     * HMAC-SHA256签名（抖音等）
     *
     * @param params 参数（按key排序）
     * @param secret 密钥
     * @return 签名结果
     */
    public static String hmacSha256Sign(Map<String, String> params, String secret) {
        // 1. 按key排序
        TreeMap<String, String> sortedParams = new TreeMap<>(params);

        // 2. 拼接字符串
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                sb.append(entry.getKey()).append(entry.getValue());
            }
        }

        // 3. HMAC-SHA256签名
        return hmacSha256(sb.toString(), secret);
    }

    /**
     * 快手签名
     *
     * @param params 参数
     * @param appSecret 应用密钥
     * @return 签名结果
     */
    public static String kuaishouSign(Map<String, String> params, String appSecret) {
        // 1. 按key排序
        TreeMap<String, String> sortedParams = new TreeMap<>(params);

        // 2. 拼接字符串（key=value&）
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                if (sb.length() > 0) {
                    sb.append("&");
                }
                sb.append(entry.getKey()).append("=").append(entry.getValue());
            }
        }

        // 3. MD5签名
        return md5(sb.toString() + appSecret).toUpperCase();
    }

    /**
     * MD5加密
     */
    public static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance(MD5);
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(digest);
        } catch (Exception e) {
            throw new RuntimeException("MD5签名失败", e);
        }
    }

    /**
     * HMAC-SHA256加密
     */
    public static String hmacSha256(String data, String key) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256签名失败", e);
        }
    }

    /**
     * 字节数组转16进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * 生成随机字符串
     */
    public static String generateNonce(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 获取当前时间戳（秒）
     */
    public static long getTimestamp() {
        return System.currentTimeMillis() / 1000;
    }
}
