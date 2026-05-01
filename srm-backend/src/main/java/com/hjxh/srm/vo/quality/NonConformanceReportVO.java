package com.hjxh.srm.vo.quality;



import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 不合格品处理报告VO（8D报告）
 *
 * @author hjxh
 * @date 2024
 */
public class NonConformanceReportVO {

    private Long id;

    private String reportCode;

    private Long inspectionId;

    private String inspectionCode;

    private Long supplierId;

    private String supplierName;

    private String supplierCode;

    private String batchNo;

    private String materialName;

    private String materialCode;

    private String defectDescription;

    private BigDecimal defectQuantity;

    private BigDecimal defectRate;

    private Integer defectLevel;

    private String defectLevelName;

    private String d1Problem;

    private String d2Team;

    private String d3Containment;

    private String d4RootCause;

    private String d5PermanentAction;

    private String d6Implementation;

    private String d7Prevention;

    private String d8Congratulation;

    private Integer handlingMethod;

    private String handlingMethodName;

    private BigDecimal handlingQuantity;

    private Integer status;

    private String statusName;

    private String responsiblePerson;

    private LocalDate dueDate;

    private LocalDate completeDate;

    private String reviewer;

    private LocalDateTime reviewTime;

    private String remark;

    private LocalDateTime createTime;

    private List<CorrectiveActionVO> actionList;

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

    public String getInspectionCode() {
        return inspectionCode;
    }

    public void setInspectionCode(String inspectionCode) {
        this.inspectionCode = inspectionCode;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public void setSupplierCode(String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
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

    public String getDefectLevelName() {
        return defectLevelName;
    }

    public void setDefectLevelName(String defectLevelName) {
        this.defectLevelName = defectLevelName;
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

    public String getHandlingMethodName() {
        return handlingMethodName;
    }

    public void setHandlingMethodName(String handlingMethodName) {
        this.handlingMethodName = handlingMethodName;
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

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public List<CorrectiveActionVO> getActionList() {
        return actionList;
    }

    public void setActionList(List<CorrectiveActionVO> actionList) {
        this.actionList = actionList;
    }
}