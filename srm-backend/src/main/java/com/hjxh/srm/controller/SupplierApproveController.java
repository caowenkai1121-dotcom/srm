package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierApproveRecord;
import com.hjxh.srm.service.SupplierApproveService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商审批管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/approve")
public class SupplierApproveController {

    @Autowired
    private SupplierApproveService supplierApproveService;

    @PostMapping("/submit/{supplierId}")
    public Result<Void> submitEntryApprove(@PathVariable Long supplierId) {
        supplierApproveService.submitEntryApprove(supplierId);
        return Result.success();
    }

    @PostMapping("/pass/{supplierId}")
    public Result<Void> approve(
            @PathVariable Long supplierId,
            @RequestParam String approveType,
            @RequestParam(required = false) String opinion) {
        supplierApproveService.approve(supplierId, approveType, opinion);
        return Result.success();
    }

    @PostMapping("/reject/{supplierId}")
    public Result<Void> reject(
            @PathVariable Long supplierId,
            @RequestParam String approveType,
            @RequestParam(required = false) String opinion) {
        supplierApproveService.reject(supplierId, approveType, opinion);
        return Result.success();
    }

    @GetMapping("/records/{supplierId}")
    public Result<List<SupplierApproveRecord>> getRecords(@PathVariable Long supplierId) {
        List<SupplierApproveRecord> records = supplierApproveService.getBySupplierId(supplierId);
        return Result.success(records);
    }

    @GetMapping("/pending")
    public Result<List<Long>> getPendingApproveList(
            @RequestParam String approveType,
            @RequestParam Integer approveLevel) {
        List<Long> supplierIds = supplierApproveService.getPendingApproveList(approveType, approveLevel);
        return Result.success(supplierIds);
    }
}
