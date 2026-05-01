package com.hjxh.srm.dto.bidding;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 招标物料明细DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidProjectItemDTO {

    private Long id;

    private Long projectId;

    private String itemCode;

    private String itemName;

    private String specification;

    private String unit;

    private BigDecimal quantity;

    private BigDecimal estimatedPrice;

    private BigDecimal estimatedAmount;

    private LocalDate deliveryDate;

    private String qualityRequirement;

    private String technicalParams;

    private String remark;

    private Integer sortOrder;
}
