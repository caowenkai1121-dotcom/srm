package com.hjxh.srm.dto.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 发票勾稽DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceInvoiceRelationDTO {

    private Long invoiceId;

    private List<RelationDetailDTO> relations;

    /**
     * 关联明细DTO
     */
    @Data
    public static class RelationDetailDTO {

        private Integer relationType;

        private Long relationId;

        private String relationCode;

        private BigDecimal relationAmount;
    }
}