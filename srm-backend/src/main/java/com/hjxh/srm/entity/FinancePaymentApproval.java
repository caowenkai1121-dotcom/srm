package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 付款审批记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_payment_approval")
public class FinancePaymentApproval extends BaseEntity {

    /**
     * 付款单ID
     */
    private Long paymentId;

    /**
     * 审批节点
     */
    private Integer approvalNode;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批状态：0-待审批，1-已通过，2-已拒绝
     */
    private Integer approvalStatus;

    /**
     * 审批意见
     */
    private String approvalOpinion;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;
}
