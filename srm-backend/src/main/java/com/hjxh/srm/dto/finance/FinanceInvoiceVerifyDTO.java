package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.math.BigDecimal;

/**
 * 发票验真DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceInvoiceVerifyDTO {

    private Long invoiceId;

    private String invoiceNumber;

    private String invoiceCodeNum;

    private String checkCode;

    private String invoiceDate;

    private BigDecimal amount;

    private String verifyCode;
}