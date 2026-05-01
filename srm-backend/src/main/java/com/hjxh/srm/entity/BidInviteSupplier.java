package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 招标邀请供应商实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_invite_supplier")
public class BidInviteSupplier extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 邀请状态：0-待发送，1-已发送，2-已接受，3-已拒绝
     */
    private Integer inviteStatus;

    /**
     * 邀请时间
     */
    private LocalDateTime inviteTime;

    /**
     * 接受时间
     */
    private LocalDateTime acceptTime;

    /**
     * 拒绝原因
     */
    private String refuseReason;

    /**
     * 是否投标：0-否，1-是
     */
    private Integer isBid;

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

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public Integer getInviteStatus() {
        return inviteStatus;
    }

    public void setInviteStatus(Integer inviteStatus) {
        this.inviteStatus = inviteStatus;
    }

    public LocalDateTime getInviteTime() {
        return inviteTime;
    }

    public void setInviteTime(LocalDateTime inviteTime) {
        this.inviteTime = inviteTime;
    }

    public LocalDateTime getAcceptTime() {
        return acceptTime;
    }

    public void setAcceptTime(LocalDateTime acceptTime) {
        this.acceptTime = acceptTime;
    }

    public String getRefuseReason() {
        return refuseReason;
    }

    public void setRefuseReason(String refuseReason) {
        this.refuseReason = refuseReason;
    }

    public Integer getIsBid() {
        return isBid;
    }

    public void setIsBid(Integer isBid) {
        this.isBid = isBid;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
