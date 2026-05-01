package com.hjxh.srm.vo.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 发票VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceInvoiceVO {

    private Long id;

    private String invoiceCode;

    private String invoiceNumber;

    private String invoiceCodeNum;

    private Integer invoiceType;

    private String invoiceTypeName;

    private Long supplierId;

    private String supplierName;

    private Long reconciliationId;

    private String reconciliationCode;

    private BigDecimal invoiceAmount;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private BigDecimal relatedAmount;

    private BigDecimal unrelateAmount;

    private LocalDate invoiceDate;

    private String invoiceFile;

    private String checkCode;

    private String buyerName;

    private String buyerTaxNumber;

    private String sellerName;

    private String sellerTaxNumber;

    private Integer verifyStatus;

    private String verifyStatusName;

    private String verifyResult;

    private LocalDateTime verifyTime;

    private Integer auditStatus;

    private String auditStatusName;

    private LocalDateTime auditTime;

    private String auditBy;

    private Integer relationStatus;

    private String relationStatusName;

    private LocalDateTime createTime;

    private String remark;

    private List<InvoiceRelationVO> relations;

    /**
     * 发票关联VO
     */
    @Data
    public static class InvoiceRelationVO {

        private Long id;

        private Integer relationType;

        private String relationTypeName;

        private Long relationId;

        private String relationCode;

        private BigDecimal relationAmount;

        private Integer relationStatus;

        private LocalDateTime confirmTime;

        private String confirmBy;
    }
}