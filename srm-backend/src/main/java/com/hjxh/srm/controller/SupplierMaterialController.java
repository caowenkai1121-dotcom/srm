package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierMaterial;
import com.hjxh.srm.service.SupplierMaterialService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应物料管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/material")
public class SupplierMaterialController {

    @Autowired
    private SupplierMaterialService supplierMaterialService;

    @GetMapping("/list")
    public Result<PageResult<SupplierMaterial>> list(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String materialName,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SupplierMaterial> result = supplierMaterialService.queryPage(supplierId, materialName, materialCode, status, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/supplier/{supplierId}")
    public Result<List<SupplierMaterial>> getBySupplierId(@PathVariable Long supplierId) {
        List<SupplierMaterial> list = supplierMaterialService.getBySupplierId(supplierId);
        return Result.success(list);
    }

    @GetMapping("/code/{materialCode}")
    public Result<List<SupplierMaterial>> getByMaterialCode(@PathVariable String materialCode) {
        List<SupplierMaterial> list = supplierMaterialService.getByMaterialCode(materialCode);
        return Result.success(list);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierMaterial material) {
        supplierMaterialService.saveMaterial(material);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SupplierMaterial material) {
        if (material.getId() == null) {
            return Result.error("物料ID不能为空");
        }
        supplierMaterialService.updateMaterial(material);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        supplierMaterialService.deleteMaterial(id);
        return Result.success();
    }

    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        supplierMaterialService.updateStatus(id, status);
        return Result.success();
    }
}
