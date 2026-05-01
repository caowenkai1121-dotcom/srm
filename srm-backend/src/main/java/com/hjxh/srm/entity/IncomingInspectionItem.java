package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 来料检验明细实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_incoming_inspection_item")
public class IncomingInspectionItem extends BaseEntity {

    /**
     * 来料检验ID
     */
    private Long inspectionId;

    /**
     * 检验项目配置ID
     */
    private Long itemConfigId;

    /**
     * 检验项目名称
     */
    private String itemName;

    /**
     * 标准值
     */
    private String standardValue;

    /**
     * 上限值
     */
    private String upperLimit;

    /**
     * 下限值
     */
    private String lowerLimit;

    /**
     * 实测值1
     */
    private String actualValue1;

    /**
     * 实测值2
     */
    private String actualValue2;

    /**
     * 实测值3
     */
    private String actualValue3;

    /**
     * 实测值4
     */
    private String actualValue4;

    /**
     * 实测值5
     */
    private String actualValue5;

    /**
     * 不良数量
     */
    private Integer defectCount;

    /**
     * 检验结果：1-合格，2-不合格
     */
    private Integer result;

    /**
     * 不合格等级：1-轻微，2-一般，3-严重，4-致命
     */
    private Integer defectLevel;

    /**
     * 异常描述
     */
    private String defectDescription;

    // Getter and Setter methods
    public Long getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Long getItemConfigId() {
        return itemConfigId;
    }

    public void setItemConfigId(Long itemConfigId) {
        this.itemConfigId = itemConfigId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getStandardValue() {
        return standardValue;
    }

    public void setStandardValue(String standardValue) {
        this.standardValue = standardValue;
    }

    public String getUpperLimit() {
        return upperLimit;
    }

    public void setUpperLimit(String upperLimit) {
        this.upperLimit = upperLimit;
    }

    public String getLowerLimit() {
        return lowerLimit;
    }

    public void setLowerLimit(String lowerLimit) {
        this.lowerLimit = lowerLimit;
    }

    public String getActualValue1() {
        return actualValue1;
    }

    public void setActualValue1(String actualValue1) {
        this.actualValue1 = actualValue1;
    }

    public String getActualValue2() {
        return actualValue2;
    }

    public void setActualValue2(String actualValue2) {
        this.actualValue2 = actualValue2;
    }

    public String getActualValue3() {
        return actualValue3;
    }

    public void setActualValue3(String actualValue3) {
        this.actualValue3 = actualValue3;
    }

    public String getActualValue4() {
        return actualValue4;
    }

    public void setActualValue4(String actualValue4) {
        this.actualValue4 = actualValue4;
    }

    public String getActualValue5() {
        return actualValue5;
    }

    public void setActualValue5(String actualValue5) {
        this.actualValue5 = actualValue5;
    }

    public Integer getDefectCount() {
        return defectCount;
    }

    public void setDefectCount(Integer defectCount) {
        this.defectCount = defectCount;
    }

    public Integer getResult() {
        return result;
    }

    public void setResult(Integer result) {
        this.result = result;
    }

    public Integer getDefectLevel() {
        return defectLevel;
    }

    public void setDefectLevel(Integer defectLevel) {
        this.defectLevel = defectLevel;
    }

    public String getDefectDescription() {
        return defectDescription;
    }

    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }
}
