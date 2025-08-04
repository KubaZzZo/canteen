package com.campus.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.canteen.entity.Store;
import com.campus.canteen.entity.StoreComment;
import com.campus.canteen.mapper.StoreCommentMapper;
import com.campus.canteen.mapper.StoreMapper;
import com.campus.canteen.service.StoreService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 店铺服务实现类
 */
@Slf4j
@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements StoreService {

    @Autowired
    private StoreCommentMapper storeCommentMapper;

    @Override
    public IPage<Store> getStoreList(int page, int size, String keyword) {
        Page<Store> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(Store::getName, keyword)
                    .or()
                    .like(Store::getLocation, keyword)
                    .or()
                    .like(Store::getDescription, keyword);
        }
        
        wrapper.orderByDesc(Store::getScore)
                .orderByDesc(Store::getCreateTime);
        
        return page(pageParam, wrapper);
    }

    @Override
    public Store getStoreDetail(Long storeId) {
        return getById(storeId);
    }

    @Override
    public IPage<StoreComment> getStoreComments(Long storeId, int page, int size) {
        Page<StoreComment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StoreComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoreComment::getStoreId, storeId)
                .orderByDesc(StoreComment::getCreateTime);
        return storeCommentMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public boolean addStoreComment(Long storeId, Long userId, String content) {
        StoreComment comment = new StoreComment();
        comment.setStoreId(storeId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setLikes(0);
        
        return storeCommentMapper.insert(comment) > 0;
    }
}
