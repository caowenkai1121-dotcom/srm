package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 对账单实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_reconciliation")
public class FinanceReconciliation extends BaseEntity {

    /**
     * 对账单编号
     */
    private String reconciliationCode;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 账期开始
     */
    private LocalDate periodStart;

    /**
     * 账期结束
     */
    private LocalDate periodEnd;

    /**
     * 对账金额
     */
    private BigDecimal totalAmount;

    /**
     * 确认金额
     */
    private BigDecimal confirmedAmount;

    /**
     * 状态：1-待确认，2-已确认，3-有异议
     */
    private Integer reconciliationStatus;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 确认人
     */
    private String confirmBy;

    /**
     * 盖章文件
     */
    private String sealFile;
}