package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 来料检验实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_incoming_inspection")
public class IncomingInspection extends BaseEntity {

    /**
     * 检验单编号
     */
    private String inspectionCode;

    /**
     * 采购订单ID
     */
    private Long orderId;

    /**
     * 采购订单明细ID
     */
    private Long orderItemId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 来料数量
     */
    private java.math.BigDecimal quantity;

    /**
     * 抽样数量
     */
    private java.math.BigDecimal sampleQuantity;

    /**
     * 检验类型：1-正常检验，2-加严检验，3-放宽检验
     */
    private Integer inspectionType;

    /**
     * 抽样方案ID
     */
    private Long samplingPlanId;

    /**
     * 检验结果：1-合格，2-不合格，3-让步接收，4-待检
     */
    private Integer inspectionResult;

    /**
     * 检验员
     */
    private String inspector;

    /**
     * 检验时间
     */
    private LocalDateTime inspectionTime;

    /**
     * 审核人
     */
    private String reviewer;

    /**
     * 审核时间
     */
    private LocalDateTime reviewTime;

    /**
     * 状态：0-待检，1-检验中，2-待审核，3-已完成
     */
    private Integer status;

    /**
     * 不良数量
     */
    private java.math.BigDecimal defectQuantity;

    /**
     * 不良率
     */
    private java.math.BigDecimal defectRate;

    // Getter and Setter methods
    public String getInspectionCode() {
        return inspectionCode;
    }

    public void setInspectionCode(String inspectionCode) {
        this.inspectionCode = inspectionCode;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public java.math.BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(java.math.BigDecimal quantity) {
        this.quantity = quantity;
    }

    public java.math.BigDecimal getSampleQuantity() {
        return sampleQuantity;
    }

    public void setSampleQuantity(java.math.BigDecimal sampleQuantity) {
        this.sampleQuantity = sampleQuantity;
    }

    public Integer getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(Integer inspectionType) {
        this.inspectionType = inspectionType;
    }

    public Long getSamplingPlanId() {
        return samplingPlanId;
    }

    public void setSamplingPlanId(Long samplingPlanId) {
        this.samplingPlanId = samplingPlanId;
    }

    public Integer getInspectionResult() {
        return inspectionResult;
    }

    public void setInspectionResult(Integer inspectionResult) {
        this.inspectionResult = inspectionResult;
    }

    public String getInspector() {
        return inspector;
    }

    public void setInspector(String inspector) {
        this.inspector = inspector;
    }

    public LocalDateTime getInspectionTime() {
        return inspectionTime;
    }

    public void setInspectionTime(LocalDateTime inspectionTime) {
        this.inspectionTime = inspectionTime;
    }

    public String getReviewer() {
        return reviewer;
    }

    public void setReviewer(String reviewer) {
        this.reviewer = reviewer;
    }

    public LocalDateTime getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(LocalDateTime reviewTime) {
        this.reviewTime = reviewTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public java.math.BigDecimal getDefectQuantity() {
        return defectQuantity;
    }

    public void setDefectQuantity(java.math.BigDecimal defectQuantity) {
        this.defectQuantity = defectQuantity;
    }

    public java.math.BigDecimal getDefectRate() {
        return defectRate;
    }

    public void setDefectRate(java.math.BigDecimal defectRate) {
        this.defectRate = defectRate;
    }
}
