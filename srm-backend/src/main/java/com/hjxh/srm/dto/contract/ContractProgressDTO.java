package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 合同履约进度DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractProgressDTO {

    /**
     * 进度ID（修改时传入）
     */
    private Long id;

    /**
     * 合同ID
     */
    @NotNull(message = "合同ID不能为空")
    private Long contractId;

    /**
     * 进度类型：1-付款进度，2-交货进度，3-验收进度
     */
    @NotNull(message = "进度类型不能为空")
    private Integer progressType;

    /**
     * 进度名称
     */
    @NotBlank(message = "进度名称不能为空")
    private String progressName;

    /**
     * 计划金额
     */
    private BigDecimal plannedAmount;

    /**
     * 实际金额
     */
    private BigDecimal actualAmount;

    /**
     * 计划日期
     */
    private LocalDate plannedDate;

    /**
     * 实际日期
     */
    private LocalDate actualDate;

    /**
     * 进度状态：1-待执行，2-执行中，3-已完成，4-已延期
     */
    private Integer progressStatus;

    /**
     * 完成百分比
     */
    private BigDecimal completionPercent;

    /**
     * 进度说明
     */
    private String progressRemark;
}