package com.campus.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.canteen.entity.PostComment;

/**
 * 帖子评论服务接口
 */
public interface PostCommentService extends IService<PostComment> {

    /**
     * 获取帖子评论列表
     */
    IPage<PostComment> getPostComments(Long postId, int page, int size);

    /**
     * 发表评论
     */
    boolean addComment(Long postId, Long userId, String content, Long parentId);

    /**
     * 删除评论
     */
    boolean deleteComment(Long commentId);

    /**
     * 点赞评论
     */
    boolean likeComment(Long commentId, Long userId);

    /**
     * 取消点赞评论
     */
    boolean unlikeComment(Long commentId, Long userId);
}
