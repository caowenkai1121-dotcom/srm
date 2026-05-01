package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.time.LocalDate;

/**
 * 发票查询DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceInvoiceQueryDTO {

    private String invoiceCode;

    private String invoiceNumber;

    private Long supplierId;

    private Integer invoiceType;

    private Integer verifyStatus;

    private Integer auditStatus;

    private Integer relationStatus;

    private LocalDate invoiceDateStart;

    private LocalDate invoiceDateEnd;

    private Integer page = 1;

    private Integer pageSize = 10;
}