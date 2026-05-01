package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.math.BigDecimal;

/**
 * 差异处理DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceDiffHandleDTO {

    private Long reconciliationId;

    private Long detailId;

    private Integer diffType;

    private BigDecimal diffAmount;

    private Integer handleType;

    private String handleRemark;

    private String handleBy;
}