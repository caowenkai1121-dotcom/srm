package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SourcingTemplate;
import com.hjxh.srm.vo.sourcing.SourcingInquiryVO;

import java.util.List;

/**
 * 寻源模板服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface SourcingTemplateService extends IService<SourcingTemplate> {

    /**
     * 获取模板列表
     */
    List<SourcingTemplate> listTemplates(Integer templateType);

    /**
     * 根据ID获取模板详情
     */
    SourcingTemplate getDetailById(Long id);

    /**
     * 保存模板
     */
    void saveTemplate(SourcingTemplate template);

    /**
     * 删除模板
     */
    void deleteTemplate(Long id);

    /**
     * 设置默认模板
     */
    void setDefaultTemplate(Long id);

    /**
     * 根据模板创建询价单
     */
    SourcingInquiryVO createFromTemplate(Long templateId);
}
