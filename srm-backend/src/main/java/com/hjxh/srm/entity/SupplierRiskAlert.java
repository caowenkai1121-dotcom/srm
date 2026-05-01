package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商风险预警记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier_risk_alert")
public class SupplierRiskAlert extends BaseEntity {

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
     * 风险类型：1-资质到期风险，2-交付风险，3-质量风险，4-财务风险，5-合规风险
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
     * 预警标题
     */
    private String alertTitle;

    /**
     * 预警内容
     */
    private String alertContent;

    /**
     * 触发规则ID
     */
    private Long ruleId;

    /**
     * 触发规则名称（非数据库字段）
     */
    @TableField(exist = false)
    private String ruleName;

    /**
     * 预警来源：auto-自动扫描，manual-手动添加
     */
    private String alertSource;

    /**
     * 预警状态：0-待处理，1-处理中，2-已处理，3-已忽略
     */
    private Integer alertStatus;

    /**
     * 处理方式：mitigate-风险缓解，transfer-风险转移，avoid-风险规避，accept-风险接受
     */
    private String processType;

    /**
     * 处理结果/措施
     */
    private String handleResult;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理人姓名
     */
    private String handlerName;

    /**
     * 预警触发时间
     */
    private LocalDateTime alertTime;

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
     * 预警状态名称（非数据库字段）
     */
    @TableField(exist = false)
    private String alertStatusName;

    /**
     * 是否已发送通知：0-未发送，1-已发送
     */
    private Integer notificationSent;

    /**
     * 通知发送时间
     */
    private LocalDateTime notificationTime;

    /**
     * 预警过期时间（可选，用于时效性预警）
     */
    private LocalDateTime expireTime;
}
