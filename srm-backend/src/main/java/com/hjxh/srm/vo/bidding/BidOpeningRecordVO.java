package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 开标记录VO
 */
@Data
public class BidOpeningRecordVO {

    private Long id;

    private Long projectId;

    private Long tenderId;

    private Long supplierId;

    private String supplierName;

    private BigDecimal tenderAmount;

    private LocalDateTime openTime;

    private String openUser;

    private Integer isValid;

    private String invalidReason;

    private String remark;
}
