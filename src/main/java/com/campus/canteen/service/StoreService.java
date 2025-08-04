package com.campus.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.canteen.entity.Store;
import com.campus.canteen.entity.StoreComment;

/**
 * 店铺服务接口
 */
public interface StoreService extends IService<Store> {

    /**
     * 分页获取店铺列表
     */
    IPage<Store> getStoreList(int page, int size, String keyword);

    /**
     * 获取店铺详情
     */
    Store getStoreDetail(Long storeId);

    /**
     * 获取店铺评论
     */
    IPage<StoreComment> getStoreComments(Long storeId, int page, int size);

    /**
     * 添加店铺评论
     */
    boolean addStoreComment(Long storeId, Long userId, String content);
}
