package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 碳排放记录实体
 *
 * @author hjxh
 * @date 2026
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_carbon_record")
public class CarbonRecord extends BaseEntity {

    /** 供应商ID */
    private Long supplierId;

    /** 记录周期 */
    private String recordPeriod;

    /** 直接排放(Scope1, 吨) */
    private BigDecimal directEmission;

    /** 间接排放(Scope2, 吨) */
    private BigDecimal indirectEmission;

    /** 供应链排放(Scope3, 吨) */
    private BigDecimal supplyChainEmission;

    /** 总排放量(吨) */
    private BigDecimal totalEmission;

    /** 排放强度(吨/万元营收) */
    private BigDecimal emissionIntensity;

    /** 基准年排放量 */
    private BigDecimal baselineEmission;

    /** 减碳目标量 */
    private BigDecimal reductionTarget;

    /** 已实现减碳量 */
    private BigDecimal reductionAchieved;

    /** 能源消耗(吨标准煤) */
    private BigDecimal energyConsumption;

    /** 可再生能源占比(%) */
    private BigDecimal renewableRatio;

    /** 水资源消耗(吨) */
    private BigDecimal waterConsumption;

    /** 碳认证状态 */
    private String certificationStatus;
}
