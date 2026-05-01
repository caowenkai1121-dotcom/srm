package com.hjxh.srm.vo.sourcing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 比价分析VO
 *
 * @author hjxh
 * @date 2026
 */
public class SourcingComparisonVO {

    private Long id;
    private Long inquiryId;
    private String comparisonName;
    private Integer comparisonMethod;
    private String comparisonMethodName;
    private Integer totalSuppliers;
    private Integer validQuotes;
    private Long recommendSupplierId;
    private String recommendSupplierName;
    private BigDecimal recommendAmount;
    private String recommendationReason;
    private String comparisonResult;
    private Integer status;
    private String statusName;
    private LocalDateTime confirmTime;
    private String confirmUser;
    private LocalDateTime createTime;
    private String createBy;

    /**
     * 评分明细列表
     */
    private List<ScoreDetailVO> scoreDetails;

    /**
     * 评分明细VO
     */
    public static class ScoreDetailVO {
        private Long quoteId;
        private Long supplierId;
        private String supplierName;
        private BigDecimal quoteAmount;
        private Integer deliveryDays;
        private LocalDate deliveryDate;
        private String paymentMethod;
        private BigDecimal priceScore;
        private BigDecimal deliveryScore;
        private BigDecimal qualityScore;
        private BigDecimal serviceScore;
        private BigDecimal totalScore;
        private Integer ranking;
        private Boolean isRecommend;

        // Getter and Setter
        public Long getQuoteId() { return quoteId; }
        public void setQuoteId(Long quoteId) { this.quoteId = quoteId; }
        public Long getSupplierId() { return supplierId; }
        public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public BigDecimal getQuoteAmount() { return quoteAmount; }
        public void setQuoteAmount(BigDecimal quoteAmount) { this.quoteAmount = quoteAmount; }
        public Integer getDeliveryDays() { return deliveryDays; }
        public void setDeliveryDays(Integer deliveryDays) { this.deliveryDays = deliveryDays; }
        public LocalDate getDeliveryDate() { return deliveryDate; }
        public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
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
        public Boolean getIsRecommend() { return isRecommend; }
        public void setIsRecommend(Boolean isRecommend) { this.isRecommend = isRecommend; }
    }

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getInquiryId() { return inquiryId; }
    public void setInquiryId(Long inquiryId) { this.inquiryId = inquiryId; }
    public String getComparisonName() { return comparisonName; }
    public void setComparisonName(String comparisonName) { this.comparisonName = comparisonName; }
    public Integer getComparisonMethod() { return comparisonMethod; }
    public void setComparisonMethod(Integer comparisonMethod) { this.comparisonMethod = comparisonMethod; }
    public String getComparisonMethodName() { return comparisonMethodName; }
    public void setComparisonMethodName(String comparisonMethodName) { this.comparisonMethodName = comparisonMethodName; }
    public Integer getTotalSuppliers() { return totalSuppliers; }
    public void setTotalSuppliers(Integer totalSuppliers) { this.totalSuppliers = totalSuppliers; }
    public Integer getValidQuotes() { return validQuotes; }
    public void setValidQuotes(Integer validQuotes) { this.validQuotes = validQuotes; }
    public Long getRecommendSupplierId() { return recommendSupplierId; }
    public void setRecommendSupplierId(Long recommendSupplierId) { this.recommendSupplierId = recommendSupplierId; }
    public String getRecommendSupplierName() { return recommendSupplierName; }
    public void setRecommendSupplierName(String recommendSupplierName) { this.recommendSupplierName = recommendSupplierName; }
    public BigDecimal getRecommendAmount() { return recommendAmount; }
    public void setRecommendAmount(BigDecimal recommendAmount) { this.recommendAmount = recommendAmount; }
    public String getRecommendationReason() { return recommendationReason; }
    public void setRecommendationReason(String recommendationReason) { this.recommendationReason = recommendationReason; }
    public String getComparisonResult() { return comparisonResult; }
    public void setComparisonResult(String comparisonResult) { this.comparisonResult = comparisonResult; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getStatusName() { return statusName; }
    public void setStatusName(String statusName) { this.statusName = statusName; }
    public LocalDateTime getConfirmTime() { return confirmTime; }
    public void setConfirmTime(LocalDateTime confirmTime) { this.confirmTime = confirmTime; }
    public String getConfirmUser() { return confirmUser; }
    public void setConfirmUser(String confirmUser) { this.confirmUser = confirmUser; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }
    public List<ScoreDetailVO> getScoreDetails() { return scoreDetails; }
    public void setScoreDetails(List<ScoreDetailVO> scoreDetails) { this.scoreDetails = scoreDetails; }
}