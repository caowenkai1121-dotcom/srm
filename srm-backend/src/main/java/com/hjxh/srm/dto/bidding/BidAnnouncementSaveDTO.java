package com.hjxh.srm.dto.bidding;

import lombok.Data;

/**
 * 招标公告保存DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class BidAnnouncementSaveDTO {

    private Long id;

    private Long projectId;

    private Integer announcementType;

    private String announcementTitle;

    private String announcementContent;

    private String files;
}
