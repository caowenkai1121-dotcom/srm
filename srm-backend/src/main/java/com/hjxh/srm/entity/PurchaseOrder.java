package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 采购订单实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("purchase_order")
public class PurchaseOrder extends BaseEntity {

    /**
     * 订单编号
     */
    private String orderCode;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 订单类型：1-普通订单，2-合同订单
     */
    private Integer orderType;

    /**
     * 订单金额
     */
    private BigDecimal totalAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 交货日期
     */
    private LocalDate deliveryDate;

    /**
     * 交货地址
     */
    private String deliveryAddress;

    /**
     * 订单状态：1-待确认，2-已确认，3-发货中，4-已收货，5-已完结，6-已取消
     */
    private Integer orderStatus;

    /**
     * ERP订单编号
     */
    private String erpOrderCode;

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
    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getErpOrderCode() {
        return erpOrderCode;
    }

    public void setErpOrderCode(String erpOrderCode) {
        this.erpOrderCode = erpOrderCode;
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
