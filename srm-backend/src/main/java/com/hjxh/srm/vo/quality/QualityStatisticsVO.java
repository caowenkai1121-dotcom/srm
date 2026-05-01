package com.hjxh.srm.vo.quality;



import java.math.BigDecimal;

/**
 * 质量统计VO
 *
 * @author hjxh
 * @date 2024
 */
public class QualityStatisticsVO {

    private String period;

    private Integer totalBatchCount;

    private Integer inspectedBatchCount;

    private Integer qualifiedBatchCount;

    private Integer unqualifiedBatchCount;

    private Integer acceptedBatchCount;

    private BigDecimal batchQualifiedRate;

    private BigDecimal totalQuantity;

    private BigDecimal qualifiedQuantity;

    private BigDecimal unqualifiedQuantity;

    private BigDecimal quantityQualifiedRate;

    private Integer totalDefectCount;

    private BigDecimal defectRate;

    private Integer minorDefectCount;

    private Integer generalDefectCount;

    private Integer majorDefectCount;

    private Integer criticalDefectCount;

    private Integer reportCount;

    private Integer completedReportCount;

    private Integer pendingComplaintCount;

    private Integer totalComplaintCount;

    private Long supplierId;

    private String supplierName;

    // Getter and Setter methods
    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public Integer getTotalBatchCount() {
        return totalBatchCount;
    }

    public void setTotalBatchCount(Integer totalBatchCount) {
        this.totalBatchCount = totalBatchCount;
    }

    public Integer getInspectedBatchCount() {
        return inspectedBatchCount;
    }

    public void setInspectedBatchCount(Integer inspectedBatchCount) {
        this.inspectedBatchCount = inspectedBatchCount;
    }

    public Integer getQualifiedBatchCount() {
        return qualifiedBatchCount;
    }

    public void setQualifiedBatchCount(Integer qualifiedBatchCount) {
        this.qualifiedBatchCount = qualifiedBatchCount;
    }

    public Integer getUnqualifiedBatchCount() {
        return unqualifiedBatchCount;
    }

    public void setUnqualifiedBatchCount(Integer unqualifiedBatchCount) {
        this.unqualifiedBatchCount = unqualifiedBatchCount;
    }

    public Integer getAcceptedBatchCount() {
        return acceptedBatchCount;
    }

    public void setAcceptedBatchCount(Integer acceptedBatchCount) {
        this.acceptedBatchCount = acceptedBatchCount;
    }

    public BigDecimal getBatchQualifiedRate() {
        return batchQualifiedRate;
    }

    public void setBatchQualifiedRate(BigDecimal batchQualifiedRate) {
        this.batchQualifiedRate = batchQualifiedRate;
    }

    public BigDecimal getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(BigDecimal totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public BigDecimal getQualifiedQuantity() {
        return qualifiedQuantity;
    }

    public void setQualifiedQuantity(BigDecimal qualifiedQuantity) {
        this.qualifiedQuantity = qualifiedQuantity;
    }

    public BigDecimal getUnqualifiedQuantity() {
        return unqualifiedQuantity;
    }

    public void setUnqualifiedQuantity(BigDecimal unqualifiedQuantity) {
        this.unqualifiedQuantity = unqualifiedQuantity;
    }

    public BigDecimal getQuantityQualifiedRate() {
        return quantityQualifiedRate;
    }

    public void setQuantityQualifiedRate(BigDecimal quantityQualifiedRate) {
        this.quantityQualifiedRate = quantityQualifiedRate;
    }

    public Integer getTotalDefectCount() {
        return totalDefectCount;
    }

    public void setTotalDefectCount(Integer totalDefectCount) {
        this.totalDefectCount = totalDefectCount;
    }

    public BigDecimal getDefectRate() {
        return defectRate;
    }

    public void setDefectRate(BigDecimal defectRate) {
        this.defectRate = defectRate;
    }

    public Integer getMinorDefectCount() {
        return minorDefectCount;
    }

    public void setMinorDefectCount(Integer minorDefectCount) {
        this.minorDefectCount = minorDefectCount;
    }

    public Integer getGeneralDefectCount() {
        return generalDefectCount;
    }

    public void setGeneralDefectCount(Integer generalDefectCount) {
        this.generalDefectCount = generalDefectCount;
    }

    public Integer getMajorDefectCount() {
        return majorDefectCount;
    }

    public void setMajorDefectCount(Integer majorDefectCount) {
        this.majorDefectCount = majorDefectCount;
    }

    public Integer getCriticalDefectCount() {
        return criticalDefectCount;
    }

    public void setCriticalDefectCount(Integer criticalDefectCount) {
        this.criticalDefectCount = criticalDefectCount;
    }

    public Integer getReportCount() {
        return reportCount;
    }

    public void setReportCount(Integer reportCount) {
        this.reportCount = reportCount;
    }

    public Integer getCompletedReportCount() {
        return completedReportCount;
    }

    public void setCompletedReportCount(Integer completedReportCount) {
        this.completedReportCount = completedReportCount;
    }

    public Integer getPendingComplaintCount() {
        return pendingComplaintCount;
    }

    public void setPendingComplaintCount(Integer pendingComplaintCount) {
        this.pendingComplaintCount = pendingComplaintCount;
    }

    public Integer getTotalComplaintCount() {
        return totalComplaintCount;
    }

    public void setTotalComplaintCount(Integer totalComplaintCount) {
        this.totalComplaintCount = totalComplaintCount;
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
}