package com.hjxh.srm.vo.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 付款单VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinancePaymentVO {

    private Long id;

    private String paymentCode;

    private Long supplierId;

    private String supplierName;

    private Long invoiceId;

    private String invoiceCode;

    private Long reconciliationId;

    private String reconciliationCode;

    private BigDecimal paymentAmount;

    private Integer paymentMethod;

    private String paymentMethodName;

    private String bankName;

    private String bankAccount;

    private Integer paymentStatus;

    private String paymentStatusName;

    private String paymentPurpose;

    private LocalDate expectedPayDate;

    private LocalDateTime applyTime;

    private String applyBy;

    private Integer auditStatus;

    private String auditStatusName;

    private LocalDateTime auditTime;

    private String auditBy;

    private LocalDateTime paymentTime;

    private String paymentVoucher;

    private LocalDateTime createTime;

    private String remark;

    private List<PaymentApprovalVO> approvals;

    /**
     * 付款审批VO
     */
    @Data
    public static class PaymentApprovalVO {

        private Long id;

        private Integer approvalNode;

        private Long approverId;

        private String approverName;

        private Integer approvalStatus;

        private String approvalStatusName;

        private String approvalOpinion;

        private LocalDateTime approvalTime;
    }
}