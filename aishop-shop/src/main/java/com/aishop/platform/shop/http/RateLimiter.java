package com.aishop.platform.shop.http;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 限流器
 * 基于Redis的滑动窗口限流，控制API调用频率
 */
@Slf4j
@Component
public class RateLimiter {

    private final StringRedisTemplate redisTemplate;

    /** 限流Key前缀 */
    private static final String RATE_LIMIT_PREFIX = "rate_limit:";

    public RateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 尝试获取令牌
     *
     * @param key 限流Key（如：platform:douyin:api）
     * @param maxRequests 窗口内最大请求数
     * @param windowSeconds 窗口时间（秒）
     * @return 是否获取成功
     */
    public boolean tryAcquire(String key, int maxRequests, int windowSeconds) {
        String redisKey = RATE_LIMIT_PREFIX + key;

        try {
            // 使用Redis的INCR命令实现计数
            Long count = redisTemplate.opsForValue().increment(redisKey);

            if (count == null || count == 0) {
                // 首次访问，设置过期时间
                redisTemplate.expire(redisKey, windowSeconds, TimeUnit.SECONDS);
                return true;
            }

            if (count <= maxRequests) {
                return true;
            }

            // 超过限流阈值
            log.warn("触发限流: key={}, count={}, maxRequests={}", key, count, maxRequests);
            return false;

        } catch (Exception e) {
            log.error("限流检查异常: key={}", key, e);
            // 异常时放行，避免影响正常业务
            return true;
        }
    }

    /**
     * 尝试获取令牌（带等待）
     *
     * @param key 限流Key
     * @param maxRequests 窗口内最大请求数
     * @param windowSeconds 窗口时间（秒）
     * @param waitMillis 等待时间（毫秒）
     * @return 是否获取成功
     */
    public boolean tryAcquireWithWait(String key, int maxRequests, int windowSeconds, long waitMillis) {
        long deadline = System.currentTimeMillis() + waitMillis;

        while (System.currentTimeMillis() < deadline) {
            if (tryAcquire(key, maxRequests, windowSeconds)) {
                return true;
            }

            try {
                Thread.sleep(100); // 每100ms重试一次
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        log.warn("限流等待超时: key={}, waitMillis={}", key, waitMillis);
        return false;
    }

    /**
     * 获取当前计数
     *
     * @param key 限流Key
     * @return 当前计数
     */
    public long getCurrentCount(String key) {
        String redisKey = RATE_LIMIT_PREFIX + key;
        String count = redisTemplate.opsForValue().get(redisKey);
        return count != null ? Long.parseLong(count) : 0;
    }

    /**
     * 重置计数
     *
     * @param key 限流Key
     */
    public void reset(String key) {
        String redisKey = RATE_LIMIT_PREFIX + key;
        redisTemplate.delete(redisKey);
    }
}
