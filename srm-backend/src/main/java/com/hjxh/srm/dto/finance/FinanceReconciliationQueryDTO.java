package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.time.LocalDate;

/**
 * 对账单查询DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceReconciliationQueryDTO {

    private String reconciliationCode;

    private Long supplierId;

    private Integer reconciliationStatus;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private Integer page = 1;

    private Integer pageSize = 10;
}