package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 合同统计VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractStatisticsVO {

    /**
     * 合同总数
     */
    private Long totalContracts;

    /**
     * 草稿合同数
     */
    private Long draftCount;

    /**
     * 审批中合同数
     */
    private Long approvalCount;

    /**
     * 执行中合同数
     */
    private Long executingCount;

    /**
     * 已完成合同数
     */
    private Long completedCount;

    /**
     * 已终止合同数
     */
    private Long terminatedCount;

    /**
     * 合同总金额
     */
    private BigDecimal totalAmount;

    /**
     * 本月新增合同数
     */
    private Long monthlyNewCount;

    /**
     * 本月新增合同金额
     */
    private BigDecimal monthlyNewAmount;

    /**
     * 即将到期合同数（30天内）
     */
    private Long expiringCount;

    /**
     * 已逾期合同数
     */
    private Long overdueCount;

    /**
     * 待归档合同数
     */
    private Long pendingArchiveCount;

    /**
     * 待处理变更申请数
     */
    private Long pendingChangeCount;

    /**
     * 本月履约完成率
     */
    private BigDecimal monthlyCompletionRate;

    /**
     * 按合同类型统计
     */
    private List<TypeStatistics> typeStatistics;

    /**
     * 按月统计
     */
    private List<MonthlyStatistics> monthlyStatistics;

    /**
     * 类型统计内部类
     */
    @Data
    public static class TypeStatistics {
        private Integer contractType;
        private String contractTypeName;
        private Long count;
        private BigDecimal amount;
    }

    /**
     * 月度统计内部类
     */
    @Data
    public static class MonthlyStatistics {
        private String month;
        private Long count;
        private BigDecimal amount;
    }
}