package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 定标记录实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_award_record")
public class BidAwardRecord extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 中标供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 中标金额
     */
    private BigDecimal awardAmount;

    /**
     * 定标日期
     */
    private LocalDate awardDate;

    /**
     * 定标方式：1-综合评分法，2-最低价中标，3-手工定标
     */
    private Integer awardMethod;

    /**
     * 定标理由
     */
    private String awardReason;

    /**
     * 关联合同ID
     */
    private Long contractId;

    /**
     * 中标通知书是否发送：0-否，1-是
     */
    private Integer noticeSent;

    /**
     * 通知书发送时间
     */
    private LocalDateTime noticeSendTime;

    /**
     * 保证金退还状态：0-未退还，1-已退还
     */
    private Integer bondRefundStatus;

    /**
     * 保证金退还时间
     */
    private LocalDateTime bondRefundTime;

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

    public BigDecimal getAwardAmount() {
        return awardAmount;
    }

    public void setAwardAmount(BigDecimal awardAmount) {
        this.awardAmount = awardAmount;
    }

    public LocalDate getAwardDate() {
        return awardDate;
    }

    public void setAwardDate(LocalDate awardDate) {
        this.awardDate = awardDate;
    }

    public Integer getAwardMethod() {
        return awardMethod;
    }

    public void setAwardMethod(Integer awardMethod) {
        this.awardMethod = awardMethod;
    }

    public String getAwardReason() {
        return awardReason;
    }

    public void setAwardReason(String awardReason) {
        this.awardReason = awardReason;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Integer getNoticeSent() {
        return noticeSent;
    }

    public void setNoticeSent(Integer noticeSent) {
        this.noticeSent = noticeSent;
    }

    public LocalDateTime getNoticeSendTime() {
        return noticeSendTime;
    }

    public void setNoticeSendTime(LocalDateTime noticeSendTime) {
        this.noticeSendTime = noticeSendTime;
    }

    public Integer getBondRefundStatus() {
        return bondRefundStatus;
    }

    public void setBondRefundStatus(Integer bondRefundStatus) {
        this.bondRefundStatus = bondRefundStatus;
    }

    public LocalDateTime getBondRefundTime() {
        return bondRefundTime;
    }

    public void setBondRefundTime(LocalDateTime bondRefundTime) {
        this.bondRefundTime = bondRefundTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
