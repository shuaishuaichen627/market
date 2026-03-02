package com.enterprise.common.constant;

/**
 * MQ 常量
 */
public interface MQConstants {
    
    // 交换机
    String ORDER_EXCHANGE = "order.exchange";
    String PAYMENT_EXCHANGE = "payment.exchange";
    String MARKETING_EXCHANGE = "marketing.exchange";
    String DELAY_EXCHANGE = "delay.exchange";
    
    // 队列
    String ORDER_CREATE_QUEUE = "order.create.queue";
    String ORDER_CANCEL_QUEUE = "order.cancel.queue";
    String ORDER_TIMEOUT_QUEUE = "order.timeout.queue";
    String PAYMENT_SUCCESS_QUEUE = "payment.success.queue";
    String PAYMENT_FAIL_QUEUE = "payment.fail.queue";
    String GROUP_BUY_QUEUE = "marketing.groupbuy.queue";
    String STOCK_DEDUCT_QUEUE = "stock.deduct.queue";
    
    // 路由键
    String ORDER_CREATE_ROUTING_KEY = "order.create";
    String ORDER_CANCEL_ROUTING_KEY = "order.cancel";
    String ORDER_TIMEOUT_ROUTING_KEY = "order.timeout";
    String PAYMENT_SUCCESS_ROUTING_KEY = "payment.success";
    String PAYMENT_FAIL_ROUTING_KEY = "payment.fail";
    String GROUP_BUY_ROUTING_KEY = "marketing.groupbuy";
    String STOCK_DEDUCT_ROUTING_KEY = "stock.deduct";
    
    // 延迟队列 TTL (毫秒)
    long ORDER_TIMEOUT_TTL = 30 * 60 * 1000L; // 30分钟
    long PAYMENT_TIMEOUT_TTL = 15 * 60 * 1000L; // 15分钟
    long GROUP_BUY_TIMEOUT_TTL = 24 * 60 * 60 * 1000L; // 24小时
}

