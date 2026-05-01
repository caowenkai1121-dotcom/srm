package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 付款申请DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinancePaymentApplyDTO {

    private Long supplierId;

    private BigDecimal paymentAmount;

    private Integer paymentMethod;

    private String bankName;

    private String bankAccount;

    private List<Long> invoiceIds;

    private Long reconciliationId;

    private String paymentPurpose;

    private java.time.LocalDate expectedPayDate;

    private String applyBy;

    private String remark;
}