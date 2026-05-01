package com.hjxh.srm.dto.purchase;




import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 订单变更DTO
 *
 * @author hjxh
 * @date 2024
 */
public class OrderChangeDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "变更类型不能为空")
    private Integer changeType;

    private String changeReason;

    private List<ChangeItemDTO> changeItems;

    private LocalDate newDeliveryDate;

    private String newDeliveryAddress;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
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

    public List<ChangeItemDTO> getChangeItems() {
        return changeItems;
    }

    public void setChangeItems(List<ChangeItemDTO> changeItems) {
        this.changeItems = changeItems;
    }

    public LocalDate getNewDeliveryDate() {
        return newDeliveryDate;
    }

    public void setNewDeliveryDate(LocalDate newDeliveryDate) {
        this.newDeliveryDate = newDeliveryDate;
    }

    public String getNewDeliveryAddress() {
        return newDeliveryAddress;
    }

    public void setNewDeliveryAddress(String newDeliveryAddress) {
        this.newDeliveryAddress = newDeliveryAddress;
    }

    public static class ChangeItemDTO {

        private Long orderItemId;

        private BigDecimal oldQuantity;

        private BigDecimal newQuantity;

        private BigDecimal oldUnitPrice;

        private BigDecimal newUnitPrice;

        private LocalDate oldDeliveryDate;

        private LocalDate newDeliveryDate;

        private String remark;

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

        public LocalDate getOldDeliveryDate() {
            return oldDeliveryDate;
        }

        public void setOldDeliveryDate(LocalDate oldDeliveryDate) {
            this.oldDeliveryDate = oldDeliveryDate;
        }

        public LocalDate getNewDeliveryDate() {
            return newDeliveryDate;
        }

        public void setNewDeliveryDate(LocalDate newDeliveryDate) {
            this.newDeliveryDate = newDeliveryDate;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
}