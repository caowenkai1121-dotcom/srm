package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierEvaluationTemplate;

import java.util.List;

/**
 * 供应商评估模板服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierEvaluationTemplateService extends IService<SupplierEvaluationTemplate> {

    /**
     * 获取启用的模板列表
     *
     * @return 模板列表
     */
    List<SupplierEvaluationTemplate> getEnabledTemplates();

    /**
     * 获取默认模板
     *
     * @return 默认模板
     */
    SupplierEvaluationTemplate getDefaultTemplate();

    /**
     * 保存模板
     *
     * @param template 模板信息
     */
    void saveTemplate(SupplierEvaluationTemplate template);

    /**
     * 更新模板
     *
     * @param template 模板信息
     */
    void updateTemplate(SupplierEvaluationTemplate template);

    /**
     * 删除模板
     *
     * @param id 模板ID
     */
    void deleteTemplate(Long id);

    /**
     * 设置默认模板
     *
     * @param id 模板ID
     */
    void setDefault(Long id);
}
