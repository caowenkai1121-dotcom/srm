package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 合同审批DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractApprovalDTO {

    /**
     * 合同ID
     */
    @NotNull(message = "合同ID不能为空")
    private Long contractId;

    /**
     * 审批状态：2-通过，3-拒绝
     */
    @NotNull(message = "审批状态不能为空")
    private Integer approvalStatus;

    /**
     * 审批意见
     */
    private String approvalRemark;

    /**
     * 审批人ID
     */
    private Long approverId;
}