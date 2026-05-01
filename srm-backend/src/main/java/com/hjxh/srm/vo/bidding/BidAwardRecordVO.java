package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 定标记录VO
 */
@Data
public class BidAwardRecordVO {

    private Long id;

    private Long projectId;

    private Long supplierId;

    private String supplierName;

    private BigDecimal awardAmount;

    private LocalDate awardDate;

    private Integer awardMethod;

    private String awardMethodName;

    private String awardReason;

    private Long contractId;

    private Integer noticeSent;

    private LocalDateTime noticeSendTime;

    private Integer bondRefundStatus;

    private LocalDateTime bondRefundTime;

    private String remark;
}
