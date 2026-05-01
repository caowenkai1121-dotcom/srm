package com.hjxh.srm.dto.performance;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 绩效评估保存DTO
 */
@Data
public class PerformanceSaveDTO {
    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 评估年度
     */
    private String year;

    /**
     * 质量得分
     */
    private BigDecimal qualityScore;

    /**
     * 交付得分
     */
    private BigDecimal deliveryScore;

    /**
     * 服务得分
     */
    private BigDecimal serviceScore;

    /**
     * 价格得分
     */
    private BigDecimal priceScore;

    /**
     * 评估说明
     */
    private String remark;
}
