package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.time.LocalDateTime;

/**
 * 招标文件VO
 */
@Data
public class BidProjectFileVO {

    private Long id;

    private Long projectId;

    private Integer fileType;

    private String fileTypeName;

    private String fileName;

    private String filePath;

    private Long fileSize;

    private String fileExt;

    private LocalDateTime uploadTime;

    private String uploadUser;

    private Integer downloadCount;

    private Integer isPublic;
}
