package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 质检单实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_inspection")
public class QualityInspection extends BaseEntity {

    /**
     * 质检单编号
     */
    private String inspectionCode;

    /**
     * 发货单ID
     */
    private Long deliveryId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 质检类型：1-到货检验，2-过程检验
     */
    private Integer inspectionType;

    /**
     * 检验结果：1-合格，2-不合格，3-让步接收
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

    // Getter and Setter methods
    public String getInspectionCode() {
        return inspectionCode;
    }

    public void setInspectionCode(String inspectionCode) {
        this.inspectionCode = inspectionCode;
    }

    public Long getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Long deliveryId) {
        this.deliveryId = deliveryId;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Integer getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(Integer inspectionType) {
        this.inspectionType = inspectionType;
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
}
