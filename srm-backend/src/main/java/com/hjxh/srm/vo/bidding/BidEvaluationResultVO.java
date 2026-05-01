package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;

/**
 * 评标结果VO
 */
@Data
public class BidEvaluationResultVO {

    private Long id;

    private Long projectId;

    private Long tenderId;

    private Long supplierId;

    private String supplierName;

    private BigDecimal technicalScore;

    private BigDecimal businessScore;

    private BigDecimal priceScore;

    private BigDecimal totalScore;

    private Integer ranking;

    private Integer isRecommend;

    private String recommendReason;

    private Integer evaluatorCount;
}
