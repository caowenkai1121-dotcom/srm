package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 合同审批VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractApprovalVO {

    /**
     * 审批记录ID
     */
    private Long id;

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 审批节点序号
     */
    private Integer nodeOrder;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批状态：1-待审批，2-已通过，3-已拒绝
     */
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    private String approvalStatusName;

    /**
     * 审批意见
     */
    private String approvalRemark;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}