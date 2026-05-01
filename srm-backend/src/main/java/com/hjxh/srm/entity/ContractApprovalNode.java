package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 合同审批节点配置实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_approval_node")
public class ContractApprovalNode extends BaseEntity {

    /**
     * 审批配置ID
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
     * 角色/部门ID（当approverType为2或3时使用）
     */
    private Long roleOrDeptId;

    /**
     * 是否必须审批：1-必须，0-可选
     */
    private Integer required;
}