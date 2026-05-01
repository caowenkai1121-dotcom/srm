package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierRiskRule;

import java.util.List;

/**
 * 供应商风险规则服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierRiskRuleService extends IService<SupplierRiskRule> {

    /**
     * 分页查询风险规则
     *
     * @param ruleName 规则名称
     * @param riskType 风险类型
     * @param isEnabled 是否启用
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<SupplierRiskRule> queryPage(String ruleName, Integer riskType, Integer isEnabled, Integer page, Integer pageSize);

    /**
     * 获取启用的规则列表
     *
     * @return 规则列表
     */
    List<SupplierRiskRule> getEnabledRules();

    /**
     * 根据风险类型获取规则列表
     *
     * @param riskType 风险类型
     * @return 规则列表
     */
    List<SupplierRiskRule> getByRiskType(Integer riskType);

    /**
     * 保存规则
     *
     * @param rule 规则信息
     */
    void saveRule(SupplierRiskRule rule);

    /**
     * 更新规则
     *
     * @param rule 规则信息
     */
    void updateRule(SupplierRiskRule rule);

    /**
     * 删除规则
     *
     * @param id 规则ID
     */
    void deleteRule(Long id);

    /**
     * 更新启用状态
     *
     * @param id 规则ID
     * @param isEnabled 是否启用
     */
    void updateEnabled(Long id, Integer isEnabled);

    /**
     * 执行风险扫描
     */
    void executeRiskScan();
}
