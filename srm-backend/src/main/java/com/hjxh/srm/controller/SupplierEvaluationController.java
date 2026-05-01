package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierEvaluationTemplate;
import com.hjxh.srm.entity.SupplierEvaluationTask;
import com.hjxh.srm.service.SupplierEvaluationTemplateService;
import com.hjxh.srm.service.SupplierEvaluationTaskService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商评估管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/evaluation")
public class SupplierEvaluationController {

    @Autowired
    private SupplierEvaluationTemplateService templateService;

    @Autowired
    private SupplierEvaluationTaskService taskService;

    // ==================== 评估模板 ====================

    @GetMapping("/template/enabled")
    public Result<List<SupplierEvaluationTemplate>> getEnabledTemplates() {
        List<SupplierEvaluationTemplate> list = templateService.getEnabledTemplates();
        return Result.success(list);
    }

    @GetMapping("/template/default")
    public Result<SupplierEvaluationTemplate> getDefaultTemplate() {
        SupplierEvaluationTemplate template = templateService.getDefaultTemplate();
        return Result.success(template);
    }

    @GetMapping("/template/{id}")
    public Result<SupplierEvaluationTemplate> getTemplateDetail(@PathVariable Long id) {
        SupplierEvaluationTemplate template = templateService.getById(id);
        return Result.success(template);
    }

    @PostMapping("/template")
    public Result<Void> addTemplate(@RequestBody SupplierEvaluationTemplate template) {
        templateService.saveTemplate(template);
        return Result.success();
    }

    @PutMapping("/template")
    public Result<Void> updateTemplate(@RequestBody SupplierEvaluationTemplate template) {
        if (template.getId() == null) {
            return Result.error("模板ID不能为空");
        }
        templateService.updateTemplate(template);
        return Result.success();
    }

    @DeleteMapping("/template/{id}")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        templateService.deleteTemplate(id);
        return Result.success();
    }

    @PutMapping("/template/setDefault/{id}")
    public Result<Void> setDefaultTemplate(@PathVariable Long id) {
        templateService.setDefault(id);
        return Result.success();
    }

    // ==================== 评估任务 ====================

    @GetMapping("/task/list")
    public Result<PageResult<SupplierEvaluationTask>> listTask(
            @RequestParam(required = false) String taskName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SupplierEvaluationTask> result = taskService.queryPage(taskName, status, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/task/{id}")
    public Result<SupplierEvaluationTask> getTaskDetail(@PathVariable Long id) {
        SupplierEvaluationTask task = taskService.getTaskDetail(id);
        return Result.success(task);
    }

    @PostMapping("/task")
    public Result<Long> createTask(@RequestBody SupplierEvaluationTask task) {
        Long taskId = taskService.createTask(task);
        return Result.success(taskId);
    }

    @PutMapping("/task")
    public Result<Void> updateTask(@RequestBody SupplierEvaluationTask task) {
        if (task.getId() == null) {
            return Result.error("任务ID不能为空");
        }
        taskService.updateTask(task);
        return Result.success();
    }

    @DeleteMapping("/task/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return Result.success();
    }

    @PostMapping("/task/{taskId}/assign")
    public Result<Void> assignEvaluators(
            @PathVariable Long taskId,
            @RequestParam List<Long> supplierIds,
            @RequestParam List<Long> evaluatorIds) {
        taskService.assignEvaluators(taskId, supplierIds, evaluatorIds);
        return Result.success();
    }

    @PutMapping("/task/start/{id}")
    public Result<Void> startTask(@PathVariable Long id) {
        taskService.startTask(id);
        return Result.success();
    }

    @PutMapping("/task/complete/{id}")
    public Result<Void> completeTask(@PathVariable Long id) {
        taskService.completeTask(id);
        return Result.success();
    }
}
