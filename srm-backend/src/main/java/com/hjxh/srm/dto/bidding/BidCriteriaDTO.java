package com.hjxh.srm.dto.bidding;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 评标标准DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidCriteriaDTO {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 评标标准列表
     */
    private List<CriteriaItemDTO> criteriaList;

    @Data
    public static class CriteriaItemDTO {
        private Long id;
        private Integer criteriaType;
        private String criteriaName;
        private String criteriaDesc;
        private BigDecimal maxScore;
        private BigDecimal weight;
        private String scoringRule;
        private Integer scoringMethod;
        private String formula;
        private Integer sortOrder;
        private Integer isRequired;
    }
}
