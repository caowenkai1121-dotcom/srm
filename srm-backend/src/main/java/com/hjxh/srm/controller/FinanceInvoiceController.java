package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.service.FinanceInvoiceService;
import com.hjxh.srm.vo.finance.FinanceInvoiceVO;
import com.hjxh.srm.vo.finance.FinanceInvoiceVerifyResultVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 发票管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/finance/invoice")
public class FinanceInvoiceController {

    @Autowired
    private FinanceInvoiceService invoiceService;

    /**
     * 分页查询发票列表
     */
    @PreAuthorize("hasAuthority('finance:invoice')")
    @GetMapping("/page")
    public Result<PageResult<FinanceInvoiceVO>> page(FinanceInvoiceQueryDTO query) {
        PageResult<FinanceInvoiceVO> result = invoiceService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 查询发票列表（简单查询）
     */
    @PreAuthorize("hasAuthority('finance:invoice')")
    @GetMapping("/list")
    public Result<List<FinanceInvoiceVO>> list(FinanceInvoiceQueryDTO query) {
        query.setPage(1);
        query.setPageSize(1000);
        PageResult<FinanceInvoiceVO> result = invoiceService.queryPage(query);
        return Result.success(result.getRecords());
    }

    /**
     * 根据ID查询发票详情
     */
    @PreAuthorize("hasAuthority('finance:invoice')")
    @GetMapping("/{id}")
    public Result<FinanceInvoiceVO> getInfo(@PathVariable Long id) {
        FinanceInvoiceVO vo = invoiceService.getDetailById(id);
        return Result.success(vo);
    }

    /**
     * 发票登记
     */
    @PreAuthorize("hasAuthority('finance:invoice:add')")
    @PostMapping("/register")
    public Result<Long> register(@RequestBody FinanceInvoiceRegisterDTO dto) {
        Long id = invoiceService.registerInvoice(dto);
        return Result.success("发票登记成功", id);
    }

    /**
     * 发票验真
     */
    @PreAuthorize("hasAuthority('finance:invoice:verify')")
    @PostMapping("/verify")
    public Result<FinanceInvoiceVerifyResultVO> verify(@RequestBody FinanceInvoiceVerifyDTO dto) {
        FinanceInvoiceVerifyResultVO result = invoiceService.verifyInvoice(dto);
        return Result.success(result);
    }

    /**
     * 发票勾稽
     */
    @PreAuthorize("hasAuthority('finance:invoice:relate')")
    @PostMapping("/relate")
    public Result<Void> relate(@RequestBody FinanceInvoiceRelationDTO dto) {
        invoiceService.relateInvoice(dto);
        return Result.success();
    }

    /**
     * 解除勾稽
     */
    @PreAuthorize("hasAuthority('finance:invoice:relate')")
    @DeleteMapping("/unrelate/{relationId}")
    public Result<Void> unrelate(@PathVariable Long relationId) {
        invoiceService.unrelateInvoice(relationId);
        return Result.success();
    }

    /**
     * 审核发票
     */
    @PreAuthorize("hasAuthority('finance:invoice:audit')")
    @PostMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Long id, @RequestParam Integer auditStatus, @RequestParam String auditBy, @RequestParam(required = false) String opinion) {
        invoiceService.auditInvoice(id, auditStatus, auditBy, opinion);
        return Result.success();
    }

    /**
     * 删除发票
     */
    @PreAuthorize("hasAuthority('finance:invoice:delete')")
    @DeleteMapping
    public Result<Void> delete(@RequestBody List<Long> ids) {
        invoiceService.deleteInvoices(ids);
        return Result.success();
    }

    /**
     * 根据对账单获取发票列表
     */
    @PreAuthorize("hasAuthority('finance:invoice')")
    @GetMapping("/by-reconciliation/{reconciliationId}")
    public Result<List<FinanceInvoiceVO>> getByReconciliation(@PathVariable Long reconciliationId) {
        List<FinanceInvoiceVO> list = invoiceService.getByReconciliationId(reconciliationId);
        return Result.success(list);
    }

    /**
     * 根据供应商获取发票列表
     */
    @PreAuthorize("hasAuthority('finance:invoice')")
    @GetMapping("/by-supplier/{supplierId}")
    public Result<List<FinanceInvoiceVO>> getBySupplier(@PathVariable Long supplierId) {
        List<FinanceInvoiceVO> list = invoiceService.getBySupplierId(supplierId);
        return Result.success(list);
    }
}