package com.hjxh.srm.vo.contract;

import lombok.Data;

/**
 * 合同审批节点VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractApprovalNodeVO {

    /**
     * 节点ID
     */
    private Long id;

    /**
     * 配置ID
     */
    private Long configId;

    /**
     * 节点序号
     */
    private Integer nodeOrder;

    /**
     * 节点名称
     */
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
    private Integer approverType;

    /**
     * 审批人类型名称
     */
    private String approverTypeName;

    /**
     * 角色/部门ID
     */
    private Long roleOrDeptId;

    /**
     * 角色/部门名称
     */
    private String roleOrDeptName;

    /**
     * 是否必须审批：1-必须，0-可选
     */
    private Integer required;
}