package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 合同履约进度实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_progress")
public class ContractProgress extends BaseEntity {

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 进度类型：1-付款进度，2-交货进度，3-验收进度
     */
    private Integer progressType;

    /**
     * 进度名称
     */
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