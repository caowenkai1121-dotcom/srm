package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 合同变更DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractChangeDTO {

    /**
     * 变更ID（修改时传入）
     */
    private Long id;

    /**
     * 合同ID
     */
    @NotNull(message = "合同ID不能为空")
    private Long contractId;

    /**
     * 变更类型：1-金额变更，2-期限变更，3-条款变更，4-其他变更
     */
    @NotNull(message = "变更类型不能为空")
    private Integer changeType;

    /**
     * 变更原因
     */
    @NotBlank(message = "变更原因不能为空")
    private String changeReason;

    /**
     * 新金额
     */
    private BigDecimal newAmount;

    /**
     * 新的开始日期
     */
    private java.time.LocalDate newStartDate;

    /**
     * 新的结束日期
     */
    private java.time.LocalDate newEndDate;

    /**
     * 变更文件
     */
    private String changeFile;

    /**
     * 备注
     */
    private String remark;
}