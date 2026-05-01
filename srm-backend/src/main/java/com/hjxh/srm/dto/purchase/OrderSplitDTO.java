package com.hjxh.srm.dto.purchase;




import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单拆分DTO
 *
 * @author hjxh
 * @date 2024
 */
public class OrderSplitDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "拆分方案不能为空")
    private List<SplitPlanDTO> splitPlans;

    private String splitReason;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public List<SplitPlanDTO> getSplitPlans() {
        return splitPlans;
    }

    public void setSplitPlans(List<SplitPlanDTO> splitPlans) {
        this.splitPlans = splitPlans;
    }

    public String getSplitReason() {
        return splitReason;
    }

    public void setSplitReason(String splitReason) {
        this.splitReason = splitReason;
    }

    public static class SplitPlanDTO {

        private String deliveryDate;

        private String deliveryAddress;

        private List<SplitItemDTO> items;

        public String getDeliveryDate() {
            return deliveryDate;
        }

        public void setDeliveryDate(String deliveryDate) {
            this.deliveryDate = deliveryDate;
        }

        public String getDeliveryAddress() {
            return deliveryAddress;
        }

        public void setDeliveryAddress(String deliveryAddress) {
            this.deliveryAddress = deliveryAddress;
        }

        public List<SplitItemDTO> getItems() {
            return items;
        }

        public void setItems(List<SplitItemDTO> items) {
            this.items = items;
        }
    }

    public static class SplitItemDTO {

        @NotNull(message = "订单明细ID不能为空")
        private Long orderItemId;

        @NotNull(message = "拆分数量不能为空")
        private BigDecimal splitQuantity;

        public Long getOrderItemId() {
            return orderItemId;
        }

        public void setOrderItemId(Long orderItemId) {
            this.orderItemId = orderItemId;
        }

        public BigDecimal getSplitQuantity() {
            return splitQuantity;
        }

        public void setSplitQuantity(BigDecimal splitQuantity) {
            this.splitQuantity = splitQuantity;
        }
    }
}