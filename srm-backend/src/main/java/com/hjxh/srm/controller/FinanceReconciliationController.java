package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.service.FinanceReconciliationService;
import com.hjxh.srm.vo.finance.FinanceDiffHandleVO;
import com.hjxh.srm.vo.finance.FinanceReconciliationVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对账管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/finance/reconciliation")
public class FinanceReconciliationController {

    @Autowired
    private FinanceReconciliationService reconciliationService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> result = new HashMap<>();
        String totalSql = "SELECT COUNT(*) FROM finance_reconciliation WHERE deleted = 0";
        result.put("totalCount", jdbcTemplate.queryForObject(totalSql, Integer.class));
        String pendingSql = "SELECT COUNT(*) FROM finance_reconciliation WHERE deleted = 0 AND reconciliation_status = 1";
        result.put("pendingCount", jdbcTemplate.queryForObject(pendingSql, Integer.class));
        String confirmedSql = "SELECT COUNT(*) FROM finance_reconciliation WHERE deleted = 0 AND reconciliation_status = 3";
        result.put("confirmedCount", jdbcTemplate.queryForObject(confirmedSql, Integer.class));
        String diffSql = "SELECT COUNT(*) FROM finance_reconciliation WHERE deleted = 0 AND reconciliation_status = 4";
        result.put("diffCount", jdbcTemplate.queryForObject(diffSql, Integer.class));
        return Result.success(result);
    }

    /**
     * 分页查询对账单列表
     */
    @PreAuthorize("hasAuthority('finance:reconciliation')")
    @GetMapping("/page")
    public Result<PageResult<FinanceReconciliationVO>> page(FinanceReconciliationQueryDTO query) {
        PageResult<FinanceReconciliationVO> result = reconciliationService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 查询对账单列表（简单查询）
     */
    @PreAuthorize("hasAuthority('finance:reconciliation')")
    @GetMapping("/list")
    public Result<List<FinanceReconciliationVO>> list(FinanceReconciliationQueryDTO query) {
        query.setPage(1);
        query.setPageSize(1000);
        PageResult<FinanceReconciliationVO> result = reconciliationService.queryPage(query);
        return Result.success(result.getRecords());
    }

    /**
     * 根据ID查询对账单详情
     */
    @PreAuthorize("hasAuthority('finance:reconciliation')")
    @GetMapping("/{id}")
    public Result<FinanceReconciliationVO> getInfo(@PathVariable Long id) {
        FinanceReconciliationVO vo = reconciliationService.getDetailById(id);
        return Result.success(vo);
    }

    /**
     * 自动生成对账单
     */
    @PreAuthorize("hasAuthority('finance:reconciliation:add')")
    @PostMapping("/generate")
    public Result<Long> generate(@RequestBody FinanceReconciliationGenerateDTO dto) {
        Long id = reconciliationService.generateReconciliation(dto);
        return Result.success("对账单生成成功", id);
    }

    /**
     * 在线确认对账
     */
    @PreAuthorize("hasAuthority('finance:reconciliation:edit')")
    @PostMapping("/confirm")
    public Result<Void> confirm(@RequestBody FinanceReconciliationConfirmDTO dto) {
        reconciliationService.confirmReconciliation(dto);
        return Result.success();
    }

    /**
     * 提出异议
     */
    @PreAuthorize("hasAuthority('finance:reconciliation:edit')")
    @PostMapping("/object/{id}")
    public Result<Void> object(@PathVariable Long id, @RequestParam String reason) {
        reconciliationService.objectReconciliation(id, reason);
        return Result.success();
    }

    /**
     * 处理差异
     */
    @PreAuthorize("hasAuthority('finance:reconciliation:handle')")
    @PostMapping("/handle-diff")
    public Result<Void> handleDiff(@RequestBody FinanceDiffHandleDTO dto) {
        reconciliationService.handleDiff(dto);
        return Result.success();
    }

    /**
     * 审核差异处理
     */
    @PreAuthorize("hasAuthority('finance:reconciliation:audit')")
    @PostMapping("/audit-diff/{handleId}")
    public Result<Void> auditDiff(@PathVariable Long handleId, @RequestParam Boolean approved, @RequestParam(required = false) String opinion) {
        reconciliationService.auditDiffHandle(handleId, approved, opinion);
        return Result.success();
    }

    /**
     * 获取差异处理记录列表
     */
    @PreAuthorize("hasAuthority('finance:reconciliation')")
    @GetMapping("/diff-handle/{reconciliationId}")
    public Result<List<FinanceDiffHandleVO>> getDiffHandleList(@PathVariable Long reconciliationId) {
        List<FinanceDiffHandleVO> list = reconciliationService.getDiffHandleList(reconciliationId);
        return Result.success(list);
    }

    /**
     * 删除对账单
     */
    @PreAuthorize("hasAuthority('finance:reconciliation:delete')")
    @DeleteMapping
    public Result<Void> delete(@RequestBody List<Long> ids) {
        reconciliationService.deleteReconciliations(ids);
        return Result.success();
    }
}