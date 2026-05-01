package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.dto.quality.SamplingPlanDTO;
import com.hjxh.srm.entity.SamplingPlan;
import com.hjxh.srm.mapper.SamplingPlanMapper;
import com.hjxh.srm.service.SamplingPlanService;
import com.hjxh.srm.vo.quality.SamplingPlanVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 抽样方案服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SamplingPlanServiceImpl extends ServiceImpl<SamplingPlanMapper, SamplingPlan> implements SamplingPlanService {

    @Override
    public Long createPlan(SamplingPlanDTO dto) {
        SamplingPlan plan = new SamplingPlan();
        BeanUtils.copyProperties(dto, plan);
        plan.setPlanCode("SP" + System.currentTimeMillis());
        if (plan.getStatus() == null) {
            plan.setStatus(1);
        }
        save(plan);
        return plan.getId();
    }

    @Override
    public void updatePlan(SamplingPlanDTO dto) {
        SamplingPlan plan = getById(dto.getId());
        if (plan == null) {
            throw new RuntimeException("抽样方案不存在");
        }
        BeanUtils.copyProperties(dto, plan);
        updateById(plan);
    }

    @Override
    public SamplingPlanVO getPlanDetail(Long id) {
        SamplingPlan plan = getById(id);
        if (plan == null) {
            return null;
        }

        SamplingPlanVO vo = new SamplingPlanVO();
        BeanUtils.copyProperties(plan, vo);
        vo.setStandardTypeName(getStandardTypeName(plan.getStandardType()));
        vo.setInspectionLevelName(getInspectionLevelName(plan.getInspectionLevel()));
        vo.setStatusName(plan.getStatus() == 1 ? "启用" : "禁用");
        return vo;
    }

    @Override
    public List<SamplingPlanVO> listByCategoryId(Long categoryId) {
        LambdaQueryWrapper<SamplingPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SamplingPlan::getStatus, 1);
        wrapper.eq(SamplingPlan::getDeleted, 0);
        wrapper.and(w -> w.like(SamplingPlan::getCategoryIds, categoryId.toString())
                .or().isNull(SamplingPlan::getCategoryIds)
                .or().eq(SamplingPlan::getCategoryIds, ""));
        List<SamplingPlan> list = list(wrapper);

        List<SamplingPlanVO> voList = new ArrayList<>();
        for (SamplingPlan plan : list) {
            SamplingPlanVO vo = new SamplingPlanVO();
            BeanUtils.copyProperties(plan, vo);
            vo.setStandardTypeName(getStandardTypeName(plan.getStandardType()));
            vo.setInspectionLevelName(getInspectionLevelName(plan.getInspectionLevel()));
            vo.setStatusName(plan.getStatus() == 1 ? "启用" : "禁用");
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public SamplingPlanVO calculateSample(Long planId, Integer batchSize) {
        SamplingPlan plan = getById(planId);
        if (plan == null) {
            return null;
        }

        // 根据批量大小查找适用的抽样方案
        LambdaQueryWrapper<SamplingPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SamplingPlan::getStatus, 1);
        wrapper.eq(SamplingPlan::getDeleted, 0);
        wrapper.le(SamplingPlan::getBatchSizeMin, batchSize);
        wrapper.ge(SamplingPlan::getBatchSizeMax, batchSize);
        SamplingPlan matchedPlan = getOne(wrapper);

        if (matchedPlan == null) {
            // 如果没有精确匹配，返回原方案
            matchedPlan = plan;
        }

        SamplingPlanVO vo = new SamplingPlanVO();
        BeanUtils.copyProperties(matchedPlan, vo);
        vo.setStandardTypeName(getStandardTypeName(matchedPlan.getStandardType()));
        vo.setInspectionLevelName(getInspectionLevelName(matchedPlan.getInspectionLevel()));
        vo.setStatusName(matchedPlan.getStatus() == 1 ? "启用" : "禁用");
        return vo;
    }

    private String getStandardTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "MIL-STD-105E";
            case 2: return "GB/T2828";
            case 3: return "自定义";
            default: return "";
        }
    }

    private String getInspectionLevelName(Integer level) {
        if (level == null) return "";
        switch (level) {
            case 1: return "一般水平I";
            case 2: return "一般水平II";
            case 3: return "一般水平III";
            case 4: return "特殊水平S-1";
            case 5: return "特殊水平S-2";
            case 6: return "特殊水平S-3";
            case 7: return "特殊水平S-4";
            default: return "";
        }
    }
}