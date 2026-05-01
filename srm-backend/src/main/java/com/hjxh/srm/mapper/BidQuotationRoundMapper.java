package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidQuotationRound;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 报价轮次Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidQuotationRoundMapper extends BaseMapper<BidQuotationRound> {

    /**
     * 根据项目ID查询报价轮次列表
     */
    List<BidQuotationRound> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID和轮次号查询
     */
    BidQuotationRound selectByProjectIdAndRoundNum(@Param("projectId") Long projectId, @Param("roundNum") Integer roundNum);
}
