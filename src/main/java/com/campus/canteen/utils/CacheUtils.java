package com.campus.canteen.utils;

import java.util.concurrent.TimeUnit;

/**
 * 缓存工具接口
 * 统一 Redis 和内存实现的接口
 */
public interface CacheUtils {
    
    /**
     * 设置缓存
     */
    void set(String key, Object value);

    /**
     * 设置缓存并设置过期时间
     */
    void set(String key, Object value, long timeout, TimeUnit unit);

    /**
     * 获取缓存
     */
    Object get(String key);

    /**
     * 删除缓存
     */
    boolean delete(String key);

    /**
     * 判断key是否存在
     */
    boolean hasKey(String key);

    /**
     * 设置过期时间
     */
    boolean expire(String key, long timeout, TimeUnit unit);

    /**
     * 获取过期时间
     */
    long getExpire(String key);

    /**
     * 递增
     */
    long increment(String key);

    /**
     * 递增指定值
     */
    long increment(String key, long delta);

    /**
     * 向Set中添加元素
     */
    long sAdd(String key, Object... values);

    /**
     * 判断Set中是否包含元素
     */
    boolean sIsMember(String key, Object value);

    /**
     * 从Set中移除元素
     */
    long sRemove(String key, Object... values);

    /**
     * 限流检查
     */
    boolean checkRateLimit(String key, int maxRequests, int timeWindow);
} 