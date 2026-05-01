package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.time.LocalDateTime;

/**
 * 招标公告VO
 */
@Data
public class BidAnnouncementVO {

    private Long id;

    private Long projectId;

    private Integer announcementType;

    private String announcementTypeName;

    private String announcementTitle;

    private String announcementContent;

    private LocalDateTime publishTime;

    private Integer publishStatus;

    private Integer viewCount;

    private String files;
}
