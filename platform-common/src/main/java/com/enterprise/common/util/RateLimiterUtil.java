package com.enterprise.common.util;

import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 限流工具类 - 支持本地限流（Guava）和分布式限流（Redis+Lua）
 */
@Slf4j
@Component
public class RateLimiterUtil {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    // 本地限流器缓存
    private static final ConcurrentHashMap<String, RateLimiter> LOCAL_LIMITERS = new ConcurrentHashMap<>();

    /**
     * 本地限流 - 基于 Guava RateLimiter
     */
    public boolean tryAcquireLocal(String key, double permitsPerSecond) {
        RateLimiter limiter = LOCAL_LIMITERS.computeIfAbsent(key, 
            k -> RateLimiter.create(permitsPerSecond));
        return limiter.tryAcquire();
    }

    /**
     * 分布式限流 - 基于 Redis + Lua 脚本（滑动窗口）
     */
    public boolean tryAcquireDistributed(String key, int maxRequests, int windowSeconds) {
        String luaScript = 
            "local key = KEYS[1] " +
            "local max = tonumber(ARGV[1]) " +
            "local window = tonumber(ARGV[2]) " +
            "local current = tonumber(redis.call('get', key) or '0') " +
            "if current < max then " +
            "    redis.call('incr', key) " +
            "    if current == 0 then " +
            "        redis.call('expire', key, window) " +
            "    end " +
            "    return 1 " +
            "else " +
            "    return 0 " +
            "end";

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaScript, Long.class);
        Long result = stringRedisTemplate.execute(
            redisScript, 
            Collections.singletonList(key), 
            String.valueOf(maxRequests), 
            String.valueOf(windowSeconds)
        );

        return result != null && result == 1L;
    }

    /**
     * 令牌桶限流 - 分布式
     */
    public boolean tryAcquireTokenBucket(String key, int capacity, int refillRate, int tokens) {
        String luaScript = 
            "local key = KEYS[1] " +
            "local capacity = tonumber(ARGV[1]) " +
            "local refill_rate = tonumber(ARGV[2]) " +
            "local tokens_requested = tonumber(ARGV[3]) " +
            "local now = tonumber(ARGV[4]) " +
            "local bucket = redis.call('hmget', key, 'tokens', 'last_refill') " +
            "local current_tokens = tonumber(bucket[1] or capacity) " +
            "local last_refill = tonumber(bucket[2] or now) " +
            "local time_passed = now - last_refill " +
            "local new_tokens = math.min(capacity, current_tokens + time_passed * refill_rate) " +
            "if new_tokens >= tokens_requested then " +
            "    redis.call('hmset', key, 'tokens', new_tokens - tokens_requested, 'last_refill', now) " +
            "    redis.call('expire', key, 60) " +
            "    return 1 " +
            "else " +
            "    redis.call('hmset', key, 'tokens', new_tokens, 'last_refill', now) " +
            "    redis.call('expire', key, 60) " +
            "    return 0 " +
            "end";

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaScript, Long.class);
        Long result = stringRedisTemplate.execute(
            redisScript,
            Collections.singletonList(key),
            String.valueOf(capacity),
            String.valueOf(refillRate),
            String.valueOf(tokens),
            String.valueOf(System.currentTimeMillis() / 1000)
        );

        return result != null && result == 1L;
    }
}

