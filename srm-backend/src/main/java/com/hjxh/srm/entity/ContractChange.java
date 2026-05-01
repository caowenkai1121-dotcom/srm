package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 合同变更记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_change")
public class ContractChange extends BaseEntity {

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 变更类型：1-金额变更，2-期限变更，3-条款变更，4-其他变更
     */
    private Integer changeType;

    /**
     * 变更申请编号
     */
    private String changeCode;

    /**
     * 变更原因
     */
    private String changeReason;

    /**
     * 原金额
     */
    private BigDecimal originalAmount;

    /**
     * 新金额
     */
    private BigDecimal newAmount;

    /**
     * 变更状态：1-草稿，2-审批中，3-已通过，4-已拒绝，5-已生效
     */
    private Integer changeStatus;

    /**
     * 申请人工号
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 审批意见
     */
    private String approvalRemark;

    /**
     * 变更生效时间
     */
    private java.time.LocalDateTime effectiveTime;
}