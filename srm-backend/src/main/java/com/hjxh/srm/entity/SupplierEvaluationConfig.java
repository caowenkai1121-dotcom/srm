package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 供应商评估配置实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier_evaluation_config")
public class SupplierEvaluationConfig extends BaseEntity {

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
     * 是否默认配置：0-否，1-是
     */
    private Integer isDefault;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 配置说明
     */
    private String description;
}
