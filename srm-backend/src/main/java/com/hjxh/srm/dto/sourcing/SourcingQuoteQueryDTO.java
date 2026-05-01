package com.hjxh.srm.dto.sourcing;

import com.hjxh.srm.dto.BaseDTO;
import java.math.BigDecimal;

/**
 * 报价查询DTO
 *
 * @author hjxh
 * @date 2026
 */
public class SourcingQuoteQueryDTO extends BaseDTO {

    /**
     * 报价单编号
     */
    private String quoteCode;

    /**
     * 询价单ID
     */
    private Long inquiryId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 报价状态
     */
    private Integer quoteStatus;

    /**
     * 最小报价金额
     */
    private BigDecimal minAmount;

    /**
     * 最大报价金额
     */
    private BigDecimal maxAmount;

    // Getter and Setter methods
    public String getQuoteCode() {
        return quoteCode;
    }

    public void setQuoteCode(String quoteCode) {
        this.quoteCode = quoteCode;
    }

    public Long getInquiryId() {
        return inquiryId;
    }

    public void setInquiryId(Long inquiryId) {
        this.inquiryId = inquiryId;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Integer getQuoteStatus() {
        return quoteStatus;
    }

    public void setQuoteStatus(Integer quoteStatus) {
        this.quoteStatus = quoteStatus;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }
}