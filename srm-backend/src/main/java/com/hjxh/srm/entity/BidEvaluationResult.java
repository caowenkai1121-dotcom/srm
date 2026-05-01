package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

/**
 * 评标结果汇总实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_evaluation_result")
public class BidEvaluationResult extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 投标记录ID
     */
    private Long tenderId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 技术得分
     */
    private BigDecimal technicalScore;

    /**
     * 商务得分
     */
    private BigDecimal businessScore;

    /**
     * 价格得分
     */
    private BigDecimal priceScore;

    /**
     * 综合得分
     */
    private BigDecimal totalScore;

    /**
     * 排名
     */
    private Integer ranking;

    /**
     * 是否推荐中标：0-否，1-是
     */
    private Integer isRecommend;

    /**
     * 推荐理由
     */
    private String recommendReason;

    /**
     * 评委人数
     */
    private Integer evaluatorCount;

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

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public BigDecimal getTechnicalScore() {
        return technicalScore;
    }

    public void setTechnicalScore(BigDecimal technicalScore) {
        this.technicalScore = technicalScore;
    }

    public BigDecimal getBusinessScore() {
        return businessScore;
    }

    public void setBusinessScore(BigDecimal businessScore) {
        this.businessScore = businessScore;
    }

    public BigDecimal getPriceScore() {
        return priceScore;
    }

    public void setPriceScore(BigDecimal priceScore) {
        this.priceScore = priceScore;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getRanking() {
        return ranking;
    }

    public void setRanking(Integer ranking) {
        this.ranking = ranking;
    }

    public Integer getIsRecommend() {
        return isRecommend;
    }

    public void setIsRecommend(Integer isRecommend) {
        this.isRecommend = isRecommend;
    }

    public String getRecommendReason() {
        return recommendReason;
    }

    public void setRecommendReason(String recommendReason) {
        this.recommendReason = recommendReason;
    }

    public Integer getEvaluatorCount() {
        return evaluatorCount;
    }

    public void setEvaluatorCount(Integer evaluatorCount) {
        this.evaluatorCount = evaluatorCount;
    }
}
