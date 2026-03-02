package com.enterprise.common.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁工具类 - 基于 Redisson
 */
@Slf4j
@Component
public class DistributedLockUtil {

    @Resource
    private RedissonClient redissonClient;

    // 本地缓存，防止重复获取锁对象
    private static final Cache<String, RLock> LOCK_CACHE = CacheBuilder.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    /**
     * 尝试获取锁并执行业务
     */
    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime, 
                                   TimeUnit unit, Supplier<T> supplier) {
        RLock lock = getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(waitTime, leaseTime, unit);
            if (!acquired) {
                log.warn("获取分布式锁失败: {}", lockKey);
                throw new RuntimeException("系统繁忙，请稍后重试");
            }
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式锁被中断: {}", lockKey, e);
            throw new RuntimeException("系统异常");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 尝试获取锁（默认等待3秒，持有10秒）
     */
    public <T> T executeWithLock(String lockKey, Supplier<T> supplier) {
        return executeWithLock(lockKey, 3, 10, TimeUnit.SECONDS, supplier);
    }

    /**
     * 获取锁对象
     */
    private RLock getLock(String lockKey) {
        RLock lock = LOCK_CACHE.getIfPresent(lockKey);
        if (lock == null) {
            lock = redissonClient.getLock(lockKey);
            LOCK_CACHE.put(lockKey, lock);
        }
        return lock;
    }

    /**
     * 释放锁
     */
    public void unlock(String lockKey) {
        RLock lock = getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}

