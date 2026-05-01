package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.BatchTraceability;
import com.hjxh.srm.service.BatchTraceabilityService;
import com.hjxh.srm.vo.quality.BatchTraceabilityVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 批次追溯控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/traceability")
public class QualityBatchTraceabilityController {

    @Autowired
    private BatchTraceabilityService batchTraceabilityService;

    /**
     * 查询批次追溯列表
     */
    @PreAuthorize("hasAuthority('quality:trace')")
    @GetMapping("/list")
    public Result<List<BatchTraceabilityVO>> list(BatchTraceability query) {
        LambdaQueryWrapper<BatchTraceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getSupplierId() != null, BatchTraceability::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getMaterialId() != null, BatchTraceability::getMaterialId, query.getMaterialId());
        wrapper.eq(query.getStatus() != null, BatchTraceability::getStatus, query.getStatus());
        wrapper.eq(query.getQualityStatus() != null, BatchTraceability::getQualityStatus, query.getQualityStatus());
        wrapper.eq(BatchTraceability::getDeleted, 0);
        wrapper.orderByDesc(BatchTraceability::getCreateTime);
        List<BatchTraceability> list = batchTraceabilityService.list(wrapper);

        List<BatchTraceabilityVO> voList = new java.util.ArrayList<>();
        for (BatchTraceability traceability : list) {
            BatchTraceabilityVO vo = batchTraceabilityService.getByBatchNo(traceability.getBatchNo());
            voList.add(vo);
        }
        return Result.success(voList);
    }

    /**
     * 根据批次号查询追溯信息
     */
    @PreAuthorize("hasAuthority('quality:trace')")
    @GetMapping("/batch/{batchNo}")
    public Result<BatchTraceabilityVO> getByBatchNo(@PathVariable String batchNo) {
        BatchTraceabilityVO vo = batchTraceabilityService.getByBatchNo(batchNo);
        return Result.success(vo);
    }

    /**
     * 根据供应商ID查询批次列表
     */
    @GetMapping("/supplier/{supplierId}")
    public Result<List<BatchTraceabilityVO>> listBySupplier(@PathVariable Long supplierId) {
        List<BatchTraceabilityVO> list = batchTraceabilityService.listBySupplierId(supplierId);
        return Result.success(list);
    }

    /**
     * 根据物料ID查询批次列表
     */
    @GetMapping("/material/{materialId}")
    public Result<List<BatchTraceabilityVO>> listByMaterial(@PathVariable Long materialId) {
        List<BatchTraceabilityVO> list = batchTraceabilityService.listByMaterialId(materialId);
        return Result.success(list);
    }

    /**
     * 查询即将过期的批次
     */
    @GetMapping("/expiring")
    public Result<List<BatchTraceabilityVO>> listExpiring(@RequestParam(defaultValue = "30") Integer days) {
        List<BatchTraceabilityVO> list = batchTraceabilityService.listExpiringBatches(days);
        return Result.success(list);
    }
}