package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.QualityStandard;

import java.util.List;

/**
 * 质检标准服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface QualityStandardService extends IService<QualityStandard> {

    /**
     * 根据品类ID获取质检标准列表
     *
     * @param categoryId 品类ID
     * @return 质检标准列表
     */
    List<QualityStandard> listByCategoryId(Long categoryId);

    /**
     * 根据品类ID列表获取质检标准
     *
     * @param categoryIds 品类ID列表
     * @return 质检标准列表
     */
    List<QualityStandard> listByCategoryIds(List<Long> categoryIds);

    /**
     * 根据检验项目获取质检标准
     *
     * @param inspectionItem 检验项目
     * @return 质检标准
     */
    QualityStandard getByInspectionItem(String inspectionItem);

    /**
     * 复制质检标准
     *
     * @param sourceId 源标准ID
     * @param targetCategoryId 目标品类ID
     * @return 新标准ID
     */
    Long copyStandard(Long sourceId, Long targetCategoryId);

    /**
     * 批量更新状态
     *
     * @param ids 标准ID列表
     * @param status 状态
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
