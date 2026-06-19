package com.aishop.platform.shop.http;

import lombok.Data;

/**
 * HTTP响应结果
 */
@Data
public class HttpResult {

    /** 是否成功 */
    private boolean success;

    /** HTTP状态码 */
    private int statusCode;

    /** 响应体 */
    private String body;

    /** 耗时（毫秒） */
    private long costTime;

    /** 错误信息 */
    private String errorMessage;

    private HttpResult() {}

    /**
     * 成功响应
     */
    public static HttpResult success(int statusCode, String body, long costTime) {
        HttpResult result = new HttpResult();
        result.setSuccess(true);
        result.setStatusCode(statusCode);
        result.setBody(body);
        result.setCostTime(costTime);
        return result;
    }

    /**
     * 失败响应（HTTP错误）
     */
    public static HttpResult fail(int statusCode, String body, long costTime) {
        HttpResult result = new HttpResult();
        result.setSuccess(false);
        result.setStatusCode(statusCode);
        result.setBody(body);
        result.setCostTime(costTime);
        result.setErrorMessage("HTTP请求失败: " + statusCode);
        return result;
    }

    /**
     * 失败响应（异常）
     */
    public static HttpResult fail(String errorMessage) {
        HttpResult result = new HttpResult();
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        return result;
    }

    /**
     * 获取响应体（如果成功）
     */
    public String getBodyOrThrow() {
        if (!success) {
            throw new RuntimeException(errorMessage);
        }
        return body;
    }
}
