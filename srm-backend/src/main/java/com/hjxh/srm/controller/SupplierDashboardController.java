package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.service.SupplierDashboardService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 供应商全景视图控制器
 * 提供供应商360°全景数据展示
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/supplier/dashboard")
public class SupplierDashboardController {

    @Autowired
    private SupplierDashboardService dashboardService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/risk-trend")
    public Result<Object> getRiskTrend(@RequestParam(defaultValue = "month") String period) {
        String format = "month".equals(period) ? "%Y-%m" : "%Y-%m-%d";
        String sql = "SELECT DATE_FORMAT(create_time, '" + format + "') as date, " +
                "SUM(CASE WHEN risk_level = 1 THEN 1 ELSE 0 END) as highCount, " +
                "SUM(CASE WHEN risk_level = 2 THEN 1 ELSE 0 END) as mediumCount, " +
                "SUM(CASE WHEN risk_level = 3 THEN 1 ELSE 0 END) as lowCount " +
                "FROM supplier_risk WHERE deleted = 0 " +
                "GROUP BY DATE_FORMAT(create_time, '" + format + "') ORDER BY date";
        return Result.success(jdbcTemplate.queryForList(sql));
    }

    /**
     * 获取供应商全景视图数据
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/panorama/{supplierId}")
    public Result<Map<String, Object>> getPanorama(@PathVariable Long supplierId) {
        return Result.success(dashboardService.getPanorama(supplierId));
    }

    /**
     * 获取供应商概览统计
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(dashboardService.getOverview());
    }

    /**
     * 获取供应商风险分布
     */
    @PreAuthorize("hasAuthority('supplier:risk')")
    @GetMapping("/risk-distribution")
    public Result<Map<String, Object>> getRiskDistribution() {
        return Result.success(dashboardService.getRiskDistribution());
    }

    /**
     * 获取供应商等级分布
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/level-distribution")
    public Result<Map<String, Object>> getLevelDistribution() {
        return Result.success(dashboardService.getLevelDistribution());
    }

    /**
     * 获取供应商分类分布
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/category-distribution")
    public Result<Map<String, Object>> getCategoryDistribution() {
        return Result.success(dashboardService.getCategoryDistribution());
    }

    /**
     * 获取供应商绩效趋势
     */
    @PreAuthorize("hasAuthority('supplier:performance')")
    @GetMapping("/performance-trend/{supplierId}")
    public Result<Map<String, Object>> getPerformanceTrend(
            @PathVariable Long supplierId,
            @RequestParam(required = false, defaultValue = "12") Integer months) {
        return Result.success(dashboardService.getPerformanceTrend(supplierId, months));
    }

    /**
     * 获取供应商采购统计
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/purchase-stats/{supplierId}")
    public Result<Map<String, Object>> getPurchaseStats(@PathVariable Long supplierId) {
        return Result.success(dashboardService.getPurchaseStats(supplierId));
    }

    /**
     * 获取供应商合作历史
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/cooperation-history/{supplierId}")
    public Result<Map<String, Object>> getCooperationHistory(
            @PathVariable Long supplierId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return Result.success(dashboardService.getCooperationHistory(supplierId, limit));
    }

    /**
     * 获取供应商画像
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/profile/{supplierId}")
    public Result<Map<String, Object>> getProfile(@PathVariable Long supplierId) {
        return Result.success(dashboardService.getProfile(supplierId));
    }

    /**
     * 获取供应商预警汇总
     */
    @PreAuthorize("hasAuthority('supplier:risk')")
    @GetMapping("/alert-summary/{supplierId}")
    public Result<Map<String, Object>> getAlertSummary(@PathVariable Long supplierId) {
        return Result.success(dashboardService.getAlertSummary(supplierId));
    }

    /**
     * 获取供应商生命周期时间线
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/lifecycle-timeline/{supplierId}")
    public Result<Map<String, Object>> getLifecycleTimeline(@PathVariable Long supplierId) {
        return Result.success(dashboardService.getLifecycleTimeline(supplierId));
    }

    /**
     * 获取供应商对比数据
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @PostMapping("/compare")
    public Result<Map<String, Object>> compareSuppliers(@RequestBody Long[] supplierIds) {
        return Result.success(dashboardService.compareSuppliers(supplierIds));
    }

    /**
     * 获取供应商推荐列表
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/recommend")
    public Result<Map<String, Object>> getRecommendList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return Result.success(dashboardService.getRecommendList(categoryId, keyword, limit));
    }

    /**
     * 获取供应商评分明细
     */
    @PreAuthorize("hasAuthority('supplier:performance')")
    @GetMapping("/score-detail/{supplierId}")
    public Result<Map<String, Object>> getScoreDetail(
            @PathVariable Long supplierId,
            @RequestParam(required = false) String periodValue) {
        return Result.success(dashboardService.getScoreDetail(supplierId, periodValue));
    }
}
