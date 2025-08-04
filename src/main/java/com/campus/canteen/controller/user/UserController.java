package com.campus.canteen.controller.user;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.canteen.annotation.LoginUser;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.entity.Post;
import com.campus.canteen.entity.PostComment;
import com.campus.canteen.entity.User;
import com.campus.canteen.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Tag(name = "用户接口", description = "用户相关的API接口")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/wxlogin")
    @Operation(summary = "微信登录", description = "通过微信授权码进行登录")
    public ResponseResult<String> wechatLogin(@RequestParam String code) {
        if (StringUtils.isBlank(code)) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        String token = userService.wechatLogin(code);
        if (token != null) {
            return ResponseResult.success("登录成功", token);
        } else {
            return ResponseResult.fail(ResultCode.WECHAT_LOGIN_FAILED);
        }
    }

    @PostMapping("/bind-student-number")
    @Operation(summary = "绑定学号", description = "首次登录时绑定学号")
    public ResponseResult<String> bindStudentNumber(
            @LoginUser User currentUser,
            @RequestParam String studentNumber) {

        if (StringUtils.isBlank(studentNumber)) {
            return ResponseResult.fail(ResultCode.PARAM_ERROR);
        }

        if (userService.isStudentNumberExists(studentNumber)) {
            return ResponseResult.fail(ResultCode.STUDENT_NUMBER_EXISTS);
        }

        boolean success = userService.bindStudentNumber(currentUser.getId(), studentNumber);
        if (success) {
            return ResponseResult.success("绑定成功");
        } else {
            return ResponseResult.fail("绑定失败");
        }
    }

    @GetMapping("/info")
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的详细信息")
    public ResponseResult<User> getUserInfo(@LoginUser User currentUser) {
        User user = userService.getById(currentUser.getId());
        if (user != null) {
            // 清除敏感信息
            user.setPassword(null);
            user.setSessionKey(null);
            return ResponseResult.success(user);
        } else {
            return ResponseResult.fail(ResultCode.USER_NOT_FOUND);
        }
    }

    @PutMapping("/info")
    @Operation(summary = "更新用户信息", description = "更新用户昵称和头像")
    public ResponseResult<String> updateUserInfo(
            @LoginUser User currentUser,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String avatar) {

        boolean success = userService.updateUserInfo(currentUser.getId(), name, avatar);
        if (success) {
            return ResponseResult.success("更新成功");
        } else {
            return ResponseResult.fail("更新失败");
        }
    }

    @GetMapping("/posts")
    @Operation(summary = "我发布的帖子", description = "获取当前用户发布的帖子列表")
    public ResponseResult<IPage<Post>> getUserPosts(
            @LoginUser User currentUser,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        
        IPage<Post> posts = userService.getUserPosts(currentUser.getId(), page, size);
        return ResponseResult.success(posts);
    }

    @GetMapping("/comments")
    @Operation(summary = "我发布的评论", description = "获取当前用户发布的评论列表")
    public ResponseResult<IPage<PostComment>> getUserComments(
            @LoginUser User currentUser,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        
        IPage<PostComment> comments = userService.getUserComments(currentUser.getId(), page, size);
        return ResponseResult.success(comments);
    }

    @GetMapping("/likes")
    @Operation(summary = "我点赞的帖子", description = "获取当前用户点赞的帖子列表")
    public ResponseResult<IPage<Post>> getUserLikedPosts(
            @LoginUser User currentUser,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        
        IPage<Post> posts = userService.getUserLikedPosts(currentUser.getId(), page, size);
        return ResponseResult.success(posts);
    }

    @GetMapping("/collects")
    @Operation(summary = "我收藏的帖子", description = "获取当前用户收藏的帖子列表")
    public ResponseResult<IPage<Post>> getUserCollectedPosts(
            @LoginUser User currentUser,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        
        IPage<Post> posts = userService.getUserCollectedPosts(currentUser.getId(), page, size);
        return ResponseResult.success(posts);
    }
}
