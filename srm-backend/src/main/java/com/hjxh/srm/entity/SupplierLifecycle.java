package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 供应商生命周期记录实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("supplier_lifecycle")
public class SupplierLifecycle extends BaseEntity {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 阶段：register-注册 potential-潜在 approved-准入 qualified-合格 core-核心 strategic-战略 eliminated-淘汰
     */
    private String stage;

    /**
     * 原阶段
     */
    private String fromStage;

    /**
     * 目标阶段
     */
    private String toStage;

    /**
     * 操作类型：create-创建 submit-提交审批 approve-审批通过 reject-审批拒绝 level_change-等级变更 status_change-状态变更 blacklist-加入黑名单 remove_blacklist-解除黑名单
     */
    private String operateType;

    /**
     * 操作内容描述
     */
    private String operateContent;

    /**
     * 变更原因
     */
    private String changeReason;

    /**
     * 变更类型：upgrade-升级 downgrade-降级 maintain-保持
     */
    private String changeType;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 操作时间
     */
    private LocalDateTime operateTime;

    /**
     * 备注
     */
    private String remark;

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getFromStage() {
        return fromStage;
    }

    public void setFromStage(String fromStage) {
        this.fromStage = fromStage;
    }

    public String getToStage() {
        return toStage;
    }

    public void setToStage(String toStage) {
        this.toStage = toStage;
    }

    public String getOperateType() {
        return operateType;
    }

    public void setOperateType(String operateType) {
        this.operateType = operateType;
    }

    public String getOperateContent() {
        return operateContent;
    }

    public void setOperateContent(String operateContent) {
        this.operateContent = operateContent;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public LocalDateTime getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(LocalDateTime operateTime) {
        this.operateTime = operateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
