package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发货通知实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("purchase_order_shipping")
public class PurchaseOrderShipping extends BaseEntity {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 发货单号
     */
    private String shippingNo;

    /**
     * 物流公司
     */
    private String logisticsCompany;

    /**
     * 物流单号
     */
    private String logisticsNo;

    /**
     * 发货日期
     */
    private LocalDateTime shippingDate;

    /**
     * 预计到达日期
     */
    private LocalDateTime expectedArrivalDate;

    /**
     * 实际到达日期
     */
    private LocalDateTime actualArrivalDate;

    /**
     * 发货人
     */
    private String shippingBy;

    /**
     * 发货状态：1-已发货，2-运输中，3-已到达
     */
    private Integer shippingStatus;

    /**
     * 发货备注
     */
    private String shippingRemark;

    // Getter and Setter methods
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getShippingNo() {
        return shippingNo;
    }

    public void setShippingNo(String shippingNo) {
        this.shippingNo = shippingNo;
    }

    public String getLogisticsCompany() {
        return logisticsCompany;
    }

    public void setLogisticsCompany(String logisticsCompany) {
        this.logisticsCompany = logisticsCompany;
    }

    public String getLogisticsNo() {
        return logisticsNo;
    }

    public void setLogisticsNo(String logisticsNo) {
        this.logisticsNo = logisticsNo;
    }

    public LocalDateTime getShippingDate() {
        return shippingDate;
    }

    public void setShippingDate(LocalDateTime shippingDate) {
        this.shippingDate = shippingDate;
    }

    public LocalDateTime getExpectedArrivalDate() {
        return expectedArrivalDate;
    }

    public void setExpectedArrivalDate(LocalDateTime expectedArrivalDate) {
        this.expectedArrivalDate = expectedArrivalDate;
    }

    public LocalDateTime getActualArrivalDate() {
        return actualArrivalDate;
    }

    public void setActualArrivalDate(LocalDateTime actualArrivalDate) {
        this.actualArrivalDate = actualArrivalDate;
    }

    public String getShippingBy() {
        return shippingBy;
    }

    public void setShippingBy(String shippingBy) {
        this.shippingBy = shippingBy;
    }

    public Integer getShippingStatus() {
        return shippingStatus;
    }

    public void setShippingStatus(Integer shippingStatus) {
        this.shippingStatus = shippingStatus;
    }

    public String getShippingRemark() {
        return shippingRemark;
    }

    public void setShippingRemark(String shippingRemark) {
        this.shippingRemark = shippingRemark;
    }
}