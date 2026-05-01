package com.hjxh.srm.dto.bidding;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 定标DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidAwardDTO {

    /**
     * 中标供应商ID
     */
    private Long supplierId;

    /**
     * 中标金额
     */
    private BigDecimal awardAmount;

    /**
     * 定标理由
     */
    private String awardReason;
}
