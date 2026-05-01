package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 供应商ESG评分实体
 *
 * @author hjxh
 * @date 2026
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_supplier_esg")
public class SupplierEsg extends BaseEntity {

    /** 供应商ID */
    private Long supplierId;

    /** 环境评分(E) */
    private BigDecimal environmentalScore;

    /** 社会责任评分(S) */
    private BigDecimal socialScore;

    /** 治理评分(G) */
    private BigDecimal governanceScore;

    /** ESG总分 */
    private BigDecimal totalScore;

    /** 碳排放量(吨) */
    private BigDecimal carbonEmission;

    /** 碳减排比例(%) */
    private BigDecimal carbonReductionRate;

    /** 能源效率评级 */
    private BigDecimal energyEfficiency;

    /** 废弃物回收率(%) */
    private BigDecimal wasteRecyclingRate;

    /** 劳工权益评分 */
    private BigDecimal laborRightsScore;

    /** 社区参与度评分 */
    private BigDecimal communityEngagement;

    /** 董事会独立性评分 */
    private BigDecimal boardIndependence;

    /** 透明度评分 */
    private BigDecimal transparencyScore;

    /** 认证资质(JSON数组) */
    private String certifications;

    /** ESG风险等级：1-低风险, 2-中等风险, 3-高风险, 4-严重风险 */
    private Integer riskLevel;

    /** 报告年度 */
    private Integer reportYear;

    /** 报告周期 */
    private String reportPeriod;

    /** 评估人 */
    private String auditor;

    /** 评估日期 */
    private LocalDate auditDate;
}
