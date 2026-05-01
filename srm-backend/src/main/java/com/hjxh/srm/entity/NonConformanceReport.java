package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 不合格品处理报告（8D报告）实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_non_conformance_report")
public class NonConformanceReport extends BaseEntity {

    /**
     * 报告编号
     */
    private String reportCode;

    /**
     * 来料检验ID
     */
    private Long inspectionId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 不良描述
     */
    private String defectDescription;

    /**
     * 不良数量
     */
    private java.math.BigDecimal defectQuantity;

    /**
     * 不良率
     */
    private java.math.BigDecimal defectRate;

    /**
     * 不合格等级：1-轻微，2-一般，3-严重，4-致命
     */
    private Integer defectLevel;

    /**
     * D1-问题描述
     */
    private String d1Problem;

    /**
     * D2-问题描述团队成员
     */
    private String d2Team;

    /**
     * D3-临时措施
     */
    private String d3Containment;

    /**
     * D4-根本原因
     */
    private String d4RootCause;

    /**
     * D5-永久对策
     */
    private String d5PermanentAction;

    /**
     * D6-措施实施
     */
    private String d6Implementation;

    /**
     * D7-预防措施
     */
    private String d7Prevention;

    /**
     * D8-表彰总结
     */
    private String d8Congratulation;

    /**
     * 处理方式：1-退货，2-换货，3-返工，4-特采，5-报废
     */
    private Integer handlingMethod;

    /**
     * 处理数量
     */
    private java.math.BigDecimal handlingQuantity;

    /**
     * 状态：0-待分配，1-分析中，2-待审核，3-实施中，4-验证中，5-已完成，6-已关闭
     */
    private Integer status;

    /**
     * 负责人
     */
    private String responsiblePerson;

    /**
     * 要求完成日期
     */
    private java.time.LocalDate dueDate;

    /**
     * 实际完成日期
     */
    private java.time.LocalDate completeDate;

    /**
     * 审核人
     */
    private String reviewer;

    /**
     * 审核时间
     */
    private LocalDateTime reviewTime;

    // Getter and Setter methods
    public String getReportCode() {
        return reportCode;
    }

    public void setReportCode(String reportCode) {
        this.reportCode = reportCode;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public String getDefectDescription() {
        return defectDescription;
    }

    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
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

    public Integer getDefectLevel() {
        return defectLevel;
    }

    public void setDefectLevel(Integer defectLevel) {
        this.defectLevel = defectLevel;
    }

    public String getD1Problem() {
        return d1Problem;
    }

    public void setD1Problem(String d1Problem) {
        this.d1Problem = d1Problem;
    }

    public String getD2Team() {
        return d2Team;
    }

    public void setD2Team(String d2Team) {
        this.d2Team = d2Team;
    }

    public String getD3Containment() {
        return d3Containment;
    }

    public void setD3Containment(String d3Containment) {
        this.d3Containment = d3Containment;
    }

    public String getD4RootCause() {
        return d4RootCause;
    }

    public void setD4RootCause(String d4RootCause) {
        this.d4RootCause = d4RootCause;
    }

    public String getD5PermanentAction() {
        return d5PermanentAction;
    }

    public void setD5PermanentAction(String d5PermanentAction) {
        this.d5PermanentAction = d5PermanentAction;
    }

    public String getD6Implementation() {
        return d6Implementation;
    }

    public void setD6Implementation(String d6Implementation) {
        this.d6Implementation = d6Implementation;
    }

    public String getD7Prevention() {
        return d7Prevention;
    }

    public void setD7Prevention(String d7Prevention) {
        this.d7Prevention = d7Prevention;
    }

    public String getD8Congratulation() {
        return d8Congratulation;
    }

    public void setD8Congratulation(String d8Congratulation) {
        this.d8Congratulation = d8Congratulation;
    }

    public Integer getHandlingMethod() {
        return handlingMethod;
    }

    public void setHandlingMethod(Integer handlingMethod) {
        this.handlingMethod = handlingMethod;
    }

    public java.math.BigDecimal getHandlingQuantity() {
        return handlingQuantity;
    }

    public void setHandlingQuantity(java.math.BigDecimal handlingQuantity) {
        this.handlingQuantity = handlingQuantity;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getResponsiblePerson() {
        return responsiblePerson;
    }

    public void setResponsiblePerson(String responsiblePerson) {
        this.responsiblePerson = responsiblePerson;
    }

    public java.time.LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(java.time.LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public java.time.LocalDate getCompleteDate() {
        return completeDate;
    }

    public void setCompleteDate(java.time.LocalDate completeDate) {
        this.completeDate = completeDate;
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
}
