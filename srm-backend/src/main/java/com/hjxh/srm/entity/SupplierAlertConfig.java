package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 供应商预警配置实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("supplier_alert_config")
public class SupplierAlertConfig extends BaseEntity {

    /**
     * 预警类型
     */
    private String alertType;

    /**
     * 预警名称
     */
    private String alertName;

    /**
     * 预警等级：1-高 2-中 3-低
     */
    private Integer alertLevel;

    /**
     * 预警条件配置JSON
     */
    private String alertCondition;

    /**
     * 通知方式：system-系统 email-邮件 sms-短信
     */
    private String notifyType;

    /**
     * 通知人员ID列表
     */
    private String notifyUsers;

    /**
     * 通知角色列表
     */
    private String notifyRoles;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public String getAlertName() {
        return alertName;
    }

    public void setAlertName(String alertName) {
        this.alertName = alertName;
    }

    public Integer getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(Integer alertLevel) {
        this.alertLevel = alertLevel;
    }

    public String getAlertCondition() {
        return alertCondition;
    }

    public void setAlertCondition(String alertCondition) {
        this.alertCondition = alertCondition;
    }

    public String getNotifyType() {
        return notifyType;
    }

    public void setNotifyType(String notifyType) {
        this.notifyType = notifyType;
    }

    public String getNotifyUsers() {
        return notifyUsers;
    }

    public void setNotifyUsers(String notifyUsers) {
        this.notifyUsers = notifyUsers;
    }

    public String getNotifyRoles() {
        return notifyRoles;
    }

    public void setNotifyRoles(String notifyRoles) {
        this.notifyRoles = notifyRoles;
    }

    public Integer getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Integer isEnabled) {
        this.isEnabled = isEnabled;
    }
}
