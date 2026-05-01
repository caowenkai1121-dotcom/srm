package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidOpeningRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 开标记录Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidOpeningRecordMapper extends BaseMapper<BidOpeningRecord> {

    /**
     * 根据项目ID查询开标记录
     */
    List<BidOpeningRecord> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据投标ID查询开标记录
     */
    BidOpeningRecord selectByTenderId(@Param("tenderId") Long tenderId);

    /**
     * 批量插入开标记录
     */
    int batchInsert(@Param("list") List<BidOpeningRecord> list);
}
