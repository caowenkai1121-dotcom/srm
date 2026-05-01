package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 合同审批记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_approval")
public class ContractApproval extends BaseEntity {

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
     * 审批意见
     */
    private String approvalRemark;

    /**
     * 审批时间
     */
    private java.time.LocalDateTime approvalTime;
}