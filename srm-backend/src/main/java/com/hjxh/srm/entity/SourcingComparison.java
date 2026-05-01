package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 比价分析实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("sourcing_comparison")
public class SourcingComparison extends BaseEntity {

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
     * 参与供应商数
     */
    private Integer totalSuppliers;

    /**
     * 有效报价数
     */
    private Integer validQuotes;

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
     * 比价结果(JSON)
     */
    private String comparisonResult;

    /**
     * 状态：0-分析中，1-已完成，2-已确认
     */
    private Integer status;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 确认人
     */
    private String confirmUser;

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

    public Integer getTotalSuppliers() {
        return totalSuppliers;
    }

    public void setTotalSuppliers(Integer totalSuppliers) {
        this.totalSuppliers = totalSuppliers;
    }

    public Integer getValidQuotes() {
        return validQuotes;
    }

    public void setValidQuotes(Integer validQuotes) {
        this.validQuotes = validQuotes;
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

    public String getComparisonResult() {
        return comparisonResult;
    }

    public void setComparisonResult(String comparisonResult) {
        this.comparisonResult = comparisonResult;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getConfirmTime() {
        return confirmTime;
    }

    public void setConfirmTime(LocalDateTime confirmTime) {
        this.confirmTime = confirmTime;
    }

    public String getConfirmUser() {
        return confirmUser;
    }

    public void setConfirmUser(String confirmUser) {
        this.confirmUser = confirmUser;
    }
}
