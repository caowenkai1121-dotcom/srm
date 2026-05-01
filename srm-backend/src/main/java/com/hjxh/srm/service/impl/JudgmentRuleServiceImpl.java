package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.dto.quality.JudgmentRuleDTO;
import com.hjxh.srm.entity.JudgmentRule;
import com.hjxh.srm.mapper.JudgmentRuleMapper;
import com.hjxh.srm.service.JudgmentRuleService;
import com.hjxh.srm.vo.quality.IncomingInspectionItemVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 判定规则服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class JudgmentRuleServiceImpl extends ServiceImpl<JudgmentRuleMapper, JudgmentRule> implements JudgmentRuleService {

    @Override
    public Long createRule(JudgmentRuleDTO dto) {
        JudgmentRule rule = new JudgmentRule();
        BeanUtils.copyProperties(dto, rule);
        rule.setRuleCode("JR" + System.currentTimeMillis());
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        save(rule);
        return rule.getId();
    }

    @Override
    public void updateRule(JudgmentRuleDTO dto) {
        JudgmentRule rule = getById(dto.getId());
        if (rule == null) {
            throw new RuntimeException("判定规则不存在");
        }
        BeanUtils.copyProperties(dto, rule);
        updateById(rule);
    }

    @Override
    public JudgmentRule getByItemConfigId(Long itemConfigId) {
        LambdaQueryWrapper<JudgmentRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JudgmentRule::getItemConfigId, itemConfigId);
        wrapper.eq(JudgmentRule::getStatus, 1);
        wrapper.eq(JudgmentRule::getDeleted, 0);
        return getOne(wrapper);
    }

    @Override
    public IncomingInspectionItemVO judge(Long itemConfigId, String actualValue) {
        JudgmentRule rule = getByItemConfigId(itemConfigId);
        if (rule == null) {
            return null;
        }

        IncomingInspectionItemVO itemVO = new IncomingInspectionItemVO();
        itemVO.setItemConfigId(itemConfigId);

        // 执行判定
        boolean isQualified = executeJudgment(rule, actualValue);
        itemVO.setResult(isQualified ? 1 : 2);
        itemVO.setResultName(isQualified ? "合格" : "不合格");

        if (!isQualified) {
            itemVO.setDefectLevel(rule.getDefectLevel());
            itemVO.setDefectLevelName(getDefectLevelName(rule.getDefectLevel()));
        }

        return itemVO;
    }

    private boolean executeJudgment(JudgmentRule rule, String actualValue) {
        if (actualValue == null || actualValue.isEmpty()) {
            return false;
        }

        Integer judgmentType = rule.getJudgmentType();
        Integer condition = rule.getCondition();

        try {
            if (judgmentType == 1) {
                // 数值判定
                double actual = Double.parseDouble(actualValue);
                double standard = Double.parseDouble(rule.getStandardValue());

                switch (condition) {
                    case 1: // 等于
                        return actual == standard;
                    case 2: // 不等于
                        return actual != standard;
                    case 3: // 大于
                        return actual > standard;
                    case 4: // 大于等于
                        return actual >= standard;
                    case 5: // 小于
                        return actual < standard;
                    case 6: // 小于等于
                        return actual <= standard;
                    case 7: // 范围内
                        double lower = rule.getToleranceLower() != null ? Double.parseDouble(rule.getToleranceLower()) : standard;
                        double upper = rule.getToleranceUpper() != null ? Double.parseDouble(rule.getToleranceUpper()) : standard;
                        return actual >= lower && actual <= upper;
                    case 8: // 范围外
                        double lowerLimit = rule.getToleranceLower() != null ? Double.parseDouble(rule.getToleranceLower()) : standard;
                        double upperLimit = rule.getToleranceUpper() != null ? Double.parseDouble(rule.getToleranceUpper()) : standard;
                        return actual < lowerLimit || actual > upperLimit;
                    default:
                        return false;
                }
            } else if (judgmentType == 2) {
                // 文本判定
                switch (condition) {
                    case 1: // 等于
                        return actualValue.equals(rule.getStandardValue());
                    case 2: // 不等于
                        return !actualValue.equals(rule.getStandardValue());
                    default:
                        return false;
                }
            } else if (judgmentType == 3) {
                // 外观判定，默认合格
                return true;
            }
        } catch (NumberFormatException e) {
            return false;
        }

        return false;
    }

    private String getDefectLevelName(Integer level) {
        if (level == null) return "";
        switch (level) {
            case 1: return "轻微";
            case 2: return "一般";
            case 3: return "严重";
            case 4: return "致命";
            default: return "";
        }
    }
}