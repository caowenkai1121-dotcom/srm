package com.hjxh.srm.dto.sourcing;

import com.hjxh.srm.dto.BaseDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 询价单查询DTO
 *
 * @author hjxh
 * @date 2026
 */
public class SourcingInquiryQueryDTO extends BaseDTO {

    /**
     * 询价单编号
     */
    private String inquiryCode;

    /**
     * 询价单名称
     */
    private String inquiryName;

    /**
     * 询价类型
     */
    private Integer inquiryType;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 关联寻源需求ID
     */
    private Long requestId;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 最小预算金额
     */
    private BigDecimal minBudgetAmount;

    /**
     * 最大预算金额
     */
    private BigDecimal maxBudgetAmount;

    /**
     * 询价开始时间-开始
     */
    private LocalDateTime startTimeBegin;

    /**
     * 询价开始时间-结束
     */
    private LocalDateTime startTimeEnd;

    // Getter and Setter methods
    public String getInquiryCode() {
        return inquiryCode;
    }

    public void setInquiryCode(String inquiryCode) {
        this.inquiryCode = inquiryCode;
    }

    public String getInquiryName() {
        return inquiryName;
    }

    public void setInquiryName(String inquiryName) {
        this.inquiryName = inquiryName;
    }

    public Integer getInquiryType() {
        return inquiryType;
    }

    public void setInquiryType(Integer inquiryType) {
        this.inquiryType = inquiryType;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public BigDecimal getMinBudgetAmount() {
        return minBudgetAmount;
    }

    public void setMinBudgetAmount(BigDecimal minBudgetAmount) {
        this.minBudgetAmount = minBudgetAmount;
    }

    public BigDecimal getMaxBudgetAmount() {
        return maxBudgetAmount;
    }

    public void setMaxBudgetAmount(BigDecimal maxBudgetAmount) {
        this.maxBudgetAmount = maxBudgetAmount;
    }

    public LocalDateTime getStartTimeBegin() {
        return startTimeBegin;
    }

    public void setStartTimeBegin(LocalDateTime startTimeBegin) {
        this.startTimeBegin = startTimeBegin;
    }

    public LocalDateTime getStartTimeEnd() {
        return startTimeEnd;
    }

    public void setStartTimeEnd(LocalDateTime startTimeEnd) {
        this.startTimeEnd = startTimeEnd;
    }
}