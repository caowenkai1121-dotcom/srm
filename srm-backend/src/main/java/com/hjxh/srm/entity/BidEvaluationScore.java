package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

/**
 * 评标打分实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_evaluation_score")
public class BidEvaluationScore extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 投标记录ID
     */
    private Long tenderId;

    /**
     * 评标标准ID
     */
    private Long criteriaId;

    /**
     * 评委ID
     */
    private Long evaluatorId;

    /**
     * 得分
     */
    private BigDecimal score;

    /**
     * 评分理由
     */
    private String scoreReason;

    // Getter and Setter methods
    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getTenderId() {
        return tenderId;
    }

    public void setTenderId(Long tenderId) {
        this.tenderId = tenderId;
    }

    public Long getCriteriaId() {
        return criteriaId;
    }

    public void setCriteriaId(Long criteriaId) {
        this.criteriaId = criteriaId;
    }

    public Long getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(Long evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getScoreReason() {
        return scoreReason;
    }

    public void setScoreReason(String scoreReason) {
        this.scoreReason = scoreReason;
    }
}
