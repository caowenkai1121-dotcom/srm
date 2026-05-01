package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierContact;
import com.hjxh.srm.service.SupplierContactService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商联系人管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/contact")
public class SupplierContactController {

    @Autowired
    private SupplierContactService supplierContactService;

    @GetMapping("/supplier/{supplierId}")
    public Result<List<SupplierContact>> getBySupplierId(@PathVariable Long supplierId) {
        List<SupplierContact> list = supplierContactService.getBySupplierId(supplierId);
        return Result.success(list);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierContact contact) {
        supplierContactService.saveContact(contact);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SupplierContact contact) {
        if (contact.getId() == null) {
            return Result.error("联系人ID不能为空");
        }
        supplierContactService.updateContact(contact);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        supplierContactService.deleteContact(id);
        return Result.success();
    }

    @PutMapping("/setDefault/{supplierId}/{contactId}")
    public Result<Void> setDefault(@PathVariable Long supplierId, @PathVariable Long contactId) {
        supplierContactService.setDefault(supplierId, contactId);
        return Result.success();
    }

    @GetMapping("/default/{supplierId}")
    public Result<SupplierContact> getDefaultContact(@PathVariable Long supplierId) {
        SupplierContact contact = supplierContactService.getDefaultContact(supplierId);
        return Result.success(contact);
    }
}
