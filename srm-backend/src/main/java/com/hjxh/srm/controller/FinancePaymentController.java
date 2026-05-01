package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.service.FinancePaymentService;
import com.hjxh.srm.vo.finance.FinancePaymentStatisticsVO;
import com.hjxh.srm.vo.finance.FinancePaymentVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 付款管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/finance/payment")
public class FinancePaymentController {

    @Autowired
    private FinancePaymentService paymentService;

    /**
     * 分页查询付款单列表
     */
    @PreAuthorize("hasAuthority('finance:payment')")
    @GetMapping("/page")
    public Result<PageResult<FinancePaymentVO>> page(FinancePaymentQueryDTO query) {
        PageResult<FinancePaymentVO> result = paymentService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 查询付款单列表（简单查询）
     */
    @PreAuthorize("hasAuthority('finance:payment')")
    @GetMapping("/list")
    public Result<List<FinancePaymentVO>> list(FinancePaymentQueryDTO query) {
        query.setPage(1);
        query.setPageSize(1000);
        PageResult<FinancePaymentVO> result = paymentService.queryPage(query);
        return Result.success(result.getRecords());
    }

    /**
     * 根据ID查询付款单详情
     */
    @PreAuthorize("hasAuthority('finance:payment')")
    @GetMapping("/{id}")
    public Result<FinancePaymentVO> getInfo(@PathVariable Long id) {
        FinancePaymentVO vo = paymentService.getDetailById(id);
        return Result.success(vo);
    }

    /**
     * 申请付款
     */
    @PreAuthorize("hasAuthority('finance:payment:add')")
    @PostMapping("/apply")
    public Result<Long> apply(@RequestBody FinancePaymentApplyDTO dto) {
        Long id = paymentService.applyPayment(dto);
        return Result.success("付款申请提交成功", id);
    }

    /**
     * 审批付款
     */
    @PreAuthorize("hasAuthority('finance:payment:audit')")
    @PostMapping("/approve")
    public Result<Void> approve(@RequestBody FinancePaymentApprovalDTO dto) {
        paymentService.approvePayment(dto);
        return Result.success();
    }

    /**
     * 确认付款
     */
    @PreAuthorize("hasAuthority('finance:payment:pay')")
    @PostMapping("/confirm/{id}")
    public Result<Void> confirm(@PathVariable Long id, @RequestParam(required = false) String paymentVoucher) {
        paymentService.confirmPayment(id, paymentVoucher);
        return Result.success();
    }

    /**
     * 拒绝付款
     */
    @PreAuthorize("hasAuthority('finance:payment:pay')")
    @PostMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id, @RequestParam String reason) {
        paymentService.rejectPayment(id, reason);
        return Result.success();
    }

    /**
     * 获取付款统计
     */
    @PreAuthorize("hasAuthority('finance:payment')")
    @GetMapping("/statistics")
    public Result<FinancePaymentStatisticsVO> statistics(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        FinancePaymentStatisticsVO statistics = paymentService.getStatistics(supplierId, startDate, endDate);
        return Result.success(statistics);
    }

    /**
     * 删除付款单
     */
    @PreAuthorize("hasAuthority('finance:payment:delete')")
    @DeleteMapping
    public Result<Void> delete(@RequestBody List<Long> ids) {
        paymentService.deletePayments(ids);
        return Result.success();
    }
}