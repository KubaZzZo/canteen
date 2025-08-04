package com.campus.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.PostComment;

import java.util.List;

/**
 * 帖子服务接口
 */
public interface PostService extends IService<Post> {

    /**
     * 分页获取帖子列表
     */
    IPage<Post> getPostList(int page, int size, String keyword, String tag);

    /**
     * 获取置顶帖子
     */
    List<Post> getPinnedPosts();

    /**
     * 获取帖子详情（包含评论）
     */
    Post getPostDetail(Long postId);

    /**
     * 发布帖子
     */
    boolean publishPost(Long userId, String title, String content, String images, String tags);

    /**
     * 点赞帖子
     */
    boolean likePost(Long postId, Long userId);

    /**
     * 取消点赞
     */
    boolean unlikePost(Long postId, Long userId);

    /**
     * 收藏帖子
     */
    boolean collectPost(Long postId, Long userId);

    /**
     * 取消收藏
     */
    boolean uncollectPost(Long postId, Long userId);

    /**
     * 检查用户是否已点赞
     */
    boolean isUserLiked(Long postId, Long userId);

    /**
     * 检查用户是否已收藏
     */
    boolean isUserCollected(Long postId, Long userId);

    /**
     * 举报帖子
     */
    boolean reportPost(Long postId, Long userId, String reason);

    /**
     * 置顶帖子（管理员功能）
     */
    boolean pinPost(Long postId);

    /**
     * 取消置顶（管理员功能）
     */
    boolean unpinPost(Long postId);

    /**
     * 删除帖子（管理员功能）
     */
    boolean deletePost(Long postId);
}
