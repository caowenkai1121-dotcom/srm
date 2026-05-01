package com.hjxh.srm.vo.sourcing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 询价单VO
 *
 * @author hjxh
 * @date 2026
 */
public class SourcingInquiryVO {

    private Long id;
    private String inquiryCode;
    private String inquiryName;
    private Long requestId;
    private String requestCode;
    private Integer inquiryType;
    private String inquiryTypeName;
    private Integer inquiryMethod;
    private String inquiryMethodName;
    private BigDecimal budgetAmount;
    private String currency;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String deliveryAddress;
    private String deliveryRequirement;
    private String paymentTerms;
    private String technicalRequirement;
    private String contactPerson;
    private String contactPhone;
    private Integer status;
    private String statusName;
    private Integer quotedSupplierCount;
    private Integer invitedSupplierCount;
    private BigDecimal lowestQuoteAmount;
    private BigDecimal highestQuoteAmount;
    private Long winningSupplierId;
    private String winningSupplierName;
    private BigDecimal winningAmount;
    private Integer approvalStatus;
    private String approvalStatusName;
    private String remark;
    private LocalDateTime createTime;
    private String createBy;
    private LocalDateTime updateTime;

    /**
     * 物料明细列表
     */
    private List<InquiryItemVO> items;

    /**
     * 邀请供应商列表
     */
    private List<InvitedSupplierVO> suppliers;

    /**
     * 物料明细VO
     */
    public static class InquiryItemVO {
        private Long id;
        private String itemCode;
        private String itemName;
        private String specification;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal budgetPrice;
        private BigDecimal budgetAmount;
        private LocalDate deliveryDate;
        private String qualityRequirement;
        private String technicalParams;
        private String remark;
        private Integer sort;

        // Getter and Setter
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getItemCode() { return itemCode; }
        public void setItemCode(String itemCode) { this.itemCode = itemCode; }
        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }
        public String getSpecification() { return specification; }
        public void setSpecification(String specification) { this.specification = specification; }
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
        public BigDecimal getBudgetPrice() { return budgetPrice; }
        public void setBudgetPrice(BigDecimal budgetPrice) { this.budgetPrice = budgetPrice; }
        public BigDecimal getBudgetAmount() { return budgetAmount; }
        public void setBudgetAmount(BigDecimal budgetAmount) { this.budgetAmount = budgetAmount; }
        public LocalDate getDeliveryDate() { return deliveryDate; }
        public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
        public String getQualityRequirement() { return qualityRequirement; }
        public void setQualityRequirement(String qualityRequirement) { this.qualityRequirement = qualityRequirement; }
        public String getTechnicalParams() { return technicalParams; }
        public void setTechnicalParams(String technicalParams) { this.technicalParams = technicalParams; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
        public Integer getSort() { return sort; }
        public void setSort(Integer sort) { this.sort = sort; }
    }

    /**
     * 邀请供应商VO
     */
    public static class InvitedSupplierVO {
        private Long id;
        private Long supplierId;
        private String supplierName;
        private Integer inviteStatus;
        private String inviteStatusName;
        private LocalDateTime inviteTime;
        private LocalDateTime responseTime;
        private Integer isQuoted;
        private Long quoteId;
        private BigDecimal quoteAmount;

        // Getter and Setter
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getSupplierId() { return supplierId; }
        public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public Integer getInviteStatus() { return inviteStatus; }
        public void setInviteStatus(Integer inviteStatus) { this.inviteStatus = inviteStatus; }
        public String getInviteStatusName() { return inviteStatusName; }
        public void setInviteStatusName(String inviteStatusName) { this.inviteStatusName = inviteStatusName; }
        public LocalDateTime getInviteTime() { return inviteTime; }
        public void setInviteTime(LocalDateTime inviteTime) { this.inviteTime = inviteTime; }
        public LocalDateTime getResponseTime() { return responseTime; }
        public void setResponseTime(LocalDateTime responseTime) { this.responseTime = responseTime; }
        public Integer getIsQuoted() { return isQuoted; }
        public void setIsQuoted(Integer isQuoted) { this.isQuoted = isQuoted; }
        public Long getQuoteId() { return quoteId; }
        public void setQuoteId(Long quoteId) { this.quoteId = quoteId; }
        public BigDecimal getQuoteAmount() { return quoteAmount; }
        public void setQuoteAmount(BigDecimal quoteAmount) { this.quoteAmount = quoteAmount; }
    }

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getInquiryCode() { return inquiryCode; }
    public void setInquiryCode(String inquiryCode) { this.inquiryCode = inquiryCode; }
    public String getInquiryName() { return inquiryName; }
    public void setInquiryName(String inquiryName) { this.inquiryName = inquiryName; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public Integer getInquiryType() { return inquiryType; }
    public void setInquiryType(Integer inquiryType) { this.inquiryType = inquiryType; }
    public String getInquiryTypeName() { return inquiryTypeName; }
    public void setInquiryTypeName(String inquiryTypeName) { this.inquiryTypeName = inquiryTypeName; }
    public Integer getInquiryMethod() { return inquiryMethod; }
    public void setInquiryMethod(Integer inquiryMethod) { this.inquiryMethod = inquiryMethod; }
    public String getInquiryMethodName() { return inquiryMethodName; }
    public void setInquiryMethodName(String inquiryMethodName) { this.inquiryMethodName = inquiryMethodName; }
    public BigDecimal getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(BigDecimal budgetAmount) { this.budgetAmount = budgetAmount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getDeliveryRequirement() { return deliveryRequirement; }
    public void setDeliveryRequirement(String deliveryRequirement) { this.deliveryRequirement = deliveryRequirement; }
    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String paymentTerms) { this.paymentTerms = paymentTerms; }
    public String getTechnicalRequirement() { return technicalRequirement; }
    public void setTechnicalRequirement(String technicalRequirement) { this.technicalRequirement = technicalRequirement; }
    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getStatusName() { return statusName; }
    public void setStatusName(String statusName) { this.statusName = statusName; }
    public Integer getQuotedSupplierCount() { return quotedSupplierCount; }
    public void setQuotedSupplierCount(Integer quotedSupplierCount) { this.quotedSupplierCount = quotedSupplierCount; }
    public Integer getInvitedSupplierCount() { return invitedSupplierCount; }
    public void setInvitedSupplierCount(Integer invitedSupplierCount) { this.invitedSupplierCount = invitedSupplierCount; }
    public BigDecimal getLowestQuoteAmount() { return lowestQuoteAmount; }
    public void setLowestQuoteAmount(BigDecimal lowestQuoteAmount) { this.lowestQuoteAmount = lowestQuoteAmount; }
    public BigDecimal getHighestQuoteAmount() { return highestQuoteAmount; }
    public void setHighestQuoteAmount(BigDecimal highestQuoteAmount) { this.highestQuoteAmount = highestQuoteAmount; }
    public Long getWinningSupplierId() { return winningSupplierId; }
    public void setWinningSupplierId(Long winningSupplierId) { this.winningSupplierId = winningSupplierId; }
    public String getWinningSupplierName() { return winningSupplierName; }
    public void setWinningSupplierName(String winningSupplierName) { this.winningSupplierName = winningSupplierName; }
    public BigDecimal getWinningAmount() { return winningAmount; }
    public void setWinningAmount(BigDecimal winningAmount) { this.winningAmount = winningAmount; }
    public Integer getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(Integer approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getApprovalStatusName() { return approvalStatusName; }
    public void setApprovalStatusName(String approvalStatusName) { this.approvalStatusName = approvalStatusName; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    public List<InquiryItemVO> getItems() { return items; }
    public void setItems(List<InquiryItemVO> items) { this.items = items; }
    public List<InvitedSupplierVO> getSuppliers() { return suppliers; }
    public void setSuppliers(List<InvitedSupplierVO> suppliers) { this.suppliers = suppliers; }
}