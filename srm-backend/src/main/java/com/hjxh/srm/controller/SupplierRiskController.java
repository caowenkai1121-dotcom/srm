package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierRisk;
import com.hjxh.srm.entity.SupplierRiskAlert;
import com.hjxh.srm.service.SupplierRiskService;
import com.hjxh.srm.task.SupplierRiskScanTask;



import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 供应商风险预警控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/risk")
public class SupplierRiskController {

    @Resource
    private SupplierRiskService riskService;

    @Resource
    private SupplierRiskScanTask riskScanTask;

    // ==================== 原有接口 ====================

    @GetMapping("/list")
    public Result<PageResult<SupplierRisk>> list(
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) Integer riskLevel,
            @RequestParam(required = false) Integer riskType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SupplierRisk> result = riskService.getRiskList(supplierName, riskLevel, riskType, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> result = riskService.getRiskOverview();
        return Result.success(result);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierRisk risk) {
        riskService.addRisk(risk);
        return Result.success();
    }

    @PutMapping("/process/{id}")
    public Result<Void> process(@PathVariable Long id, @RequestBody SupplierRisk risk) {
        riskService.processRisk(id, risk.getProcessType(), risk.getHandleResult());
        return Result.success();
    }

    @PutMapping("/ignore/{id}")
    public Result<Void> ignore(@PathVariable Long id) {
        riskService.ignoreRisk(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<SupplierRisk> getDetail(@PathVariable Long id) {
        SupplierRisk risk = riskService.getRiskDetail(id);
        return Result.success(risk);
    }

    // ==================== 风险预警记录接口 ====================

    @GetMapping("/alert/list")
    public Result<PageResult<SupplierRiskAlert>> getAlertList(
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) Integer riskLevel,
            @RequestParam(required = false) Integer riskType,
            @RequestParam(required = false) Integer alertStatus,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SupplierRiskAlert> result = riskService.getAlertList(supplierName, riskLevel, riskType, alertStatus, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/alert/{id}")
    public Result<SupplierRiskAlert> getAlertDetail(@PathVariable Long id) {
        SupplierRiskAlert alert = riskService.getAlertDetail(id);
        return Result.success(alert);
    }

    @PutMapping("/alert/process/{id}")
    public Result<Void> processAlert(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        String processType = (String) params.get("processType");
        String handleResult = (String) params.get("handleResult");
        Long handlerId = params.get("handlerId") != null ? Long.valueOf(params.get("handlerId").toString()) : null;
        String handlerName = (String) params.get("handlerName");
        riskService.processAlert(id, processType, handleResult, handlerId, handlerName);
        return Result.success();
    }

    @PutMapping("/alert/ignore/{id}")
    public Result<Void> ignoreAlert(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long handlerId = params.get("handlerId") != null ? Long.valueOf(params.get("handlerId").toString()) : null;
        String handlerName = (String) params.get("handlerName");
        riskService.ignoreAlert(id, handlerId, handlerName);
        return Result.success();
    }

    @PutMapping("/alert/batch-process")
    public Result<Void> batchProcessAlerts(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        String processType = (String) params.get("processType");
        String handleResult = (String) params.get("handleResult");
        Long handlerId = params.get("handlerId") != null ? Long.valueOf(params.get("handlerId").toString()) : null;
        String handlerName = (String) params.get("handlerName");
        riskService.batchProcessAlerts(ids, processType, handleResult, handlerId, handlerName);
        return Result.success();
    }

    // ==================== 供应商风险画像接口 ====================

    @GetMapping("/profile/{supplierId}")
    public Result<Map<String, Object>> getSupplierRiskProfile(@PathVariable Long supplierId) {
        Map<String, Object> profile = riskService.getSupplierRiskProfile(supplierId);
        return Result.success(profile);
    }

    @GetMapping("/stats/{supplierId}")
    public Result<List<Map<String, Object>>> getSupplierAlertStats(@PathVariable Long supplierId) {
        List<Map<String, Object>> stats = riskService.getSupplierAlertStats(supplierId);
        return Result.success(stats);
    }

    @PutMapping("/score/{supplierId}")
    public Result<Void> updateSupplierRiskScore(@PathVariable Long supplierId) {
        riskService.updateSupplierRiskScore(supplierId);
        return Result.success();
    }

    // ==================== 风险处理跟踪接口 ====================

    @GetMapping("/handling/list")
    public Result<PageResult<Map<String, Object>>> getRiskHandlingList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Map<String, Object>> result = riskService.getRiskHandlingList(page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/handling/stats")
    public Result<Map<String, Object>> getRiskHandlingStats() {
        Map<String, Object> stats = riskService.getRiskHandlingStats();
        return Result.success(stats);
    }

    // ==================== 风险扫描接口 ====================

    @PostMapping("/scan")
    public Result<Integer> manualScan() {
        int count = riskScanTask.manualScan();
        return Result.success(count);
    }

    @PostMapping("/rules/init")
    public Result<Void> initDefaultRules() {
        riskService.initDefaultRiskRules();
        return Result.success();
    }

    @GetMapping("/rules/enabled")
    public Result<List<com.hjxh.srm.entity.SupplierRiskRule>> getEnabledRules() {
        List<com.hjxh.srm.entity.SupplierRiskRule> rules = riskService.getEnabledRiskRules();
        return Result.success(rules);
    }

    // ==================== 风险通知接口 ====================

    @PostMapping("/notification/send")
    public Result<Integer> sendPendingNotifications() {
        int count = riskService.sendPendingNotifications();
        return Result.success(count);
    }
}
