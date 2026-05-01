package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierBankAccount;
import com.hjxh.srm.service.SupplierBankAccountService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商银行账户管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/bank")
public class SupplierBankAccountController {

    @Autowired
    private SupplierBankAccountService supplierBankAccountService;

    @GetMapping("/supplier/{supplierId}")
    public Result<List<SupplierBankAccount>> getBySupplierId(@PathVariable Long supplierId) {
        List<SupplierBankAccount> list = supplierBankAccountService.getBySupplierId(supplierId);
        return Result.success(list);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierBankAccount account) {
        supplierBankAccountService.saveAccount(account);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SupplierBankAccount account) {
        if (account.getId() == null) {
            return Result.error("银行账户ID不能为空");
        }
        supplierBankAccountService.updateAccount(account);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        supplierBankAccountService.deleteAccount(id);
        return Result.success();
    }

    @PutMapping("/setDefault/{supplierId}/{accountId}")
    public Result<Void> setDefault(@PathVariable Long supplierId, @PathVariable Long accountId) {
        supplierBankAccountService.setDefault(supplierId, accountId);
        return Result.success();
    }

    @GetMapping("/default/{supplierId}")
    public Result<SupplierBankAccount> getDefaultAccount(@PathVariable Long supplierId) {
        SupplierBankAccount account = supplierBankAccountService.getDefaultAccount(supplierId);
        return Result.success(account);
    }
}
