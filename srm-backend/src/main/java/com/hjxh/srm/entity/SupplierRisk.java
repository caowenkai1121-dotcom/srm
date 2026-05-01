package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商风险预警实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier_risk")
public class SupplierRisk extends BaseEntity {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称（非数据库字段，关联查询）
     */
    @TableField(exist = false)
    private String supplierName;

    /**
     * 供应商编码（非数据库字段，关联查询）
     */
    @TableField(exist = false)
    private String supplierCode;

    /**
     * 风险类型：1-财务风险，2-交付风险，3-质量风险，4-合规风险
     */
    private Integer riskType;

    /**
     * 风险等级：1-高风险，2-中风险，3-低风险
     */
    private Integer riskLevel;

    /**
     * 风险分值（0-100）
     */
    private Integer riskScore;

    /**
     * 风险内容
     */
    private String riskContent;

    /**
     * 处理状态：0-未处理，1-处理中，2-已处理，3-已忽略
     */
    private Integer handleStatus;

    /**
     * 处理方式：mitigate-风险缓解，transfer-风险转移，avoid-风险规避
     */
    private String processType;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理人
     */
    private String handleBy;

    /**
     * 风险类型名称（非数据库字段）
     */
    @TableField(exist = false)
    private String riskTypeName;

    /**
     * 风险等级名称（非数据库字段）
     */
    @TableField(exist = false)
    private String riskLevelName;

    /**
     * 处理状态名称（非数据库字段）
     */
    @TableField(exist = false)
    private String statusName;

    /**
     * 风险来源：manual-手动 rule-规则
     */
    private String riskSource;

    /**
     * 触发规则ID
     */
    private Long ruleId;

    /**
     * 状态：0-待处理 1-已处理 2-已忽略
     */
    private Integer status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理人姓名
     */
    private String handlerName;
}
