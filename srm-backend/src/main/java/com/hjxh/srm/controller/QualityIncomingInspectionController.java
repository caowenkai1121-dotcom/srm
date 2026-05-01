package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.quality.IncomingInspectionDTO;
import com.hjxh.srm.entity.IncomingInspection;
import com.hjxh.srm.service.IncomingInspectionService;
import com.hjxh.srm.vo.quality.IncomingInspectionVO;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 来料检验控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/inspection")
public class QualityIncomingInspectionController {

    @Autowired
    private IncomingInspectionService incomingInspectionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> result = new HashMap<>();
        String totalSql = "SELECT COUNT(*) FROM quality_inspection WHERE deleted = 0";
        result.put("totalInspections", jdbcTemplate.queryForObject(totalSql, Integer.class));
        String passSql = "SELECT COUNT(*) FROM quality_inspection WHERE deleted = 0 AND inspection_result = 1";
        result.put("passInspections", jdbcTemplate.queryForObject(passSql, Integer.class));
        String failSql = "SELECT COUNT(*) FROM quality_inspection WHERE deleted = 0 AND inspection_result = 2";
        result.put("failInspections", jdbcTemplate.queryForObject(failSql, Integer.class));
        return Result.success(result);
    }

    /**
     * 查询来料检验列表
     */
    @PreAuthorize("hasAuthority('quality:inspection')")
    @GetMapping("/list")
    public Result<List<IncomingInspectionVO>> list(IncomingInspection query) {
        LambdaQueryWrapper<IncomingInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getSupplierId() != null, IncomingInspection::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getMaterialId() != null, IncomingInspection::getMaterialId, query.getMaterialId());
        wrapper.eq(query.getInspectionResult() != null, IncomingInspection::getInspectionResult, query.getInspectionResult());
        wrapper.eq(query.getStatus() != null, IncomingInspection::getStatus, query.getStatus());
        wrapper.like(StringUtils.isNotBlank(query.getBatchNo()), IncomingInspection::getBatchNo, query.getBatchNo());
        wrapper.eq(IncomingInspection::getDeleted, 0);
        wrapper.orderByDesc(IncomingInspection::getCreateTime);
        List<IncomingInspection> list = incomingInspectionService.list(wrapper);

        List<IncomingInspectionVO> voList = new java.util.ArrayList<>();
        for (IncomingInspection inspection : list) {
            IncomingInspectionVO vo = incomingInspectionService.getInspectionDetail(inspection.getId());
            voList.add(vo);
        }
        return Result.success(voList);
    }

    /**
     * 根据ID查询来料检验详情
     */
    @PreAuthorize("hasAuthority('quality:inspection')")
    @GetMapping("/{id}")
    public Result<IncomingInspectionVO> getInfo(@PathVariable Long id) {
        IncomingInspectionVO vo = incomingInspectionService.getInspectionDetail(id);
        return Result.success(vo);
    }

    /**
     * 根据批次号查询来料检验
     */
    @PreAuthorize("hasAuthority('quality:inspection')")
    @GetMapping("/batch/{batchNo}")
    public Result<IncomingInspectionVO> getByBatchNo(@PathVariable String batchNo) {
        IncomingInspectionVO vo = incomingInspectionService.getByBatchNo(batchNo);
        return Result.success(vo);
    }

    /**
     * 创建来料检验单
     */
    @PreAuthorize("hasAuthority('quality:inspection:add')")
    @PostMapping
    public Result<Long> add(@RequestBody IncomingInspectionDTO dto) {
        Long id = incomingInspectionService.createInspection(dto);
        return Result.success(id);
    }

    /**
     * 提交检验结果
     */
    @PreAuthorize("hasAuthority('quality:inspection:edit')")
    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody IncomingInspectionDTO dto) {
        incomingInspectionService.submitInspection(dto);
        return Result.success();
    }

    /**
     * 审核检验单
     */
    @PreAuthorize("hasAuthority('quality:inspection:review')")
    @PostMapping("/review/{id}")
    public Result<Void> review(@PathVariable Long id, @RequestParam Boolean approved, @RequestParam(required = false) String remark) {
        incomingInspectionService.reviewInspection(id, approved, remark);
        return Result.success();
    }

    /**
     * 根据供应商ID查询来料检验列表
     */
    @GetMapping("/supplier/{supplierId}")
    public Result<List<IncomingInspectionVO>> listBySupplier(@PathVariable Long supplierId) {
        List<IncomingInspectionVO> list = incomingInspectionService.listBySupplierId(supplierId);
        return Result.success(list);
    }
}