package com.hjxh.srm.dto.quality;




/**
 * 判定规则DTO
 *
 * @author hjxh
 * @date 2024
 */
public class JudgmentRuleDTO {

    private Long id;

    private String ruleCode;

    private String ruleName;

    private Long categoryId;

    private Long itemConfigId;

    private Integer judgmentType;

    private Integer condition;

    private String standardValue;

    private String toleranceUpper;

    private String toleranceLower;

    private Integer defectLevel;

    private Integer handlingMethod;

    private Integer status;

    private String remark;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getItemConfigId() {
        return itemConfigId;
    }

    public void setItemConfigId(Long itemConfigId) {
        this.itemConfigId = itemConfigId;
    }

    public Integer getJudgmentType() {
        return judgmentType;
    }

    public void setJudgmentType(Integer judgmentType) {
        this.judgmentType = judgmentType;
    }

    public Integer getCondition() {
        return condition;
    }

    public void setCondition(Integer condition) {
        this.condition = condition;
    }

    public String getStandardValue() {
        return standardValue;
    }

    public void setStandardValue(String standardValue) {
        this.standardValue = standardValue;
    }

    public String getToleranceUpper() {
        return toleranceUpper;
    }

    public void setToleranceUpper(String toleranceUpper) {
        this.toleranceUpper = toleranceUpper;
    }

    public String getToleranceLower() {
        return toleranceLower;
    }

    public void setToleranceLower(String toleranceLower) {
        this.toleranceLower = toleranceLower;
    }

    public Integer getDefectLevel() {
        return defectLevel;
    }

    public void setDefectLevel(Integer defectLevel) {
        this.defectLevel = defectLevel;
    }

    public Integer getHandlingMethod() {
        return handlingMethod;
    }

    public void setHandlingMethod(Integer handlingMethod) {
        this.handlingMethod = handlingMethod;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
