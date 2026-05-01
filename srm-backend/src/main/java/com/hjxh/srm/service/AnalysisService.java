package com.hjxh.srm.service;

import java.util.Map;

/**
 * 数据分析服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface AnalysisService {

    // ==================== 采购分析 ====================

    /**
     * 采购趋势分析（按月度/季度/年度）
     * @param periodType 周期类型：1-月度，2-季度，3-年度
     * @param periods 查询周期数
     */
    Map<String, Object> getPurchaseTrend(Integer periodType, Integer periods);

    /**
     * 品类采购分析
     */
    Map<String, Object> getCategoryPurchaseAnalysis();

    /**
     * 成本分析（同比环比）
     * @param year 年份
     * @param month 月份（可选）
     */
    Map<String, Object> getCostAnalysis(Integer year, Integer month);

    /**
     * 供应商集中度分析
     */
    Map<String, Object> getSupplierConcentration();

    // ==================== 供应商分析 ====================

    /**
     * 供应商绩效排名优化
     * @param categoryId 品类ID（可选）
     * @param periodValue 周期值（如：2024-01, 2024-Q1）
     * @param limit 限制数量
     */
    Map<String, Object> getSupplierPerformanceRanking(Long categoryId, String periodValue, Integer limit);

    /**
     * 供应商风险分布分析
     */
    Map<String, Object> getSupplierRiskDistribution();

    /**
     * 供应商供应占比分析
     * @param categoryId 品类ID（可选）
     */
    Map<String, Object> getSupplierSupplyShare(Long categoryId);

    /**
     * 供应商合作趋势分析
     * @param supplierId 供应商ID
     * @param months 月份数
     */
    Map<String, Object> getSupplierCooperationTrend(Long supplierId, Integer months);

    // ==================== 质量分析 ====================

    /**
     * 质量合格率趋势
     * @param months 月份数
     */
    Map<String, Object> getQualityPassRateTrend(Integer months);

    /**
     * 质量不良统计
     * @param supplierId 供应商ID（可选）
     * @param months 月份数
     */
    Map<String, Object> getQualityDefectStats(Long supplierId, Integer months);

    /**
     * 供应商质量对比
     * @param supplierIds 供应商ID数组
     */
    Map<String, Object> compareSupplierQuality(Long[] supplierIds);

    // ==================== 综合看板 ====================

    /**
     * 综合数据概览
     */
    Map<String, Object> getComprehensiveOverview();

    /**
     * 关键指标趋势
     * @param months 月份数
     */
    Map<String, Object> getKeyIndicatorTrend(Integer months);

    // ==================== 高级数据分析 ====================

    /**
     * 采购金额预测（移动平均法）
     * @param months 预测月份数
     */
    Map<String, Object> getPurchaseForecast(Integer months);

    /**
     * 供应商异常检测（基于标准差）
     */
    Map<String, Object> getAnomalyDetection();

    /**
     * 质量趋势预测
     * @param months 预测月份数
     */
    Map<String, Object> getQualityTrend(Integer months);
}
