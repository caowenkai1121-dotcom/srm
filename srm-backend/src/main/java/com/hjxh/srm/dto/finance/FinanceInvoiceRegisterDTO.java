package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 发票登记DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceInvoiceRegisterDTO {

    private String invoiceNumber;

    private Integer invoiceType;

    private Long supplierId;

    private BigDecimal invoiceAmount;

    private BigDecimal taxAmount;

    private LocalDate invoiceDate;

    private String invoiceCodeNum;

    private String checkCode;

    private String buyerName;

    private String buyerTaxNumber;

    private String sellerName;

    private String sellerTaxNumber;

    private String invoiceFile;

    private String remark;
}