package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 对账单生成DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceReconciliationGenerateDTO {

    private Long supplierId;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private BigDecimal totalAmount;

    private List<ReconciliationDetailDTO> details;

    private String remark;

    /**
     * 对账明细DTO
     */
    @Data
    public static class ReconciliationDetailDTO {

        private Long orderId;

        private String orderCode;

        private BigDecimal orderAmount;

        private BigDecimal paidAmount;

        private BigDecimal reconcileAmount;

        private String remark;
    }
}