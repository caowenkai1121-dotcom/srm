package com.hjxh.srm.dto.quality;



import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 不合格品处理报告DTO（8D报告）
 *
 * @author hjxh
 * @date 2024
 */
public class NonConformanceReportDTO {

    private Long id;

    private String reportCode;

    private Long inspectionId;

    private Long supplierId;

    private String batchNo;

    private String defectDescription;

    private BigDecimal defectQuantity;

    private BigDecimal defectRate;

    private Integer defectLevel;

    private String d1Problem;

    private String d2Team;

    private String d3Containment;

    private String d4RootCause;

    private String d5PermanentAction;

    private String d6Implementation;

    private String d7Prevention;

    private String d8Congratulation;

    private Integer handlingMethod;

    private BigDecimal handlingQuantity;

    private Integer status;

    private String responsiblePerson;

    private LocalDate dueDate;

    private LocalDate completeDate;

    private String remark;

    private List<CorrectiveActionDTO> actionList;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public BigDecimal getDefectQuantity() {
        return defectQuantity;
    }

    public void setDefectQuantity(BigDecimal defectQuantity) {
        this.defectQuantity = defectQuantity;
    }

    public BigDecimal getDefectRate() {
        return defectRate;
    }

    public void setDefectRate(BigDecimal defectRate) {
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

    public BigDecimal getHandlingQuantity() {
        return handlingQuantity;
    }

    public void setHandlingQuantity(BigDecimal handlingQuantity) {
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

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getCompleteDate() {
        return completeDate;
    }

    public void setCompleteDate(LocalDate completeDate) {
        this.completeDate = completeDate;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<CorrectiveActionDTO> getActionList() {
        return actionList;
    }

    public void setActionList(List<CorrectiveActionDTO> actionList) {
        this.actionList = actionList;
    }
}
