package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.QualityComplaint;
import com.hjxh.srm.mapper.QualityComplaintMapper;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 客诉管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/complaint")
public class QualityComplaintController {

    @Autowired
    private QualityComplaintMapper qualityComplaintMapper;

    /**
     * 查询客诉列表
     */
    @PreAuthorize("hasAuthority('quality:complaint')")
    @GetMapping("/list")
    public Result<List<QualityComplaint>> list(QualityComplaint complaint) {
        LambdaQueryWrapper<QualityComplaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(complaint.getSupplierId() != null, QualityComplaint::getSupplierId, complaint.getSupplierId());
        wrapper.eq(complaint.getComplaintType() != null, QualityComplaint::getComplaintType, complaint.getComplaintType());
        wrapper.eq(complaint.getComplaintStatus() != null, QualityComplaint::getComplaintStatus, complaint.getComplaintStatus());
        wrapper.like(StringUtils.isNotBlank(complaint.getComplaintCode()), QualityComplaint::getComplaintCode, complaint.getComplaintCode());
        wrapper.like(StringUtils.isNotBlank(complaint.getBatchNo()), QualityComplaint::getBatchNo, complaint.getBatchNo());
        wrapper.eq(QualityComplaint::getDeleted, 0);
        wrapper.orderByDesc(QualityComplaint::getCreateTime);
        List<QualityComplaint> list = qualityComplaintMapper.selectList(wrapper);
        return Result.success(list);
    }

    /**
     * 分页查询客诉列表
     */
    @PreAuthorize("hasAuthority('quality:complaint')")
    @GetMapping("/page")
    public Result<PageResult<QualityComplaint>> page(
            QualityComplaint complaint,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<QualityComplaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(complaint.getSupplierId() != null, QualityComplaint::getSupplierId, complaint.getSupplierId());
        wrapper.eq(complaint.getComplaintType() != null, QualityComplaint::getComplaintType, complaint.getComplaintType());
        wrapper.eq(complaint.getComplaintStatus() != null, QualityComplaint::getComplaintStatus, complaint.getComplaintStatus());
        wrapper.like(StringUtils.isNotBlank(complaint.getComplaintCode()), QualityComplaint::getComplaintCode, complaint.getComplaintCode());
        wrapper.like(StringUtils.isNotBlank(complaint.getBatchNo()), QualityComplaint::getBatchNo, complaint.getBatchNo());
        wrapper.eq(QualityComplaint::getDeleted, 0);
        wrapper.orderByDesc(QualityComplaint::getCreateTime);

        // 简化分页查询
        List<QualityComplaint> list = qualityComplaintMapper.selectList(wrapper);
        int total = list.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<QualityComplaint> pageList = list.subList(fromIndex, toIndex);

        PageResult<QualityComplaint> pageResult = new PageResult<>();
        pageResult.setRecords(pageList);
        pageResult.setTotal((long) total);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询客诉详情
     */
    @PreAuthorize("hasAuthority('quality:complaint')")
    @GetMapping("/{id}")
    public Result<QualityComplaint> getInfo(@PathVariable Long id) {
        QualityComplaint complaint = qualityComplaintMapper.selectById(id);
        return Result.success(complaint);
    }

    /**
     * 新增客诉
     */
    @PreAuthorize("hasAuthority('quality:complaint:add')")
    @PostMapping
    public Result<Void> add(@RequestBody QualityComplaint complaint) {
        complaint.setComplaintCode("QC" + System.currentTimeMillis());
        complaint.setComplaintStatus(1); // 待处理
        qualityComplaintMapper.insert(complaint);
        return Result.success();
    }

    /**
     * 处理客诉
     */
    @PreAuthorize("hasAuthority('quality:complaint:edit')")
    @PutMapping("/handle")
    public Result<Void> handle(@RequestBody QualityComplaint complaint) {
        QualityComplaint update = new QualityComplaint();
        update.setId(complaint.getId());
        update.setComplaintStatus(complaint.getComplaintStatus());
        update.setCauseAnalysis(complaint.getCauseAnalysis());
        update.setCorrectiveAction(complaint.getCorrectiveAction());
        update.setHandler(complaint.getHandler());
        update.setHandleTime(LocalDateTime.now());
        qualityComplaintMapper.updateById(update);
        return Result.success();
    }

    /**
     * 分配客诉处理人
     */
    @PreAuthorize("hasAuthority('quality:complaint:edit')")
    @PutMapping("/assign/{id}")
    public Result<Void> assign(@PathVariable Long id, @RequestParam String handler) {
        QualityComplaint update = new QualityComplaint();
        update.setId(id);
        update.setHandler(handler);
        update.setComplaintStatus(2); // 处理中
        qualityComplaintMapper.updateById(update);
        return Result.success();
    }

    /**
     * 提交整改报告
     */
    @PreAuthorize("hasAuthority('quality:complaint:edit')")
    @PutMapping("/submit-correction/{id}")
    public Result<Void> submitCorrection(@PathVariable Long id,
            @RequestParam String causeAnalysis,
            @RequestParam String correctiveAction) {
        QualityComplaint update = new QualityComplaint();
        update.setId(id);
        update.setCauseAnalysis(causeAnalysis);
        update.setCorrectiveAction(correctiveAction);
        update.setComplaintStatus(3); // 已整改
        update.setHandleTime(LocalDateTime.now());
        qualityComplaintMapper.updateById(update);
        return Result.success();
    }

    /**
     * 验证整改效果
     */
    @PreAuthorize("hasAuthority('quality:complaint:verify')")
    @PutMapping("/verify/{id}")
    public Result<Void> verify(@PathVariable Long id, @RequestParam Boolean passed, @RequestParam(required = false) String remark) {
        QualityComplaint update = new QualityComplaint();
        update.setId(id);
        if (passed) {
            update.setComplaintStatus(4); // 已关闭
        } else {
            update.setComplaintStatus(2); // 处理中，需要重新处理
        }
        if (StringUtils.isNotBlank(remark)) {
            update.setRemark(remark);
        }
        qualityComplaintMapper.updateById(update);
        return Result.success();
    }

    /**
     * 关闭客诉
     */
    @PreAuthorize("hasAuthority('quality:complaint:edit')")
    @PutMapping("/close/{id}")
    public Result<Void> close(@PathVariable Long id) {
        QualityComplaint update = new QualityComplaint();
        update.setId(id);
        update.setComplaintStatus(4); // 已关闭
        qualityComplaintMapper.updateById(update);
        return Result.success();
    }

    /**
     * 重新打开客诉
     */
    @PreAuthorize("hasAuthority('quality:complaint:edit')")
    @PutMapping("/reopen/{id}")
    public Result<Void> reopen(@PathVariable Long id) {
        QualityComplaint update = new QualityComplaint();
        update.setId(id);
        update.setComplaintStatus(1); // 待处理
        qualityComplaintMapper.updateById(update);
        return Result.success();
    }

    /**
     * 删除客诉
     */
    @PreAuthorize("hasAuthority('quality:complaint:remove')")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        QualityComplaint update = new QualityComplaint();
        update.setId(id);
        update.setDeleted(1);
        qualityComplaintMapper.updateById(update);
        return Result.success();
    }

    /**
     * 根据供应商ID查询客诉列表
     */
    @GetMapping("/supplier/{supplierId}")
    public Result<List<QualityComplaint>> listBySupplier(@PathVariable Long supplierId) {
        LambdaQueryWrapper<QualityComplaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityComplaint::getSupplierId, supplierId);
        wrapper.eq(QualityComplaint::getDeleted, 0);
        wrapper.orderByDesc(QualityComplaint::getCreateTime);
        List<QualityComplaint> list = qualityComplaintMapper.selectList(wrapper);
        return Result.success(list);
    }

    /**
     * 统计客诉数量
     */
    @GetMapping("/count")
    public Result<Integer> count(@RequestParam(required = false) Integer status,
                                   @RequestParam(required = false) Long supplierId) {
        LambdaQueryWrapper<QualityComplaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, QualityComplaint::getComplaintStatus, status);
        wrapper.eq(supplierId != null, QualityComplaint::getSupplierId, supplierId);
        wrapper.eq(QualityComplaint::getDeleted, 0);
        Long count = qualityComplaintMapper.selectCount(wrapper);
        return Result.success(count.intValue());
    }
}
