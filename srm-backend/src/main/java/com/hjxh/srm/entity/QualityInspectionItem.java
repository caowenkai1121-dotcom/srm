package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 质检明细实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_inspection_item")
public class QualityInspectionItem extends BaseEntity {

    /**
     * 质检单ID
     */
    private Long inspectionId;

    /**
     * 质检标准ID
     */
    private Long standardId;

    /**
     * 检验项目
     */
    private String inspectionItem;

    /**
     * 标准值
     */
    private String standardValue;

    /**
     * 实际值
     */
    private String actualValue;

    /**
     * 检验结果：1-合格，2-不合格
     */
    private Integer inspectionResult;

    // Getter and Setter methods
    public Long getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Long getStandardId() {
        return standardId;
    }

    public void setStandardId(Long standardId) {
        this.standardId = standardId;
    }

    public String getInspectionItem() {
        return inspectionItem;
    }

    public void setInspectionItem(String inspectionItem) {
        this.inspectionItem = inspectionItem;
    }

    public String getStandardValue() {
        return standardValue;
    }

    public void setStandardValue(String standardValue) {
        this.standardValue = standardValue;
    }

    public String getActualValue() {
        return actualValue;
    }

    public void setActualValue(String actualValue) {
        this.actualValue = actualValue;
    }

    public Integer getInspectionResult() {
        return inspectionResult;
    }

    public void setInspectionResult(Integer inspectionResult) {
        this.inspectionResult = inspectionResult;
    }
}
