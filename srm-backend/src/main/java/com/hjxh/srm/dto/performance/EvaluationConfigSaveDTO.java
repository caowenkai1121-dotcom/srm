package com.hjxh.srm.dto.performance;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 评估配置保存DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class EvaluationConfigSaveDTO {

    /**
     * 配置ID（更新时传入）
     */
    private Long id;

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 配置编码
     */
    private String configCode;

    /**
     * 周期类型：1-月度，2-季度，3-年度
     */
    private Integer periodType;

    /**
     * 质量维度权重
     */
    private BigDecimal qualityWeight;

    /**
     * 成本维度权重
     */
    private BigDecimal costWeight;

    /**
     * 交付维度权重
     */
    private BigDecimal deliveryWeight;

    /**
     * 服务维度权重
     */
    private BigDecimal serviceWeight;

    /**
     * 技术维度权重
     */
    private BigDecimal technologyWeight;

    /**
     * A级最低分数
     */
    private BigDecimal levelAScore;

    /**
     * B级最低分数
     */
    private BigDecimal levelBScore;

    /**
     * C级最低分数
     */
    private BigDecimal levelCScore;

    /**
     * 是否默认配置
     */
    private Integer isDefault;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 配置说明
     */
    private String description;

    /**
     * 维度配置列表
     */
    private List<DimensionSaveDTO> dimensions;
}