package com.aishop.platform.shop.http;

import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * 重试工具类
 * 支持指数退避重试策略
 */
@Slf4j
public class RetryUtil {

    /** 默认最大重试次数 */
    private static final int DEFAULT_MAX_RETRIES = 3;

    /** 默认初始等待时间（毫秒） */
    private static final long DEFAULT_INITIAL_WAIT_MS = 1000;

    /** 默认最大等待时间（毫秒） */
    private static final long DEFAULT_MAX_WAIT_MS = 10000;

    /**
     * 执行带重试的操作
     *
     * @param supplier 操作
     * @param <T> 返回类型
     * @return 操作结果
     */
    public static <T> T executeWithRetry(Supplier<T> supplier) {
        return executeWithRetry(supplier, DEFAULT_MAX_RETRIES, DEFAULT_INITIAL_WAIT_MS, DEFAULT_MAX_WAIT_MS);
    }

    /**
     * 执行带重试的操作
     *
     * @param supplier 操作
     * @param maxRetries 最大重试次数
     * @param initialWaitMs 初始等待时间（毫秒）
     * @param maxWaitMs 最大等待时间（毫秒）
     * @param <T> 返回类型
     * @return 操作结果
     */
    public static <T> T executeWithRetry(Supplier<T> supplier, int maxRetries,
                                         long initialWaitMs, long maxWaitMs) {
        Exception lastException = null;

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                return supplier.get();
            } catch (Exception e) {
                lastException = e;

                if (attempt < maxRetries) {
                    long waitTime = calculateWaitTime(attempt, initialWaitMs, maxWaitMs);
                    log.warn("操作失败，第{}次重试，等待{}ms: {}", attempt + 1, waitTime, e.getMessage());

                    try {
                        Thread.sleep(waitTime);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("重试被中断", ie);
                    }
                }
            }
        }

        throw new RuntimeException("操作失败，已重试" + maxRetries + "次", lastException);
    }

    /**
     * 执行带重试的操作（无返回值）
     *
     * @param runnable 操作
     */
    public static void executeWithRetry(Runnable runnable) {
        executeWithRetry(runnable, DEFAULT_MAX_RETRIES, DEFAULT_INITIAL_WAIT_MS, DEFAULT_MAX_WAIT_MS);
    }

    /**
     * 执行带重试的操作（无返回值）
     *
     * @param runnable 操作
     * @param maxRetries 最大重试次数
     * @param initialWaitMs 初始等待时间（毫秒）
     * @param maxWaitMs 最大等待时间（毫秒）
     */
    public static void executeWithRetry(Runnable runnable, int maxRetries,
                                        long initialWaitMs, long maxWaitMs) {
        executeWithRetry(() -> {
            runnable.run();
            return null;
        }, maxRetries, initialWaitMs, maxWaitMs);
    }

    /**
     * 计算等待时间（指数退避）
     *
     * @param attempt 当前尝试次数
     * @param initialWaitMs 初始等待时间
     * @param maxWaitMs 最大等待时间
     * @return 等待时间（毫秒）
     */
    private static long calculateWaitTime(int attempt, long initialWaitMs, long maxWaitMs) {
        // 指数退避：initialWait * 2^attempt
        long waitTime = initialWaitMs * (1L << attempt);

        // 添加随机抖动（±10%）
        double jitter = 0.9 + Math.random() * 0.2;
        waitTime = (long) (waitTime * jitter);

        // 限制最大等待时间
        return Math.min(waitTime, maxWaitMs);
    }

    /**
     * 判断是否可重试的异常
     *
     * @param e 异常
     * @return 是否可重试
     */
    public static boolean isRetryableException(Exception e) {
        // 网络异常、超时异常可重试
        String message = e.getMessage();
        if (message == null) {
            return false;
        }

        return message.contains("timeout") ||
               message.contains("connection") ||
               message.contains("socket") ||
               message.contains("502") ||
               message.contains("503") ||
               message.contains("504");
    }
}
