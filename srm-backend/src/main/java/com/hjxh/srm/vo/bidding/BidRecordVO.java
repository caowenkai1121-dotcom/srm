package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 投标记录VO（增强版）
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidRecordVO {

    private Long id;

    private Long projectId;

    private String projectName;

    private String projectCode;

    private String tenderCode;

    private Long supplierId;

    private String supplierName;

    private BigDecimal bidAmount;

    private LocalDateTime bidTime;

    private Integer bidStatus;

    private String bidStatusName;

    private BigDecimal technicalScore;

    private BigDecimal businessScore;

    private BigDecimal totalScore;

    private Integer ranking;

    private Integer bidRound;

    private Integer bondStatus;

    private BigDecimal bondAmount;

    private Integer isValid;

    private String invalidReason;

    private String contactPerson;

    private String contactPhone;

    private List<BidTenderItemVO> items;
}
