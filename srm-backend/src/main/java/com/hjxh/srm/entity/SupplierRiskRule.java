package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 供应商风险规则实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("supplier_risk_rule")
public class SupplierRiskRule extends BaseEntity {

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 风险类型：1-财务，2-交付，3-质量，4-合规
     */
    private Integer riskType;

    /**
     * 风险等级：1-高，2-中，3-低
     */
    private Integer riskLevel;

    /**
     * 规则表达式
     */
    private String ruleExpression;

    /**
     * 阈值
     */
    private String thresholdValue;

    /**
     * 规则说明
     */
    private String description;

    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer isEnabled;

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public Integer getRiskType() {
        return riskType;
    }

    public void setRiskType(Integer riskType) {
        this.riskType = riskType;
    }

    public Integer getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(Integer riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getRuleExpression() {
        return ruleExpression;
    }

    public void setRuleExpression(String ruleExpression) {
        this.ruleExpression = ruleExpression;
    }

    public String getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(String thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Integer isEnabled) {
        this.isEnabled = isEnabled;
    }
}
