package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 供应商黑名单实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier_blacklist")
public class SupplierBlacklist extends BaseEntity {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 拉黑原因
     */
    private String reason;

    /**
     * 拉黑类型
     */
    private Integer blackType;

    /**
     * 开始日期
     */
    @TableField("start_time")
    private LocalDate startDate;

    /**
     * 结束日期（空表示永久）
     */
    @TableField("end_time")
    private LocalDate endDate;

    /**
     * 状态：1-生效中，0-已解除
     */
    private Integer status;
}
