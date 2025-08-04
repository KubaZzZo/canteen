package com.campus.canteen.websocket;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 评论WebSocket服务端
 */
@Slf4j
@Component
@ServerEndpoint("/ws/comments/{postId}")
public class CommentWebSocketServer {

    /**
     * 存放每个客户端对应的WebSocket对象
     */
    private static final ConcurrentHashMap<String, CommentWebSocketServer> webSocketMap = new ConcurrentHashMap<>();

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    private Session session;

    /**
     * 接收帖子ID
     */
    private String postId = "";

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("postId") String postId) {
        this.session = session;
        this.postId = postId;
        
        String key = postId + "_" + session.getId();
        webSocketMap.put(key, this);
        
        log.info("用户连接WebSocket，帖子ID：{}，会话ID：{}，当前在线人数：{}", 
                postId, session.getId(), webSocketMap.size());
        
        try {
            sendMessage("连接成功");
        } catch (IOException e) {
            log.error("WebSocket连接异常", e);
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        String key = postId + "_" + session.getId();
        webSocketMap.remove(key);
        
        log.info("用户断开WebSocket连接，帖子ID：{}，会话ID：{}，当前在线人数：{}", 
                postId, session.getId(), webSocketMap.size());
    }

    /**
     * 收到客户端消息后调用的方法
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到来自客户端的消息，帖子ID：{}，会话ID：{}，消息：{}", 
                postId, session.getId(), message);
    }

    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket发生错误，帖子ID：{}，会话ID：{}", postId, session.getId(), error);
    }

    /**
     * 实现服务器主动推送
     */
    public void sendMessage(String message) throws IOException {
        this.session.getBasicRemote().sendText(message);
    }

    /**
     * 发送自定义消息
     */
    public static void sendInfo(String message, String postId) throws IOException {
        log.info("发送消息到帖子：{}，消息：{}", postId, message);
        
        for (String key : webSocketMap.keySet()) {
            if (key.startsWith(postId + "_")) {
                try {
                    webSocketMap.get(key).sendMessage(message);
                } catch (IOException e) {
                    log.error("发送消息失败", e);
                }
            }
        }
    }

    /**
     * 发送新评论通知
     */
    public static void sendNewComment(Long postId, WebSocketMessage message) {
        try {
            String jsonMessage = JSON.toJSONString(message);
            sendInfo(jsonMessage, postId.toString());
        } catch (IOException e) {
            log.error("发送新评论通知失败", e);
        }
    }

    /**
     * 获取当前在线人数
     */
    public static int getOnlineCount() {
        return webSocketMap.size();
    }

    /**
     * 获取指定帖子的在线人数
     */
    public static int getPostOnlineCount(String postId) {
        int count = 0;
        for (String key : webSocketMap.keySet()) {
            if (key.startsWith(postId + "_")) {
                count++;
            }
        }
        return count;
    }
}
