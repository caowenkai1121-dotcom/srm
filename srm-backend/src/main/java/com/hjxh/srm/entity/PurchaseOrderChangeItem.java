package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

/**
 * 订单变更明细实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("purchase_order_change_item")
public class PurchaseOrderChangeItem extends BaseEntity {

    /**
     * 变更记录ID
     */
    private Long changeId;

    /**
     * 订单明细ID
     */
    private Long orderItemId;

    /**
     * 原数量
     */
    private BigDecimal oldQuantity;

    /**
     * 新数量
     */
    private BigDecimal newQuantity;

    /**
     * 原单价
     */
    private BigDecimal oldUnitPrice;

    /**
     * 新单价
     */
    private BigDecimal newUnitPrice;

    /**
     * 原交货日期
     */
    private String oldDeliveryDate;

    /**
     * 新交货日期
     */
    private String newDeliveryDate;

    /**
     * 变更备注
     */
    private String remark;

    // Getter and Setter methods
    public Long getChangeId() {
        return changeId;
    }

    public void setChangeId(Long changeId) {
        this.changeId = changeId;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public BigDecimal getOldQuantity() {
        return oldQuantity;
    }

    public void setOldQuantity(BigDecimal oldQuantity) {
        this.oldQuantity = oldQuantity;
    }

    public BigDecimal getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(BigDecimal newQuantity) {
        this.newQuantity = newQuantity;
    }

    public BigDecimal getOldUnitPrice() {
        return oldUnitPrice;
    }

    public void setOldUnitPrice(BigDecimal oldUnitPrice) {
        this.oldUnitPrice = oldUnitPrice;
    }

    public BigDecimal getNewUnitPrice() {
        return newUnitPrice;
    }

    public void setNewUnitPrice(BigDecimal newUnitPrice) {
        this.newUnitPrice = newUnitPrice;
    }

    public String getOldDeliveryDate() {
        return oldDeliveryDate;
    }

    public void setOldDeliveryDate(String oldDeliveryDate) {
        this.oldDeliveryDate = oldDeliveryDate;
    }

    public String getNewDeliveryDate() {
        return newDeliveryDate;
    }

    public void setNewDeliveryDate(String newDeliveryDate) {
        this.newDeliveryDate = newDeliveryDate;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}