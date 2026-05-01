package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidEvaluationResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评标结果Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidEvaluationResultMapper extends BaseMapper<BidEvaluationResult> {

    /**
     * 根据项目ID查询评标结果（按排名排序）
     */
    List<BidEvaluationResult> selectByProjectIdOrderByRanking(@Param("projectId") Long projectId);

    /**
     * 根据投标ID查询评标结果
     */
    BidEvaluationResult selectByTenderId(@Param("tenderId") Long tenderId);

    /**
     * 批量插入评标结果
     */
    int batchInsert(@Param("list") List<BidEvaluationResult> list);
}
