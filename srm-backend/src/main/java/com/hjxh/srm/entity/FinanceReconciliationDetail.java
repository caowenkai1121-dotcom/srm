package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 对账单明细实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_reconciliation_detail")
public class FinanceReconciliationDetail extends BaseEntity {

    /**
     * 对账单ID
     */
    private Long reconciliationId;

    /**
     * 采购订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderCode;

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 已付款金额
     */
    private BigDecimal paidAmount;

    /**
     * 本次对账金额
     */
    private BigDecimal reconcileAmount;

    /**
     * 差异金额
     */
    private BigDecimal diffAmount;

    /**
     * 差异类型：0-无差异，1-金额差异，2-数量差异，3-其他
     */
    private Integer diffType;

    /**
     * 差异说明
     */
    private String diffRemark;

    /**
     * 处理状态：0-待处理，1-已处理
     */
    private Integer handleStatus;

    /**
     * 处理结果
     */
    private String handleResult;
}
