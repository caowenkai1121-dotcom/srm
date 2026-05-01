package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 投标记录实体（增强版）
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_tender")
public class BidRecord extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 投标编号
     */
    private String tenderCode;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 投标金额
     */
    private BigDecimal tenderAmount;

    /**
     * 投标文件(JSON)
     */
    private String tenderFiles;

    /**
     * 技术文件(JSON)
     */
    private String technicalFiles;

    /**
     * 商务文件(JSON)
     */
    private String businessFiles;

    /**
     * 报价轮次
     */
    private Integer bidRound;

    /**
     * 保证金状态：0-未缴纳，1-已缴纳，2-已退还，3-已没收
     */
    private Integer bondStatus;

    /**
     * 保证金金额
     */
    private BigDecimal bondAmount;

    /**
     * 保证金缴纳时间
     */
    private LocalDateTime bondTime;

    /**
     * 保证金退还时间
     */
    private LocalDateTime bondRefundTime;

    /**
     * 投标有效期(天)
     */
    private Integer validityPeriod;

    /**
     * 投标截止日期
     */
    private LocalDateTime expireDate;

    /**
     * 是否有效：0-废标，1-有效
     */
    private Integer isValid;

    /**
     * 废标原因
     */
    private String invalidReason;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 投标状态：1-已提交，2-已开标，3-中标，4-未中标
     */
    private Integer tenderStatus;

    /**
     * 技术得分
     */
    private BigDecimal technicalScore;

    /**
     * 商务得分
     */
    private BigDecimal businessScore;

    /**
     * 综合得分
     */
    private BigDecimal totalScore;

    /**
     * 排名
     */
    private Integer ranking;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    // Getter and Setter methods
    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTenderCode() {
        return tenderCode;
    }

    public void setTenderCode(String tenderCode) {
        this.tenderCode = tenderCode;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public BigDecimal getTenderAmount() {
        return tenderAmount;
    }

    public void setTenderAmount(BigDecimal tenderAmount) {
        this.tenderAmount = tenderAmount;
    }

    public String getTenderFiles() {
        return tenderFiles;
    }

    public void setTenderFiles(String tenderFiles) {
        this.tenderFiles = tenderFiles;
    }

    public String getTechnicalFiles() {
        return technicalFiles;
    }

    public void setTechnicalFiles(String technicalFiles) {
        this.technicalFiles = technicalFiles;
    }

    public String getBusinessFiles() {
        return businessFiles;
    }

    public void setBusinessFiles(String businessFiles) {
        this.businessFiles = businessFiles;
    }

    public Integer getBidRound() {
        return bidRound;
    }

    public void setBidRound(Integer bidRound) {
        this.bidRound = bidRound;
    }

    public Integer getBondStatus() {
        return bondStatus;
    }

    public void setBondStatus(Integer bondStatus) {
        this.bondStatus = bondStatus;
    }

    public BigDecimal getBondAmount() {
        return bondAmount;
    }

    public void setBondAmount(BigDecimal bondAmount) {
        this.bondAmount = bondAmount;
    }

    public LocalDateTime getBondTime() {
        return bondTime;
    }

    public void setBondTime(LocalDateTime bondTime) {
        this.bondTime = bondTime;
    }

    public LocalDateTime getBondRefundTime() {
        return bondRefundTime;
    }

    public void setBondRefundTime(LocalDateTime bondRefundTime) {
        this.bondRefundTime = bondRefundTime;
    }

    public Integer getValidityPeriod() {
        return validityPeriod;
    }

    public void setValidityPeriod(Integer validityPeriod) {
        this.validityPeriod = validityPeriod;
    }

    public LocalDateTime getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(LocalDateTime expireDate) {
        this.expireDate = expireDate;
    }

    public Integer getIsValid() {
        return isValid;
    }

    public void setIsValid(Integer isValid) {
        this.isValid = isValid;
    }

    public String getInvalidReason() {
        return invalidReason;
    }

    public void setInvalidReason(String invalidReason) {
        this.invalidReason = invalidReason;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public Integer getTenderStatus() {
        return tenderStatus;
    }

    public void setTenderStatus(Integer tenderStatus) {
        this.tenderStatus = tenderStatus;
    }

    public BigDecimal getTechnicalScore() {
        return technicalScore;
    }

    public void setTechnicalScore(BigDecimal technicalScore) {
        this.technicalScore = technicalScore;
    }

    public BigDecimal getBusinessScore() {
        return businessScore;
    }

    public void setBusinessScore(BigDecimal businessScore) {
        this.businessScore = businessScore;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getRanking() {
        return ranking;
    }

    public void setRanking(Integer ranking) {
        this.ranking = ranking;
    }

    public LocalDateTime getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(LocalDateTime submitTime) {
        this.submitTime = submitTime;
    }
}
