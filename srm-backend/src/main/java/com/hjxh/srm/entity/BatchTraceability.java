package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 批次追溯实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_batch_traceability")
public class BatchTraceability extends BaseEntity {

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 采购订单ID
     */
    private Long orderId;

    /**
     * 来料检验ID
     */
    private Long inspectionId;

    /**
     * 入库单ID
     */
    private Long inboundId;

    /**
     * 入库数量
     */
    private java.math.BigDecimal inboundQuantity;

    /**
     * 入库时间
     */
    private LocalDateTime inboundTime;

    /**
     * 库存数量
     */
    private java.math.BigDecimal stockQuantity;

    /**
     * 出库数量
     */
    private java.math.BigDecimal outboundQuantity;

    /**
     * 生产批次号
     */
    private String productionBatchNo;

    /**
     * 生产日期
     */
    private java.time.LocalDate productionDate;

    /**
     * 有效期至
     */
    private java.time.LocalDate expiryDate;

    /**
     * 质检状态：1-待检，2-合格，3-不合格，4-让步接收
     */
    private Integer qualityStatus;

    /**
     * 存储位置
     */
    private String storageLocation;

    /**
     * 状态：0-在库，1-已出库，2-已报废
     */
    private Integer status;

    // Getter and Setter methods
    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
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

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Long getInboundId() {
        return inboundId;
    }

    public void setInboundId(Long inboundId) {
        this.inboundId = inboundId;
    }

    public java.math.BigDecimal getInboundQuantity() {
        return inboundQuantity;
    }

    public void setInboundQuantity(java.math.BigDecimal inboundQuantity) {
        this.inboundQuantity = inboundQuantity;
    }

    public LocalDateTime getInboundTime() {
        return inboundTime;
    }

    public void setInboundTime(LocalDateTime inboundTime) {
        this.inboundTime = inboundTime;
    }

    public java.math.BigDecimal getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(java.math.BigDecimal stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public java.math.BigDecimal getOutboundQuantity() {
        return outboundQuantity;
    }

    public void setOutboundQuantity(java.math.BigDecimal outboundQuantity) {
        this.outboundQuantity = outboundQuantity;
    }

    public String getProductionBatchNo() {
        return productionBatchNo;
    }

    public void setProductionBatchNo(String productionBatchNo) {
        this.productionBatchNo = productionBatchNo;
    }

    public java.time.LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(java.time.LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public java.time.LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(java.time.LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getQualityStatus() {
        return qualityStatus;
    }

    public void setQualityStatus(Integer qualityStatus) {
        this.qualityStatus = qualityStatus;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
