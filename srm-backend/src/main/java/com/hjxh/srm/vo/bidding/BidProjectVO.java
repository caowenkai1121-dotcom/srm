package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 招标项目VO（增强版）
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidProjectVO {

    private Long id;

    private String projectCode;

    private String projectName;

    private Long categoryId;

    private String categoryName;

    private Integer bidType;

    private String bidTypeName;

    private Integer procurementType;

    private String procurementTypeName;

    private Integer procurementMethod;

    private Integer evaluationMethod;

    private String evaluationMethodName;

    private BigDecimal budgetAmount;

    private String currency;

    private Integer bondRequired;

    private BigDecimal bondAmount;

    private LocalDateTime bondDeadline;

    private Integer maxRounds;

    private Integer currentRound;

    private Integer allowPartialBid;

    private LocalDateTime bidStartTime;

    private LocalDateTime bidEndTime;

    private LocalDateTime openBidTime;

    private String deliveryAddress;

    private String deliveryRequirement;

    private String paymentTerms;

    private String contactPerson;

    private String contactPhone;

    private Integer projectStatus;

    private String projectStatusName;

    private String description;

    private String requirements;

    private Integer invitedSupplierCount;

    private Integer submittedSupplierCount;

    private BigDecimal lowestBidAmount;

    private BigDecimal highestBidAmount;

    private Long winningSupplierId;

    private String winningSupplierName;

    private BigDecimal winningAmount;

    private Integer flowStatus;

    private String createTime;

    private List<BidProjectItemVO> items;

    private List<BidProjectFileVO> files;

    private List<BidInviteSupplierVO> inviteSuppliers;

    private List<BidRecordVO> bids;
}
