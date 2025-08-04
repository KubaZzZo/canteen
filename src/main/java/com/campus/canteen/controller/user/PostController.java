package com.campus.canteen.controller.user;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.canteen.annotation.LoginUser;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.PostComment;
import com.campus.canteen.entity.User;
import com.campus.canteen.service.PostCommentService;
import com.campus.canteen.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帖子控制器
 */
@Slf4j
@RestController
@RequestMapping("/posts")
@Tag(name = "帖子接口", description = "帖子相关的API接口")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private PostCommentService postCommentService;

    @GetMapping
    @Operation(summary = "获取帖子列表", description = "分页获取帖子列表，支持关键词和标签搜索")
    public ResponseResult<IPage<Post>> getPostList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "标签") @RequestParam(required = false) String tag) {
        
        IPage<Post> posts = postService.getPostList(page, size, keyword, tag);
        return ResponseResult.success(posts);
    }

    @GetMapping("/pinned")
    @Operation(summary = "获取置顶帖子", description = "获取所有置顶帖子")
    public ResponseResult<List<Post>> getPinnedPosts() {
        List<Post> posts = postService.getPinnedPosts();
        return ResponseResult.success(posts);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取帖子详情", description = "根据帖子ID获取帖子详细信息")
    public ResponseResult<Post> getPostDetail(@PathVariable Long id) {
        Post post = postService.getPostDetail(id);
        if (post != null) {
            return ResponseResult.success(post);
        } else {
            return ResponseResult.fail(ResultCode.POST_NOT_FOUND);
        }
    }

    @PostMapping
    @Operation(summary = "发布帖子", description = "发布新帖子")
    public ResponseResult<String> publishPost(
            @LoginUser User currentUser,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String images,
            @RequestParam(required = false) String tags) {

        if (StringUtils.isBlank(title) || StringUtils.isBlank(content)) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        boolean success = postService.publishPost(currentUser.getId(), title, content, images, tags);
        if (success) {
            return ResponseResult.success("发布成功");
        } else {
            return ResponseResult.fail("发布失败");
        }
    }

    @PostMapping("/{id}/like")
    @Operation(summary = "点赞帖子", description = "为指定帖子点赞")
    public ResponseResult<String> likePost(@PathVariable Long id, @LoginUser User currentUser) {
        boolean success = postService.likePost(id, currentUser.getId());
        if (success) {
            return ResponseResult.success("点赞成功");
        } else {
            return ResponseResult.fail(ResultCode.POST_ALREADY_LIKED);
        }
    }

    @DeleteMapping("/{id}/like")
    @Operation(summary = "取消点赞", description = "取消对指定帖子的点赞")
    public ResponseResult<String> unlikePost(@PathVariable Long id, @LoginUser User currentUser) {
        boolean success = postService.unlikePost(id, currentUser.getId());
        if (success) {
            return ResponseResult.success("取消点赞成功");
        } else {
            return ResponseResult.fail(ResultCode.POST_NOT_LIKED);
        }
    }

    @PostMapping("/{id}/collect")
    @Operation(summary = "收藏帖子", description = "收藏指定帖子")
    public ResponseResult<String> collectPost(@PathVariable Long id, @LoginUser User currentUser) {
        boolean success = postService.collectPost(id, currentUser.getId());
        if (success) {
            return ResponseResult.success("收藏成功");
        } else {
            return ResponseResult.fail(ResultCode.POST_ALREADY_COLLECTED);
        }
    }

    @DeleteMapping("/{id}/collect")
    @Operation(summary = "取消收藏", description = "取消对指定帖子的收藏")
    public ResponseResult<String> uncollectPost(@PathVariable Long id, @LoginUser User currentUser) {
        boolean success = postService.uncollectPost(id, currentUser.getId());
        if (success) {
            return ResponseResult.success("取消收藏成功");
        } else {
            return ResponseResult.fail(ResultCode.POST_NOT_COLLECTED);
        }
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "获取帖子评论", description = "分页获取指定帖子的评论列表")
    public ResponseResult<IPage<PostComment>> getPostComments(
            @PathVariable Long id,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        
        IPage<PostComment> comments = postCommentService.getPostComments(id, page, size);
        return ResponseResult.success(comments);
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "发表评论", description = "为指定帖子发表评论")
    public ResponseResult<String> addComment(
            @PathVariable Long id,
            @LoginUser User currentUser,
            @RequestParam String content,
            @RequestParam(required = false) Long parentId) {

        if (StringUtils.isBlank(content)) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        boolean success = postCommentService.addComment(id, currentUser.getId(), content, parentId);
        if (success) {
            return ResponseResult.success("评论成功");
        } else {
            return ResponseResult.fail(ResultCode.COMMENT_TOO_FREQUENT);
        }
    }

    @PostMapping("/{id}/report")
    @Operation(summary = "举报帖子", description = "举报指定帖子")
    public ResponseResult<String> reportPost(
            @PathVariable Long id,
            @LoginUser User currentUser,
            @RequestParam String reason) {

        if (StringUtils.isBlank(reason)) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        boolean success = postService.reportPost(id, currentUser.getId(), reason);
        if (success) {
            return ResponseResult.success("举报成功");
        } else {
            return ResponseResult.fail("举报失败");
        }
    }
}
