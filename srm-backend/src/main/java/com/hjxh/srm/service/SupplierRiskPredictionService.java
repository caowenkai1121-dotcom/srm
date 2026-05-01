package com.hjxh.srm.service;

import java.util.Map;

/**
 * 供应商风险预测引擎服务
 *
 * @author hjxh
 * @date 2026
 */
public interface SupplierRiskPredictionService {

    /**
     * 供应商风险预测
     * 基于历史绩效、交付准时率、质量合格率、财务稳定性因子进行加权评分
     *
     * @param supplierId 供应商ID
     * @return 风险预测结果
     */
    Map<String, Object> predictRisk(Long supplierId);

    /**
     * 批量供应商风险分析
     * @return 所有供应商的风险评估结果
     */
    Map<String, Object> batchRiskAnalysis();

    /**
     * 风险趋势预测图表数据
     * @param supplierId 供应商ID
     * @param months 预测月份数
     * @return 趋势数据
     */
    Map<String, Object> riskTrendPrediction(Long supplierId, Integer months);
}
