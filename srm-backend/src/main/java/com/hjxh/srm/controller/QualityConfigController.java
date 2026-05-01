package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.quality.JudgmentRuleDTO;
import com.hjxh.srm.dto.quality.SamplingPlanDTO;
import com.hjxh.srm.entity.InspectionItemConfig;
import com.hjxh.srm.entity.JudgmentRule;
import com.hjxh.srm.entity.SamplingPlan;
import com.hjxh.srm.service.InspectionItemConfigService;
import com.hjxh.srm.service.JudgmentRuleService;
import com.hjxh.srm.service.SamplingPlanService;
import com.hjxh.srm.vo.quality.IncomingInspectionItemVO;
import com.hjxh.srm.vo.quality.SamplingPlanVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 检验配置控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/config")
public class QualityConfigController {

    @Autowired
    private SamplingPlanService samplingPlanService;

    @Autowired
    private JudgmentRuleService judgmentRuleService;

    @Autowired
    private InspectionItemConfigService inspectionItemConfigService;

    // ==================== 抽样方案管理 ====================

    /**
     * 查询抽样方案列表
     */
    @PreAuthorize("hasAuthority('quality:config')")
    @GetMapping("/sampling/list")
    public Result<List<SamplingPlanVO>> listSamplingPlan(SamplingPlan query) {
        LambdaQueryWrapper<SamplingPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getStatus() != null, SamplingPlan::getStatus, query.getStatus());
        wrapper.eq(SamplingPlan::getDeleted, 0);
        wrapper.orderByDesc(SamplingPlan::getCreateTime);
        List<SamplingPlan> list = samplingPlanService.list(wrapper);

        List<SamplingPlanVO> voList = new java.util.ArrayList<>();
        for (SamplingPlan plan : list) {
            SamplingPlanVO vo = samplingPlanService.getPlanDetail(plan.getId());
            voList.add(vo);
        }
        return Result.success(voList);
    }

    /**
     * 查询抽样方案详情
     */
    @PreAuthorize("hasAuthority('quality:config')")
    @GetMapping("/sampling/{id}")
    public Result<SamplingPlanVO> getSamplingPlan(@PathVariable Long id) {
        SamplingPlanVO vo = samplingPlanService.getPlanDetail(id);
        return Result.success(vo);
    }

    /**
     * 新增抽样方案
     */
    @PreAuthorize("hasAuthority('quality:config:add')")
    @PostMapping("/sampling")
    public Result<Long> addSamplingPlan(@RequestBody SamplingPlanDTO dto) {
        Long id = samplingPlanService.createPlan(dto);
        return Result.success(id);
    }

    /**
     * 修改抽样方案
     */
    @PreAuthorize("hasAuthority('quality:config:edit')")
    @PutMapping("/sampling")
    public Result<Void> editSamplingPlan(@RequestBody SamplingPlanDTO dto) {
        samplingPlanService.updatePlan(dto);
        return Result.success();
    }

    /**
     * 删除抽样方案
     */
    @PreAuthorize("hasAuthority('quality:config:remove')")
    @DeleteMapping("/sampling/{id}")
    public Result<Void> removeSamplingPlan(@PathVariable Long id) {
        SamplingPlan plan = new SamplingPlan();
        plan.setId(id);
        plan.setDeleted(1);
        samplingPlanService.updateById(plan);
        return Result.success();
    }

    /**
     * 根据品类ID获取适用的抽样方案
     */
    @GetMapping("/sampling/category/{categoryId}")
    public Result<List<SamplingPlanVO>> listSamplingPlanByCategory(@PathVariable Long categoryId) {
        List<SamplingPlanVO> list = samplingPlanService.listByCategoryId(categoryId);
        return Result.success(list);
    }

    /**
     * 计算抽样方案
     */
    @GetMapping("/sampling/calculate")
    public Result<SamplingPlanVO> calculateSamplingPlan(@RequestParam Long planId, @RequestParam Integer batchSize) {
        SamplingPlanVO vo = samplingPlanService.calculateSample(planId, batchSize);
        return Result.success(vo);
    }

    // ==================== 判定规则管理 ====================

    /**
     * 查询判定规则列表
     */
    @PreAuthorize("hasAuthority('quality:config')")
    @GetMapping("/rule/list")
    public Result<List<JudgmentRule>> listJudgmentRule(JudgmentRule query) {
        LambdaQueryWrapper<JudgmentRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getCategoryId() != null, JudgmentRule::getCategoryId, query.getCategoryId());
        wrapper.eq(query.getItemConfigId() != null, JudgmentRule::getItemConfigId, query.getItemConfigId());
        wrapper.eq(query.getStatus() != null, JudgmentRule::getStatus, query.getStatus());
        wrapper.eq(JudgmentRule::getDeleted, 0);
        wrapper.orderByDesc(JudgmentRule::getCreateTime);
        List<JudgmentRule> list = judgmentRuleService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 新增判定规则
     */
    @PreAuthorize("hasAuthority('quality:config:add')")
    @PostMapping("/rule")
    public Result<Long> addJudgmentRule(@RequestBody JudgmentRuleDTO dto) {
        Long id = judgmentRuleService.createRule(dto);
        return Result.success(id);
    }

    /**
     * 修改判定规则
     */
    @PreAuthorize("hasAuthority('quality:config:edit')")
    @PutMapping("/rule")
    public Result<Void> editJudgmentRule(@RequestBody JudgmentRuleDTO dto) {
        judgmentRuleService.updateRule(dto);
        return Result.success();
    }

    /**
     * 删除判定规则
     */
    @PreAuthorize("hasAuthority('quality:config:remove')")
    @DeleteMapping("/rule/{id}")
    public Result<Void> removeJudgmentRule(@PathVariable Long id) {
        JudgmentRule rule = new JudgmentRule();
        rule.setId(id);
        rule.setDeleted(1);
        judgmentRuleService.updateById(rule);
        return Result.success();
    }

    /**
     * 执行判定
     */
    @PostMapping("/rule/judge")
    public Result<IncomingInspectionItemVO> executeJudge(@RequestParam Long itemConfigId, @RequestParam String actualValue) {
        IncomingInspectionItemVO vo = judgmentRuleService.judge(itemConfigId, actualValue);
        return Result.success(vo);
    }

    // ==================== 检验项目配置管理 ====================

    /**
     * 查询检验项目配置列表
     */
    @PreAuthorize("hasAuthority('quality:config')")
    @GetMapping("/item/list")
    public Result<List<InspectionItemConfig>> listItemConfig(InspectionItemConfig query) {
        LambdaQueryWrapper<InspectionItemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getCategoryId() != null, InspectionItemConfig::getCategoryId, query.getCategoryId());
        wrapper.eq(query.getItemType() != null, InspectionItemConfig::getItemType, query.getItemType());
        wrapper.eq(query.getStatus() != null, InspectionItemConfig::getStatus, query.getStatus());
        wrapper.eq(InspectionItemConfig::getDeleted, 0);
        wrapper.orderByAsc(InspectionItemConfig::getSortOrder);
        List<InspectionItemConfig> list = inspectionItemConfigService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 根据品类ID获取检验项目配置列表（用于检验）
     */
    @GetMapping("/item/category/{categoryId}")
    public Result<List<IncomingInspectionItemVO>> listItemConfigByCategory(@PathVariable Long categoryId) {
        List<IncomingInspectionItemVO> list = inspectionItemConfigService.getItemConfigDetailList(categoryId);
        return Result.success(list);
    }

    /**
     * 新增检验项目配置
     */
    @PreAuthorize("hasAuthority('quality:config:add')")
    @PostMapping("/item")
    public Result<Void> addItemConfig(@RequestBody InspectionItemConfig config) {
        if (config.getStatus() == null) {
            config.setStatus(1);
        }
        inspectionItemConfigService.save(config);
        return Result.success();
    }

    /**
     * 修改检验项目配置
     */
    @PreAuthorize("hasAuthority('quality:config:edit')")
    @PutMapping("/item")
    public Result<Void> editItemConfig(@RequestBody InspectionItemConfig config) {
        inspectionItemConfigService.updateById(config);
        return Result.success();
    }

    /**
     * 删除检验项目配置
     */
    @PreAuthorize("hasAuthority('quality:config:remove')")
    @DeleteMapping("/item/{id}")
    public Result<Void> removeItemConfig(@PathVariable Long id) {
        InspectionItemConfig config = new InspectionItemConfig();
        config.setId(id);
        config.setDeleted(1);
        inspectionItemConfigService.updateById(config);
        return Result.success();
    }
}