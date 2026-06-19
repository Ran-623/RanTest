package com.aishop.platform.shop.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HTTP客户端封装
 * 基于OkHttp的通用HTTP客户端，支持GET/POST/PUT/DELETE请求
 */
@Slf4j
@Component
public class HttpClient {

    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    /** 默认超时时间（秒） */
    private static final int DEFAULT_CONNECT_TIMEOUT = 10;
    private static final int DEFAULT_READ_TIMEOUT = 30;
    private static final int DEFAULT_WRITE_TIMEOUT = 30;

    public HttpClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(DEFAULT_CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(DEFAULT_READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(DEFAULT_WRITE_TIMEOUT, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    /**
     * GET请求
     *
     * @param url 请求URL
     * @param headers 请求头
     * @param params 查询参数
     * @return 响应结果
     */
    public HttpResult get(String url, Map<String, String> headers, Map<String, String> params) {
        String fullUrl = buildUrl(url, params);
        Request.Builder builder = new Request.Builder().url(fullUrl).get();

        if (headers != null) {
            headers.forEach(builder::addHeader);
        }

        return execute(builder.build());
    }

    /**
     * GET请求（简化版）
     *
     * @param url 请求URL
     * @return 响应结果
     */
    public HttpResult get(String url) {
        return get(url, null, null);
    }

    /**
     * POST请求（JSON body）
     *
     * @param url 请求URL
     * @param headers 请求头
     * @param body 请求体对象
     * @return 响应结果
     */
    public HttpResult postJson(String url, Map<String, String> headers, Object body) {
        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            return HttpResult.fail("JSON序列化失败: " + e.getMessage());
        }

        RequestBody requestBody = RequestBody.create(
                jsonBody, MediaType.parse("application/json; charset=utf-8")
        );

        Request.Builder builder = new Request.Builder().url(url).post(requestBody);

        if (headers != null) {
            headers.forEach(builder::addHeader);
        }

        return execute(builder.build());
    }

    /**
     * POST请求（JSON body，简化版）
     *
     * @param url 请求URL
     * @param body 请求体对象
     * @return 响应结果
     */
    public HttpResult postJson(String url, Object body) {
        return postJson(url, null, body);
    }

    /**
     * POST请求（表单）
     *
     * @param url 请求URL
     * @param headers 请求头
     * @param formData 表单数据
     * @return 响应结果
     */
    public HttpResult postForm(String url, Map<String, String> headers, Map<String, String> formData) {
        FormBody.Builder formBuilder = new FormBody.Builder();
        if (formData != null) {
            formData.forEach(formBuilder::add);
        }

        Request.Builder builder = new Request.Builder().url(url).post(formBuilder.build());

        if (headers != null) {
            headers.forEach(builder::addHeader);
        }

        return execute(builder.build());
    }

    /**
     * POST请求（表单，简化版）
     *
     * @param url 请求URL
     * @param formData 表单数据
     * @return 响应结果
     */
    public HttpResult postForm(String url, Map<String, String> formData) {
        return postForm(url, null, formData);
    }

    /**
     * PUT请求（JSON body）
     *
     * @param url 请求URL
     * @param headers 请求头
     * @param body 请求体对象
     * @return 响应结果
     */
    public HttpResult putJson(String url, Map<String, String> headers, Object body) {
        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            return HttpResult.fail("JSON序列化失败: " + e.getMessage());
        }

        RequestBody requestBody = RequestBody.create(
                jsonBody, MediaType.parse("application/json; charset=utf-8")
        );

        Request.Builder builder = new Request.Builder().url(url).put(requestBody);

        if (headers != null) {
            headers.forEach(builder::addHeader);
        }

        return execute(builder.build());
    }

    /**
     * DELETE请求
     *
     * @param url 请求URL
     * @param headers 请求头
     * @return 响应结果
     */
    public HttpResult delete(String url, Map<String, String> headers) {
        Request.Builder builder = new Request.Builder().url(url).delete();

        if (headers != null) {
            headers.forEach(builder::addHeader);
        }

        return execute(builder.build());
    }

    /**
     * 执行HTTP请求
     */
    private HttpResult execute(Request request) {
        long startTime = System.currentTimeMillis();
        log.debug("HTTP请求: {} {}", request.method(), request.url());

        try (Response response = okHttpClient.newCall(request).execute()) {
            long costTime = System.currentTimeMillis() - startTime;
            String responseBody = response.body() != null ? response.body().string() : "";

            log.debug("HTTP响应: {} {} - {} ({}ms)", request.method(), request.url(),
                    response.code(), costTime);

            if (response.isSuccessful()) {
                return HttpResult.success(response.code(), responseBody, costTime);
            } else {
                log.warn("HTTP请求失败: {} {} - {} {}", request.method(), request.url(),
                        response.code(), responseBody);
                return HttpResult.fail(response.code(), responseBody, costTime);
            }

        } catch (IOException e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("HTTP请求异常: {} {} ({}ms)", request.method(), request.url(), costTime, e);
            return HttpResult.fail("HTTP请求异常: " + e.getMessage());
        }
    }

    /**
     * 构建完整URL（带查询参数）
     */
    private String buildUrl(String url, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return url;
        }

        StringBuilder sb = new StringBuilder(url);
        sb.append("?");

        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!first) {
                sb.append("&");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
            first = false;
        }

        return sb.toString();
    }

    /**
     * 解析JSON响应
     */
    public <T> T parseJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON解析失败: " + e.getMessage(), e);
        }
    }
}
