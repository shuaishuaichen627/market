package com.enterprise.common.constant;

/**
 * Redis Key 常量
 */
public interface RedisKeyConstants {
    
    // 用户相关
    String USER_TOKEN_PREFIX = "user:token:";
    String USER_INFO_PREFIX = "user:info:";
    String USER_LOGIN_LOCK = "user:login:lock:";
    
    // 商品相关
    String PRODUCT_INFO_PREFIX = "product:info:";
    String PRODUCT_STOCK_PREFIX = "product:stock:";
    String PRODUCT_CACHE_PREFIX = "product:cache:";
    
    // 订单相关
    String ORDER_INFO_PREFIX = "order:info:";
    String ORDER_LOCK_PREFIX = "order:lock:";
    String ORDER_TIMEOUT_PREFIX = "order:timeout:";
    
    // 营销活动相关
    String MARKETING_ACTIVITY_PREFIX = "marketing:activity:";
    String GROUP_BUY_PREFIX = "marketing:group:";
    String SECKILL_STOCK_PREFIX = "marketing:seckill:stock:";
    String SECKILL_USER_PREFIX = "marketing:seckill:user:";
    String COUPON_PREFIX = "marketing:coupon:";
    
    // 分布式锁
    String DISTRIBUTED_LOCK_PREFIX = "lock:";
    
    // 限流
    String RATE_LIMIT_PREFIX = "ratelimit:";
    
    // 幂等性
    String IDEMPOTENT_PREFIX = "idempotent:";
}

