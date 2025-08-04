package com.campus.canteen.service;

import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.Store;

import java.util.List;

/**
 * 缓存服务接口
 */
public interface CacheService {

    /**
     * 缓存热门帖子
     */
    void cacheHotPosts(List<Post> posts);

    /**
     * 获取热门帖子缓存
     */
    List<Post> getHotPosts();

    /**
     * 缓存店铺信息
     */
    void cacheStore(Store store);

    /**
     * 获取店铺信息缓存
     */
    Store getStore(Long storeId);

    /**
     * 清除帖子相关缓存
     */
    void clearPostCache(Long postId);

    /**
     * 清除店铺相关缓存
     */
    void clearStoreCache(Long storeId);

    /**
     * 预热缓存
     */
    void warmUpCache();
} 