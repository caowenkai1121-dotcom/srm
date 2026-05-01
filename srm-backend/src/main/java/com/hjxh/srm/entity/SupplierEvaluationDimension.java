package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 供应商评估维度实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier_evaluation_dimension")
public class SupplierEvaluationDimension extends BaseEntity {

    /**
     * 配置ID（关联评估配置）
     */
    private Long configId;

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
     * 权重（百分比，如20表示20%）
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
     * 状态：0-禁用，1-启用
     */
    private Integer status;
}
