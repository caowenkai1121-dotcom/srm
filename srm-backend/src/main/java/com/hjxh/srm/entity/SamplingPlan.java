package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 抽样标准实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_sampling_plan")
public class SamplingPlan extends BaseEntity {

    /**
     * 方案编码
     */
    private String planCode;

    /**
     * 方案名称
     */
    private String planName;

    /**
     * 抽样标准：1-MIL-STD-105E，2-GB/T2828，3-自定义
     */
    private Integer standardType;

    /**
     * 检验水平：1-一般水平I，2-一般水平II，3-一般水平III，4-特殊水平S-1，5-特殊水平S-2，6-特殊水平S-3，7-特殊水平S-4
     */
    private Integer inspectionLevel;

    /**
     * AQL值
     */
    private java.math.BigDecimal aql;

    /**
     * 批量范围下限
     */
    private Integer batchSizeMin;

    /**
     * 批量范围上限
     */
    private Integer batchSizeMax;

    /**
     * 样本量
     */
    private Integer sampleSize;

    /**
     * 允收数Ac
     */
    private Integer acceptNumber;

    /**
     * 拒收数Re
     */
    private Integer rejectNumber;

    /**
     * 适用品类ID（多个用逗号分隔）
     */
    private String categoryIds;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    // Getter and Setter methods
    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public Integer getStandardType() {
        return standardType;
    }

    public void setStandardType(Integer standardType) {
        this.standardType = standardType;
    }

    public Integer getInspectionLevel() {
        return inspectionLevel;
    }

    public void setInspectionLevel(Integer inspectionLevel) {
        this.inspectionLevel = inspectionLevel;
    }

    public java.math.BigDecimal getAql() {
        return aql;
    }

    public void setAql(java.math.BigDecimal aql) {
        this.aql = aql;
    }

    public Integer getBatchSizeMin() {
        return batchSizeMin;
    }

    public void setBatchSizeMin(Integer batchSizeMin) {
        this.batchSizeMin = batchSizeMin;
    }

    public Integer getBatchSizeMax() {
        return batchSizeMax;
    }

    public void setBatchSizeMax(Integer batchSizeMax) {
        this.batchSizeMax = batchSizeMax;
    }

    public Integer getSampleSize() {
        return sampleSize;
    }

    public void setSampleSize(Integer sampleSize) {
        this.sampleSize = sampleSize;
    }

    public Integer getAcceptNumber() {
        return acceptNumber;
    }

    public void setAcceptNumber(Integer acceptNumber) {
        this.acceptNumber = acceptNumber;
    }

    public Integer getRejectNumber() {
        return rejectNumber;
    }

    public void setRejectNumber(Integer rejectNumber) {
        this.rejectNumber = rejectNumber;
    }

    public String getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(String categoryIds) {
        this.categoryIds = categoryIds;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
