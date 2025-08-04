package com.campus.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.canteen.entity.*;
import com.campus.canteen.mapper.*;
import com.campus.canteen.service.PostService;
import com.campus.canteen.utils.CacheUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 帖子服务实现类
 */
@Slf4j
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostCollectMapper postCollectMapper;

    @Autowired
    private PostReportMapper postReportMapper;

    @Autowired
    private CacheUtils cacheUtils;

    @Override
    public IPage<Post> getPostList(int page, int size, String keyword, String tag) {
        Page<Post> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(Post::getTitle, keyword)
                    .or()
                    .like(Post::getContent, keyword);
        }
        
        if (StringUtils.isNotBlank(tag)) {
            wrapper.like(Post::getTags, tag);
        }
        
        wrapper.eq(Post::getPinned, 0) // 非置顶帖子
                .orderByDesc(Post::getCreateTime);
        
        return page(pageParam, wrapper);
    }

    @Override
    public List<Post> getPinnedPosts() {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getPinned, 1)
                .orderByDesc(Post::getCreateTime);
        return list(wrapper);
    }

    @Override
    public Post getPostDetail(Long postId) {
        return getById(postId);
    }

    @Override
    public boolean publishPost(Long userId, String title, String content, String images, String tags) {
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(title);
        post.setContent(content);
        post.setImages(images);
        post.setTags(tags);
        post.setLikes(0);
        post.setCollect(0);
        post.setComments(0);
        post.setPinned(0);
        
        return save(post);
    }

    @Override
    @Transactional
    public boolean likePost(Long postId, Long userId) {
        // 检查是否已经点赞
        if (isUserLiked(postId, userId)) {
            return false;
        }

        // Redis幂等控制
        String likeKey = "post:like:" + postId + ":" + userId;
        if (cacheUtils.hasKey(likeKey)) {
            return false;
        }

        // 添加点赞记录
        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLike.setUserId(userId);
        
        if (postLikeMapper.insert(postLike) > 0) {
            // 更新帖子点赞数
            Post post = getById(postId);
            if (post != null) {
                post.setLikes(post.getLikes() + 1);
                updateById(post);
            }
            
            // 设置Redis标记
            cacheUtils.set(likeKey, "1", 24, java.util.concurrent.TimeUnit.HOURS);
            return true;
        }
        
        return false;
    }

    @Override
    @Transactional
    public boolean unlikePost(Long postId, Long userId) {
        // 检查是否已经点赞
        if (!isUserLiked(postId, userId)) {
            return false;
        }

        // 删除点赞记录
        LambdaQueryWrapper<PostLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, userId);
        
        if (postLikeMapper.delete(wrapper) > 0) {
            // 更新帖子点赞数
            Post post = getById(postId);
            if (post != null && post.getLikes() > 0) {
                post.setLikes(post.getLikes() - 1);
                updateById(post);
            }
            
            // 删除Redis标记
            String likeKey = "post:like:" + postId + ":" + userId;
            cacheUtils.delete(likeKey);
            return true;
        }
        
        return false;
    }

    @Override
    @Transactional
    public boolean collectPost(Long postId, Long userId) {
        // 检查是否已经收藏
        if (isUserCollected(postId, userId)) {
            return false;
        }

        // 添加收藏记录
        PostCollect postCollect = new PostCollect();
        postCollect.setPostId(postId);
        postCollect.setUserId(userId);
        
        if (postCollectMapper.insert(postCollect) > 0) {
            // 更新帖子收藏数
            Post post = getById(postId);
            if (post != null) {
                post.setCollect(post.getCollect() + 1);
                updateById(post);
            }
            return true;
        }
        
        return false;
    }

    @Override
    @Transactional
    public boolean uncollectPost(Long postId, Long userId) {
        // 检查是否已经收藏
        if (!isUserCollected(postId, userId)) {
            return false;
        }

        // 删除收藏记录
        LambdaQueryWrapper<PostCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostCollect::getPostId, postId)
                .eq(PostCollect::getUserId, userId);
        
        if (postCollectMapper.delete(wrapper) > 0) {
            // 更新帖子收藏数
            Post post = getById(postId);
            if (post != null && post.getCollect() > 0) {
                post.setCollect(post.getCollect() - 1);
                updateById(post);
            }
            return true;
        }
        
        return false;
    }

    @Override
    public boolean isUserLiked(Long postId, Long userId) {
        LambdaQueryWrapper<PostLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, userId);
        return postLikeMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean isUserCollected(Long postId, Long userId) {
        LambdaQueryWrapper<PostCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostCollect::getPostId, postId)
                .eq(PostCollect::getUserId, userId);
        return postCollectMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean reportPost(Long postId, Long userId, String reason) {
        PostReport report = new PostReport();
        report.setPostId(postId);
        report.setUserId(userId);
        report.setReason(reason);
        report.setStatus(0); // 待处理
        
        return postReportMapper.insert(report) > 0;
    }

    @Override
    public boolean pinPost(Long postId) {
        Post post = getById(postId);
        if (post != null) {
            post.setPinned(1);
            return updateById(post);
        }
        return false;
    }

    @Override
    public boolean unpinPost(Long postId) {
        Post post = getById(postId);
        if (post != null) {
            post.setPinned(0);
            return updateById(post);
        }
        return false;
    }

    @Override
    public boolean deletePost(Long postId) {
        return removeById(postId);
    }
}
