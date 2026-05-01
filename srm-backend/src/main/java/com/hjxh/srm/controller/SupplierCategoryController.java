package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierCategory;
import com.hjxh.srm.service.SupplierCategoryService;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商品类管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/category")
public class SupplierCategoryController {

    @Autowired
    private SupplierCategoryService supplierCategoryService;

    /**
     * 查询品类树
     */
    @GetMapping("/tree")
    public Result<List<SupplierCategory>> tree() {
        List<SupplierCategory> tree = supplierCategoryService.getCategoryTree();
        return Result.success(tree);
    }

    /**
     * 查询品类列表
     */
    @GetMapping("/list")
    public Result<List<SupplierCategory>> list(SupplierCategory category) {
        LambdaQueryWrapper<SupplierCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(category.getCategoryName()), SupplierCategory::getCategoryName, category.getCategoryName());
        wrapper.eq(category.getCategoryType() != null, SupplierCategory::getCategoryType, category.getCategoryType());
        wrapper.eq(category.getStatus() != null, SupplierCategory::getStatus, category.getStatus());
        wrapper.eq(SupplierCategory::getDeleted, 0);
        wrapper.orderByAsc(SupplierCategory::getSort);
        List<SupplierCategory> list = supplierCategoryService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 根据ID查询品类详情
     */
    @PreAuthorize("hasAuthority('supplier:category')")
    @GetMapping("/{id}")
    public Result<SupplierCategory> getInfo(@PathVariable Long id) {
        SupplierCategory category = supplierCategoryService.getById(id);
        return Result.success(category);
    }

    /**
     * 新增品类
     */
    @PreAuthorize("hasAuthority('supplier:category')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody SupplierCategory category) {
        // 检查品类编码是否已存在
        LambdaQueryWrapper<SupplierCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierCategory::getCategoryCode, category.getCategoryCode());
        wrapper.eq(SupplierCategory::getDeleted, 0);
        if (supplierCategoryService.count(wrapper) > 0) {
            return Result.error("品类编码已存在");
        }
        category.setStatus(category.getStatus() != null ? category.getStatus() : 1);
        supplierCategoryService.save(category);
        return Result.success();
    }

    /**
     * 修改品类
     */
    @PreAuthorize("hasAuthority('supplier:category')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody SupplierCategory category) {
        if (category.getId() == null) {
            return Result.error("品类ID不能为空");
        }
        supplierCategoryService.updateById(category);
        return Result.success();
    }

    /**
     * 删除品类
     */
    @PreAuthorize("hasAuthority('supplier:category')")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        // 检查是否有子品类
        LambdaQueryWrapper<SupplierCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierCategory::getParentId, id);
        wrapper.eq(SupplierCategory::getDeleted, 0);
        if (supplierCategoryService.count(wrapper) > 0) {
            return Result.error("存在子品类，不能删除");
        }
        supplierCategoryService.removeById(id);
        return Result.success();
    }

    /**
     * 根据品类类型获取品类列表
     */
    @GetMapping("/type/{type}")
    public Result<List<SupplierCategory>> listByType(@PathVariable Integer type) {
        List<SupplierCategory> list = supplierCategoryService.listByType(type);
        return Result.success(list);
    }
}
