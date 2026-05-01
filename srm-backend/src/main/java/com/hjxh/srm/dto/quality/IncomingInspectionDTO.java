package com.hjxh.srm.dto.quality;



import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 来料检验DTO
 *
 * @author hjxh
 * @date 2024
 */
public class IncomingInspectionDTO {

    private Long id;

    private String inspectionCode;

    private Long orderId;

    private Long orderItemId;

    private Long supplierId;

    private Long materialId;

    private String batchNo;

    private BigDecimal quantity;

    private BigDecimal sampleQuantity;

    private Integer inspectionType;

    private Long samplingPlanId;

    private Integer inspectionResult;

    private String inspector;

    private LocalDateTime inspectionTime;

    private BigDecimal defectQuantity;

    private BigDecimal defectRate;

    private String remark;

    private List<IncomingInspectionItemDTO> itemList;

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

    public List<IncomingInspectionItemDTO> getItemList() {
        return itemList;
    }

    public void setItemList(List<IncomingInspectionItemDTO> itemList) {
        this.itemList = itemList;
    }
}
