package com.hjxh.srm.dto.bidding;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 投标物料明细DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidTenderItemDTO {

    private Long projectItemId;

    private String itemCode;

    private String itemName;

    private String specification;

    private String unit;

    private BigDecimal quantity;

    private BigDecimal unitPrice;

    private BigDecimal amount;

    private BigDecimal taxRate;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private LocalDate deliveryDate;

    private Integer deliveryDays;

    private String brand;

    private String origin;

    private String qualityCommitment;

    private String remark;
}
