package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 检验项目配置实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("quality_inspection_item_config")
public class InspectionItemConfig extends BaseEntity {

    /**
     * 项目编码
     */
    private String itemCode;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 品类ID
     */
    private Long categoryId;

    /**
     * 检验类型：1-外观检验，2-尺寸检验，3-功能检验，4-性能检验，5-化学检验，6-其他
     */
    private Integer itemType;

    /**
     * 检验方法
     */
    private String inspectionMethod;

    /**
     * 检测设备
     */
    private String inspectionEquipment;

    /**
     * 标准值
     */
    private String standardValue;

    /**
     * 上限值
     */
    private String upperLimit;

    /**
     * 下限值
     */
    private String lowerLimit;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 检验频次：1-全检，2-抽检
     */
    private Integer frequency;

    /**
     * 是否关键检验项：0-否，1-是
     */
    private Integer isKey;

    /**
     * AQL值
     */
    private java.math.BigDecimal aql;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    // Getter and Setter methods
    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getItemType() {
        return itemType;
    }

    public void setItemType(Integer itemType) {
        this.itemType = itemType;
    }

    public String getInspectionMethod() {
        return inspectionMethod;
    }

    public void setInspectionMethod(String inspectionMethod) {
        this.inspectionMethod = inspectionMethod;
    }

    public String getInspectionEquipment() {
        return inspectionEquipment;
    }

    public void setInspectionEquipment(String inspectionEquipment) {
        this.inspectionEquipment = inspectionEquipment;
    }

    public String getStandardValue() {
        return standardValue;
    }

    public void setStandardValue(String standardValue) {
        this.standardValue = standardValue;
    }

    public String getUpperLimit() {
        return upperLimit;
    }

    public void setUpperLimit(String upperLimit) {
        this.upperLimit = upperLimit;
    }

    public String getLowerLimit() {
        return lowerLimit;
    }

    public void setLowerLimit(String lowerLimit) {
        this.lowerLimit = lowerLimit;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public Integer getIsKey() {
        return isKey;
    }

    public void setIsKey(Integer isKey) {
        this.isKey = isKey;
    }

    public java.math.BigDecimal getAql() {
        return aql;
    }

    public void setAql(java.math.BigDecimal aql) {
        this.aql = aql;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
