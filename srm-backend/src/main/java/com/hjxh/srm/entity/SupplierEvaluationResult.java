package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 供应商评估结果实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("supplier_evaluation_result")
public class SupplierEvaluationResult {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 综合得分
     */
    private BigDecimal totalScore;

    /**
     * 等级：A/B/C/D
     */
    private String grade;

    /**
     * 排名
     */
    private Integer ranking;

    /**
     * 原供应商等级
     */
    private Integer oldLevel;

    /**
     * 新供应商等级
     */
    private Integer newLevel;

    /**
     * 是否等级变更：0-否，1-是
     */
    private Integer isLevelChanged;

    /**
     * 评估人数
     */
    private Integer evaluatorCount;

    /**
     * 状态：0-待确认，1-已确认
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 更新人
     */
    private String updateBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Integer getRanking() {
        return ranking;
    }

    public void setRanking(Integer ranking) {
        this.ranking = ranking;
    }

    public Integer getOldLevel() {
        return oldLevel;
    }

    public void setOldLevel(Integer oldLevel) {
        this.oldLevel = oldLevel;
    }

    public Integer getNewLevel() {
        return newLevel;
    }

    public void setNewLevel(Integer newLevel) {
        this.newLevel = newLevel;
    }

    public Integer getIsLevelChanged() {
        return isLevelChanged;
    }

    public void setIsLevelChanged(Integer isLevelChanged) {
        this.isLevelChanged = isLevelChanged;
    }

    public Integer getEvaluatorCount() {
        return evaluatorCount;
    }

    public void setEvaluatorCount(Integer evaluatorCount) {
        this.evaluatorCount = evaluatorCount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }
}
