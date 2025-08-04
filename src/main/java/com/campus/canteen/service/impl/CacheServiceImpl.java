package com.campus.canteen.service.impl;

import com.alibaba.fastjson.JSON;
import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.Store;
import com.campus.canteen.service.CacheService;
import com.campus.canteen.utils.CacheUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务实现类
 */
@Slf4j
@Service
public class CacheServiceImpl implements CacheService {

    @Autowired
    private CacheUtils cacheUtils;

    private static final String HOT_POSTS_KEY = "cache:hot_posts";
    private static final String STORE_PREFIX = "cache:store:";
    private static final String POST_PREFIX = "cache:post:";

    @Override
    public void cacheHotPosts(List<Post> posts) {
        try {
            String json = JSON.toJSONString(posts);
            cacheUtils.set(HOT_POSTS_KEY, json, 30, TimeUnit.MINUTES);
            log.info("缓存热门帖子，数量: {}", posts.size());
        } catch (Exception e) {
            log.error("缓存热门帖子失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public List<Post> getHotPosts() {
        try {
            Object cached = cacheUtils.get(HOT_POSTS_KEY);
            if (cached != null) {
                return JSON.parseArray(cached.toString(), Post.class);
            }
        } catch (Exception e) {
            log.error("获取热门帖子缓存失败: {}", e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void cacheStore(Store store) {
        try {
            String key = STORE_PREFIX + store.getId();
            String json = JSON.toJSONString(store);
            cacheUtils.set(key, json, 1, TimeUnit.HOURS);
            log.info("缓存店铺信息，店铺ID: {}", store.getId());
        } catch (Exception e) {
            log.error("缓存店铺信息失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public Store getStore(Long storeId) {
        try {
            String key = STORE_PREFIX + storeId;
            Object cached = cacheUtils.get(key);
            if (cached != null) {
                return JSON.parseObject(cached.toString(), Store.class);
            }
        } catch (Exception e) {
            log.error("获取店铺缓存失败: {}", e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void clearPostCache(Long postId) {
        try {
            String key = POST_PREFIX + postId;
            cacheUtils.delete(key);
            // 清除热门帖子缓存，因为可能包含该帖子
            cacheUtils.delete(HOT_POSTS_KEY);
            log.info("清除帖子缓存，帖子ID: {}", postId);
        } catch (Exception e) {
            log.error("清除帖子缓存失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void clearStoreCache(Long storeId) {
        try {
            String key = STORE_PREFIX + storeId;
            cacheUtils.delete(key);
            log.info("清除店铺缓存，店铺ID: {}", storeId);
        } catch (Exception e) {
            log.error("清除店铺缓存失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void warmUpCache() {
        try {
            log.info("开始预热缓存...");
            // 这里可以添加缓存预热逻辑
            // 比如加载热门帖子、热门店铺等
            log.info("缓存预热完成");
        } catch (Exception e) {
            log.error("缓存预热失败: {}", e.getMessage(), e);
        }
    }
} 