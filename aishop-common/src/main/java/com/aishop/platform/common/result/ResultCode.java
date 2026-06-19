package com.aishop.platform.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // ========== 成功 ==========
    SUCCESS(200, "操作成功"),

    // ========== 客户端错误 4xx ==========
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),

    // ========== 业务错误 5xxx ==========
    FAILURE(5000, "操作失败"),
    DATA_NOT_EXIST(5001, "数据不存在"),
    DATA_ALREADY_EXIST(5002, "数据已存在"),
    TENANT_NOT_FOUND(5010, "租户不存在"),
    TENANT_DISABLED(5011, "租户已禁用"),
    USER_NOT_FOUND(5020, "用户不存在"),
    USER_PASSWORD_ERROR(5021, "密码错误"),
    USER_DISABLED(5022, "用户已禁用"),
    PRODUCT_AUDIT_FAIL(5030, "商品审核失败"),
    INVENTORY_NOT_ENOUGH(5040, "库存不足"),
    ORDER_STATUS_ERROR(5050, "订单状态异常"),

    // ========== 店铺错误 51xx ==========
    STORE_NOT_FOUND(5100, "店铺不存在"),
    STORE_ALREADY_EXISTS(5101, "店铺已存在"),
    STORE_AUTH_FAILED(5102, "店铺授权失败"),
    STORE_AUTH_EXPIRED(5103, "店铺授权已过期"),
    STORE_DISABLED(5104, "店铺已禁用"),
    STORE_PLATFORM_ERROR(5105, "平台接口调用失败"),

    // ========== 铺货错误 52xx ==========
    PUBLISH_TASK_NOT_FOUND(5200, "铺货任务不存在"),
    PUBLISH_TASK_RUNNING(5201, "铺货任务执行中"),
    PUBLISH_ITEM_FAILED(5202, "铺货明细处理失败"),

    // ========== 系统错误 9xxx ==========
    SYSTEM_ERROR(9999, "系统内部错误");

    /** 状态码 */
    private final int code;

    /** 消息 */
    private final String message;
}
