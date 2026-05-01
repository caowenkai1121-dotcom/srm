package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.InspectionItemConfig;
import com.hjxh.srm.vo.quality.IncomingInspectionItemVO;

import java.util.List;

/**
 * 检验项目配置服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface InspectionItemConfigService extends IService<InspectionItemConfig> {

    /**
     * 根据品类ID获取检验项目配置列表
     *
     * @param categoryId 品类ID
     * @return 检验项目配置列表
     */
    List<InspectionItemConfig> listByCategoryId(Long categoryId);

    /**
     * 根据物料ID获取检验项目配置列表
     *
     * @param materialId 物料ID
     * @return 检验项目配置列表
     */
    List<InspectionItemConfig> listByMaterialId(Long materialId);

    /**
     * 获取检验项目配置详情列表（用于检验）
     *
     * @param categoryId 品类ID
     * @return 检验项目详情列表
     */
    List<IncomingInspectionItemVO> getItemConfigDetailList(Long categoryId);
}