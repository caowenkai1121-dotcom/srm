package com.hjxh.srm.dto.performance;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 维度配置保存DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class DimensionSaveDTO {

    /**
     * 维度ID（更新时传入）
     */
    private Long id;

    /**
     * 维度编码
     */
    private String dimensionCode;

    /**
     * 维度名称
     */
    private String dimensionName;

    /**
     * 维度类型：1-质量，2-成本，3-交付，4-服务，5-技术
     */
    private Integer dimensionType;

    /**
     * 权重
     */
    private BigDecimal weight;

    /**
     * 评分规则说明
     */
    private String scoringRule;

    /**
     * 最高分
     */
    private BigDecimal maxScore;

    /**
     * 最低分
     */
    private BigDecimal minScore;

    /**
     * 排序号
     */
    private Integer sort;

    /**
     * 状态
     */
    private Integer status;
}