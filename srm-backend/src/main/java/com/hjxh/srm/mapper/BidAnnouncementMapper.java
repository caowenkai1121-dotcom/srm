package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidAnnouncement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 招标公告Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidAnnouncementMapper extends BaseMapper<BidAnnouncement> {

    /**
     * 根据项目ID查询公告列表
     */
    List<BidAnnouncement> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID和公告类型查询
     */
    BidAnnouncement selectByProjectIdAndType(@Param("projectId") Long projectId, @Param("announcementType") Integer announcementType);
}
