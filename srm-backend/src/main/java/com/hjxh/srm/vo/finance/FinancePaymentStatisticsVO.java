package com.hjxh.srm.vo.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 付款统计VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinancePaymentStatisticsVO {

    private BigDecimal totalApplyAmount;

    private BigDecimal pendingAmount;

    private BigDecimal paidAmount;

    private BigDecimal rejectedAmount;

    private Integer pendingCount;

    private Integer paidCount;

    private Integer rejectedCount;

    private BigDecimal monthPaidAmount;

    private Integer monthPaidCount;

    private BigDecimal yearPaidAmount;

    private Integer yearPaidCount;

    private List<SupplierPaymentRank> supplierRanks;

    /**
     * 供应商付款排行
     */
    @Data
    public static class SupplierPaymentRank {

        private Long supplierId;

        private String supplierName;

        private BigDecimal paymentAmount;

        private Integer paymentCount;
    }
}