package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 询价邀请供应商实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("sourcing_inquiry_supplier")
public class SourcingInquirySupplier extends BaseEntity {

    /**
     * 询价单ID
     */
    private Long inquiryId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 邀请状态：0-待发送，1-已邀请，2-已接受，3-已拒绝
     */
    private Integer inviteStatus;

    /**
     * 邀请时间
     */
    private LocalDateTime inviteTime;

    /**
     * 响应时间
     */
    private LocalDateTime responseTime;

    /**
     * 是否已报价：0-否，1-是
     */
    private Integer isQuoted;

    /**
     * 报价单ID
     */
    private Long quoteId;

    /**
     * 是否已发送通知：0-否，1-是
     */
    private Integer notifySent;

    /**
     * 备注
     */
    private String remark;

    // Getter and Setter methods
    public Long getInquiryId() {
        return inquiryId;
    }

    public void setInquiryId(Long inquiryId) {
        this.inquiryId = inquiryId;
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

    public LocalDateTime getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(LocalDateTime responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getIsQuoted() {
        return isQuoted;
    }

    public void setIsQuoted(Integer isQuoted) {
        this.isQuoted = isQuoted;
    }

    public Long getQuoteId() {
        return quoteId;
    }

    public void setQuoteId(Long quoteId) {
        this.quoteId = quoteId;
    }

    public Integer getNotifySent() {
        return notifySent;
    }

    public void setNotifySent(Integer notifySent) {
        this.notifySent = notifySent;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
