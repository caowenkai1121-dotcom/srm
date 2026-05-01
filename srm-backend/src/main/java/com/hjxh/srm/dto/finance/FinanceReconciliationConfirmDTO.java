package com.hjxh.srm.dto.finance;



import lombok.Data;

/**
 * 对账确认DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceReconciliationConfirmDTO {

    private Long reconciliationId;

    private java.math.BigDecimal confirmedAmount;

    private String confirmBy;

    private String sealFile;

    private String remark;
}