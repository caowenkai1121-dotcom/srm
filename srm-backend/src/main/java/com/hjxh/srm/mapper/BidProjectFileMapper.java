package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidProjectFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 招标文件Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidProjectFileMapper extends BaseMapper<BidProjectFile> {

    /**
     * 根据项目ID查询文件列表
     */
    List<BidProjectFile> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID和文件类型查询文件列表
     */
    List<BidProjectFile> selectByProjectIdAndType(@Param("projectId") Long projectId, @Param("fileType") Integer fileType);
}
