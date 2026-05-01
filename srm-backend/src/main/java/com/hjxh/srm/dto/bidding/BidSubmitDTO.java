package com.hjxh.srm.dto.bidding;




import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 投标提交DTO
 *
 * @author hjxh
 * @date 2024
 */
public class BidSubmitDTO {

    private BigDecimal totalAmount;

    private Integer validDays;

    private Integer deliveryDays;

    private String remark;

    private List<BidQuoteItemDTO> items;

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getValidDays() {
        return validDays;
    }

    public void setValidDays(Integer validDays) {
        this.validDays = validDays;
    }

    public Integer getDeliveryDays() {
        return deliveryDays;
    }

    public void setDeliveryDays(Integer deliveryDays) {
        this.deliveryDays = deliveryDays;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<BidQuoteItemDTO> getItems() {
        return items;
    }

    public void setItems(List<BidQuoteItemDTO> items) {
        this.items = items;
    }

    public static class BidQuoteItemDTO {
        private Long bidItemId;

        private String materialName;

        @NotNull(message = "报价不能为空")
        private BigDecimal quotePrice;

        public Long getBidItemId() {
            return bidItemId;
        }

        public void setBidItemId(Long bidItemId) {
            this.bidItemId = bidItemId;
        }

        public String getMaterialName() {
            return materialName;
        }

        public void setMaterialName(String materialName) {
            this.materialName = materialName;
        }

        public BigDecimal getQuotePrice() {
            return quotePrice;
        }

        public void setQuotePrice(BigDecimal quotePrice) {
            this.quotePrice = quotePrice;
        }
    }
}
