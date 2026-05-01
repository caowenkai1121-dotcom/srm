package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 合同变更VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractChangeVO {

    /**
     * 变更ID
     */
    private Long id;

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 变更类型：1-金额变更，2-期限变更，3-条款变更，4-其他变更
     */
    private Integer changeType;

    /**
     * 变更类型名称
     */
    private String changeTypeName;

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
     * 变更金额差额
     */
    private BigDecimal amountDifference;

    /**
     * 变更状态：1-草稿，2-审批中，3-已通过，4-已拒��，5-已生效
     */
    private Integer changeStatus;

    /**
     * 变更状态名称
     */
    private String changeStatusName;

    /**
     * 申请人ID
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
    private LocalDateTime effectiveTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}