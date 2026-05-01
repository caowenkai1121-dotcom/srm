package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierCategory;

import java.util.List;

/**
 * 供应商品类服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierCategoryService extends IService<SupplierCategory> {

    /**
     * 获取品类树
     *
     * @return 品类树
     */
    List<SupplierCategory> getCategoryTree();

    /**
     * 根据品类类型获取品类列表
     *
     * @param categoryType 品类类型
     * @return 品类列表
     */
    List<SupplierCategory> listByType(Integer categoryType);
}
