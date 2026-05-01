package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.time.LocalDate;

/**
 * 付款查询DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinancePaymentQueryDTO {

    private String paymentCode;

    private Long supplierId;

    private Integer paymentStatus;

    private Integer auditStatus;

    private Integer paymentMethod;

    private LocalDate applyDateStart;

    private LocalDate applyDateEnd;

    private Integer page = 1;

    private Integer pageSize = 10;
}