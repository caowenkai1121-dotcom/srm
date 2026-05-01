package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 询价单实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("sourcing_inquiry")
public class SourcingInquiry extends BaseEntity {

    /**
     * 询价单编号
     */
    private String inquiryCode;

    /**
     * 询价单名称
     */
    private String inquiryName;

    /**
     * 关联寻源需求ID
     */
    private Long requestId;

    /**
     * 寻源需求编号
     */
    private String requestCode;

    /**
     * 询价类型：1-普通询价，2-紧急询价，3-框架协议
     */
    private Integer inquiryType;

    /**
     * 询价方式：1-公开询价，2-邀请询价
     */
    private Integer inquiryMethod;

    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 询价开始时间
     */
    private LocalDateTime startTime;

    /**
     * 询价截止时间
     */
    private LocalDateTime endTime;

    /**
     * 交货地址
     */
    private String deliveryAddress;

    /**
     * 交货要求
     */
    private String deliveryRequirement;

    /**
     * 付款条件
     */
    private String paymentTerms;

    /**
     * 技术要求
     */
    private String technicalRequirement;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 状态：0-草稿，1-已发布，2-报价中，3-已截止，4-已定标，5-已取消
     */
    private Integer status;

    /**
     * 已报价供应商数
     */
    private Integer quotedSupplierCount;

    /**
     * 邀请供应商数
     */
    private Integer invitedSupplierCount;

    /**
     * 最低报价
     */
    private BigDecimal lowestQuoteAmount;

    /**
     * 最高报价
     */
    private BigDecimal highestQuoteAmount;

    /**
     * 中标供应商ID
     */
    private Long winningSupplierId;

    /**
     * 中标供应商名称
     */
    private String winningSupplierName;

    /**
     * 中标金额
     */
    private BigDecimal winningAmount;

    /**
     * 审批状态：0-未提交，1-审批中，2-已通过，3-已驳回
     */
    private Integer approvalStatus;

    /**
     * 审批流程ID
     */
    private Long approvalFlowId;

    /**
     * 当前审批步骤
     */
    private Integer currentApproveStep;

    /**
     * 备注
     */
    private String remark;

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

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public Integer getInquiryType() {
        return inquiryType;
    }

    public void setInquiryType(Integer inquiryType) {
        this.inquiryType = inquiryType;
    }

    public Integer getInquiryMethod() {
        return inquiryMethod;
    }

    public void setInquiryMethod(Integer inquiryMethod) {
        this.inquiryMethod = inquiryMethod;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliveryRequirement() {
        return deliveryRequirement;
    }

    public void setDeliveryRequirement(String deliveryRequirement) {
        this.deliveryRequirement = deliveryRequirement;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public String getTechnicalRequirement() {
        return technicalRequirement;
    }

    public void setTechnicalRequirement(String technicalRequirement) {
        this.technicalRequirement = technicalRequirement;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getQuotedSupplierCount() {
        return quotedSupplierCount;
    }

    public void setQuotedSupplierCount(Integer quotedSupplierCount) {
        this.quotedSupplierCount = quotedSupplierCount;
    }

    public Integer getInvitedSupplierCount() {
        return invitedSupplierCount;
    }

    public void setInvitedSupplierCount(Integer invitedSupplierCount) {
        this.invitedSupplierCount = invitedSupplierCount;
    }

    public BigDecimal getLowestQuoteAmount() {
        return lowestQuoteAmount;
    }

    public void setLowestQuoteAmount(BigDecimal lowestQuoteAmount) {
        this.lowestQuoteAmount = lowestQuoteAmount;
    }

    public BigDecimal getHighestQuoteAmount() {
        return highestQuoteAmount;
    }

    public void setHighestQuoteAmount(BigDecimal highestQuoteAmount) {
        this.highestQuoteAmount = highestQuoteAmount;
    }

    public Long getWinningSupplierId() {
        return winningSupplierId;
    }

    public void setWinningSupplierId(Long winningSupplierId) {
        this.winningSupplierId = winningSupplierId;
    }

    public String getWinningSupplierName() {
        return winningSupplierName;
    }

    public void setWinningSupplierName(String winningSupplierName) {
        this.winningSupplierName = winningSupplierName;
    }

    public BigDecimal getWinningAmount() {
        return winningAmount;
    }

    public void setWinningAmount(BigDecimal winningAmount) {
        this.winningAmount = winningAmount;
    }

    public Integer getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(Integer approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Long getApprovalFlowId() {
        return approvalFlowId;
    }

    public void setApprovalFlowId(Long approvalFlowId) {
        this.approvalFlowId = approvalFlowId;
    }

    public Integer getCurrentApproveStep() {
        return currentApproveStep;
    }

    public void setCurrentApproveStep(Integer currentApproveStep) {
        this.currentApproveStep = currentApproveStep;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
