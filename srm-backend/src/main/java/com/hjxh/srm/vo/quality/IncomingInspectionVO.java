package com.hjxh.srm.vo.quality;



import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 来料检验VO
 *
 * @author hjxh
 * @date 2024
 */
public class IncomingInspectionVO {

    private Long id;

    private String inspectionCode;

    private Long orderId;

    private String orderCode;

    private Long supplierId;

    private String supplierName;

    private String supplierCode;

    private Long materialId;

    private String materialName;

    private String materialCode;

    private String batchNo;

    private BigDecimal quantity;

    private BigDecimal sampleQuantity;

    private Integer inspectionType;

    private String inspectionTypeName;

    private Long samplingPlanId;

    private String samplingPlanName;

    private Integer inspectionResult;

    private String inspectionResultName;

    private String inspector;

    private LocalDateTime inspectionTime;

    private String reviewer;

    private LocalDateTime reviewTime;

    private Integer status;

    private String statusName;

    private BigDecimal defectQuantity;

    private BigDecimal defectRate;

    private String remark;

    private LocalDateTime createTime;

    private List<IncomingInspectionItemVO> itemList;

    // Getter and Setter methods

    /**
     * 内部类：检验明细VO（简化版）
     */
    public static class IncomingInspectionItemVO {
        private Long id;
        private Long itemConfigId;
        private String itemName;
        private String standardValue;
        private String upperLimit;
        private String lowerLimit;
        private String actualValue1;
        private String actualValue2;
        private String actualValue3;
        private String actualValue4;
        private String actualValue5;
        private Integer defectCount;
        private Integer result;
        private String resultName;
        private Integer defectLevel;
        private String defectLevelName;
        private String defectDescription;
        private Integer isKey;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getItemConfigId() { return itemConfigId; }
        public void setItemConfigId(Long itemConfigId) { this.itemConfigId = itemConfigId; }
        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }
        public String getStandardValue() { return standardValue; }
        public void setStandardValue(String standardValue) { this.standardValue = standardValue; }
        public String getUpperLimit() { return upperLimit; }
        public void setUpperLimit(String upperLimit) { this.upperLimit = upperLimit; }
        public String getLowerLimit() { return lowerLimit; }
        public void setLowerLimit(String lowerLimit) { this.lowerLimit = lowerLimit; }
        public String getActualValue1() { return actualValue1; }
        public void setActualValue1(String actualValue1) { this.actualValue1 = actualValue1; }
        public String getActualValue2() { return actualValue2; }
        public void setActualValue2(String actualValue2) { this.actualValue2 = actualValue2; }
        public String getActualValue3() { return actualValue3; }
        public void setActualValue3(String actualValue3) { this.actualValue3 = actualValue3; }
        public String getActualValue4() { return actualValue4; }
        public void setActualValue4(String actualValue4) { this.actualValue4 = actualValue4; }
        public String getActualValue5() { return actualValue5; }
        public void setActualValue5(String actualValue5) { this.actualValue5 = actualValue5; }
        public Integer getDefectCount() { return defectCount; }
        public void setDefectCount(Integer defectCount) { this.defectCount = defectCount; }
        public Integer getResult() { return result; }
        public void setResult(Integer result) { this.result = result; }
        public String getResultName() { return resultName; }
        public void setResultName(String resultName) { this.resultName = resultName; }
        public Integer getDefectLevel() { return defectLevel; }
        public void setDefectLevel(Integer defectLevel) { this.defectLevel = defectLevel; }
        public String getDefectLevelName() { return defectLevelName; }
        public void setDefectLevelName(String defectLevelName) { this.defectLevelName = defectLevelName; }
        public String getDefectDescription() { return defectDescription; }
        public void setDefectDescription(String defectDescription) { this.defectDescription = defectDescription; }
        public Integer getIsKey() { return isKey; }
        public void setIsKey(Integer isKey) { this.isKey = isKey; }
    }

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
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

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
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

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSampleQuantity() {
        return sampleQuantity;
    }

    public void setSampleQuantity(BigDecimal sampleQuantity) {
        this.sampleQuantity = sampleQuantity;
    }

    public Integer getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(Integer inspectionType) {
        this.inspectionType = inspectionType;
    }

    public String getInspectionTypeName() {
        return inspectionTypeName;
    }

    public void setInspectionTypeName(String inspectionTypeName) {
        this.inspectionTypeName = inspectionTypeName;
    }

    public Long getSamplingPlanId() {
        return samplingPlanId;
    }

    public void setSamplingPlanId(Long samplingPlanId) {
        this.samplingPlanId = samplingPlanId;
    }

    public String getSamplingPlanName() {
        return samplingPlanName;
    }

    public void setSamplingPlanName(String samplingPlanName) {
        this.samplingPlanName = samplingPlanName;
    }

    public Integer getInspectionResult() {
        return inspectionResult;
    }

    public void setInspectionResult(Integer inspectionResult) {
        this.inspectionResult = inspectionResult;
    }

    public String getInspectionResultName() {
        return inspectionResultName;
    }

    public void setInspectionResultName(String inspectionResultName) {
        this.inspectionResultName = inspectionResultName;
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

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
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

    public List<IncomingInspectionItemVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<IncomingInspectionItemVO> itemList) {
        this.itemList = itemList;
    }
}