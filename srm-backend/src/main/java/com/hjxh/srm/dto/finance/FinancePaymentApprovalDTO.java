package com.hjxh.srm.dto.finance;



import lombok.Data;

/**
 * 付款审批DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinancePaymentApprovalDTO {

    private Long paymentId;

    private Integer approvalStatus;

    private String approvalOpinion;

    private String approverName;
}