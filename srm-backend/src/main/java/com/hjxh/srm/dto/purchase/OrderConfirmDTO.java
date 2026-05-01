package com.hjxh.srm.dto.purchase;




import jakarta.validation.constraints.NotNull;

/**
 * 订单确认DTO
 *
 * @author hjxh
 * @date 2024
 */
public class OrderConfirmDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "确认类型不能为空")
    private Integer confirmType;

    private String confirmOpinion;

    private String confirmBy;

    private Integer confirmResult;

    private String rejectReason;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getConfirmType() {
        return confirmType;
    }

    public void setConfirmType(Integer confirmType) {
        this.confirmType = confirmType;
    }

    public String getConfirmOpinion() {
        return confirmOpinion;
    }

    public void setConfirmOpinion(String confirmOpinion) {
        this.confirmOpinion = confirmOpinion;
    }

    public String getConfirmBy() {
        return confirmBy;
    }

    public void setConfirmBy(String confirmBy) {
        this.confirmBy = confirmBy;
    }

    public Integer getConfirmResult() {
        return confirmResult;
    }

    public void setConfirmResult(Integer confirmResult) {
        this.confirmResult = confirmResult;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}
