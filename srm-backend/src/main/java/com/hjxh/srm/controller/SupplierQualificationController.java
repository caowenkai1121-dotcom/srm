package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierQualification;
import com.hjxh.srm.service.SupplierQualificationService;


import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 供应商资质管理控制器
 */
@RestController
@RequestMapping("/supplier/qualification")
public class SupplierQualificationController {

    @Resource
    private SupplierQualificationService qualificationService;

    @GetMapping("/supplier/{supplierId}")
    public Result<List<SupplierQualification>> getBySupplierId(@PathVariable Long supplierId) {
        List<SupplierQualification> list = qualificationService.getBySupplierId(supplierId);
        return Result.success(list);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierQualification qualification) {
        qualificationService.saveQualification(qualification);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SupplierQualification qualification) {
        qualificationService.updateQualification(qualification);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        qualificationService.deleteQualification(id);
        return Result.success();
    }

    @GetMapping("/expiring")
    public Result<List<SupplierQualification>> getExpiring(@RequestParam(defaultValue = "30") Integer days) {
        List<SupplierQualification> list = qualificationService.getExpiringQualifications(days);
        return Result.success(list);
    }
}
