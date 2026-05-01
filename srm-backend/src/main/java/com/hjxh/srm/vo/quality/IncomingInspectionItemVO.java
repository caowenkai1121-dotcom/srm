package com.hjxh.srm.vo.quality;




/**
 * 来料检验明细VO
 *
 * @author hjxh
 * @date 2024
 */
public class IncomingInspectionItemVO {

    private Long id;

    private Long inspectionId;

    private Long itemConfigId;

    private String itemName;

    private Integer itemType;

    private String itemTypeName;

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

    public Integer getItemType() {
        return itemType;
    }

    public void setItemType(Integer itemType) {
        this.itemType = itemType;
    }

    public String getItemTypeName() {
        return itemTypeName;
    }

    public void setItemTypeName(String itemTypeName) {
        this.itemTypeName = itemTypeName;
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

    public String getResultName() {
        return resultName;
    }

    public void setResultName(String resultName) {
        this.resultName = resultName;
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

    public String getDefectDescription() {
        return defectDescription;
    }

    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }

    public Integer getIsKey() {
        return isKey;
    }

    public void setIsKey(Integer isKey) {
        this.isKey = isKey;
    }
}