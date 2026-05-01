package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.performance.*;
import com.hjxh.srm.entity.SupplierEvaluationConfig;
import com.hjxh.srm.entity.SupplierEvaluationDimension;
import com.hjxh.srm.entity.SupplierPerformance;
import com.hjxh.srm.service.SupplierPerformanceService;


import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 供应商绩效评估控制器
 */
@RestController
@RequestMapping("/supplier/performance")
public class SupplierPerformanceController {

    @Resource
    private SupplierPerformanceService performanceService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> result = new HashMap<>();
        String evaluatedSql = "SELECT COUNT(DISTINCT supplier_id) FROM supplier_performance WHERE deleted = 0";
        result.put("evaluatedCount", jdbcTemplate.queryForObject(evaluatedSql, Integer.class));
        String avgSql = "SELECT COALESCE(AVG(total_score), 0) FROM supplier_performance WHERE deleted = 0";
        result.put("avgScore", jdbcTemplate.queryForObject(avgSql, BigDecimal.class));
        String excellentSql = "SELECT COUNT(DISTINCT supplier_id) FROM supplier_performance WHERE deleted = 0 AND level = 1";
        result.put("excellentCount", jdbcTemplate.queryForObject(excellentSql, Integer.class));
        String pendingSql = "SELECT COUNT(DISTINCT s.id) FROM supplier s WHERE s.deleted = 0 AND s.supplier_status = 4 AND s.id NOT IN (SELECT DISTINCT supplier_id FROM supplier_performance WHERE deleted = 0 AND period_value = DATE_FORMAT(CURDATE(), '%Y'))";
        result.put("pendingCount", jdbcTemplate.queryForObject(pendingSql, Integer.class));
        return Result.success(result);
    }

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "6") Integer months) {
        String sql = "SELECT period_value as period, ROUND(AVG(total_score), 1) as totalScore, ROUND(AVG(quality_score), 1) as qualityScore " +
                "FROM supplier_performance WHERE deleted = 0 " +
                "GROUP BY period_value ORDER BY period_value DESC LIMIT ?";
        return Result.success(jdbcTemplate.queryForList(sql, months));
    }

    @GetMapping("/ranking")
    public Result<List<Map<String, Object>>> ranking(
            @RequestParam(defaultValue = "total") String type,
            @RequestParam(defaultValue = "10") Integer limit) {
        String orderField = "total_score";
        if ("quality".equals(type)) orderField = "quality_score";
        else if ("delivery".equals(type)) orderField = "delivery_score";
        String sql = "SELECT sp.*, s.supplier_name as supplierName, s.supplier_code as supplierCode, " +
                "s.supplier_level as supplierLevel FROM supplier_performance sp " +
                "LEFT JOIN supplier s ON sp.supplier_id = s.id " +
                "WHERE sp.deleted = 0 AND sp.total_score IS NOT NULL " +
                "ORDER BY sp." + orderField + " DESC LIMIT ?";
        return Result.success(jdbcTemplate.queryForList(sql, limit));
    }

    @GetMapping("/radar/{supplierId}")
    public Result<Map<String, Object>> radar(@PathVariable Long supplierId) {
        String sql = "SELECT quality_score as qualityScore, delivery_score as deliveryScore, " +
                "price_score as costScore, service_score as serviceScore, 0 as techScore " +
                "FROM supplier_performance WHERE supplier_id = ? AND deleted = 0 ORDER BY create_time DESC LIMIT 1";
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, supplierId);
        return Result.success(list.isEmpty() ? new HashMap<>() : list.get(0));
    }

    @GetMapping("/list")
    public Result<PageResult<SupplierPerformance>> list(PerformanceQueryDTO query) {
        PageResult<SupplierPerformance> result = performanceService.getPerformanceList(
                query.getSupplierName(),
                query.getYear(),
                query.getSupplierLevel(),
                query.getPage(),
                query.getPageSize()
        );
        return Result.success(result);
    }

    @PostMapping
    public Result<Void> submit(@RequestBody PerformanceSaveDTO dto) {
        SupplierPerformance performance = new SupplierPerformance();
        BeanUtils.copyProperties(dto, performance);
        performanceService.submitPerformance(performance);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<SupplierPerformance> getDetail(@PathVariable Long id) {
        SupplierPerformance performance = performanceService.getPerformanceDetail(id);
        return Result.success(performance);
    }

    @GetMapping("/history")
    public Result<List<SupplierPerformance>> getHistory(@RequestParam Long supplierId) {
        List<SupplierPerformance> list = performanceService.getHistoryBySupplierId(supplierId);
        return Result.success(list);
    }

    @GetMapping("/config")
    public Result<SupplierEvaluationConfig> getConfig(@RequestParam(required = false) Long configId) {
        SupplierEvaluationConfig config = performanceService.getEvaluationConfig(configId);
        return Result.success(config);
    }

    @GetMapping("/config/default")
    public Result<SupplierEvaluationConfig> getDefaultConfig() {
        SupplierEvaluationConfig config = performanceService.getDefaultEvaluationConfig();
        return Result.success(config);
    }

    @PostMapping("/config")
    public Result<Void> saveConfig(@RequestBody EvaluationConfigSaveDTO dto) {
        performanceService.saveEvaluationConfig(dto);
        return Result.success();
    }

    @GetMapping("/config/dimensions")
    public Result<List<SupplierEvaluationDimension>> getConfigDimensions(@RequestParam Long configId) {
        List<SupplierEvaluationDimension> dimensions = performanceService.getConfigDimensions(configId);
        return Result.success(dimensions);
    }

    @PostMapping("/multi-dimension")
    public Result<Void> submitMultiDimension(@RequestBody MultiDimensionEvaluationDTO dto) {
        performanceService.submitMultiDimensionEvaluation(dto);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result<Void> batchStart(@RequestBody BatchEvaluationDTO dto) {
        performanceService.batchStartEvaluation(dto);
        return Result.success();
    }

    @GetMapping("/compare")
    public Result<List<EvaluationCompareDTO>> getCompare(
            @RequestParam Long supplierId,
            @RequestParam(required = false) Integer periodType) {
        List<EvaluationCompareDTO> compareList = performanceService.getEvaluationCompare(supplierId, periodType);
        return Result.success(compareList);
    }

    @GetMapping("/periods")
    public Result<List<String>> getPeriods(@RequestParam(required = false) Integer periodType) {
        List<String> periods = performanceService.getPeriodHistoryList(periodType);
        return Result.success(periods);
    }
}