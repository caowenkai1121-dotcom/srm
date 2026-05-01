package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

/**
 * 订单变更记录实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("purchase_order_change")
public class PurchaseOrderChange extends BaseEntity {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 变更单号
     */
    private String changeNo;

    /**
     * 变更类型：1-数量变更，2-价格变更，3-交期变更，4-物料变更
     */
    private Integer changeType;

    /**
     * 变更原因
     */
    private String changeReason;

    /**
     * 变更状态：1-待确认，2-已确认，3-已拒绝
     */
    private Integer changeStatus;

    /**
     * 变更前金额
     */
    private BigDecimal oldAmount;

    /**
     * 变更后金额
     */
    private BigDecimal newAmount;

    /**
     * 变更前交货日期
     */
    private String oldDeliveryDate;

    /**
     * 变更后交货日期
     */
    private String newDeliveryDate;

    /**
     * 申请人
     */
    private String applyBy;

    /**
     * 确认人
     */
    private String confirmBy;

    /**
     * 确认时间
     */
    private String confirmTime;

    /**
     * 拒绝原因
     */
    private String rejectReason;

    // Getter and Setter methods
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getChangeNo() {
        return changeNo;
    }

    public void setChangeNo(String changeNo) {
        this.changeNo = changeNo;
    }

    public Integer getChangeType() {
        return changeType;
    }

    public void setChangeType(Integer changeType) {
        this.changeType = changeType;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public Integer getChangeStatus() {
        return changeStatus;
    }

    public void setChangeStatus(Integer changeStatus) {
        this.changeStatus = changeStatus;
    }

    public BigDecimal getOldAmount() {
        return oldAmount;
    }

    public void setOldAmount(BigDecimal oldAmount) {
        this.oldAmount = oldAmount;
    }

    public BigDecimal getNewAmount() {
        return newAmount;
    }

    public void setNewAmount(BigDecimal newAmount) {
        this.newAmount = newAmount;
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

    public String getApplyBy() {
        return applyBy;
    }

    public void setApplyBy(String applyBy) {
        this.applyBy = applyBy;
    }

    public String getConfirmBy() {
        return confirmBy;
    }

    public void setConfirmBy(String confirmBy) {
        this.confirmBy = confirmBy;
    }

    public String getConfirmTime() {
        return confirmTime;
    }

    public void setConfirmTime(String confirmTime) {
        this.confirmTime = confirmTime;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}