package com.hjxh.srm.dto.quality;



import java.math.BigDecimal;

/**
 * 抽样方案DTO
 *
 * @author hjxh
 * @date 2024
 */
public class SamplingPlanDTO {

    private Long id;

    private String planCode;

    private String planName;

    private Integer standardType;

    private Integer inspectionLevel;

    private BigDecimal aql;

    private Integer batchSizeMin;

    private Integer batchSizeMax;

    private Integer sampleSize;

    private Integer acceptNumber;

    private Integer rejectNumber;

    private String categoryIds;

    private Integer status;

    private String remark;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public BigDecimal getAql() {
        return aql;
    }

    public void setAql(BigDecimal aql) {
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
