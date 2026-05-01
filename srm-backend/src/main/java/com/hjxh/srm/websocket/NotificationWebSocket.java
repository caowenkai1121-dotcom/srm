package com.hjxh.srm.websocket;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket通知处理器 - 实时推送系统通知、业务提醒、预警消息
 */
@Slf4j
@Component
@ServerEndpoint("/ws/notification/{userId}")
public class NotificationWebSocket {

    private static final Map<String, Session> ONLINE_SESSIONS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) {
        ONLINE_SESSIONS.put(userId, session);
        log.info("WebSocket连接建立，用户ID: {}", userId);
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") String userId) {
        ONLINE_SESSIONS.remove(userId);
        log.info("WebSocket连接关闭，用户ID: {}", userId);
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("userId") String userId) {
        log.info("收到消息，用户ID: {}, 内容: {}", userId, message);
        if ("ping".equals(message)) {
            try {
                session.getBasicRemote().sendText("pong");
            } catch (IOException e) {
                log.error("心跳响应失败", e);
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable error, @PathParam("userId") String userId) {
        log.error("WebSocket错误，用户ID: {}", userId, error);
        ONLINE_SESSIONS.remove(userId);
    }

    public void sendMessage(String userId, String message) {
        Session session = ONLINE_SESSIONS.get(userId);
        if (session != null && session.isOpen()) {
            try {
                synchronized (session) {
                    session.getBasicRemote().sendText(message);
                }
            } catch (IOException e) {
                log.error("消息发送失败，用户ID: {}", userId, e);
                ONLINE_SESSIONS.remove(userId);
            }
        }
    }

    public void sendMessage(String userId, Object data) {
        sendMessage(userId, JSON.toJSONString(data));
    }

    public boolean isOnline(String userId) {
        Session session = ONLINE_SESSIONS.get(userId);
        return session != null && session.isOpen();
    }

    public int getOnlineCount() {
        return ONLINE_SESSIONS.size();
    }
}
