package com.hjxh.srm.dto.purchase;




import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单合并DTO
 *
 * @author hjxh
 * @date 2024
 */
public class OrderMergeDTO {

    @NotNull(message = "订单ID列表不能为空")
    private List<Long> orderIds;

    private String deliveryDate;

    private String deliveryAddress;

    private String mergeReason;

    public List<Long> getOrderIds() {
        return orderIds;
    }

    public void setOrderIds(List<Long> orderIds) {
        this.orderIds = orderIds;
    }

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

    public String getMergeReason() {
        return mergeReason;
    }

    public void setMergeReason(String mergeReason) {
        this.mergeReason = mergeReason;
    }
}