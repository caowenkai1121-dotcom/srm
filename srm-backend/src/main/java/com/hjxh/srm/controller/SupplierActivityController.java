package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierActivity;
import com.hjxh.srm.service.SupplierActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 供应商活动控制器
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/api/supplier")
public class SupplierActivityController {

    @Autowired
    private SupplierActivityService activityService;

    /**
     * 供应商活动时间线
     */
    @GetMapping("/{id}/activity-timeline")
    public Result<List<SupplierActivity>> getActivityTimeline(
            @PathVariable Long id,
            @RequestParam(required = false) String activityType,
            @RequestParam(defaultValue = "20") Integer limit) {
        List<SupplierActivity> timeline = activityService.getActivityTimeline(id, activityType, limit);
        return Result.success(timeline);
    }

    /**
     * 待办事项（按时间倒序）
     */
    @GetMapping("/todo-list")
    public Result<List<Map<String, Object>>> getTodoList(@RequestParam(required = false) Long supplierId) {
        List<Map<String, Object>> todoList = activityService.getTodoList(supplierId);
        return Result.success(todoList);
    }
}
