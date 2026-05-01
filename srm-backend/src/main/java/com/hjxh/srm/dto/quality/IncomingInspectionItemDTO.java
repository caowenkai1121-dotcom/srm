package com.hjxh.srm.dto.quality;




/**
 * 来料检验明细DTO
 *
 * @author hjxh
 * @date 2024
 */
public class IncomingInspectionItemDTO {

    private Long id;

    private Long inspectionId;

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

    private Integer defectLevel;

    private String defectDescription;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
