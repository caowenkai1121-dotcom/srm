package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.quality.NonConformanceReportDTO;
import com.hjxh.srm.entity.NonConformanceReport;
import com.hjxh.srm.service.NonConformanceReportService;
import com.hjxh.srm.vo.quality.NonConformanceReportVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 不合格品处理控制器（8D报告）
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/non-conformance")
public class QualityNonConformanceController {

    @Autowired
    private NonConformanceReportService nonConformanceReportService;

    /**
     * 查询8D报告列表
     */
    @PreAuthorize("hasAuthority('quality:non-conformance')")
    @GetMapping("/list")
    public Result<List<NonConformanceReportVO>> list(NonConformanceReport query) {
        LambdaQueryWrapper<NonConformanceReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getSupplierId() != null, NonConformanceReport::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getStatus() != null, NonConformanceReport::getStatus, query.getStatus());
        wrapper.eq(query.getDefectLevel() != null, NonConformanceReport::getDefectLevel, query.getDefectLevel());
        wrapper.eq(NonConformanceReport::getDeleted, 0);
        wrapper.orderByDesc(NonConformanceReport::getCreateTime);
        List<NonConformanceReport> list = nonConformanceReportService.list(wrapper);

        List<NonConformanceReportVO> voList = new java.util.ArrayList<>();
        for (NonConformanceReport report : list) {
            NonConformanceReportVO vo = nonConformanceReportService.getReportDetail(report.getId());
            voList.add(vo);
        }
        return Result.success(voList);
    }

    /**
     * 查询8D报告详情
     */
    @PreAuthorize("hasAuthority('quality:non-conformance')")
    @GetMapping("/{id}")
    public Result<NonConformanceReportVO> getInfo(@PathVariable Long id) {
        NonConformanceReportVO vo = nonConformanceReportService.getReportDetail(id);
        return Result.success(vo);
    }

    /**
     * 创建8D报告
     */
    @PreAuthorize("hasAuthority('quality:non-conformance:add')")
    @PostMapping
    public Result<Long> add(@RequestBody NonConformanceReportDTO dto) {
        Long id = nonConformanceReportService.createReport(dto);
        return Result.success(id);
    }

    /**
     * 更新8D报告
     */
    @PreAuthorize("hasAuthority('quality:non-conformance:edit')")
    @PutMapping
    public Result<Void> edit(@RequestBody NonConformanceReportDTO dto) {
        nonConformanceReportService.updateReport(dto);
        return Result.success();
    }

    /**
     * 提交8D报告审核
     */
    @PreAuthorize("hasAuthority('quality:non-conformance:edit')")
    @PostMapping("/submit/{id}")
    public Result<Void> submitForReview(@PathVariable Long id) {
        nonConformanceReportService.submitForReview(id);
        return Result.success();
    }

    /**
     * 审核8D报告
     */
    @PreAuthorize("hasAuthority('quality:non-conformance:review')")
    @PostMapping("/review/{id}")
    public Result<Void> review(@PathVariable Long id, @RequestParam Boolean approved, @RequestParam(required = false) String remark) {
        nonConformanceReportService.reviewReport(id, approved, remark);
        return Result.success();
    }

    /**
     * 完成措施实施
     */
    @PreAuthorize("hasAuthority('quality:non-conformance:edit')")
    @PostMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Long id) {
        nonConformanceReportService.completeImplementation(id);
        return Result.success();
    }

    /**
     * 验证措施效果
     */
    @PreAuthorize("hasAuthority('quality:non-conformance:verify')")
    @PostMapping("/verify/{id}")
    public Result<Void> verifyEffectiveness(@PathVariable Long id, @RequestParam Boolean effective, @RequestParam(required = false) String note) {
        nonConformanceReportService.verifyEffectiveness(id, effective, note);
        return Result.success();
    }

    /**
     * 关闭8D报告
     */
    @PreAuthorize("hasAuthority('quality:non-conformance:close')")
    @PostMapping("/close/{id}")
    public Result<Void> close(@PathVariable Long id) {
        nonConformanceReportService.closeReport(id);
        return Result.success();
    }

    /**
     * 根据来料检验ID查询8D报告
     */
    @GetMapping("/inspection/{inspectionId}")
    public Result<NonConformanceReportVO> getByInspectionId(@PathVariable Long inspectionId) {
        NonConformanceReportVO vo = nonConformanceReportService.getByInspectionId(inspectionId);
        return Result.success(vo);
    }

    /**
     * 根据供应商ID查询8D报告列表
     */
    @GetMapping("/supplier/{supplierId}")
    public Result<List<NonConformanceReportVO>> listBySupplier(@PathVariable Long supplierId) {
        List<NonConformanceReportVO> list = nonConformanceReportService.listBySupplierId(supplierId);
        return Result.success(list);
    }
}