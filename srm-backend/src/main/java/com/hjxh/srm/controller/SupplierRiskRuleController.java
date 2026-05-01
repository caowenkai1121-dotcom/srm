package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierRiskRule;
import com.hjxh.srm.service.SupplierRiskRuleService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商风险规则管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/supplier/risk/rule")
public class SupplierRiskRuleController {

    @Autowired
    private SupplierRiskRuleService supplierRiskRuleService;

    @GetMapping("/list")
    public Result<PageResult<SupplierRiskRule>> list(
            @RequestParam(required = false) String ruleName,
            @RequestParam(required = false) Integer riskType,
            @RequestParam(required = false) Integer isEnabled,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SupplierRiskRule> result = supplierRiskRuleService.queryPage(ruleName, riskType, isEnabled, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/enabled")
    public Result<List<SupplierRiskRule>> getEnabledRules() {
        List<SupplierRiskRule> list = supplierRiskRuleService.getEnabledRules();
        return Result.success(list);
    }

    @GetMapping("/type/{riskType}")
    public Result<List<SupplierRiskRule>> getByRiskType(@PathVariable Integer riskType) {
        List<SupplierRiskRule> list = supplierRiskRuleService.getByRiskType(riskType);
        return Result.success(list);
    }

    @PostMapping
    public Result<Void> add(@RequestBody SupplierRiskRule rule) {
        supplierRiskRuleService.saveRule(rule);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SupplierRiskRule rule) {
        if (rule.getId() == null) {
            return Result.error("规则ID不能为空");
        }
        supplierRiskRuleService.updateRule(rule);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        supplierRiskRuleService.deleteRule(id);
        return Result.success();
    }

    @PutMapping("/enable/{id}")
    public Result<Void> updateEnabled(@PathVariable Long id, @RequestParam Integer isEnabled) {
        supplierRiskRuleService.updateEnabled(id, isEnabled);
        return Result.success();
    }

    @PostMapping("/scan")
    public Result<Void> executeRiskScan() {
        supplierRiskRuleService.executeRiskScan();
        return Result.success();
    }
}
