package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 纠正预防措施跟踪实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_corrective_action")
public class CorrectiveAction extends BaseEntity {

    /**
     * 措施编号
     */
    private String actionCode;

    /**
     * 8D报告ID
     */
    private Long reportId;

    /**
     * 措施类型：1-纠正措施，2-预防措施
     */
    private Integer actionType;

    /**
     * 措施描述
     */
    private String actionDescription;

    /**
     * 根本原因类型：1-人，2-机，3-料，4-法，5-环，6-测
     */
    private Integer causeType;

    /**
     * 根本原因描述
     */
    private String causeDescription;

    /**
     * 预期效果
     */
    private String expectedEffect;

    /**
     * 负责人
     */
    private String responsiblePerson;

    /**
     * 计划开始日期
     */
    private java.time.LocalDate plannedStartDate;

    /**
     * 计划完成日期
     */
    private java.time.LocalDate plannedEndDate;

    /**
     * 实际开始日期
     */
    private java.time.LocalDate actualStartDate;

    /**
     * 实际完成日期
     */
    private java.time.LocalDate actualEndDate;

    /**
     * 状态：0-待实施，1-进行中，2-待验证，3-已完成，4-已关闭，5-已逾期
     */
    private Integer status;

    /**
     * 验证结果：1-有效，2-部分有效，3-无效
     */
    private Integer verificationResult;

    /**
     * 验证人
     */
    private String verifier;

    /**
     * 验证时间
     */
    private LocalDateTime verificationTime;

    /**
     * 验证说明
     */
    private String verificationNote;

    /**
     * 关联附件
     */
    private String attachments;

    // Getter and Setter methods
    public String getActionCode() {
        return actionCode;
    }

    public void setActionCode(String actionCode) {
        this.actionCode = actionCode;
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public Integer getActionType() {
        return actionType;
    }

    public void setActionType(Integer actionType) {
        this.actionType = actionType;
    }

    public String getActionDescription() {
        return actionDescription;
    }

    public void setActionDescription(String actionDescription) {
        this.actionDescription = actionDescription;
    }

    public Integer getCauseType() {
        return causeType;
    }

    public void setCauseType(Integer causeType) {
        this.causeType = causeType;
    }

    public String getCauseDescription() {
        return causeDescription;
    }

    public void setCauseDescription(String causeDescription) {
        this.causeDescription = causeDescription;
    }

    public String getExpectedEffect() {
        return expectedEffect;
    }

    public void setExpectedEffect(String expectedEffect) {
        this.expectedEffect = expectedEffect;
    }

    public String getResponsiblePerson() {
        return responsiblePerson;
    }

    public void setResponsiblePerson(String responsiblePerson) {
        this.responsiblePerson = responsiblePerson;
    }

    public java.time.LocalDate getPlannedStartDate() {
        return plannedStartDate;
    }

    public void setPlannedStartDate(java.time.LocalDate plannedStartDate) {
        this.plannedStartDate = plannedStartDate;
    }

    public java.time.LocalDate getPlannedEndDate() {
        return plannedEndDate;
    }

    public void setPlannedEndDate(java.time.LocalDate plannedEndDate) {
        this.plannedEndDate = plannedEndDate;
    }

    public java.time.LocalDate getActualStartDate() {
        return actualStartDate;
    }

    public void setActualStartDate(java.time.LocalDate actualStartDate) {
        this.actualStartDate = actualStartDate;
    }

    public java.time.LocalDate getActualEndDate() {
        return actualEndDate;
    }

    public void setActualEndDate(java.time.LocalDate actualEndDate) {
        this.actualEndDate = actualEndDate;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getVerificationResult() {
        return verificationResult;
    }

    public void setVerificationResult(Integer verificationResult) {
        this.verificationResult = verificationResult;
    }

    public String getVerifier() {
        return verifier;
    }

    public void setVerifier(String verifier) {
        this.verifier = verifier;
    }

    public LocalDateTime getVerificationTime() {
        return verificationTime;
    }

    public void setVerificationTime(LocalDateTime verificationTime) {
        this.verificationTime = verificationTime;
    }

    public String getVerificationNote() {
        return verificationNote;
    }

    public void setVerificationNote(String verificationNote) {
        this.verificationNote = verificationNote;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }
}
