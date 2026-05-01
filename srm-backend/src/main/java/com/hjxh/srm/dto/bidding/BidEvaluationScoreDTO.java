package com.hjxh.srm.dto.bidding;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 评标打分DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidEvaluationScoreDTO {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 投标记录ID
     */
    private Long tenderId;

    /**
     * 评标标准ID
     */
    private Long criteriaId;

    /**
     * 得分
     */
    private BigDecimal score;

    /**
     * 评分理由
     */
    private String scoreReason;
}
