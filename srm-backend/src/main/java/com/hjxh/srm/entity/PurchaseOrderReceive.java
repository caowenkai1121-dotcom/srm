package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

/**
 * 收货记录实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("purchase_order_receive")
public class PurchaseOrderReceive extends BaseEntity {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 发货记录ID
     */
    private Long shippingId;

    /**
     * 收货单号
     */
    private String receiveNo;

    /**
     * 收货人
     */
    private String receiveBy;

    /**
     * 收货日期
     */
    private String receiveTime;

    /**
     * 收货仓库
     */
    private String warehouse;

    /**
     * 收货状态：1-部分收货，2-全部收货
     */
    private Integer receiveStatus;

    /**
     * 备注
     */
    private String remark;

    // Getter and Setter methods
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getShippingId() {
        return shippingId;
    }

    public void setShippingId(Long shippingId) {
        this.shippingId = shippingId;
    }

    public String getReceiveNo() {
        return receiveNo;
    }

    public void setReceiveNo(String receiveNo) {
        this.receiveNo = receiveNo;
    }

    public String getReceiveBy() {
        return receiveBy;
    }

    public void setReceiveBy(String receiveBy) {
        this.receiveBy = receiveBy;
    }

    public String getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(String receiveTime) {
        this.receiveTime = receiveTime;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(String warehouse) {
        this.warehouse = warehouse;
    }

    public Integer getReceiveStatus() {
        return receiveStatus;
    }

    public void setReceiveStatus(Integer receiveStatus) {
        this.receiveStatus = receiveStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}