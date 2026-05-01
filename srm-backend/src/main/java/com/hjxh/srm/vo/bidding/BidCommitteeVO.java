package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评标委员会VO
 */
@Data
public class BidCommitteeVO {

    private Long id;

    private Long projectId;

    private Long userId;

    private String userName;

    private String department;

    private Integer roleType;

    private String roleTypeName;

    private String expertise;

    private Integer isEvaluated;

    private LocalDateTime evaluateTime;

    private String remark;
}
