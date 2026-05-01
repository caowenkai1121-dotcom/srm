package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 付款单实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_payment")
public class FinancePayment extends BaseEntity {

    /**
     * 付款单编号
     */
    private String paymentCode;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 发票ID
     */
    private Long invoiceId;

    /**
     * 关联对账单ID
     */
    private Long reconciliationId;

    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 付款方式：1-银行转账，2-承兑汇票，3-现金
     */
    private Integer paymentMethod;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 付款用途
     */
    private String paymentPurpose;

    /**
     * 期望付款日期
     */
    private LocalDate expectedPayDate;

    /**
     * 付款状态：1-待付款，2-付款中，3-已付款，4-已拒绝
     */
    private Integer paymentStatus;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 申请人
     */
    private String applyBy;

    /**
     * 审核状态：0-待审核，1-已通过，2-已拒绝
     */
    private Integer auditStatus;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核人
     */
    private String auditBy;

    /**
     * 付款时间
     */
    private LocalDateTime paymentTime;

    /**
     * 付款凭证
     */
    private String paymentVoucher;
}