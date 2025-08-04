package com.campus.canteen.controller.user;

import com.campus.canteen.annotation.LoginUser;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.entity.User;
import com.campus.canteen.service.PostCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 评论操作控制器
 */
@Slf4j
@RestController
@RequestMapping("/comments")
@Tag(name = "评论操作接口", description = "评论点赞等操作相关的API接口")
public class CommentController {

    @Autowired
    private PostCommentService postCommentService;

    @PostMapping("/{id}/like")
    @Operation(summary = "点赞评论", description = "为指定评论点赞")
    public ResponseResult<String> likeComment(
            @PathVariable Long id,
            @LoginUser User currentUser) {
        
        boolean success = postCommentService.likeComment(id, currentUser.getId());
        if (success) {
            return ResponseResult.success("点赞成功");
        } else {
            return ResponseResult.fail("点赞失败或已点赞");
        }
    }

    @DeleteMapping("/{id}/like")
    @Operation(summary = "取消点赞评论", description = "取消对指定评论的点赞")
    public ResponseResult<String> unlikeComment(
            @PathVariable Long id,
            @LoginUser User currentUser) {
        
        boolean success = postCommentService.unlikeComment(id, currentUser.getId());
        if (success) {
            return ResponseResult.success("取消点赞成功");
        } else {
            return ResponseResult.fail("取消点赞失败或未点赞");
        }
    }
} 