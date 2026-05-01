package com.hjxh.srm.dto.sourcing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 询价单保存DTO
 *
 * @author hjxh
 * @date 2026
 */
public class SourcingInquirySaveDTO {

    /**
     * 询价单ID（修改时必填）
     */
    private Long id;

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
     * 备注
     */
    private String remark;

    /**
     * 物料明细列表
     */
    private List<InquiryItemDTO> items;

    /**
     * 邀请供应商ID列表
     */
    private List<Long> supplierIds;

    /**
     * 物料明细DTO
     */
    public static class InquiryItemDTO {
        private Long id;
        private String itemCode;
        private String itemName;
        private String specification;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal budgetPrice;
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

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<InquiryItemDTO> getItems() {
        return items;
    }

    public void setItems(List<InquiryItemDTO> items) {
        this.items = items;
    }

    public List<Long> getSupplierIds() {
        return supplierIds;
    }

    public void setSupplierIds(List<Long> supplierIds) {
        this.supplierIds = supplierIds;
    }
}