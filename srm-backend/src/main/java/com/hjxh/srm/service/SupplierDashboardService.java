package com.hjxh.srm.service;

import java.util.Map;

/**
 * 供应商全景视图服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface SupplierDashboardService {

    /**
     * 获取供应商全景视图数据
     */
    Map<String, Object> getPanorama(Long supplierId);

    /**
     * 获取供应商概览统计
     */
    Map<String, Object> getOverview();

    /**
     * 获取供应商风险分布
     */
    Map<String, Object> getRiskDistribution();

    /**
     * 获取供应商等级分布
     */
    Map<String, Object> getLevelDistribution();

    /**
     * 获取供应商分类分布
     */
    Map<String, Object> getCategoryDistribution();

    /**
     * 获取供应商绩效趋势
     */
    Map<String, Object> getPerformanceTrend(Long supplierId, Integer months);

    /**
     * 获取供应商采购统计
     */
    Map<String, Object> getPurchaseStats(Long supplierId);

    /**
     * 获取供应商合作历史
     */
    Map<String, Object> getCooperationHistory(Long supplierId, Integer limit);

    /**
     * 获取供应商画像
     */
    Map<String, Object> getProfile(Long supplierId);

    /**
     * 获取供应商预警汇总
     */
    Map<String, Object> getAlertSummary(Long supplierId);

    /**
     * 获取供应商生命周期时间线
     */
    Map<String, Object> getLifecycleTimeline(Long supplierId);

    /**
     * 供应商对比
     */
    Map<String, Object> compareSuppliers(Long[] supplierIds);

    /**
     * 获取供应商推荐列表
     */
    Map<String, Object> getRecommendList(Long categoryId, String keyword, Integer limit);

    /**
     * 获取供应商评分明细
     */
    Map<String, Object> getScoreDetail(Long supplierId, String periodValue);
}
