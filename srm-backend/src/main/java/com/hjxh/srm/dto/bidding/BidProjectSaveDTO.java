package com.hjxh.srm.dto.bidding;




import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 招标项目保存DTO
 *
 * @author hjxh
 * @date 2026
 */
public class BidProjectSaveDTO {

    private Long id;

    @NotBlank(message = "项目名称不能为空")
    private String projectName;

    private Long categoryId;

    @NotNull(message = "招标类型不能为空")
    private Integer bidType;

    private Integer procurementType;

    private Integer procurementMethod;

    private Integer evaluationMethod;

    private BigDecimal budgetAmount;

    private Integer bondRequired;

    private BigDecimal bondAmount;

    private LocalDateTime bondDeadline;

    private Integer maxRounds;

    private Integer allowPartialBid;

    private LocalDateTime bidStartTime;

    private LocalDateTime bidEndTime;

    private LocalDateTime openBidTime;

    private String deliveryAddress;

    private String deliveryRequirement;

    private String paymentTerms;

    private String contactPerson;

    private String contactPhone;

    private String description;

    private String requirements;

    private List<Long> inviteSupplierIds;

    private List<BidItemDTO> items;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getBidType() {
        return bidType;
    }

    public void setBidType(Integer bidType) {
        this.bidType = bidType;
    }

    public Integer getProcurementType() {
        return procurementType;
    }

    public void setProcurementType(Integer procurementType) {
        this.procurementType = procurementType;
    }

    public Integer getProcurementMethod() {
        return procurementMethod;
    }

    public void setProcurementMethod(Integer procurementMethod) {
        this.procurementMethod = procurementMethod;
    }

    public Integer getEvaluationMethod() {
        return evaluationMethod;
    }

    public void setEvaluationMethod(Integer evaluationMethod) {
        this.evaluationMethod = evaluationMethod;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public Integer getBondRequired() {
        return bondRequired;
    }

    public void setBondRequired(Integer bondRequired) {
        this.bondRequired = bondRequired;
    }

    public BigDecimal getBondAmount() {
        return bondAmount;
    }

    public void setBondAmount(BigDecimal bondAmount) {
        this.bondAmount = bondAmount;
    }

    public LocalDateTime getBondDeadline() {
        return bondDeadline;
    }

    public void setBondDeadline(LocalDateTime bondDeadline) {
        this.bondDeadline = bondDeadline;
    }

    public Integer getMaxRounds() {
        return maxRounds;
    }

    public void setMaxRounds(Integer maxRounds) {
        this.maxRounds = maxRounds;
    }

    public Integer getAllowPartialBid() {
        return allowPartialBid;
    }

    public void setAllowPartialBid(Integer allowPartialBid) {
        this.allowPartialBid = allowPartialBid;
    }

    public LocalDateTime getBidStartTime() {
        return bidStartTime;
    }

    public void setBidStartTime(LocalDateTime bidStartTime) {
        this.bidStartTime = bidStartTime;
    }

    public LocalDateTime getBidEndTime() {
        return bidEndTime;
    }

    public void setBidEndTime(LocalDateTime bidEndTime) {
        this.bidEndTime = bidEndTime;
    }

    public LocalDateTime getOpenBidTime() {
        return openBidTime;
    }

    public void setOpenBidTime(LocalDateTime openBidTime) {
        this.openBidTime = openBidTime;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public List<Long> getInviteSupplierIds() {
        return inviteSupplierIds;
    }

    public void setInviteSupplierIds(List<Long> inviteSupplierIds) {
        this.inviteSupplierIds = inviteSupplierIds;
    }

    public List<BidItemDTO> getItems() {
        return items;
    }

    public void setItems(List<BidItemDTO> items) {
        this.items = items;
    }

    public static class BidItemDTO {
        private Long id;

        private String materialCode;

        private String materialName;

        private String specification;

        private String unit;

        private BigDecimal quantity;

        private BigDecimal referencePrice;

        private BigDecimal referenceAmount;

        private String deliveryDate;

        private String qualityRequirement;

        private String technicalParams;

        private String remark;

        private Integer sortOrder;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getMaterialCode() {
            return materialCode;
        }

        public void setMaterialCode(String materialCode) {
            this.materialCode = materialCode;
        }

        public String getMaterialName() {
            return materialName;
        }

        public void setMaterialName(String materialName) {
            this.materialName = materialName;
        }

        public String getSpecification() {
            return specification;
        }

        public void setSpecification(String specification) {
            this.specification = specification;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public void setQuantity(BigDecimal quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getReferencePrice() {
            return referencePrice;
        }

        public void setReferencePrice(BigDecimal referencePrice) {
            this.referencePrice = referencePrice;
        }

        public BigDecimal getReferenceAmount() {
            return referenceAmount;
        }

        public void setReferenceAmount(BigDecimal referenceAmount) {
            this.referenceAmount = referenceAmount;
        }

        public String getDeliveryDate() {
            return deliveryDate;
        }

        public void setDeliveryDate(String deliveryDate) {
            this.deliveryDate = deliveryDate;
        }

        public String getQualityRequirement() {
            return qualityRequirement;
        }

        public void setQualityRequirement(String qualityRequirement) {
            this.qualityRequirement = qualityRequirement;
        }

        public String getTechnicalParams() {
            return technicalParams;
        }

        public void setTechnicalParams(String technicalParams) {
            this.technicalParams = technicalParams;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public Integer getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
        }
    }
}
