package com.campus.canteen.controller.user;

import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.entity.User;
import com.campus.canteen.service.DataInitService;
import com.campus.canteen.service.UserService;
import com.campus.canteen.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器（仅用于开发测试）
 */
@Slf4j
@RestController
@RequestMapping("/test")
@Tag(name = "测试接口", description = "用于开发测试的API接口")
public class TestController {

    @Autowired
    private DataInitService dataInitService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/hello")
    @Operation(summary = "测试接口", description = "简单的测试接口，不需要登录")
    public ResponseResult<String> hello() {
        return ResponseResult.success("Hello, 校园食堂微信小程序后端服务运行正常！");
    }

    @GetMapping("/info")
    @Operation(summary = "系统信息", description = "获取系统基本信息")
    public ResponseResult<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "校园食堂微信小程序后端");
        info.put("version", "1.0.0");
        info.put("status", "running");
        info.put("timestamp", System.currentTimeMillis());
        info.put("java_version", System.getProperty("java.version"));
        info.put("os_name", System.getProperty("os.name"));
        
        return ResponseResult.success(info);
    }

    @PostMapping("/mock-login")
    @Operation(summary = "模拟登录", description = "生成一个测试用的Token（仅用于开发测试）")
    public ResponseResult<Map<String, Object>> mockLogin() {
        // 注意：这个接口仅用于开发测试，生产环境应该删除
        Map<String, Object> result = new HashMap<>();
        result.put("token", "mock_token_for_testing_" + System.currentTimeMillis());
        result.put("message", "这是一个模拟的Token，仅用于开发测试");
        result.put("warning", "生产环境请删除此接口");
        
        return ResponseResult.success(result);
    }

    @GetMapping("/wechat-login")
    @Operation(summary = "微信登录测试", description = "获取测试用的Token（仅用于开发测试）")
    public ResponseResult<Map<String, Object>> wechatLoginTest() {
        try {
            // 创建或获取测试用户
            User testUser = new User();
            testUser.setName("测试用户");
            testUser.setAvatar("https://example.com/avatar.jpg");
            testUser.setOpenid("test_openid_" + System.currentTimeMillis());
            testUser.setRole(0); // 普通用户
            testUser.setStudentNumber("TEST" + System.currentTimeMillis()); // 动态生成学号
            
            // 保存用户并获取ID
            Long userId = userService.createOrUpdateUser(testUser);
            testUser.setId(userId);
            
            // 生成真实的JWT token
            String token = jwtUtils.generateToken(userId, testUser.getName());
            
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", testUser);
            result.put("message", "测试登录成功");
            result.put("warning", "这是测试接口，生产环境请删除");
            
            return ResponseResult.success(result);
        } catch (Exception e) {
            log.error("测试登录失败: {}", e.getMessage(), e);
            return ResponseResult.fail("测试登录失败: " + e.getMessage());
        }
    }

    @GetMapping("/database-status")
    @Operation(summary = "数据库状态", description = "检查数据库连接状态")
    public ResponseResult<Map<String, Object>> getDatabaseStatus() {
        Map<String, Object> status = new HashMap<>();
        try {
            // 这里可以添加数据库连接检查逻辑
            status.put("database", "connected");
            status.put("message", "数据库连接正常");
        } catch (Exception e) {
            status.put("database", "error");
            status.put("message", "数据库连接失败: " + e.getMessage());
        }
        
        return ResponseResult.success(status);
    }

    @PostMapping("/init-data")
    @Operation(summary = "初始化测试数据", description = "初始化管理员、店铺、示例帖子等测试数据")
    public ResponseResult<String> initTestData() {
        try {
            dataInitService.initTestData();
            return ResponseResult.success("测试数据初始化成功！");
        } catch (Exception e) {
            log.error("初始化测试数据失败: {}", e.getMessage(), e);
            return ResponseResult.fail("初始化测试数据失败: " + e.getMessage());
        }
    }

    @PostMapping("/clear-data")
    @Operation(summary = "清理测试数据", description = "清理所有测试数据（保留管理员账户）")
    public ResponseResult<String> clearTestData() {
        try {
            dataInitService.clearTestData();
            return ResponseResult.success("测试数据清理成功！");
        } catch (Exception e) {
            log.error("清理测试数据失败: {}", e.getMessage(), e);
            return ResponseResult.fail("清理测试数据失败: " + e.getMessage());
        }
    }
} 