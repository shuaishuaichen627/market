package com.enterprise.common.result;

import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    
    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    
    // 业务错误 1xxx
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_ALREADY_EXIST(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    TOKEN_EXPIRED(1004, "Token已过期"),
    TOKEN_INVALID(1005, "Token无效"),
    
    PRODUCT_NOT_EXIST(2001, "商品不存在"),
    PRODUCT_STOCK_NOT_ENOUGH(2002, "商品库存不足"),
    PRODUCT_OFF_SHELF(2003, "商品已下架"),
    
    ORDER_NOT_EXIST(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态错误"),
    ORDER_TIMEOUT(3003, "订单超时"),
    
    MARKETING_ACTIVITY_NOT_EXIST(4001, "营销活动不存在"),
    MARKETING_ACTIVITY_NOT_START(4002, "营销活动未开始"),
    MARKETING_ACTIVITY_END(4003, "营销活动已结束"),
    GROUP_BUY_FULL(4004, "拼团已满"),
    GROUP_BUY_TIMEOUT(4005, "拼团超时"),
    
    PAYMENT_FAIL(5001, "支付失败"),
    PAYMENT_TIMEOUT(5002, "支付超时"),
    
    // 系统错误 9xxx
    SYSTEM_ERROR(9000, "系统错误"),
    SERVICE_UNAVAILABLE(9001, "服务不可用"),
    DATABASE_ERROR(9002, "数据库错误"),
    CACHE_ERROR(9003, "缓存错误"),
    MQ_ERROR(9004, "消息队列错误"),
    RPC_ERROR(9005, "远程调用错误");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}

