package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;

/**
 * 评标标准VO
 */
@Data
public class BidCriteriaVO {

    private Long id;

    private Long projectId;

    private Integer criteriaType;

    private String criteriaTypeName;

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
