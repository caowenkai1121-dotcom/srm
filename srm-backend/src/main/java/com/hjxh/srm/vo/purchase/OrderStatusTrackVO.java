package com.hjxh.srm.vo.purchase;




import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单状态跟踪VO
 *
 * @author hjxh
 * @date 2024
 */
public class OrderStatusTrackVO {

    private Long orderId;

    private String orderCode;

    private Integer currentStatus;

    private String currentStatusName;

    private String supplierName;

    private List<StatusRecordVO> statusRecords;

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

    public Integer getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(Integer currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getCurrentStatusName() {
        return currentStatusName;
    }

    public void setCurrentStatusName(String currentStatusName) {
        this.currentStatusName = currentStatusName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public List<StatusRecordVO> getStatusRecords() {
        return statusRecords;
    }

    public void setStatusRecords(List<StatusRecordVO> statusRecords) {
        this.statusRecords = statusRecords;
    }

    public static class StatusRecordVO {

        private Long id;

        private Integer status;

        private String statusName;

        private String operationType;

        private String operator;

        private LocalDateTime operationTime;

        private String remark;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public String getStatusName() {
            return statusName;
        }

        public void setStatusName(String statusName) {
            this.statusName = statusName;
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

        public LocalDateTime getOperationTime() {
            return operationTime;
        }

        public void setOperationTime(LocalDateTime operationTime) {
            this.operationTime = operationTime;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
}