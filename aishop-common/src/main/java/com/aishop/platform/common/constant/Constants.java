package com.aishop.platform.common.constant;

/**
 * 系统常量
 */
public final class Constants {

    private Constants() {}

    /** 租户ID请求头 */
    public static final String TENANT_ID_HEADER = "X-Tenant-Id";

    /** 用户ID请求头 */
    public static final String USER_ID_HEADER = "X-User-Id";

    /** Token 请求头 */
    public static final String TOKEN_HEADER = "Authorization";

    /** Redis Key 前缀 */
    public static final String REDIS_PREFIX = "aishop:";

    /** 用户缓存前缀 */
    public static final String USER_CACHE_PREFIX = REDIS_PREFIX + "user:";

    /** 租户缓存前缀 */
    public static final String TENANT_CACHE_PREFIX = REDIS_PREFIX + "tenant:";

    /** 默认分页大小 */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /** 最大分页大小 */
    public static final int MAX_PAGE_SIZE = 100;
}
