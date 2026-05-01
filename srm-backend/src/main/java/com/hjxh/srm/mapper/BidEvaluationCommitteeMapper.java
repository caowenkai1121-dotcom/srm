package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidEvaluationCommittee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评标委员会Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidEvaluationCommitteeMapper extends BaseMapper<BidEvaluationCommittee> {

    /**
     * 根据项目ID查询评标委员会
     */
    List<BidEvaluationCommittee> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 批量插入评委
     */
    int batchInsert(@Param("list") List<BidEvaluationCommittee> list);
}
