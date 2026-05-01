package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 审批节点配置实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("sourcing_approval_node")
public class SourcingApprovalNode {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 步骤序号
     */
    private Integer step;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 审批人类型：1-指定人员，2-部门负责人，3-角色
     */
    private Integer approverType;

    /**
     * 审批人ID列表(JSON)
     */
    private String approverIds;

    /**
     * 角色ID（当approver_type=3时）
     */
    private Long roleId;

    /**
     * 是否会签：0-或签，1-会签
     */
    private Integer isCounterSign;

    /**
     * 超时时间(小时)
     */
    private Integer timeoutHours;

    /**
     * 超时动作：1-自动通过，2-自动驳回，3-转交上级
     */
    private Integer timeoutAction;

    /**
     * 节点说明
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFlowId() {
        return flowId;
    }

    public void setFlowId(Long flowId) {
        this.flowId = flowId;
    }

    public Integer getStep() {
        return step;
    }

    public void setStep(Integer step) {
        this.step = step;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public Integer getApproverType() {
        return approverType;
    }

    public void setApproverType(Integer approverType) {
        this.approverType = approverType;
    }

    public String getApproverIds() {
        return approverIds;
    }

    public void setApproverIds(String approverIds) {
        this.approverIds = approverIds;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Integer getIsCounterSign() {
        return isCounterSign;
    }

    public void setIsCounterSign(Integer isCounterSign) {
        this.isCounterSign = isCounterSign;
    }

    public Integer getTimeoutHours() {
        return timeoutHours;
    }

    public void setTimeoutHours(Integer timeoutHours) {
        this.timeoutHours = timeoutHours;
    }

    public Integer getTimeoutAction() {
        return timeoutAction;
    }

    public void setTimeoutAction(Integer timeoutAction) {
        this.timeoutAction = timeoutAction;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
