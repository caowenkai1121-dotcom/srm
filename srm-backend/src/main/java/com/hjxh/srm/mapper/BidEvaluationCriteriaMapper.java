package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidEvaluationCriteria;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评标标准Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidEvaluationCriteriaMapper extends BaseMapper<BidEvaluationCriteria> {

    /**
     * 根据项目ID查询评标标准
     */
    List<BidEvaluationCriteria> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID和评审类型查询评标标准
     */
    List<BidEvaluationCriteria> selectByProjectIdAndType(@Param("projectId") Long projectId, @Param("criteriaType") Integer criteriaType);

    /**
     * 批量插入评标标准
     */
    int batchInsert(@Param("list") List<BidEvaluationCriteria> list);
}
