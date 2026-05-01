package com.hjxh.srm.vo.finance;



import lombok.Data;

import java.math.BigDecimal;

/**
 * 发票验真结果VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceInvoiceVerifyResultVO {

    private Boolean verified;

    private String invoiceNumber;

    private String invoiceCodeNum;

    private String invoiceType;

    private String invoiceDate;

    private String buyerName;

    private String buyerTaxNumber;

    private String sellerName;

    private String sellerTaxNumber;

    private BigDecimal amount;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private String checkCode;

    private Integer verifyStatus;

    private String verifyMessage;

    private String verifyDetail;
}