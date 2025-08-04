package com.campus.canteen.context;

import com.campus.canteen.entity.User;

/**
 * 用户上下文工具类
 * 使用ThreadLocal存储当前登录用户信息
 */
public class UserContext {

    private static final ThreadLocal<User> userThreadLocal = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setCurrentUser(User user) {
        userThreadLocal.set(user);
    }

    /**
     * 获取当前用户
     */
    public static User getCurrentUser() {
        return userThreadLocal.get();
    }

    /**
     * 获取当前用户ID
     */
    public static Long getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户角色
     */
    public static Integer getCurrentUserRole() {
        User user = getCurrentUser();
        return user != null ? user.getRole() : 0;
    }

    /**
     * 检查当前用户是否为管理员
     */
    public static boolean isAdmin() {
        Integer role = getCurrentUserRole();
        return role != null && role >= 1;
    }

    /**
     * 检查当前用户是否为超级管理员
     */
    public static boolean isSuperAdmin() {
        Integer role = getCurrentUserRole();
        return role != null && role >= 2;
    }

    /**
     * 清除当前用户信息
     */
    public static void clear() {
        userThreadLocal.remove();
    }
}
