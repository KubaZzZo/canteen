package com.campus.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.PostComment;
import com.campus.canteen.entity.User;
import com.campus.canteen.mapper.PostCommentMapper;
import com.campus.canteen.mapper.PostMapper;
import com.campus.canteen.mapper.UserMapper;
import com.campus.canteen.service.CommentLikeService;
import com.campus.canteen.service.PostCommentService;
import com.campus.canteen.utils.CacheUtils;
import com.campus.canteen.websocket.CommentWebSocketServer;
import com.campus.canteen.websocket.WebSocketMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 帖子评论服务实现类
 */
@Slf4j
@Service
public class PostCommentServiceImpl extends ServiceImpl<PostCommentMapper, PostComment> implements PostCommentService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CacheUtils cacheUtils;

    @Autowired
    private CommentLikeService commentLikeService;

    @Value("${rate-limit.comment.max-requests:10}")
    private int maxCommentRequests;

    @Value("${rate-limit.comment.time-window:60}")
    private int commentTimeWindow;

    @Override
    public IPage<PostComment> getPostComments(Long postId, int page, int size) {
        Page<PostComment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PostComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostComment::getPostId, postId)
                .orderByAsc(PostComment::getCreateTime); // 评论按时间正序排列
        return page(pageParam, wrapper);
    }

    @Override
    @Transactional
    public boolean addComment(Long postId, Long userId, String content, Long parentId) {
        // 限流检查
        String rateLimitKey = "comment:rate_limit:" + userId;
        if (!cacheUtils.checkRateLimit(rateLimitKey, maxCommentRequests, commentTimeWindow)) {
            log.warn("用户{}评论过于频繁", userId);
            return false;
        }

        // 创建评论
        PostComment comment = new PostComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId);
        comment.setLikes(0);

        if (save(comment)) {
            // 更新帖子评论数
            Post post = postMapper.selectById(postId);
            if (post != null) {
                post.setComments(post.getComments() + 1);
                postMapper.updateById(post);
            }

            // 发送WebSocket实时推送
            try {
                User user = userMapper.selectById(userId);
                WebSocketMessage message = new WebSocketMessage();
                message.setType(WebSocketMessage.TYPE_NEW_COMMENT);
                message.setPostId(postId);
                message.setCommentId(comment.getId());
                message.setUserId(userId);
                message.setUsername(user != null ? user.getName() : "匿名用户");
                message.setAvatar(user != null ? user.getAvatar() : null);
                message.setContent(content);
                message.setParentId(parentId);

                CommentWebSocketServer.sendNewComment(postId, message);
            } catch (Exception e) {
                log.error("发送WebSocket消息失败", e);
            }

            return true;
        }

        return false;
    }

    @Override
    @Transactional
    public boolean deleteComment(Long commentId) {
        PostComment comment = getById(commentId);
        if (comment != null) {
            // 删除评论
            if (removeById(commentId)) {
                // 更新帖子评论数
                Post post = postMapper.selectById(comment.getPostId());
                if (post != null && post.getComments() > 0) {
                    post.setComments(post.getComments() - 1);
                    postMapper.updateById(post);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean likeComment(Long commentId, Long userId) {
        return commentLikeService.likeComment(commentId, userId);
    }

    @Override
    public boolean unlikeComment(Long commentId, Long userId) {
        return commentLikeService.unlikeComment(commentId, userId);
    }
}
