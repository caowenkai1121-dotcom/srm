package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidEvaluationScore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评标打分Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidEvaluationScoreMapper extends BaseMapper<BidEvaluationScore> {

    /**
     * 根据投标ID和评委ID查询打分记录
     */
    List<BidEvaluationScore> selectByTenderIdAndEvaluatorId(@Param("tenderId") Long tenderId, @Param("evaluatorId") Long evaluatorId);

    /**
     * 根据投标ID查询所有打分记录
     */
    List<BidEvaluationScore> selectByTenderId(@Param("tenderId") Long tenderId);

    /**
     * 批量插入打分记录
     */
    int batchInsert(@Param("list") List<BidEvaluationScore> list);
}
