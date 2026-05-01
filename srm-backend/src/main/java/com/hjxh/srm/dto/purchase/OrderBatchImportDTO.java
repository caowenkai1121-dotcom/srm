package com.hjxh.srm.dto.purchase;




import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 订单批量导入DTO
 *
 * @author hjxh
 * @date 2024
 */
public class OrderBatchImportDTO {

    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    private Long contractId;

    private Integer orderType;

    private String deliveryAddress;

    private String remark;

    @NotNull(message = "订单明细不能为空")
    private List<OrderImportItemDTO> items;

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<OrderImportItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderImportItemDTO> items) {
        this.items = items;
    }

    public static class OrderImportItemDTO {

        private String materialCode;

        private String materialName;

        private String specification;

        private String unit;

        private BigDecimal quantity;

        private BigDecimal unitPrice;

        private LocalDate deliveryDate;

        private String erpMaterialCode;

        public String getMaterialCode() {
            return materialCode;
        }

        public void setMaterialCode(String materialCode) {
            this.materialCode = materialCode;
        }

        public String getMaterialName() {
            return materialName;
        }

        public void setMaterialName(String materialName) {
            this.materialName = materialName;
        }

        public String getSpecification() {
            return specification;
        }

        public void setSpecification(String specification) {
            this.specification = specification;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public void setQuantity(BigDecimal quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }

        public LocalDate getDeliveryDate() {
            return deliveryDate;
        }

        public void setDeliveryDate(LocalDate deliveryDate) {
            this.deliveryDate = deliveryDate;
        }

        public String getErpMaterialCode() {
            return erpMaterialCode;
        }

        public void setErpMaterialCode(String erpMaterialCode) {
            this.erpMaterialCode = erpMaterialCode;
        }
    }
}
