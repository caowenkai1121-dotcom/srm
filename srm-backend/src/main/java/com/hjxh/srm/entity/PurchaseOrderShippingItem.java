package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

/**
 * 发货明细实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("purchase_order_shipping_item")
public class PurchaseOrderShippingItem extends BaseEntity {

    /**
     * 发货记录ID
     */
    private Long shippingId;

    /**
     * 订单明细ID
     */
    private Long orderItemId;

    /**
     * 发货数量
     */
    private BigDecimal shippingQuantity;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 包装数量
     */
    private Integer packageCount;

    // Getter and Setter methods
    public Long getShippingId() {
        return shippingId;
    }

    public void setShippingId(Long shippingId) {
        this.shippingId = shippingId;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public BigDecimal getShippingQuantity() {
        return shippingQuantity;
    }

    public void setShippingQuantity(BigDecimal shippingQuantity) {
        this.shippingQuantity = shippingQuantity;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public Integer getPackageCount() {
        return packageCount;
    }

    public void setPackageCount(Integer packageCount) {
        this.packageCount = packageCount;
    }
}