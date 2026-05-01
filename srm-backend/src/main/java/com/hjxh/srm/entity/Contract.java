package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 合同实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("contract")
public class Contract extends BaseEntity {

    /**
     * 合同编号
     */
    private String contractCode;

    /**
     * 合同名称
     */
    private String contractName;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 合同类型：1-采购合同，2-框架协议
     */
    private Integer contractType;

    /**
     * 合同金额
     */
    private BigDecimal contractAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 签订日期
     */
    private LocalDate signDate;

    /**
     * 合同状态：1-草稿，2-审批中，3-已签订，4-执行中，5-已完成，6-已终止
     */
    private Integer contractStatus;

    /**
     * 付款方式
     */
    private String paymentMethod;

    /**
     * 交货地址
     */
    private String deliveryAddress;

    /**
     * 合同文件
     */
    private String contractFile;

    /**
     * 盖章文件
     */
    private String sealFile;

    /**
     * 关联招标项目ID
     */
    private Long projectId;

    /**
     * 招标项目编号
     */
    private String projectCode;

    /**
     * 关联寻源需求ID
     */
    private Long sourcingRequestId;

    /**
     * 备注
     */
    private String remark;

    // Getter and Setter methods
    public String getContractCode() {
        return contractCode;
    }

    public void setContractCode(String contractCode) {
        this.contractCode = contractCode;
    }

    public String getContractName() {
        return contractName;
    }

    public void setContractName(String contractName) {
        this.contractName = contractName;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Integer getContractType() {
        return contractType;
    }

    public void setContractType(Integer contractType) {
        this.contractType = contractType;
    }

    public BigDecimal getContractAmount() {
        return contractAmount;
    }

    public void setContractAmount(BigDecimal contractAmount) {
        this.contractAmount = contractAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getSignDate() {
        return signDate;
    }

    public void setSignDate(LocalDate signDate) {
        this.signDate = signDate;
    }

    public Integer getContractStatus() {
        return contractStatus;
    }

    public void setContractStatus(Integer contractStatus) {
        this.contractStatus = contractStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getContractFile() {
        return contractFile;
    }

    public void setContractFile(String contractFile) {
        this.contractFile = contractFile;
    }

    public String getSealFile() {
        return sealFile;
    }

    public void setSealFile(String sealFile) {
        this.sealFile = sealFile;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public Long getSourcingRequestId() {
        return sourcingRequestId;
    }

    public void setSourcingRequestId(Long sourcingRequestId) {
        this.sourcingRequestId = sourcingRequestId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
