package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.dto.quality.JudgmentRuleDTO;
import com.hjxh.srm.entity.JudgmentRule;
import com.hjxh.srm.vo.quality.IncomingInspectionItemVO;

/**
 * 判定规则服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface JudgmentRuleService extends IService<JudgmentRule> {

    /**
     * 创建判定规则
     *
     * @param dto 判定规则DTO
     * @return 规则ID
     */
    Long createRule(JudgmentRuleDTO dto);

    /**
     * 更新判定规则
     *
     * @param dto 判定规则DTO
     */
    void updateRule(JudgmentRuleDTO dto);

    /**
     * 根据检验项目配置ID获取判定规则
     *
     * @param itemConfigId 检验项目配置ID
     * @return 判定规则
     */
    JudgmentRule getByItemConfigId(Long itemConfigId);

    /**
     * 执行判定
     *
     * @param itemConfigId 检验项目配置ID
     * @param actualValue 实测值
     * @return 判定结果
     */
    IncomingInspectionItemVO judge(Long itemConfigId, String actualValue);
}