package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.entity.SupplierEvaluationTemplate;
import com.hjxh.srm.mapper.SupplierEvaluationTemplateMapper;
import com.hjxh.srm.service.SupplierEvaluationTemplateService;
import com.hjxh.srm.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商评估模板服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierEvaluationTemplateServiceImpl extends ServiceImpl<SupplierEvaluationTemplateMapper, SupplierEvaluationTemplate> implements SupplierEvaluationTemplateService {

    @Override
    public List<SupplierEvaluationTemplate> getEnabledTemplates() {
        LambdaQueryWrapper<SupplierEvaluationTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierEvaluationTemplate::getStatus, 1)
               .eq(SupplierEvaluationTemplate::getDeleted, 0)
               .orderByDesc(SupplierEvaluationTemplate::getIsDefault)
               .orderByDesc(SupplierEvaluationTemplate::getCreateTime);
        return list(wrapper);
    }

    @Override
    public SupplierEvaluationTemplate getDefaultTemplate() {
        LambdaQueryWrapper<SupplierEvaluationTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierEvaluationTemplate::getIsDefault, 1)
               .eq(SupplierEvaluationTemplate::getStatus, 1)
               .eq(SupplierEvaluationTemplate::getDeleted, 0);
        return getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTemplate(SupplierEvaluationTemplate template) {
        template.setStatus(1);
        template.setCreateTime(LocalDateTime.now());
        template.setCreateBy(SecurityUtils.getUsername());
        if (template.getIsDefault() == null) {
            template.setIsDefault(0);
        }
        // 如果设置为默认，先清除其他默认
        if (template.getIsDefault() == 1) {
            clearDefault();
        }
        save(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(SupplierEvaluationTemplate template) {
        template.setUpdateTime(LocalDateTime.now());
        template.setUpdateBy(SecurityUtils.getUsername());
        // 如果设置为默认，先清除其他默认
        if (template.getIsDefault() != null && template.getIsDefault() == 1) {
            clearDefault();
        }
        updateById(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        SupplierEvaluationTemplate template = new SupplierEvaluationTemplate();
        template.setId(id);
        template.setDeleted(1);
        template.setUpdateTime(LocalDateTime.now());
        updateById(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        // 先清除所有默认
        clearDefault();
        // 设置新的默认
        LambdaUpdateWrapper<SupplierEvaluationTemplate> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SupplierEvaluationTemplate::getId, id)
               .set(SupplierEvaluationTemplate::getIsDefault, 1)
               .set(SupplierEvaluationTemplate::getUpdateTime, LocalDateTime.now())
               .set(SupplierEvaluationTemplate::getUpdateBy, SecurityUtils.getUsername());
        update(wrapper);
    }

    /**
     * 清除默认模板
     */
    private void clearDefault() {
        LambdaUpdateWrapper<SupplierEvaluationTemplate> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SupplierEvaluationTemplate::getIsDefault, 1)
               .set(SupplierEvaluationTemplate::getIsDefault, 0);
        update(wrapper);
    }
}
