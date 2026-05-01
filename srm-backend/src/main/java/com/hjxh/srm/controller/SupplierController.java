package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.supplier.SupplierQueryDTO;
import com.hjxh.srm.dto.supplier.SupplierSaveDTO;
import com.hjxh.srm.service.SupplierRiskPredictionService;
import com.hjxh.srm.service.SupplierEsgService;
import com.hjxh.srm.service.SupplierService;
import com.hjxh.srm.vo.supplier.SupplierVO;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private SupplierRiskPredictionService riskPredictionService;

    @Autowired
    private SupplierEsgService esgService;

    /**
     * 分页查询供应商列表
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/list")
    public Result<PageResult<SupplierVO>> list(SupplierQueryDTO query) {
        PageResult<SupplierVO> result = supplierService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 根据ID查询供应商详情
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/{id}")
    public Result<SupplierVO> getInfo(@PathVariable Long id) {
        SupplierVO vo = supplierService.getDetailById(id);
        return Result.success(vo);
    }

    /**
     * 新增供应商
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody SupplierSaveDTO dto) {
        supplierService.saveSupplier(dto);
        return Result.success();
    }

    /**
     * 修改供应商
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody SupplierSaveDTO dto) {
        if (dto.getId() == null) {
            return Result.error("供应商ID不能为空");
        }
        supplierService.updateSupplier(dto);
        return Result.success();
    }

    /**
     * 删除供应商
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        supplierService.deleteSuppliers(ids);
        return Result.success();
    }

    /**
     * 修改供应商状态
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @PutMapping("/changeStatus")
    public Result<Void> changeStatus(@RequestParam Long id, @RequestParam Integer status) {
        supplierService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 供应商准入审批
     */
    @PreAuthorize("hasAuthority('supplier:entry')")
    @PostMapping("/approve")
    public Result<Void> approve(@RequestParam Long id, @RequestParam Boolean approved, @RequestParam(required = false) String opinion) {
        supplierService.approve(id, approved, opinion);
        return Result.success();
    }

    /**
     * 获取当前供应商信息（供应商端）
     */
    @GetMapping("/current")
    public Result<SupplierVO> currentSupplier() {
        SupplierVO vo = supplierService.getCurrentSupplier();
        return Result.success(vo);
    }

    // ==================== AI风险预测 ====================

    /**
     * 供应商风险预测评分
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/risk/prediction")
    public Result<Map<String, Object>> riskPrediction(@RequestParam Long supplierId) {
        Map<String, Object> result = riskPredictionService.predictRisk(supplierId);
        return Result.success(result);
    }

    /**
     * 批量供应商风险分析
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/risk/batch-analysis")
    public Result<Map<String, Object>> batchRiskAnalysis() {
        Map<String, Object> result = riskPredictionService.batchRiskAnalysis();
        return Result.success(result);
    }

    /**
     * 供应商风险趋势预测图表数据
     */
    @PreAuthorize("hasAuthority('supplier:archive')")
    @GetMapping("/risk/trend-prediction")
    public Result<Map<String, Object>> riskTrendPrediction(
            @RequestParam Long supplierId,
            @RequestParam(defaultValue = "12") Integer months) {
        Map<String, Object> result = riskPredictionService.riskTrendPrediction(supplierId, months);
        return Result.success(result);
    }

    /**
     * 供应商可持续性报告
     */
    @GetMapping("/{id}/sustainability-report")
    public Result<Map<String, Object>> sustainabilityReport(@PathVariable Long id) {
        Map<String, Object> report = esgService.getSustainabilityReport(id);
        return Result.success(report);
    }
}
