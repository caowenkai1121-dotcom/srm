package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 合同审批节点DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractApprovalNodeDTO {

    /**
     * 节点ID（修改时传入）
     */
    private Long id;

    /**
     * 节点序号
     */
    @NotNull(message = "节点序号不能为空")
    private Integer nodeOrder;

    /**
     * 节点名称
     */
    @NotBlank(message = "节点名称不能为空")
    private String nodeName;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批人类型：1-指定人员，2-部门负责人，3-角色审批
     */
    @NotNull(message = "审批人类型不能为空")
    private Integer approverType;

    /**
     * 角色/部门ID
     */
    private Long roleOrDeptId;

    /**
     * 是否必须审批：1-必须，0-可选
     */
    private Integer required;
}