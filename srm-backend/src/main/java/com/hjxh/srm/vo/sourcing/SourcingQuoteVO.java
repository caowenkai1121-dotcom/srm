package com.hjxh.srm.vo.sourcing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报价单VO
 *
 * @author hjxh
 * @date 2026
 */
public class SourcingQuoteVO {

    private Long id;
    private String quoteCode;
    private Long inquiryId;
    private Long supplierId;
    private String supplierName;
    private BigDecimal quoteAmount;
    private BigDecimal quoteAmountNoTax;
    private String currency;
    private Integer validDays;
    private LocalDate expireDate;
    private Integer deliveryDays;
    private LocalDate deliveryDate;
    private String paymentMethod;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private Integer quoteStatus;
    private String quoteStatusName;
    private String remark;
    private String attachmentUrls;
    private LocalDateTime submitTime;
    private LocalDateTime auditTime;
    private String auditUser;
    private String auditRemark;
    private LocalDateTime createTime;
    private String createBy;

    /**
     * 报价明细列表
     */
    private List<QuoteItemVO> items;

    /**
     * 报价明细VO
     */
    public static class QuoteItemVO {
        private Long id;
        private Long inquiryItemId;
        private String itemCode;
        private String itemName;
        private String specification;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal unitPriceNoTax;
        private BigDecimal amount;
        private BigDecimal amountNoTax;
        private BigDecimal taxRate;
        private BigDecimal taxAmount;
        private LocalDate deliveryDate;
        private String remark;
        private Integer sort;

        // Getter and Setter
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getInquiryItemId() { return inquiryItemId; }
        public void setInquiryItemId(Long inquiryItemId) { this.inquiryItemId = inquiryItemId; }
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
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public BigDecimal getUnitPriceNoTax() { return unitPriceNoTax; }
        public void setUnitPriceNoTax(BigDecimal unitPriceNoTax) { this.unitPriceNoTax = unitPriceNoTax; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public BigDecimal getAmountNoTax() { return amountNoTax; }
        public void setAmountNoTax(BigDecimal amountNoTax) { this.amountNoTax = amountNoTax; }
        public BigDecimal getTaxRate() { return taxRate; }
        public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
        public BigDecimal getTaxAmount() { return taxAmount; }
        public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
        public LocalDate getDeliveryDate() { return deliveryDate; }
        public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
        public Integer getSort() { return sort; }
        public void setSort(Integer sort) { this.sort = sort; }
    }

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuoteCode() { return quoteCode; }
    public void setQuoteCode(String quoteCode) { this.quoteCode = quoteCode; }
    public Long getInquiryId() { return inquiryId; }
    public void setInquiryId(Long inquiryId) { this.inquiryId = inquiryId; }
    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public BigDecimal getQuoteAmount() { return quoteAmount; }
    public void setQuoteAmount(BigDecimal quoteAmount) { this.quoteAmount = quoteAmount; }
    public BigDecimal getQuoteAmountNoTax() { return quoteAmountNoTax; }
    public void setQuoteAmountNoTax(BigDecimal quoteAmountNoTax) { this.quoteAmountNoTax = quoteAmountNoTax; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Integer getValidDays() { return validDays; }
    public void setValidDays(Integer validDays) { this.validDays = validDays; }
    public LocalDate getExpireDate() { return expireDate; }
    public void setExpireDate(LocalDate expireDate) { this.expireDate = expireDate; }
    public Integer getDeliveryDays() { return deliveryDays; }
    public void setDeliveryDays(Integer deliveryDays) { this.deliveryDays = deliveryDays; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public Integer getQuoteStatus() { return quoteStatus; }
    public void setQuoteStatus(Integer quoteStatus) { this.quoteStatus = quoteStatus; }
    public String getQuoteStatusName() { return quoteStatusName; }
    public void setQuoteStatusName(String quoteStatusName) { this.quoteStatusName = quoteStatusName; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getAttachmentUrls() { return attachmentUrls; }
    public void setAttachmentUrls(String attachmentUrls) { this.attachmentUrls = attachmentUrls; }
    public LocalDateTime getSubmitTime() { return submitTime; }
    public void setSubmitTime(LocalDateTime submitTime) { this.submitTime = submitTime; }
    public LocalDateTime getAuditTime() { return auditTime; }
    public void setAuditTime(LocalDateTime auditTime) { this.auditTime = auditTime; }
    public String getAuditUser() { return auditUser; }
    public void setAuditUser(String auditUser) { this.auditUser = auditUser; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }
    public List<QuoteItemVO> getItems() { return items; }
    public void setItems(List<QuoteItemVO> items) { this.items = items; }
}