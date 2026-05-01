package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报价轮次实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_quotation_round")
public class BidQuotationRound extends BaseEntity {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 轮次号
     */
    private Integer roundNum;

    /**
     * 轮次名称
     */
    private String roundName;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 截止时间
     */
    private LocalDateTime endTime;

    /**
     * 轮次状态：0-未开始，1-进行中，2-已结束
     */
    private Integer roundStatus;

    /**
     * 参与供应商数
     */
    private Integer supplierCount;

    /**
     * 本轮最低报价
     */
    private BigDecimal lowestAmount;

    /**
     * 本轮最高报价
     */
    private BigDecimal highestAmount;

    /**
     * 本轮平均报价
     */
    private BigDecimal averageAmount;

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

    public Integer getRoundNum() {
        return roundNum;
    }

    public void setRoundNum(Integer roundNum) {
        this.roundNum = roundNum;
    }

    public String getRoundName() {
        return roundName;
    }

    public void setRoundName(String roundName) {
        this.roundName = roundName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getRoundStatus() {
        return roundStatus;
    }

    public void setRoundStatus(Integer roundStatus) {
        this.roundStatus = roundStatus;
    }

    public Integer getSupplierCount() {
        return supplierCount;
    }

    public void setSupplierCount(Integer supplierCount) {
        this.supplierCount = supplierCount;
    }

    public BigDecimal getLowestAmount() {
        return lowestAmount;
    }

    public void setLowestAmount(BigDecimal lowestAmount) {
        this.lowestAmount = lowestAmount;
    }

    public BigDecimal getHighestAmount() {
        return highestAmount;
    }

    public void setHighestAmount(BigDecimal highestAmount) {
        this.highestAmount = highestAmount;
    }

    public BigDecimal getAverageAmount() {
        return averageAmount;
    }

    public void setAverageAmount(BigDecimal averageAmount) {
        this.averageAmount = averageAmount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
