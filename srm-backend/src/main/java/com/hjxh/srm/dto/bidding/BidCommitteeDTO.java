package com.hjxh.srm.dto.bidding;

import lombok.Data;
import java.util.List;

/**
 * 评标委员会DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidCommitteeDTO {

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 评委列表
     */
    private List<EvaluatorDTO> evaluators;

    @Data
    public static class EvaluatorDTO {
        private Long userId;
        private String userName;
        private String department;
        private Integer roleType;
        private String expertise;
    }
}
