package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 订单状态跟踪记录实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("purchase_order_status_log")
public class PurchaseOrderStatusLog extends BaseEntity {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 操作类型
     */
    private String operationType;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 操作时间
     */
    private String operationTime;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(String operationTime) {
        this.operationTime = operationTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}