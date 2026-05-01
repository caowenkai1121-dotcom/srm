package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 客诉单实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_complaint")
public class QualityComplaint extends BaseEntity {

    /**
     * 客诉单编号
     */
    private String complaintCode;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 投诉类型：1-质量问题，2-包装问题，3-数量问题，4-其他
     */
    private Integer complaintType;

    /**
     * 投诉内容
     */
    private String complaintContent;

    /**
     * 原因分析
     */
    private String causeAnalysis;

    /**
     * 整改措施
     */
    private String correctiveAction;

    /**
     * 状态：1-待处理，2-处理中，3-已整改，4-已关闭
     */
    private Integer complaintStatus;

    /**
     * 处理人
     */
    private String handler;

    /**
     * 处理时间
     */
    private java.time.LocalDateTime handleTime;

    // Getter and Setter methods
    public String getComplaintCode() {
        return complaintCode;
    }

    public void setComplaintCode(String complaintCode) {
        this.complaintCode = complaintCode;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public Integer getComplaintType() {
        return complaintType;
    }

    public void setComplaintType(Integer complaintType) {
        this.complaintType = complaintType;
    }

    public String getComplaintContent() {
        return complaintContent;
    }

    public void setComplaintContent(String complaintContent) {
        this.complaintContent = complaintContent;
    }

    public String getCauseAnalysis() {
        return causeAnalysis;
    }

    public void setCauseAnalysis(String causeAnalysis) {
        this.causeAnalysis = causeAnalysis;
    }

    public String getCorrectiveAction() {
        return correctiveAction;
    }

    public void setCorrectiveAction(String correctiveAction) {
        this.correctiveAction = correctiveAction;
    }

    public Integer getComplaintStatus() {
        return complaintStatus;
    }

    public void setComplaintStatus(Integer complaintStatus) {
        this.complaintStatus = complaintStatus;
    }

    public String getHandler() {
        return handler;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public java.time.LocalDateTime getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(java.time.LocalDateTime handleTime) {
        this.handleTime = handleTime;
    }
}
