package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

/**
 * 质检标准实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_standard")
public class QualityStandard extends BaseEntity {

    /**
     * 标准名称
     */
    private String standardName;

    /**
     * 品类ID
     */
    private Long categoryId;

    /**
     * 检验项目
     */
    private String inspectionItem;

    /**
     * 检验方法
     */
    private String inspectionMethod;

    /**
     * 标准值
     */
    private String standardValue;

    /**
     * 允差范围
     */
    private String tolerance;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    // Getter and Setter methods
    public String getStandardName() {
        return standardName;
    }

    public void setStandardName(String standardName) {
        this.standardName = standardName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getInspectionItem() {
        return inspectionItem;
    }

    public void setInspectionItem(String inspectionItem) {
        this.inspectionItem = inspectionItem;
    }

    public String getInspectionMethod() {
        return inspectionMethod;
    }

    public void setInspectionMethod(String inspectionMethod) {
        this.inspectionMethod = inspectionMethod;
    }

    public String getStandardValue() {
        return standardValue;
    }

    public void setStandardValue(String standardValue) {
        this.standardValue = standardValue;
    }

    public String getTolerance() {
        return tolerance;
    }

    public void setTolerance(String tolerance) {
        this.tolerance = tolerance;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
