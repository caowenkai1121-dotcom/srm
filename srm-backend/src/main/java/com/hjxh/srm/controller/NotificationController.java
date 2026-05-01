package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.Notification;
import com.hjxh.srm.mapper.NotificationMapper;
import com.hjxh.srm.websocket.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知消息控制器
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private NotificationService notificationService;

    /**
     * 分页查询通知列表
     */
    @GetMapping("/list")
    public Result<PageResult<Notification>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(Notification::getUserId, userId);
        }
        wrapper.orderByDesc(Notification::getCreateTime);

        Page<Notification> page = new Page<>(pageNum, pageSize);
        Page<Notification> result = notificationMapper.selectPage(page, wrapper);
        return Result.success(PageResult.of(result));
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public Result<Integer> unreadCount(@RequestParam Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0);
        Long count = notificationMapper.selectCount(wrapper);
        return Result.success(count.intValue());
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification != null) {
            notification.setIsRead(1);
            notification.setReadTime(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
        return Result.success();
    }

    /**
     * 批量标记通知为已读
     */
    @PutMapping("/batch-read")
    public Result<Void> batchMarkAsRead(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            Notification notification = notificationMapper.selectById(id);
            if (notification != null) {
                notification.setIsRead(1);
                notification.setReadTime(LocalDateTime.now());
                notificationMapper.updateById(notification);
            }
        }
        return Result.success();
    }

    /**
     * 发送测试通知（调试接口）
     */
    @PostMapping("/send")
    public Result<Void> sendNotification(
            @RequestParam Long userId,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(defaultValue = "1") Integer type,
            @RequestParam(defaultValue = "1") Integer level) {
        notificationService.sendNotification(userId, title, content, type, level, null, null);
        return Result.success();
    }

    /**
     * 获取在线用户数
     */
    @GetMapping("/online-count")
    public Result<Integer> onlineCount() {
        return Result.success(notificationService.getNotificationWebSocket() != null ?
                notificationService.getNotificationWebSocket().getOnlineCount() : 0);
    }
}
