package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierRiskRule;
import com.hjxh.srm.mapper.SupplierRiskRuleMapper;
import com.hjxh.srm.service.SupplierRiskRuleService;
import com.hjxh.srm.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商风险规则服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierRiskRuleServiceImpl extends ServiceImpl<SupplierRiskRuleMapper, SupplierRiskRule> implements SupplierRiskRuleService {

    @Override
    public PageResult<SupplierRiskRule> queryPage(String ruleName, Integer riskType, Integer isEnabled, Integer page, Integer pageSize) {
        Page<SupplierRiskRule> pageParam = new Page<>(page, pageSize);

        LambdaQueryWrapper<SupplierRiskRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(ruleName), SupplierRiskRule::getRuleName, ruleName);
        wrapper.eq(riskType != null, SupplierRiskRule::getRiskType, riskType);
        wrapper.eq(isEnabled != null, SupplierRiskRule::getIsEnabled, isEnabled);
        wrapper.eq(SupplierRiskRule::getDeleted, 0);
        wrapper.orderByDesc(SupplierRiskRule::getCreateTime);

        Page<SupplierRiskRule> result = page(pageParam, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public List<SupplierRiskRule> getEnabledRules() {
        LambdaQueryWrapper<SupplierRiskRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierRiskRule::getIsEnabled, 1)
               .eq(SupplierRiskRule::getDeleted, 0)
               .orderByAsc(SupplierRiskRule::getRiskLevel);
        return list(wrapper);
    }

    @Override
    public List<SupplierRiskRule> getByRiskType(Integer riskType) {
        LambdaQueryWrapper<SupplierRiskRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierRiskRule::getRiskType, riskType)
               .eq(SupplierRiskRule::getIsEnabled, 1)
               .eq(SupplierRiskRule::getDeleted, 0);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRule(SupplierRiskRule rule) {
        rule.setIsEnabled(1);
        rule.setCreateTime(LocalDateTime.now());
        rule.setCreateBy(SecurityUtils.getUsername());
        save(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRule(SupplierRiskRule rule) {
        rule.setUpdateTime(LocalDateTime.now());
        rule.setUpdateBy(SecurityUtils.getUsername());
        updateById(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRule(Long id) {
        SupplierRiskRule rule = new SupplierRiskRule();
        rule.setId(id);
        rule.setDeleted(1);
        rule.setUpdateTime(LocalDateTime.now());
        updateById(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEnabled(Long id, Integer isEnabled) {
        SupplierRiskRule rule = new SupplierRiskRule();
        rule.setId(id);
        rule.setIsEnabled(isEnabled);
        rule.setUpdateTime(LocalDateTime.now());
        updateById(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeRiskScan() {
        // 获取所有启用的规则
        List<SupplierRiskRule> rules = getEnabledRules();

        // 遍历规则执行扫描
        for (SupplierRiskRule rule : rules) {
            switch (rule.getRuleExpression()) {
                case "qualification_expiring":
                    // TODO: 资质到期扫描
                    break;
                case "performance_decline":
                    // TODO: 绩效下滑扫描
                    break;
                case "delivery_delay_rate":
                    // TODO: 交付延迟率扫描
                    break;
                case "quality_complaint_count":
                    // TODO: 质量投诉扫描
                    break;
                case "no_cooperation_months":
                    // TODO: 合作中断扫描
                    break;
                default:
                    break;
            }
        }
    }
}
