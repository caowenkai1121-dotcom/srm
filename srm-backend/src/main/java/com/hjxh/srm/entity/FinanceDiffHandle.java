package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 差异处理记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_diff_handle")
public class FinanceDiffHandle extends BaseEntity {

    /**
     * 对账单ID
     */
    private Long reconciliationId;

    /**
     * 对账明细ID
     */
    private Long detailId;

    /**
     * 差异类型：1-金额差异，2-数量差异，3-其他
     */
    private Integer diffType;

    /**
     * 差异金额
     */
    private java.math.BigDecimal diffAmount;

    /**
     * 处理方式：1-调整对账金额，2-退货处理，3-补开票，4-其他
     */
    private Integer handleType;

    /**
     * 处理说明
     */
    private String handleRemark;

    /**
     * 处理状态：0-待处理，1-处理中，2-已完成
     */
    private Integer handleStatus;

    /**
     * 处理人
     */
    private String handleBy;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 审核人
     */
    private String auditBy;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
}
