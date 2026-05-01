package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidTenderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 投标物料明细Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidTenderItemMapper extends BaseMapper<BidTenderItem> {

    /**
     * 根据投标ID查询物料明细
     */
    List<BidTenderItem> selectByTenderId(@Param("tenderId") Long tenderId);

    /**
     * 批量插入投标物料明细
     */
    int batchInsert(@Param("list") List<BidTenderItem> list);

    /**
     * 根据投标ID删除物料明细
     */
    int deleteByTenderId(@Param("tenderId") Long tenderId);
}
