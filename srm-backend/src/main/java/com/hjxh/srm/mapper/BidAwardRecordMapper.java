package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidAwardRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 定标记录Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidAwardRecordMapper extends BaseMapper<BidAwardRecord> {

    /**
     * 根据项目ID查询定标记录
     */
    BidAwardRecord selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据供应商ID查询定标记录列表
     */
    java.util.List<BidAwardRecord> selectBySupplierId(@Param("supplierId") Long supplierId);
}
