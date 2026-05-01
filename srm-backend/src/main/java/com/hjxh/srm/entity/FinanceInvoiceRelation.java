package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 发票勾稽关联实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_invoice_relation")
public class FinanceInvoiceRelation extends BaseEntity {

    /**
     * 发票ID
     */
    private Long invoiceId;

    /**
     * 关联类型：1-对账单，2-付款单，3-采购订单
     */
    private Integer relationType;

    /**
     * 关联业务ID
     */
    private Long relationId;

    /**
     * 关联业务编号
     */
    private String relationCode;

    /**
     * 关联金额
     */
    private java.math.BigDecimal relationAmount;

    /**
     * 勾稽状态：0-待确认，1-已确认
     */
    private Integer relationStatus;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 确认人
     */
    private String confirmBy;
}
