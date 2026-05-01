package com.hjxh.srm.dto.purchase;




import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 发货通知DTO
 *
 * @author hjxh
 * @date 2024
 */
public class ShippingNotifyDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    private String shippingNo;

    private String logisticsCompany;

    private String logisticsNo;

    private LocalDateTime shippingDate;

    private LocalDateTime expectedArrivalDate;

    private String shippingBy;

    private String shippingRemark;

    @NotNull(message = "发货明细不能为空")
    private List<ShippingItemDTO> items;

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

    public String getShippingBy() {
        return shippingBy;
    }

    public void setShippingBy(String shippingBy) {
        this.shippingBy = shippingBy;
    }

    public String getShippingRemark() {
        return shippingRemark;
    }

    public void setShippingRemark(String shippingRemark) {
        this.shippingRemark = shippingRemark;
    }

    public List<ShippingItemDTO> getItems() {
        return items;
    }

    public void setItems(List<ShippingItemDTO> items) {
        this.items = items;
    }

    public static class ShippingItemDTO {

        @NotNull(message = "订单明细ID不能为空")
        private Long orderItemId;

        @NotNull(message = "发货数量不能为空")
        private BigDecimal shippingQuantity;

        private String batchNo;

        private Integer packageCount;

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
}