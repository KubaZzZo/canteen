package com.campus.canteen.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 通用状态码
    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),

    // 用户相关状态码
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已被禁用"),
    LOGIN_FAILED(1003, "登录失败"),
    TOKEN_INVALID(1004, "Token无效"),
    TOKEN_EXPIRED(1005, "Token已过期"),
    PERMISSION_DENIED(1006, "权限不足"),
    STUDENT_NUMBER_EXISTS(1007, "学号已存在"),
    WECHAT_LOGIN_FAILED(1008, "微信登录失败"),

    // 帖子相关状态码
    POST_NOT_FOUND(2001, "帖子不存在"),
    POST_DELETED(2002, "帖子已被删除"),
    POST_ALREADY_LIKED(2003, "已经点赞过了"),
    POST_NOT_LIKED(2004, "还未点赞"),
    POST_ALREADY_COLLECTED(2005, "已经收藏过了"),
    POST_NOT_COLLECTED(2006, "还未收藏"),

    // 评论相关状态码
    COMMENT_NOT_FOUND(3001, "评论不存在"),
    COMMENT_DELETED(3002, "评论已被删除"),
    COMMENT_TOO_FREQUENT(3003, "评论过于频繁"),

    // 店铺相关状态码
    STORE_NOT_FOUND(4001, "店铺不存在"),

    // 文件相关状态码
    FILE_UPLOAD_FAILED(5001, "文件上传失败"),
    FILE_TYPE_NOT_ALLOWED(5002, "文件类型不允许"),
    FILE_SIZE_EXCEEDED(5003, "文件大小超出限制"),

    // 系统相关状态码
    SYSTEM_ERROR(9001, "系统错误"),
    DATABASE_ERROR(9002, "数据库错误"),
    REDIS_ERROR(9003, "Redis错误"),
    NETWORK_ERROR(9004, "网络错误");

    private final Integer code;
    private final String message;
}
