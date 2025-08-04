package com.campus.canteen.controller.admin;

import com.campus.canteen.annotation.RequireRole;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员帖子控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/posts")
@RequireRole(1) // 需要管理员权限
@Tag(name = "管理员帖子接口", description = "管理员帖子管理相关的API接口")
public class AdminPostController {

    @Autowired
    private PostService postService;

    @PostMapping("/{id}/pin")
    @Operation(summary = "置顶帖子", description = "将指定帖子设置为置顶")
    public ResponseResult<String> pinPost(@PathVariable Long id) {
        boolean success = postService.pinPost(id);
        if (success) {
            return ResponseResult.success("置顶成功");
        } else {
            return ResponseResult.fail(ResultCode.POST_NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}/pin")
    @Operation(summary = "取消置顶", description = "取消指定帖子的置顶状态")
    public ResponseResult<String> unpinPost(@PathVariable Long id) {
        boolean success = postService.unpinPost(id);
        if (success) {
            return ResponseResult.success("取消置顶成功");
        } else {
            return ResponseResult.fail(ResultCode.POST_NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除帖子", description = "删除指定帖子")
    public ResponseResult<String> deletePost(@PathVariable Long id) {
        boolean success = postService.deletePost(id);
        if (success) {
            return ResponseResult.success("删除成功");
        } else {
            return ResponseResult.fail(ResultCode.POST_NOT_FOUND);
        }
    }
}
