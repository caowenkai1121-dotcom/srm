package com.hjxh.srm.vo.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 对账单VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceReconciliationVO {

    private Long id;

    private String reconciliationCode;

    private Long supplierId;

    private String supplierName;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private BigDecimal totalAmount;

    private BigDecimal confirmedAmount;

    private BigDecimal diffAmount;

    private Integer reconciliationStatus;

    private String reconciliationStatusName;

    private LocalDateTime confirmTime;

    private String confirmBy;

    private String sealFile;

    private LocalDateTime createTime;

    private String remark;

    private List<ReconciliationDetailVO> details;

    /**
     * 对账明细VO
     */
    @Data
    public static class ReconciliationDetailVO {

        private Long id;

        private Long orderId;

        private String orderCode;

        private BigDecimal orderAmount;

        private BigDecimal paidAmount;

        private BigDecimal reconcileAmount;

        private BigDecimal diffAmount;

        private Integer diffType;

        private String diffTypeName;

        private String diffRemark;

        private Integer handleStatus;

        private String handleResult;
    }
}