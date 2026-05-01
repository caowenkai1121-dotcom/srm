package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 判定规则实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_judgment_rule")
public class JudgmentRule extends BaseEntity {

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 品类ID
     */
    private Long categoryId;

    /**
     * 检验项目配置ID
     */
    private Long itemConfigId;

    /**
     * 判定类型：1-数值判定，2-文本判定，3-外观判定
     */
    private Integer judgmentType;

    /**
     * 判定条件：1-等于，2-不等于，3-大于，4-大于等于，5-小于，6-小于等于，7-范围内，8-范围外
     */
    @TableField("`condition`")
    private Integer condition;

    /**
     * 标准值
     */
    private String standardValue;

    /**
     * 允差上限
     */
    private String toleranceUpper;

    /**
     * 允差下限
     */
    private String toleranceLower;

    /**
     * 不合格等级：1-轻微，2-一般，3-严重，4-致命
     */
    private Integer defectLevel;

    /**
     * 处理方式：1-退货，2-换货，3-返工，4-特采，5-报废
     */
    private Integer handlingMethod;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    // Getter and Setter methods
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
}
