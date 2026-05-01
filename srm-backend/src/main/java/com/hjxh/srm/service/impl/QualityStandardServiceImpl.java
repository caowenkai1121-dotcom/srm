package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.QualityStandard;
import com.hjxh.srm.mapper.QualityStandardMapper;
import com.hjxh.srm.service.QualityStandardService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 质检标准服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class QualityStandardServiceImpl extends ServiceImpl<QualityStandardMapper, QualityStandard> implements QualityStandardService {

    @Override
    public List<QualityStandard> listByCategoryId(Long categoryId) {
        LambdaQueryWrapper<QualityStandard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityStandard::getCategoryId, categoryId);
        wrapper.eq(QualityStandard::getStatus, 1);
        wrapper.eq(QualityStandard::getDeleted, 0);
        return list(wrapper);
    }

    /**
     * 根据品类ID列表获取质检标准
     *
     * @param categoryIds 品类ID列表
     * @return 质检标准列表
     */
    public List<QualityStandard> listByCategoryIds(List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<QualityStandard> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(QualityStandard::getCategoryId, categoryIds);
        wrapper.eq(QualityStandard::getStatus, 1);
        wrapper.eq(QualityStandard::getDeleted, 0);
        return list(wrapper);
    }

    /**
     * 根据检验项目获取质检标准
     *
     * @param inspectionItem 检验项目
     * @return 质检标准
     */
    public QualityStandard getByInspectionItem(String inspectionItem) {
        LambdaQueryWrapper<QualityStandard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityStandard::getInspectionItem, inspectionItem);
        wrapper.eq(QualityStandard::getStatus, 1);
        wrapper.eq(QualityStandard::getDeleted, 0);
        return getOne(wrapper);
    }

    /**
     * 复制质检标准
     *
     * @param sourceId 源标准ID
     * @param targetCategoryId 目标品类ID
     * @return 新标准ID
     */
    public Long copyStandard(Long sourceId, Long targetCategoryId) {
        QualityStandard source = getById(sourceId);
        if (source == null) {
            throw new RuntimeException("源质检标准不存在");
        }

        QualityStandard target = new QualityStandard();
        target.setStandardName(source.getStandardName() + "(复制)");
        target.setCategoryId(targetCategoryId);
        target.setInspectionItem(source.getInspectionItem());
        target.setInspectionMethod(source.getInspectionMethod());
        target.setStandardValue(source.getStandardValue());
        target.setTolerance(source.getTolerance());
        target.setStatus(1);
        save(target);

        return target.getId();
    }

    /**
     * 批量更新状态
     *
     * @param ids 标准ID列表
     * @param status 状态
     */
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            QualityStandard standard = new QualityStandard();
            standard.setId(id);
            standard.setStatus(status);
            updateById(standard);
        }
    }
}
