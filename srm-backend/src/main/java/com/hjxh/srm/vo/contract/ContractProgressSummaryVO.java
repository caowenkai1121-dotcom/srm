package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 合同履约进度汇总VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractProgressSummaryVO {

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 合同金额
     */
    private BigDecimal contractAmount;

    /**
     * 总进度条目数
     */
    private Integer totalCount;

    /**
     * 已完成条目数
     */
    private Integer completedCount;

    /**
     * 执行中条目数
     */
    private Integer inProgressCount;

    /**
     * 待执行条目数
     */
    private Integer pendingCount;

    /**
     * 已延期条目数
     */
    private Integer delayedCount;

    /**
     * 总体完成百分比
     */
    private BigDecimal overallPercent;

    /**
     * 付款进度
     */
    private ProgressDetail paymentProgress;

    /**
     * 交货进度
     */
    private ProgressDetail deliveryProgress;

    /**
     * 验收进度
     */
    private ProgressDetail acceptanceProgress;

    /**
     * 进度详情内部类
     */
    @Data
    public static class ProgressDetail {
        /**
         * 计划金额
         */
        private BigDecimal plannedAmount;

        /**
         * 实际金额
         */
        private BigDecimal actualAmount;

        /**
         * 完成百分比
         */
        private BigDecimal completionPercent;

        /**
         * 是否延期
         */
        private Boolean delayed;

        /**
         * 条目总数
         */
        private Integer count;
    }
}