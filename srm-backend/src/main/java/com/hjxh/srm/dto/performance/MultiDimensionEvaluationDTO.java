package com.hjxh.srm.dto.performance;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 多维度评估DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class MultiDimensionEvaluationDTO {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 周期类型：1-月度，2-季度，3-年度
     */
    private Integer periodType;

    /**
     * 周期值（如：2024-01, 2024-Q1, 2024）
     */
    private String periodValue;

    /**
     * 配置ID
     */
    private Long configId;

    /**
     * 质量得分
     */
    private BigDecimal qualityScore;

    /**
     * 成本得分
     */
    private BigDecimal costScore;

    /**
     * 交付得分
     */
    private BigDecimal deliveryScore;

    /**
     * 服务得分
     */
    private BigDecimal serviceScore;

    /**
     * 技术得分
     */
    private BigDecimal technologyScore;

    /**
     * 评估说明
     */
    private String remark;
}