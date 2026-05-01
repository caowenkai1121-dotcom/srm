package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 供应商绩效评估实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier_performance")
public class SupplierPerformance extends BaseEntity {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称（非数据库字段，用于显示）
     */
    @TableField(exist = false)
    private String supplierName;

    /**
     * 供应商编码（非数据库字段，用于显示）
     */
    @TableField(exist = false)
    private String supplierCode;

    /**
     * 供应商等级（非数据库字段，用于显示）
     */
    @TableField(exist = false)
    private Integer supplierLevel;

    /**
     * 周期类型：1-月度，2-季度，3-年度
     */
    private Integer periodType;

    /**
     * 周期值（如：2024-01, 2024-Q1, 2024）
     */
    private String periodValue;

    /**
     * 评估年度（非数据库字段，用于查询）
     */
    @TableField(exist = false)
    private String year;

    /**
     * 总分
     */
    private BigDecimal totalScore;

    /**
     * 质量得分
     */
    private BigDecimal qualityScore;

    /**
     * 交付得分
     */
    private BigDecimal deliveryScore;

    /**
     * 价格得分
     */
    private BigDecimal priceScore;

    /**
     * 服务得分
     */
    private BigDecimal serviceScore;

    /**
     * 成本得分
     */
    private BigDecimal costScore;

    /**
     * 技术得分
     */
    private BigDecimal technologyScore;

    /**
     * 配置ID（关联评估配置）
     */
    private Long configId;

    /**
     * 排名
     */
    private Integer ranking;

    /**
     * 等级：A/B/C/D
     */
    private Integer level;

    /**
     * 评估时间（非数据库字段）
     */
    @TableField(exist = false)
    private String evaluateTime;

    /**
     * 评估人（非数据库字段）
     */
    @TableField(exist = false)
    private String evaluatorName;
}
