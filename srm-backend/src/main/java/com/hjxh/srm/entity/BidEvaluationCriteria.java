package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

/**
 * 评标标准实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_evaluation_criteria")
public class BidEvaluationCriteria extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 评审类型：1-技术评审，2-商务评审，3-价格评审
     */
    private Integer criteriaType;

    /**
     * 评审项名称
     */
    private String criteriaName;

    /**
     * 评审项说明
     */
    private String criteriaDesc;

    /**
     * 满分分值
     */
    private BigDecimal maxScore;

    /**
     * 权重(%)
     */
    private BigDecimal weight;

    /**
     * 评分规则
     */
    private String scoringRule;

    /**
     * 评分方式：1-手动打分，2-公式计算
     */
    private Integer scoringMethod;

    /**
     * 计算公式
     */
    private String formula;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否必评：0-否，1-是
     */
    private Integer isRequired;

    // Getter and Setter methods
    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Integer getCriteriaType() {
        return criteriaType;
    }

    public void setCriteriaType(Integer criteriaType) {
        this.criteriaType = criteriaType;
    }

    public String getCriteriaName() {
        return criteriaName;
    }

    public void setCriteriaName(String criteriaName) {
        this.criteriaName = criteriaName;
    }

    public String getCriteriaDesc() {
        return criteriaDesc;
    }

    public void setCriteriaDesc(String criteriaDesc) {
        this.criteriaDesc = criteriaDesc;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public String getScoringRule() {
        return scoringRule;
    }

    public void setScoringRule(String scoringRule) {
        this.scoringRule = scoringRule;
    }

    public Integer getScoringMethod() {
        return scoringMethod;
    }

    public void setScoringMethod(Integer scoringMethod) {
        this.scoringMethod = scoringMethod;
    }

    public String getFormula() {
        return formula;
    }

    public void setFormula(String formula) {
        this.formula = formula;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getIsRequired() {
        return isRequired;
    }

    public void setIsRequired(Integer isRequired) {
        this.isRequired = isRequired;
    }
}
