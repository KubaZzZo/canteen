package com.campus.canteen.interceptor;

import com.alibaba.fastjson.JSON;
import com.campus.canteen.annotation.RequireRole;
import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import com.campus.canteen.context.UserContext;
import com.campus.canteen.entity.User;
import com.campus.canteen.service.UserService;
import com.campus.canteen.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 认证拦截器
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果不是方法处理器，直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 获取Token
        String token = getTokenFromRequest(request);
        if (token == null) {
            writeErrorResponse(response, ResultCode.UNAUTHORIZED);
            return false;
        }

        // 验证Token
        if (!jwtUtils.validateToken(token)) {
            writeErrorResponse(response, ResultCode.TOKEN_INVALID);
            return false;
        }

        // 检查Token是否过期
        if (jwtUtils.isTokenExpired(token)) {
            writeErrorResponse(response, ResultCode.TOKEN_EXPIRED);
            return false;
        }

        // 获取用户信息
        Long userId = jwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            writeErrorResponse(response, ResultCode.TOKEN_INVALID);
            return false;
        }

        User user = userService.getById(userId);
        if (user == null) {
            writeErrorResponse(response, ResultCode.USER_NOT_FOUND);
            return false;
        }

        // 设置用户上下文
        UserContext.setCurrentUser(user);

        // 检查权限
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        if (requireRole != null) {
            int requiredRole = requireRole.value();
            if (user.getRole() < requiredRole) {
                writeErrorResponse(response, ResultCode.PERMISSION_DENIED);
                return false;
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清除用户上下文
        UserContext.clear();
    }

    /**
     * 从请求中获取Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String header = request.getHeader(jwtUtils.getHeader());
        return jwtUtils.getTokenFromHeader(header);
    }

    /**
     * 写入错误响应
     */
    private void writeErrorResponse(HttpServletResponse response, ResultCode resultCode) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        
        ResponseResult<Object> result = ResponseResult.fail(resultCode);
        String jsonResult = JSON.toJSONString(result);
        
        try (PrintWriter writer = response.getWriter()) {
            writer.write(jsonResult);
            writer.flush();
        }
    }
}
