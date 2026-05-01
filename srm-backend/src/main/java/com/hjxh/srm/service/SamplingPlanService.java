package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.dto.quality.SamplingPlanDTO;
import com.hjxh.srm.entity.SamplingPlan;
import com.hjxh.srm.vo.quality.SamplingPlanVO;

import java.util.List;

/**
 * 抽样方案服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SamplingPlanService extends IService<SamplingPlan> {

    /**
     * 创建抽样方案
     *
     * @param dto 抽样方案DTO
     * @return 方案ID
     */
    Long createPlan(SamplingPlanDTO dto);

    /**
     * 更新抽样方案
     *
     * @param dto 抽样方案DTO
     */
    void updatePlan(SamplingPlanDTO dto);

    /**
     * 获取方案详情
     *
     * @param id 方案ID
     * @return 方案详情
     */
    SamplingPlanVO getPlanDetail(Long id);

    /**
     * 根据品类ID获取适用的抽样方案
     *
     * @param categoryId 品类ID
     * @return 抽样方案列表
     */
    List<SamplingPlanVO> listByCategoryId(Long categoryId);

    /**
     * 根据批量大小计算抽样方案
     *
     * @param planId 方案ID
     * @param batchSize 批量大小
     * @return 抽样方案详情
     */
    SamplingPlanVO calculateSample(Long planId, Integer batchSize);
}