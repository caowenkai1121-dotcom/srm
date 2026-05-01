package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;

/**
 * 评标打分VO
 */
@Data
public class BidEvaluationScoreVO {

    private Long id;

    private Long projectId;

    private Long tenderId;

    private Long criteriaId;

    private Long evaluatorId;

    private BigDecimal score;

    private String scoreReason;
}
