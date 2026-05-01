package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 招标项目实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("bid_project")
public class BidProject extends BaseEntity {

    /**
     * 项目编号
     */
    private String projectCode;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 品类ID
     */
    private Long categoryId;

    /**
     * 招标类型：1-公开招标，2-邀请招标，3-线上定价
     */
    private Integer bidType;

    /**
     * 采购类型：1-物资采购，2-工程采购，3-服务采购
     */
    private Integer procurementType;

    /**
     * 采购方式：1-公开招标，2-邀请招标，3-竞争性谈判，4-询价采购，5-单一来源
     */
    private Integer procurementMethod;

    /**
     * 评标方法：1-综合评分法，2-最低价中标法，3-性价比法
     */
    private Integer evaluationMethod;

    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 是否需要保证金：0-否，1-是
     */
    private Integer bondRequired;

    /**
     * 保证金金额
     */
    private BigDecimal bondAmount;

    /**
     * 保证金截止时间
     */
    private LocalDateTime bondDeadline;

    /**
     * 最大报价轮次
     */
    private Integer maxRounds;

    /**
     * 当前报价轮次
     */
    private Integer currentRound;

    /**
     * 是否允许分项投标：0-否，1-是
     */
    private Integer allowPartialBid;

    /**
     * 开始时间
     */
    private LocalDateTime bidStartTime;

    /**
     * 截止时间
     */
    private LocalDateTime bidEndTime;

    /**
     * 开标时间
     */
    private LocalDateTime openBidTime;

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
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 项目状态：1-草稿，2-发布中，3-开标中，4-评标中，5-已定标，6-已流标
     */
    private Integer projectStatus;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 技术要求
     */
    private String requirements;

    /**
     * 邀请供应商数量
     */
    private Integer invitedSupplierCount;

    /**
     * 已投标供应商数量
     */
    private Integer submittedSupplierCount;

    /**
     * 最低投标金额
     */
    private BigDecimal lowestBidAmount;

    /**
     * 最高投标金额
     */
    private BigDecimal highestBidAmount;

    /**
     * 中标供应商ID
     */
    private Long winningSupplierId;

    /**
     * 中标金额
     */
    private BigDecimal winningAmount;

    /**
     * 审批状态：0-未提交，1-审批中，2-审批通过，3-审批驳回
     */
    private Integer flowStatus;

    /**
     * 审批流程实例ID
     */
    private String flowInstanceId;

    /**
     * 组织机构ID
     */
    private Long orgId;

    /**
     * 关联寻源需求ID
     */
    private Long sourcingRequestId;

    /**
     * 寻源需求编号
     */
    private String sourcingRequestCode;

    /**
     * 关联合同ID
     */
    private Long contractId;

    /**
     * 合同编号
     */
    private String contractCode;

    /**
     * 关联采购订单ID
     */
    private Long orderId;

    /**
     * 采购订单编号
     */
    private String orderCode;

    // Getter and Setter methods
    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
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

    public Integer getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(Integer currentRound) {
        this.currentRound = currentRound;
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

    public Integer getProjectStatus() {
        return projectStatus;
    }

    public void setProjectStatus(Integer projectStatus) {
        this.projectStatus = projectStatus;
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

    public Integer getInvitedSupplierCount() {
        return invitedSupplierCount;
    }

    public void setInvitedSupplierCount(Integer invitedSupplierCount) {
        this.invitedSupplierCount = invitedSupplierCount;
    }

    public Integer getSubmittedSupplierCount() {
        return submittedSupplierCount;
    }

    public void setSubmittedSupplierCount(Integer submittedSupplierCount) {
        this.submittedSupplierCount = submittedSupplierCount;
    }

    public BigDecimal getLowestBidAmount() {
        return lowestBidAmount;
    }

    public void setLowestBidAmount(BigDecimal lowestBidAmount) {
        this.lowestBidAmount = lowestBidAmount;
    }

    public BigDecimal getHighestBidAmount() {
        return highestBidAmount;
    }

    public void setHighestBidAmount(BigDecimal highestBidAmount) {
        this.highestBidAmount = highestBidAmount;
    }

    public Long getWinningSupplierId() {
        return winningSupplierId;
    }

    public void setWinningSupplierId(Long winningSupplierId) {
        this.winningSupplierId = winningSupplierId;
    }

    public BigDecimal getWinningAmount() {
        return winningAmount;
    }

    public void setWinningAmount(BigDecimal winningAmount) {
        this.winningAmount = winningAmount;
    }

    public Integer getFlowStatus() {
        return flowStatus;
    }

    public void setFlowStatus(Integer flowStatus) {
        this.flowStatus = flowStatus;
    }

    public String getFlowInstanceId() {
        return flowInstanceId;
    }

    public void setFlowInstanceId(String flowInstanceId) {
        this.flowInstanceId = flowInstanceId;
    }

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public Long getSourcingRequestId() {
        return sourcingRequestId;
    }

    public void setSourcingRequestId(Long sourcingRequestId) {
        this.sourcingRequestId = sourcingRequestId;
    }

    public String getSourcingRequestCode() {
        return sourcingRequestCode;
    }

    public void setSourcingRequestCode(String sourcingRequestCode) {
        this.sourcingRequestCode = sourcingRequestCode;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getContractCode() {
        return contractCode;
    }

    public void setContractCode(String contractCode) {
        this.contractCode = contractCode;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }
}
