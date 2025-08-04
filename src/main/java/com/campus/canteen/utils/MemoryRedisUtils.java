package com.campus.canteen.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存版本的Redis工具类
 * 当 redis.enabled=false 时使用此实现
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "redis.enabled", havingValue = "false", matchIfMissing = true)
public class MemoryRedisUtils implements CacheUtils {

    private final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> expireTimes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();

    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        cache.put(key, value);
    }

    /**
     * 设置缓存并设置过期时间
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        cache.put(key, value);
        long expireTime = System.currentTimeMillis() + unit.toMillis(timeout);
        expireTimes.put(key, expireTime);
    }

    /**
     * 获取缓存
     */
    public Object get(String key) {
        if (isExpired(key)) {
            delete(key);
            return null;
        }
        return cache.get(key);
    }

    /**
     * 删除缓存
     */
    public boolean delete(String key) {
        cache.remove(key);
        expireTimes.remove(key);
        counters.remove(key);
        return true;
    }

    /**
     * 判断key是否存在
     */
    public boolean hasKey(String key) {
        if (isExpired(key)) {
            delete(key);
            return false;
        }
        return cache.containsKey(key);
    }

    /**
     * 设置过期时间
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        if (!cache.containsKey(key)) {
            return false;
        }
        long expireTime = System.currentTimeMillis() + unit.toMillis(timeout);
        expireTimes.put(key, expireTime);
        return true;
    }

    /**
     * 获取过期时间
     */
    public long getExpire(String key) {
        Long expireTime = expireTimes.get(key);
        if (expireTime == null) {
            return -1;
        }
        long remaining = expireTime - System.currentTimeMillis();
        return remaining > 0 ? remaining / 1000 : -1;
    }

    /**
     * 递增
     */
    public long increment(String key) {
        AtomicLong counter = counters.computeIfAbsent(key, k -> new AtomicLong(0));
        return counter.incrementAndGet();
    }

    /**
     * 递增指定值
     */
    public long increment(String key, long delta) {
        AtomicLong counter = counters.computeIfAbsent(key, k -> new AtomicLong(0));
        return counter.addAndGet(delta);
    }

    /**
     * 向Set中添加元素（简化实现，使用List）
     */
    public long sAdd(String key, Object... values) {
        @SuppressWarnings("unchecked")
        List<Object> set = (List<Object>) cache.computeIfAbsent(key, k -> new java.util.ArrayList<>());
        long added = 0;
        for (Object value : values) {
            if (!set.contains(value)) {
                set.add(value);
                added++;
            }
        }
        return added;
    }

    /**
     * 判断Set中是否包含元素
     */
    public boolean sIsMember(String key, Object value) {
        @SuppressWarnings("unchecked")
        List<Object> set = (List<Object>) cache.get(key);
        return set != null && set.contains(value);
    }

    /**
     * 从Set中移除元素
     */
    public long sRemove(String key, Object... values) {
        @SuppressWarnings("unchecked")
        List<Object> set = (List<Object>) cache.get(key);
        if (set == null) {
            return 0;
        }
        long removed = 0;
        for (Object value : values) {
            if (set.remove(value)) {
                removed++;
            }
        }
        return removed;
    }

    /**
     * 限流检查
     */
    public boolean checkRateLimit(String key, int maxRequests, int timeWindow) {
        long currentTime = System.currentTimeMillis();
        String counterKey = key + ":counter";
        String windowKey = key + ":window";
        
        // 检查时间窗口
        Long windowStart = (Long) cache.get(windowKey);
        if (windowStart == null || currentTime - windowStart > timeWindow * 1000L) {
            // 新的时间窗口
            cache.put(windowKey, currentTime);
            counters.put(counterKey, new AtomicLong(1));
            return true;
        }
        
        // 在时间窗口内，检查计数
        AtomicLong counter = counters.computeIfAbsent(counterKey, k -> new AtomicLong(0));
        long current = counter.incrementAndGet();
        return current <= maxRequests;
    }

    /**
     * 检查是否过期
     */
    private boolean isExpired(String key) {
        Long expireTime = expireTimes.get(key);
        return expireTime != null && System.currentTimeMillis() > expireTime;
    }
} 