package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商活动实体
 *
 * @author hjxh
 * @date 2026
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_supplier_activity")
public class SupplierActivity extends BaseEntity {

    /** 供应商ID */
    private Long supplierId;

    /** 活动类型 */
    private String activityType;

    /** 活动标题 */
    private String activityTitle;

    /** 活动内容 */
    private String activityContent;

    /** 业务类型 */
    private String businessType;

    /** 关联业务ID */
    private Long businessId;

    /** 操作人 */
    private String operator;

    /** 操作人角色：buyer-采购方, supplier-供应商 */
    private String operatorRole;

    /** 发生时间 */
    private LocalDateTime occurTime;
}
