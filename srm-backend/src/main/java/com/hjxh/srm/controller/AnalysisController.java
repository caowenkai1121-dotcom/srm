package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.service.AnalysisService;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * 数据分析看板控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AnalysisService analysisService;

    // ==================== 采购分析 ====================

    /**
     * 采购趋势分析（按月度/季度/年度）
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/purchase/trend")
    public Result<Map<String, Object>> purchaseTrend(
            @RequestParam(defaultValue = "1") Integer periodType,
            @RequestParam(defaultValue = "12") Integer periods) {
        return Result.success(analysisService.getPurchaseTrend(periodType, periods));
    }

    /**
     * 品类采购分析
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/purchase/category")
    public Result<Map<String, Object>> categoryPurchaseAnalysis() {
        return Result.success(analysisService.getCategoryPurchaseAnalysis());
    }

    /**
     * 成本分析（同比环比）
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/purchase/cost")
    public Result<Map<String, Object>> costAnalysis(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        return Result.success(analysisService.getCostAnalysis(year, month));
    }

    /**
     * 供应商集中度分析
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/purchase/concentration")
    public Result<Map<String, Object>> supplierConcentration() {
        return Result.success(analysisService.getSupplierConcentration());
    }

    /**
     * 采购金额统计（旧接口兼容）
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/purchase/amount")
    public Result<Map<String, Object>> purchaseAmount(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        String sql = "SELECT DATE_FORMAT(create_time, '%Y-%m') as month, " +
                "SUM(total_amount) as total_amount " +
                "FROM purchase_order " +
                "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                "ORDER BY month DESC " +
                "LIMIT 12";
        List<Map<String, Object>> monthly = jdbcTemplate.queryForList(sql);

        // 总金额
        String totalSql = "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order WHERE deleted = 0 AND order_status IN (2,3,4,5)";
        BigDecimal totalAmount = jdbcTemplate.queryForObject(totalSql, BigDecimal.class);

        Map<String, Object> result = new HashMap<>();
        result.put("monthly", monthly);
        result.put("totalAmount", totalAmount);
        return Result.success(result);
    }

    // ==================== 供应商分析 ====================

    /**
     * 供应商绩效排名统计（增强版）
     */
    @PreAuthorize("hasAuthority('analysis:supplier')")
    @GetMapping("/supplier/ranking")
    public Result<Map<String, Object>> supplierRanking(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String periodValue,
            @RequestParam(required = false) Integer limit) {
        return Result.success(analysisService.getSupplierPerformanceRanking(categoryId, periodValue, limit));
    }

    /**
     * 供应商风险分布分析
     */
    @PreAuthorize("hasAuthority('analysis:supplier')")
    @GetMapping("/supplier/risk-distribution")
    public Result<Map<String, Object>> supplierRiskDistribution() {
        return Result.success(analysisService.getSupplierRiskDistribution());
    }

    /**
     * 供应商供应占比分析
     */
    @PreAuthorize("hasAuthority('analysis:supplier')")
    @GetMapping("/supplier/supply-share")
    public Result<Map<String, Object>> supplierSupplyShare(
            @RequestParam(required = false) Long categoryId) {
        return Result.success(analysisService.getSupplierSupplyShare(categoryId));
    }

    /**
     * 供应商合作趋势分析
     */
    @PreAuthorize("hasAuthority('analysis:supplier')")
    @GetMapping("/supplier/cooperation-trend")
    public Result<Map<String, Object>> supplierCooperationTrend(
            @RequestParam Long supplierId,
            @RequestParam(defaultValue = "12") Integer months) {
        return Result.success(analysisService.getSupplierCooperationTrend(supplierId, months));
    }

    /**
     * 供应商分类统计
     */
    @PreAuthorize("hasAuthority('analysis:supplier')")
    @GetMapping("/supplier/category")
    public Result<List<Map<String, Object>>> supplierByCategory() {
        String sql = "SELECT c.category_name, COUNT(s.id) as count " +
                "FROM supplier s " +
                "LEFT JOIN supplier_category c ON FIND_IN_SET(c.id, s.category_ids) > 0 " +
                "WHERE s.deleted = 0 AND s.supplier_status = 4 " +
                "GROUP BY c.id, c.category_name " +
                "ORDER BY count DESC";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }

    /**
     * 供应商等级分布
     */
    @PreAuthorize("hasAuthority('analysis:supplier')")
    @GetMapping("/supplier/level")
    public Result<List<Map<String, Object>>> supplierByLevel() {
        String sql = "SELECT " +
                "CASE supplier_level " +
                "WHEN 1 THEN '战略' " +
                "WHEN 2 THEN '核心' " +
                "WHEN 3 THEN '一般' " +
                "WHEN 4 THEN '受限' " +
                "END as level_name, " +
                "COUNT(*) as count " +
                "FROM supplier " +
                "WHERE deleted = 0 AND supplier_status = 4 " +
                "GROUP BY supplier_level " +
                "ORDER BY supplier_level";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        return Result.success(result);
    }

    // ==================== 质量分析 ====================

    /**
     * 质量合格率趋势
     */
    @PreAuthorize("hasAuthority('analysis:quality')")
    @GetMapping("/quality/pass-rate-trend")
    public Result<Map<String, Object>> qualityPassRateTrend(
            @RequestParam(defaultValue = "12") Integer months) {
        return Result.success(analysisService.getQualityPassRateTrend(months));
    }

    /**
     * 质量不良统计
     */
    @PreAuthorize("hasAuthority('analysis:quality')")
    @GetMapping("/quality/defect-stats")
    public Result<Map<String, Object>> qualityDefectStats(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(defaultValue = "12") Integer months) {
        return Result.success(analysisService.getQualityDefectStats(supplierId, months));
    }

    /**
     * 异常品类统计（前端兼容接口）
     */
    @PreAuthorize("hasAuthority('analysis:quality')")
    @GetMapping("/quality/abnormal-stats")
    public Result<Map<String, Object>> qualityAbnormalStats(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(defaultValue = "6") Integer months) {
        return Result.success(analysisService.getQualityDefectStats(supplierId, months));
    }

    /**
     * 供应商质量对比
     */
    @PreAuthorize("hasAuthority('analysis:quality')")
    @GetMapping("/quality/compare")
    public Result<Map<String, Object>> compareSupplierQuality(
            @RequestParam Long[] supplierIds) {
        return Result.success(analysisService.compareSupplierQuality(supplierIds));
    }

    /**
     * 质检合格率统计（旧接口兼容）
     */
    @PreAuthorize("hasAuthority('analysis:quality')")
    @GetMapping("/quality/passrate")
    public Result<Map<String, Object>> qualityPassRate() {
        // 总质检单数
        String totalSql = "SELECT COUNT(*) FROM quality_inspection WHERE deleted = 0";
        Integer totalInspections = jdbcTemplate.queryForObject(totalSql, Integer.class);

        // 合格质检单数
        String passSql = "SELECT COUNT(*) FROM quality_inspection WHERE deleted = 0 AND inspection_result = 1";
        Integer passInspections = jdbcTemplate.queryForObject(passSql, Integer.class);

        // 计算合格率
        double passRate = totalInspections > 0 ? (double) passInspections / totalInspections * 100 : 0;

        Map<String, Object> result = new HashMap<>();
        result.put("totalInspections", totalInspections);
        result.put("passInspections", passInspections);
        result.put("passRate", String.format("%.2f", passRate));
        return Result.success(result);
    }

    /**
     * 质量问题趋势（旧接口兼容）
     */
    @PreAuthorize("hasAuthority('analysis:quality')")
    @GetMapping("/quality/trend")
    public Result<List<Map<String, Object>>> qualityTrend(@RequestParam(defaultValue = "12") Integer months) {
        String sql = "SELECT " +
                "DATE_FORMAT(create_time, '%Y-%m') as month, " +
                "COUNT(*) as complaint_count " +
                "FROM quality_complaint " +
                "WHERE deleted = 0 " +
                "AND create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                "ORDER BY month";
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, months);
        return Result.success(result);
    }

    // ==================== 综合看板 ====================

    /**
     * 综合数据概览
     */
    @GetMapping("/comprehensive/overview")
    public Result<Map<String, Object>> comprehensiveOverview() {
        return Result.success(analysisService.getComprehensiveOverview());
    }

    /**
     * 关键指标趋势
     */
    @GetMapping("/comprehensive/key-indicators")
    public Result<Map<String, Object>> keyIndicatorTrend(
            @RequestParam(defaultValue = "12") Integer months) {
        return Result.success(analysisService.getKeyIndicatorTrend(months));
    }

    /**
     * 看板概览数据（旧接口兼容）
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> result = new HashMap<>();

        // 供应商总数
        String supplierSql = "SELECT COUNT(*) FROM supplier WHERE deleted = 0";
        result.put("totalSuppliers", jdbcTemplate.queryForObject(supplierSql, Integer.class));

        // 合格供应商数
        String qualifiedSql = "SELECT COUNT(*) FROM supplier WHERE deleted = 0 AND supplier_status = 4";
        result.put("qualifiedSuppliers", jdbcTemplate.queryForObject(qualifiedSql, Integer.class));

        // 待处理订单数
        String pendingOrderSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0 AND order_status = 1";
        result.put("pendingOrders", jdbcTemplate.queryForObject(pendingOrderSql, Integer.class));

        // 待处理客诉数
        String pendingComplaintSql = "SELECT COUNT(*) FROM quality_complaint WHERE deleted = 0 AND complaint_status = 1";
        result.put("pendingComplaints", jdbcTemplate.queryForObject(pendingComplaintSql, Integer.class));

        // 本月采购金额
        String monthlyAmountSql = "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order WHERE deleted = 0 AND DATE_FORMAT(create_time, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m')";
        result.put("monthlyAmount", jdbcTemplate.queryForObject(monthlyAmountSql, BigDecimal.class));

        // 本月发货单数
        String monthlyDeliverySql = "SELECT COUNT(*) FROM delivery_order WHERE deleted = 0 AND DATE_FORMAT(create_time, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m')";
        result.put("monthlyDeliveries", jdbcTemplate.queryForObject(monthlyDeliverySql, Integer.class));

        return Result.success(result);
    }

    /**
     * 采购金额统计（增强版，兼容前端amount-stats调用）
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/purchase/amount-stats")
    public Result<Map<String, Object>> purchaseAmountStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return purchaseAmount(startDate, endDate);
    }

    // ==================== 其他接口 ====================

    /**
     * 订单满足率统计
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/order/fulfillment")
    public Result<Map<String, Object>> orderFulfillment() {
        // 总订单数
        String totalSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0";
        Integer totalOrders = jdbcTemplate.queryForObject(totalSql, Integer.class);

        // 已完结订单数
        String completedSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0 AND order_status = 5";
        Integer completedOrders = jdbcTemplate.queryForObject(completedSql, Integer.class);

        // 计算满足率
        double fulfillmentRate = totalOrders > 0 ? (double) completedOrders / totalOrders * 100 : 0;

        Map<String, Object> result = new HashMap<>();
        result.put("totalOrders", totalOrders);
        result.put("completedOrders", completedOrders);
        result.put("fulfillmentRate", String.format("%.2f", fulfillmentRate));
        return Result.success(result);
    }

    /**
     * 准时交付率统计
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/delivery/ontime")
    public Result<Map<String, Object>> deliveryOntime() {
        // 总发货单数
        String totalSql = "SELECT COUNT(*) FROM delivery_order WHERE deleted = 0 AND delivery_status = 4";
        Integer totalDeliveries = jdbcTemplate.queryForObject(totalSql, Integer.class);

        // 准时交付数（实际到货时间 <= 预计到货时间）
        String ontimeSql = "SELECT COUNT(*) FROM delivery_order WHERE deleted = 0 AND delivery_status = 4 AND actual_arrival_time <= estimated_arrival_time";
        Integer ontimeDeliveries = jdbcTemplate.queryForObject(ontimeSql, Integer.class);

        // 计算准时率
        double ontimeRate = totalDeliveries > 0 ? (double) ontimeDeliveries / totalDeliveries * 100 : 0;

        Map<String, Object> result = new HashMap<>();
        result.put("totalDeliveries", totalDeliveries);
        result.put("ontimeDeliveries", ontimeDeliveries);
        result.put("ontimeRate", String.format("%.2f", ontimeRate));
        return Result.success(result);
    }

    /**
     * 待办事项
     */
    @GetMapping("/todo")
    public Result<List<Map<String, Object>>> todoList() {
        List<Map<String, Object>> result = new ArrayList<>();

        // 待确认订单
        String orderSql = "SELECT '订单确认' as type, " +
                "CONCAT('订单【', order_code, '】待确认') as content, " +
                "DATE_FORMAT(create_time, '%Y-%m-%d %H:%i') as time, " +
                "id as businessId, 'order' as businessType " +
                "FROM purchase_order WHERE deleted = 0 AND order_status = 1 ORDER BY create_time DESC LIMIT 5";
        List<Map<String, Object>> orders = jdbcTemplate.queryForList(orderSql);
        result.addAll(orders);

        // 待审批供应商
        String supplierSql = "SELECT '供应商审批' as type, " +
                "CONCAT('供应商【', supplier_name, '】准入申请待审批') as content, " +
                "DATE_FORMAT(create_time, '%Y-%m-%d %H:%i') as time, " +
                "id as businessId, 'supplier' as businessType " +
                "FROM supplier WHERE deleted = 0 AND supplier_status = 1 ORDER BY create_time DESC LIMIT 5";
        List<Map<String, Object>> suppliers = jdbcTemplate.queryForList(supplierSql);
        result.addAll(suppliers);

        // 待处理客诉
        String complaintSql = "SELECT '客诉处理' as type, " +
                "CONCAT('客诉单【', complaint_code, '】待处理') as content, " +
                "DATE_FORMAT(create_time, '%Y-%m-%d %H:%i') as time, " +
                "id as businessId, 'complaint' as businessType " +
                "FROM quality_complaint WHERE deleted = 0 AND complaint_status = 1 ORDER BY create_time DESC LIMIT 5";
        List<Map<String, Object>> complaints = jdbcTemplate.queryForList(complaintSql);
        result.addAll(complaints);

        // 按时间排序
        result.sort((a, b) -> {
            String timeA = (String) a.get("time");
            String timeB = (String) b.get("time");
            if (timeA == null) return 1;
            if (timeB == null) return -1;
            return timeB.compareTo(timeA);
        });

        // 最多返回10条
        if (result.size() > 10) {
            result = result.subList(0, 10);
        }

        return Result.success(result);
    }

    // ==================== 高级数据分析 ====================

    /**
     * 采购金额预测（移动平均法）
     */
    @PreAuthorize("hasAuthority('analysis:purchase')")
    @GetMapping("/purchase-forecast")
    public Result<Map<String, Object>> purchaseForecast(
            @RequestParam(defaultValue = "6") Integer months) {
        return Result.success(analysisService.getPurchaseForecast(months));
    }

    /**
     * 供应商异常检测（基于标准差）
     */
    @PreAuthorize("hasAuthority('analysis:supplier')")
    @GetMapping("/anomaly-detection")
    public Result<Map<String, Object>> anomalyDetection() {
        return Result.success(analysisService.getAnomalyDetection());
    }

    /**
     * 质量趋势预测
     */
    @PreAuthorize("hasAuthority('analysis:quality')")
    @GetMapping("/quality-trend")
    public Result<Map<String, Object>> qualityTrendPrediction(
            @RequestParam(defaultValue = "12") Integer months) {
        return Result.success(analysisService.getQualityTrend(months));
    }
}
