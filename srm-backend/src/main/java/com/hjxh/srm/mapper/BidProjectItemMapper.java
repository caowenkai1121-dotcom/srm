package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidProjectItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 招标物料明细Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidProjectItemMapper extends BaseMapper<BidProjectItem> {

    /**
     * 根据项目ID查询物料明细列表
     */
    List<BidProjectItem> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 批量插入物料明细
     */
    int batchInsert(@Param("list") List<BidProjectItem> list);

    /**
     * 根据项目ID删除物料明细
     */
    int deleteByProjectId(@Param("projectId") Long projectId);
}
