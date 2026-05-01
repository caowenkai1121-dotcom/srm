package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SysMessage;
import com.hjxh.srm.mapper.SysMessageMapper;
import com.hjxh.srm.utils.SecurityUtils;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private SysMessageMapper sysMessageMapper;

    @GetMapping("/list")
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(required = false) String type) {

        Long userId = SecurityUtils.getCurrentUserId();
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getUserId, userId);

        if (isRead != null) {
            wrapper.eq(SysMessage::getIsRead, isRead);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(SysMessage::getType, type);
        }

        wrapper.orderByDesc(SysMessage::getCreateTime);
        Page<SysMessage> pageObj = new Page<>(page, pageSize);
        Page<SysMessage> result = sysMessageMapper.selectPage(pageObj, wrapper);
        return Result.success(result);
    }

    @GetMapping("/unread-count")
    public Result<?> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getUserId, userId);
        wrapper.eq(SysMessage::getIsRead, 0);
        Long count = sysMessageMapper.selectCount(wrapper);
        return Result.success(count);
    }

    @PostMapping("/mark-read/{id}")
    public Result<?> markRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        LambdaUpdateWrapper<SysMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysMessage::getId, id);
        wrapper.eq(SysMessage::getUserId, userId);
        wrapper.set(SysMessage::getIsRead, 1);
        sysMessageMapper.update(null, wrapper);
        return Result.success();
    }

    @PostMapping("/mark-all-read")
    public Result<?> markAllRead() {
        Long userId = SecurityUtils.getCurrentUserId();
        LambdaUpdateWrapper<SysMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysMessage::getUserId, userId);
        wrapper.eq(SysMessage::getIsRead, 0);
        wrapper.set(SysMessage::getIsRead, 1);
        sysMessageMapper.update(null, wrapper);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getId, id);
        wrapper.eq(SysMessage::getUserId, userId);
        sysMessageMapper.delete(wrapper);
        return Result.success();
    }

    @PostMapping("/batch-delete")
    public Result<?> batchDelete(@RequestBody List<Long> ids) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (ids != null && !ids.isEmpty()) {
            LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(SysMessage::getId, ids);
            wrapper.eq(SysMessage::getUserId, userId);
            sysMessageMapper.delete(wrapper);
        }
        return Result.success();
    }

    @PostMapping("/send")
    public Result<?> send(@RequestBody SysMessage message) {
        if (message.getUserId() == null) {
            return Result.error("接收用户不能为空");
        }
        message.setIsRead(0);
        sysMessageMapper.insert(message);
        return Result.success();
    }
}
