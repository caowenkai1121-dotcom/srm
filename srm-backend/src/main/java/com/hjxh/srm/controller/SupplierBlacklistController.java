package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierBlacklist;
import com.hjxh.srm.service.SupplierBlacklistService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 供应商黑名单管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/blacklist")
public class SupplierBlacklistController {

    @Autowired
    private SupplierBlacklistService supplierBlacklistService;

    @GetMapping("/list")
    public Result<PageResult<SupplierBlacklist>> list(
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SupplierBlacklist> result = supplierBlacklistService.queryPage(supplierName, status, page, pageSize);
        return Result.success(result);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierBlacklist blacklist) {
        supplierBlacklistService.addToBlacklist(blacklist);
        return Result.success();
    }

    @PutMapping("/remove/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        supplierBlacklistService.removeFromBlacklist(id);
        return Result.success();
    }

    @GetMapping("/check/{supplierId}")
    public Result<Boolean> check(@PathVariable Long supplierId) {
        boolean inBlacklist = supplierBlacklistService.isInBlacklist(supplierId);
        return Result.success(inBlacklist);
    }

    @GetMapping("/supplier/{supplierId}")
    public Result<SupplierBlacklist> getBySupplierId(@PathVariable Long supplierId) {
        SupplierBlacklist blacklist = supplierBlacklistService.getBySupplierId(supplierId);
        return Result.success(blacklist);
    }
}
