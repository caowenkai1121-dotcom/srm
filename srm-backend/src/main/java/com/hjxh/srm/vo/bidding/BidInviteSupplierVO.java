package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.time.LocalDateTime;

/**
 * 招标邀请供应商VO
 */
@Data
public class BidInviteSupplierVO {

    private Long id;

    private Long projectId;

    private Long supplierId;

    private String supplierName;

    private Integer inviteStatus;

    private String inviteStatusName;

    private LocalDateTime inviteTime;

    private LocalDateTime acceptTime;

    private String refuseReason;

    private Integer isBid;

    private String remark;
}
