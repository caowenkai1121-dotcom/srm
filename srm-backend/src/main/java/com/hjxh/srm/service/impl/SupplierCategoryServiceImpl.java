package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.SupplierCategory;
import com.hjxh.srm.mapper.SupplierCategoryMapper;
import com.hjxh.srm.service.SupplierCategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 供应商品类服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierCategoryServiceImpl extends ServiceImpl<SupplierCategoryMapper, SupplierCategory> implements SupplierCategoryService {

    @Override
    public List<SupplierCategory> getCategoryTree() {
        LambdaQueryWrapper<SupplierCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierCategory::getStatus, 1);
        wrapper.eq(SupplierCategory::getDeleted, 0);
        wrapper.orderByAsc(SupplierCategory::getSort);
        List<SupplierCategory> allCategories = list(wrapper);
        return buildTree(allCategories, 0L);
    }

    @Override
    public List<SupplierCategory> listByType(Integer categoryType) {
        LambdaQueryWrapper<SupplierCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierCategory::getCategoryType, categoryType);
        wrapper.eq(SupplierCategory::getStatus, 1);
        wrapper.eq(SupplierCategory::getDeleted, 0);
        wrapper.orderByAsc(SupplierCategory::getSort);
        return list(wrapper);
    }

    /**
     * 构建品类树
     */
    private List<SupplierCategory> buildTree(List<SupplierCategory> categories, Long parentId) {
        List<SupplierCategory> result = new ArrayList<>();
        for (SupplierCategory category : categories) {
            if (category.getParentId().equals(parentId)) {
                List<SupplierCategory> children = buildTree(categories, category.getId());
                result.add(category);
            }
        }
        return result;
    }
}
