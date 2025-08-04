package com.campus.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.canteen.entity.CommentLike;
import com.campus.canteen.entity.PostComment;
import com.campus.canteen.mapper.CommentLikeMapper;
import com.campus.canteen.mapper.PostCommentMapper;
import com.campus.canteen.service.CommentLikeService;
import com.campus.canteen.utils.CacheUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论点赞服务实现类
 */
@Slf4j
@Service
public class CommentLikeServiceImpl extends ServiceImpl<CommentLikeMapper, CommentLike> implements CommentLikeService {

    @Autowired
    private PostCommentMapper postCommentMapper;

    @Autowired
    private CacheUtils cacheUtils;

    @Override
    @Transactional
    public boolean likeComment(Long commentId, Long userId) {
        // 检查评论是否存在
        PostComment comment = postCommentMapper.selectById(commentId);
        if (comment == null) {
            return false;
        }

        // 检查是否已经点赞
        if (isUserLikedComment(commentId, userId)) {
            return false;
        }

        // Redis幂等控制
        String likeKey = "comment:like:" + commentId + ":" + userId;
        if (cacheUtils.hasKey(likeKey)) {
            return false;
        }

        // 创建点赞记录
        CommentLike commentLike = new CommentLike();
        commentLike.setCommentId(commentId);
        commentLike.setUserId(userId);

        if (save(commentLike)) {
            // 更新评论点赞数
            comment.setLikes(comment.getLikes() + 1);
            postCommentMapper.updateById(comment);

            // 设置Redis缓存，防止重复点赞
            cacheUtils.set(likeKey, "1", 5, java.util.concurrent.TimeUnit.MINUTES);

            return true;
        }

        return false;
    }

    @Override
    @Transactional
    public boolean unlikeComment(Long commentId, Long userId) {
        // 检查是否已经点赞
        if (!isUserLikedComment(commentId, userId)) {
            return false;
        }

        // 删除点赞记录
        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId);

        if (remove(wrapper)) {
            // 更新评论点赞数
            PostComment comment = postCommentMapper.selectById(commentId);
            if (comment != null && comment.getLikes() > 0) {
                comment.setLikes(comment.getLikes() - 1);
                postCommentMapper.updateById(comment);
            }

            // 删除Redis缓存
            String likeKey = "comment:like:" + commentId + ":" + userId;
            cacheUtils.delete(likeKey);

            return true;
        }

        return false;
    }

    @Override
    public boolean isUserLikedComment(Long commentId, Long userId) {
        // 先检查Redis缓存
        String likeKey = "comment:like:" + commentId + ":" + userId;
        if (cacheUtils.hasKey(likeKey)) {
            return true;
        }

        // 查询数据库
        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId);

        CommentLike commentLike = getOne(wrapper);
        boolean isLiked = commentLike != null;

        // 如果已点赞，缓存到Redis
        if (isLiked) {
            cacheUtils.set(likeKey, "1", 5, java.util.concurrent.TimeUnit.MINUTES);
        }

        return isLiked;
    }

    @Override
    public int getCommentLikeCount(Long commentId) {
        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId);
        return (int) count(wrapper);
    }
} 