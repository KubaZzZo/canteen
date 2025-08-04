package com.campus.canteen.websocket;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * WebSocket消息实体
 */
@Data
public class WebSocketMessage {

    /**
     * 消息类型
     */
    private String type;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 评论ID
     */
    private Long commentId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 父评论ID
     */
    private Long parentId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 消息数据
     */
    private Object data;

    public WebSocketMessage() {
        this.createTime = LocalDateTime.now();
    }

    public WebSocketMessage(String type, Object data) {
        this.type = type;
        this.data = data;
        this.createTime = LocalDateTime.now();
    }

    // 消息类型常量
    public static final String TYPE_NEW_COMMENT = "NEW_COMMENT";
    public static final String TYPE_COMMENT_LIKE = "COMMENT_LIKE";
    public static final String TYPE_POST_LIKE = "POST_LIKE";
    public static final String TYPE_SYSTEM_NOTICE = "SYSTEM_NOTICE";
}
