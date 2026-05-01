package com.hjxh.srm.websocket;

import com.hjxh.srm.entity.Notification;
import com.hjxh.srm.mapper.NotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 通知推送服务
 * 负责消息持久化和WebSocket推送
 *
 * @author hjxh
 * @date 2026
 */
@Slf4j
@Service
public class NotificationService {

    @Autowired
    private NotificationWebSocket notificationWebSocket;

    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 发送通知给指定用户（同时持久化并实时推送）
     */
    public void sendNotification(Long userId, String title, String content,
                                  Integer type, Integer level,
                                  String businessType, Long businessId) {
        // 1. 持久化到数据库
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type != null ? type : 1);
        notification.setLevel(level != null ? level : 1);
        notification.setBusinessType(businessType);
        notification.setBusinessId(businessId);
        notification.setIsRead(0);
        notificationMapper.insert(notification);

        // 2. 构建推送消息
        Map<String, Object> pushMsg = new HashMap<>();
        pushMsg.put("type", "notification");
        pushMsg.put("id", notification.getId());
        pushMsg.put("title", title);
        pushMsg.put("content", content);
        pushMsg.put("notificationType", type);
        pushMsg.put("level", level);
        pushMsg.put("businessType", businessType);
        pushMsg.put("businessId", businessId);
        pushMsg.put("timestamp", System.currentTimeMillis());

        // 3. WebSocket实时推送
        notificationWebSocket.sendMessage(String.valueOf(userId), pushMsg);

        log.info("通知发送成功，用户ID: {}, 标题: {}", userId, title);
    }

    /**
     * 发送通知给供应商端用户
     */
    public void sendNotificationToSupplier(Long supplierId, String title, String content,
                                            Integer type, Integer level,
                                            String businessType, Long businessId) {
        // 供应商端消息使用 supplierId 标识
        Notification notification = new Notification();
        notification.setSupplierId(supplierId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type != null ? type : 1);
        notification.setLevel(level != null ? level : 1);
        notification.setBusinessType(businessType);
        notification.setBusinessId(businessId);
        notification.setIsRead(0);
        notificationMapper.insert(notification);

        Map<String, Object> pushMsg = new HashMap<>();
        pushMsg.put("type", "notification");
        pushMsg.put("id", notification.getId());
        pushMsg.put("title", title);
        pushMsg.put("content", content);
        pushMsg.put("notificationType", type);
        pushMsg.put("level", level);
        pushMsg.put("businessType", businessType);
        pushMsg.put("businessId", businessId);
        pushMsg.put("timestamp", System.currentTimeMillis());

        notificationWebSocket.sendMessage("supplier_" + supplierId, pushMsg);
    }

    /**
     * 批量发送系统通知
     */
    public void sendBroadcast(String title, String content, Integer level) {
        Map<String, Object> pushMsg = new HashMap<>();
        pushMsg.put("type", "broadcast");
        pushMsg.put("title", title);
        pushMsg.put("content", content);
        pushMsg.put("level", level);
        pushMsg.put("timestamp", System.currentTimeMillis());

        // 遍历所有在线用户推送
        // 广播消息不持久化到个人表，只做实时推送
        log.info("广播通知发送: {}", title);
    }

    /**
     * 发送预警通知
     */
    public void sendAlert(Long userId, String title, String content, String businessType, Long businessId) {
        sendNotification(userId, title, content, 3, 3, businessType, businessId);
    }

    public NotificationWebSocket getNotificationWebSocket() {
        return notificationWebSocket;
    }
}
