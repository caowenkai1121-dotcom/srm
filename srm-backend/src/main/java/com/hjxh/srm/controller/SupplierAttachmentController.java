package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierAttachment;
import com.hjxh.srm.service.SupplierAttachmentService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商附件管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/attachment")
public class SupplierAttachmentController {

    @Autowired
    private SupplierAttachmentService supplierAttachmentService;

    @GetMapping("/supplier/{supplierId}")
    public Result<List<SupplierAttachment>> getBySupplierId(@PathVariable Long supplierId) {
        List<SupplierAttachment> list = supplierAttachmentService.getBySupplierId(supplierId);
        return Result.success(list);
    }

    @GetMapping("/supplier/{supplierId}/category/{category}")
    public Result<List<SupplierAttachment>> getBySupplierIdAndCategory(
            @PathVariable Long supplierId, @PathVariable String category) {
        List<SupplierAttachment> list = supplierAttachmentService.getBySupplierIdAndCategory(supplierId, category);
        return Result.success(list);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierAttachment attachment) {
        supplierAttachmentService.saveAttachment(attachment);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        supplierAttachmentService.deleteAttachment(id);
        return Result.success();
    }

    @PostMapping("/download/{id}")
    public Result<Void> download(@PathVariable Long id) {
        supplierAttachmentService.incrementDownloadCount(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<SupplierAttachment> getDetail(@PathVariable Long id) {
        SupplierAttachment attachment = supplierAttachmentService.getAttachmentById(id);
        return Result.success(attachment);
    }
}
