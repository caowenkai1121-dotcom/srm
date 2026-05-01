package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发票实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_invoice")
public class FinanceInvoice extends BaseEntity {

    /**
     * 发票编号
     */
    private String invoiceCode;

    /**
     * 发票号码
     */
    private String invoiceNumber;

    /**
     * 发票代码
     */
    private String invoiceCodeNum;

    /**
     * 发票类型：1-增值税专用发票，2-增值税普通发票
     */
    private Integer invoiceType;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 对账单ID
     */
    private Long reconciliationId;

    /**
     * 发票金额
     */
    private BigDecimal invoiceAmount;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 开票日期
     */
    private LocalDate invoiceDate;

    /**
     * 发票文件
     */
    private String invoiceFile;

    /**
     * 校验码
     */
    private String checkCode;

    /**
     * 购买方名称
     */
    private String buyerName;

    /**
     * 购买方税号
     */
    private String buyerTaxNumber;

    /**
     * 销售方名称
     */
    private String sellerName;

    /**
     * 销售方税号
     */
    private String sellerTaxNumber;

    /**
     * 校验状态：0-待校验，1-校验通过，2-校验失败
     */
    private Integer verifyStatus;

    /**
     * 校验结果
     */
    private String verifyResult;

    /**
     * 校验时间
     */
    private LocalDateTime verifyTime;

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
     * 勾稽状态：0-未勾稽，1-部分勾稽，2-全部勾稽
     */
    private Integer relationStatus;
}