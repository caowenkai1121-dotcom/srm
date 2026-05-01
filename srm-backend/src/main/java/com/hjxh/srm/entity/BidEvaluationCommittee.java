package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 评标委员会实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_evaluation_committee")
public class BidEvaluationCommittee extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 评委用户ID
     */
    private Long userId;

    /**
     * 评委姓名
     */
    private String userName;

    /**
     * 所属部门
     */
    private String department;

    /**
     * 评委角色：1-普通评委，2-组长，3-监督员
     */
    private Integer roleType;

    /**
     * 专业领域
     */
    private String expertise;

    /**
     * 是否已评标：0-否，1-是
     */
    private Integer isEvaluated;

    /**
     * 评标时间
     */
    private LocalDateTime evaluateTime;

    /**
     * 备注
     */
    private String remark;

    // Getter and Setter methods
    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getRoleType() {
        return roleType;
    }

    public void setRoleType(Integer roleType) {
        this.roleType = roleType;
    }

    public String getExpertise() {
        return expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

    public Integer getIsEvaluated() {
        return isEvaluated;
    }

    public void setIsEvaluated(Integer isEvaluated) {
        this.isEvaluated = isEvaluated;
    }

    public LocalDateTime getEvaluateTime() {
        return evaluateTime;
    }

    public void setEvaluateTime(LocalDateTime evaluateTime) {
        this.evaluateTime = evaluateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
