package com.hjxh.srm.dto.purchase;




import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单收货DTO
 *
 * @author hjxh
 * @date 2024
 */
public class OrderReceiveDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "收货明细不能为空")
    private List<ReceiveItemDTO> items;

    private String receiveBy;

    private LocalDateTime receiveTime;

    private String warehouse;

    private String remark;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public List<ReceiveItemDTO> getItems() {
        return items;
    }

    public void setItems(List<ReceiveItemDTO> items) {
        this.items = items;
    }

    public String getReceiveBy() {
        return receiveBy;
    }

    public void setReceiveBy(String receiveBy) {
        this.receiveBy = receiveBy;
    }

    public LocalDateTime getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(LocalDateTime receiveTime) {
        this.receiveTime = receiveTime;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(String warehouse) {
        this.warehouse = warehouse;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public static class ReceiveItemDTO {

        @NotNull(message = "订单明细ID不能为空")
        private Long orderItemId;

        @NotNull(message = "收货数量不能为空")
        private BigDecimal receiveQuantity;

        private BigDecimal qualifiedQuantity;

        private BigDecimal unqualifiedQuantity;

        private String unqualifiedReason;

        private String batchNo;

        public Long getOrderItemId() {
            return orderItemId;
        }

        public void setOrderItemId(Long orderItemId) {
            this.orderItemId = orderItemId;
        }

        public BigDecimal getReceiveQuantity() {
            return receiveQuantity;
        }

        public void setReceiveQuantity(BigDecimal receiveQuantity) {
            this.receiveQuantity = receiveQuantity;
        }

        public BigDecimal getQualifiedQuantity() {
            return qualifiedQuantity;
        }

        public void setQualifiedQuantity(BigDecimal qualifiedQuantity) {
            this.qualifiedQuantity = qualifiedQuantity;
        }

        public BigDecimal getUnqualifiedQuantity() {
            return unqualifiedQuantity;
        }

        public void setUnqualifiedQuantity(BigDecimal unqualifiedQuantity) {
            this.unqualifiedQuantity = unqualifiedQuantity;
        }

        public String getUnqualifiedReason() {
            return unqualifiedReason;
        }

        public void setUnqualifiedReason(String unqualifiedReason) {
            this.unqualifiedReason = unqualifiedReason;
        }

        public String getBatchNo() {
            return batchNo;
        }

        public void setBatchNo(String batchNo) {
            this.batchNo = batchNo;
        }
    }
}
