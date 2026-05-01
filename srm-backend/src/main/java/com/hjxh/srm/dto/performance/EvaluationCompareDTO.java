package com.hjxh.srm.dto.performance;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 评估对比数据DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class EvaluationCompareDTO {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 当前周期总分
     */
    private BigDecimal currentTotalScore;

    /**
     * 当前周期等级
     */
    private Integer currentLevel;

    /**
     * 上期总分
     */
    private BigDecimal previousTotalScore;

    /**
     * 上期等级
     */
    private Integer previousLevel;

    /**
     * 分数变化（当前-上期）
     */
    private BigDecimal scoreChange;

    /**
     * 等级变化：1-提升，0-不变，-1-下降
     */
    private Integer levelChange;

    /**
     * 当前周期质量得分
     */
    private BigDecimal currentQualityScore;

    /**
     * 当前周期成本得分
     */
    private BigDecimal currentCostScore;

    /**
     * 当前周期交付得分
     */
    private BigDecimal currentDeliveryScore;

    /**
     * 当前周期服务得分
     */
    private BigDecimal currentServiceScore;

    /**
     * 当前周期技术得分
     */
    private BigDecimal currentTechnologyScore;

    /**
     * 上期质量得分
     */
    private BigDecimal previousQualityScore;

    /**
     * 上期成本得分
     */
    private BigDecimal previousCostScore;

    /**
     * 上期交付得分
     */
    private BigDecimal previousDeliveryScore;

    /**
     * 上期服务得分
     */
    private BigDecimal previousServiceScore;

    /**
     * 上期技术得分
     */
    private BigDecimal previousTechnologyScore;

    /**
     * 当前周期值
     */
    private String currentPeriodValue;

    /**
     * 上期周期值
     */
    private String previousPeriodValue;
}