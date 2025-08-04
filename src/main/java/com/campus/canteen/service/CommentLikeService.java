package com.campus.canteen.service;

/**
 * 评论点赞服务接口
 */
public interface CommentLikeService {

    /**
     * 点赞评论
     */
    boolean likeComment(Long commentId, Long userId);

    /**
     * 取消点赞评论
     */
    boolean unlikeComment(Long commentId, Long userId);

    /**
     * 检查用户是否已点赞评论
     */
    boolean isUserLikedComment(Long commentId, Long userId);

    /**
     * 获取评论点赞数
     */
    int getCommentLikeCount(Long commentId);
} 