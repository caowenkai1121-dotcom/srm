package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 招标模板实体
 *
 * @author hjxh
 * @date 2026
 */
@TableName("bid_template")
public class BidTemplate extends BaseEntity {

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 模板类型：1-物资采购，2-工程采购，3-服务采购
     */
    private Integer templateType;

    /**
     * 招标类型
     */
    private Integer bidType;

    /**
     * 评标方法
     */
    private Integer evaluationMethod;

    /**
     * 模板描述
     */
    private String description;

    /**
     * 模板内容(JSON)
     */
    private String content;

    /**
     * 是否默认模板：0-否，1-是
     */
    private Integer isDefault;

    /**
     * 使用次数
     */
    private Integer useCount;

    // Getter and Setter methods
    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public Integer getTemplateType() {
        return templateType;
    }

    public void setTemplateType(Integer templateType) {
        this.templateType = templateType;
    }

    public Integer getBidType() {
        return bidType;
    }

    public void setBidType(Integer bidType) {
        this.bidType = bidType;
    }

    public Integer getEvaluationMethod() {
        return evaluationMethod;
    }

    public void setEvaluationMethod(Integer evaluationMethod) {
        this.evaluationMethod = evaluationMethod;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }

    public Integer getUseCount() {
        return useCount;
    }

    public void setUseCount(Integer useCount) {
        this.useCount = useCount;
    }
}
