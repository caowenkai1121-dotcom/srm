package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SupplierEsg;
import com.hjxh.srm.service.SupplierEsgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 供应商ESG评分控制器
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/esg")
public class SupplierEsgController {

    @Autowired
    private SupplierEsgService supplierEsgService;

    /**
     * 提交ESG评分
     */
    @PreAuthorize("hasAuthority('esg:score')")
    @PostMapping("/score")
    public Result<Map<String, Object>> submitScore(@RequestBody SupplierEsg esg) {
        Map<String, Object> result = supplierEsgService.submitScore(esg);
        return Result.success(result);
    }

    /**
     * 查询供应商最新ESG评分
     */
    @PreAuthorize("hasAuthority('esg:score')")
    @GetMapping("/{supplierId}")
    public Result<SupplierEsg> getInfo(@PathVariable Long supplierId) {
        SupplierEsg esg = supplierEsgService.getLatestEsg(supplierId);
        return Result.success(esg);
    }

    /**
     * ESG评分历史
     */
    @PreAuthorize("hasAuthority('esg:score')")
    @GetMapping("/{supplierId}/history")
    public Result<Map<String, Object>> getHistory(@PathVariable Long supplierId,
                                                   @RequestParam(required = false) Integer year,
                                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = supplierEsgService.getEsgList(supplierId, year, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * ESG排名
     */
    @PreAuthorize("hasAuthority('esg:score')")
    @GetMapping("/ranking")
    public Result<Map<String, Object>> getRanking(@RequestParam(defaultValue = "1") Integer pageNum,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = supplierEsgService.getEsgList(null, null, pageNum, pageSize);
        return Result.success(result);
    }
}
