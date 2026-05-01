package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.QualityStandard;
import com.hjxh.srm.service.QualityStandardService;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 质检标准管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/standard")
public class QualityStandardController {

    @Autowired
    private QualityStandardService qualityStandardService;

    /**
     * 查询质检标准列表
     */
    @PreAuthorize("hasAuthority('quality:standard')")
    @GetMapping("/list")
    public Result<List<QualityStandard>> list(QualityStandard standard) {
        LambdaQueryWrapper<QualityStandard> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(standard.getStandardName()), QualityStandard::getStandardName, standard.getStandardName());
        wrapper.eq(standard.getCategoryId() != null, QualityStandard::getCategoryId, standard.getCategoryId());
        wrapper.eq(standard.getStatus() != null, QualityStandard::getStatus, standard.getStatus());
        wrapper.eq(QualityStandard::getDeleted, 0);
        List<QualityStandard> list = qualityStandardService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 根据ID查询质检标准详情
     */
    @PreAuthorize("hasAuthority('quality:standard')")
    @GetMapping("/{id}")
    public Result<QualityStandard> getInfo(@PathVariable Long id) {
        QualityStandard standard = qualityStandardService.getById(id);
        return Result.success(standard);
    }

    /**
     * 新增质检标准
     */
    @PreAuthorize("hasAuthority('quality:standard:add')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody QualityStandard standard) {
        standard.setStatus(standard.getStatus() != null ? standard.getStatus() : 1);
        qualityStandardService.save(standard);
        return Result.success();
    }

    /**
     * 修改质检标准
     */
    @PreAuthorize("hasAuthority('quality:standard:edit')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody QualityStandard standard) {
        if (standard.getId() == null) {
            return Result.error("质检标准ID不能为空");
        }
        qualityStandardService.updateById(standard);
        return Result.success();
    }

    /**
     * 删除质检标准
     */
    @PreAuthorize("hasAuthority('quality:standard:remove')")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        QualityStandard standard = new QualityStandard();
        standard.setId(id);
        standard.setDeleted(1);
        qualityStandardService.updateById(standard);
        return Result.success();
    }

    /**
     * 根据品类ID获取质检标准列表
     */
    @GetMapping("/category/{categoryId}")
    public Result<List<QualityStandard>> listByCategory(@PathVariable Long categoryId) {
        List<QualityStandard> list = qualityStandardService.listByCategoryId(categoryId);
        return Result.success(list);
    }
}
