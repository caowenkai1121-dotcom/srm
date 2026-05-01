package com.hjxh.srm.dto.sourcing;

import java.math.BigDecimal;
import java.util.List;

/**
 * 比价分析DTO
 *
 * @author hjxh
 * @date 2026
 */
public class SourcingComparisonDTO {

    /**
     * 询价单ID
     */
    private Long inquiryId;

    /**
     * 比价报告名称
     */
    private String comparisonName;

    /**
     * 比价方式：1-综合评分，2-最低价，3-性价比
     */
    private Integer comparisonMethod;

    /**
     * 推荐供应商ID
     */
    private Long recommendSupplierId;

    /**
     * 推荐供应商名称
     */
    private String recommendSupplierName;

    /**
     * 推荐金额
     */
    private BigDecimal recommendAmount;

    /**
     * 推荐理由
     */
    private String recommendationReason;

    /**
     * 评分明细列表（综合评分时使用）
     */
    private List<ScoreDetailDTO> scoreDetails;

    /**
     * 评分明细DTO
     */
    public static class ScoreDetailDTO {
        private Long quoteId;
        private Long supplierId;
        private String supplierName;
        private BigDecimal quoteAmount;
        private BigDecimal priceScore;
        private BigDecimal deliveryScore;
        private BigDecimal qualityScore;
        private BigDecimal serviceScore;
        private BigDecimal totalScore;
        private Integer ranking;

        // Getter and Setter
        public Long getQuoteId() { return quoteId; }
        public void setQuoteId(Long quoteId) { this.quoteId = quoteId; }
        public Long getSupplierId() { return supplierId; }
        public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public BigDecimal getQuoteAmount() { return quoteAmount; }
        public void setQuoteAmount(BigDecimal quoteAmount) { this.quoteAmount = quoteAmount; }
        public BigDecimal getPriceScore() { return priceScore; }
        public void setPriceScore(BigDecimal priceScore) { this.priceScore = priceScore; }
        public BigDecimal getDeliveryScore() { return deliveryScore; }
        public void setDeliveryScore(BigDecimal deliveryScore) { this.deliveryScore = deliveryScore; }
        public BigDecimal getQualityScore() { return qualityScore; }
        public void setQualityScore(BigDecimal qualityScore) { this.qualityScore = qualityScore; }
        public BigDecimal getServiceScore() { return serviceScore; }
        public void setServiceScore(BigDecimal serviceScore) { this.serviceScore = serviceScore; }
        public BigDecimal getTotalScore() { return totalScore; }
        public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }
        public Integer getRanking() { return ranking; }
        public void setRanking(Integer ranking) { this.ranking = ranking; }
    }

    // Getter and Setter methods
    public Long getInquiryId() {
        return inquiryId;
    }

    public void setInquiryId(Long inquiryId) {
        this.inquiryId = inquiryId;
    }

    public String getComparisonName() {
        return comparisonName;
    }

    public void setComparisonName(String comparisonName) {
        this.comparisonName = comparisonName;
    }

    public Integer getComparisonMethod() {
        return comparisonMethod;
    }

    public void setComparisonMethod(Integer comparisonMethod) {
        this.comparisonMethod = comparisonMethod;
    }

    public Long getRecommendSupplierId() {
        return recommendSupplierId;
    }

    public void setRecommendSupplierId(Long recommendSupplierId) {
        this.recommendSupplierId = recommendSupplierId;
    }

    public String getRecommendSupplierName() {
        return recommendSupplierName;
    }

    public void setRecommendSupplierName(String recommendSupplierName) {
        this.recommendSupplierName = recommendSupplierName;
    }

    public BigDecimal getRecommendAmount() {
        return recommendAmount;
    }

    public void setRecommendAmount(BigDecimal recommendAmount) {
        this.recommendAmount = recommendAmount;
    }

    public String getRecommendationReason() {
        return recommendationReason;
    }

    public void setRecommendationReason(String recommendationReason) {
        this.recommendationReason = recommendationReason;
    }

    public List<ScoreDetailDTO> getScoreDetails() {
        return scoreDetails;
    }

    public void setScoreDetails(List<ScoreDetailDTO> scoreDetails) {
        this.scoreDetails = scoreDetails;
    }
}