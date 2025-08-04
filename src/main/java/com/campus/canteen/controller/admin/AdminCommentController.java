package com.campus.canteen.controller.admin;

import com.campus.canteen.annotation.RequireRole;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.service.PostCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员评论控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/comments")
@RequireRole(1) // 需要管理员权限
@Tag(name = "管理员评论接口", description = "管理员评论管理相关的API接口")
public class AdminCommentController {

    @Autowired
    private PostCommentService postCommentService;

    @DeleteMapping("/{id}")
    @Operation(summary = "删除评论", description = "删除指定评论")
    public ResponseResult<String> deleteComment(@PathVariable Long id) {
        boolean success = postCommentService.deleteComment(id);
        if (success) {
            return ResponseResult.success("删除成功");
        } else {
            return ResponseResult.fail(ResultCode.COMMENT_NOT_FOUND);
        }
    }
}
