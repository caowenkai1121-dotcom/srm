package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SysPermission;
import com.hjxh.srm.service.SysPermissionService;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/system/permission")
public class SysPermissionController {

    @Autowired
    private SysPermissionService sysPermissionService;

    /**
     * 查询权限列表
     */
    @PreAuthorize("hasAuthority('system:permission')")
    @GetMapping("/list")
    public Result<List<SysPermission>> list(SysPermission permission) {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(permission.getPermissionName()), SysPermission::getPermissionName, permission.getPermissionName());
        wrapper.like(StringUtils.isNotBlank(permission.getPermissionCode()), SysPermission::getPermissionCode, permission.getPermissionCode());
        wrapper.eq(permission.getPermissionType() != null, SysPermission::getPermissionType, permission.getPermissionType());
        wrapper.eq(permission.getStatus() != null, SysPermission::getStatus, permission.getStatus());
        wrapper.eq(SysPermission::getDeleted, 0);
        wrapper.orderByAsc(SysPermission::getSort);
        List<SysPermission> list = sysPermissionService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 查询权限树
     */
    @GetMapping("/tree")
    public Result<List<SysPermission>> tree() {
        List<SysPermission> tree = sysPermissionService.getPermissionTree();
        return Result.success(tree);
    }

    /**
     * 根据ID查询权限详情
     */
    @PreAuthorize("hasAuthority('system:permission')")
    @GetMapping("/{id}")
    public Result<SysPermission> getInfo(@PathVariable Long id) {
        SysPermission permission = sysPermissionService.getById(id);
        return Result.success(permission);
    }

    /**
     * 新增权限
     */
    @PreAuthorize("hasAuthority('system:permission')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody SysPermission permission) {
        // 检查权限编码是否已存在
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionCode, permission.getPermissionCode());
        wrapper.eq(SysPermission::getDeleted, 0);
        if (sysPermissionService.count(wrapper) > 0) {
            return Result.error("权限编码已存在");
        }
        sysPermissionService.save(permission);
        return Result.success();
    }

    /**
     * 修改权限
     */
    @PreAuthorize("hasAuthority('system:permission')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody SysPermission permission) {
        if (permission.getId() == null) {
            return Result.error("权限ID不能为空");
        }
        // 检查权限编码是否已存在
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionCode, permission.getPermissionCode());
        wrapper.eq(SysPermission::getDeleted, 0);
        wrapper.ne(SysPermission::getId, permission.getId());
        if (sysPermissionService.count(wrapper) > 0) {
            return Result.error("权限编码已存在");
        }
        sysPermissionService.updateById(permission);
        return Result.success();
    }

    /**
     * 删除权限
     */
    @PreAuthorize("hasAuthority('system:permission')")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        // 检查是否有子权限
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getParentId, id);
        wrapper.eq(SysPermission::getDeleted, 0);
        if (sysPermissionService.count(wrapper) > 0) {
            return Result.error("存在子权限，不能删除");
        }
        sysPermissionService.deletePermission(id);
        return Result.success();
    }

    /**
     * 修改权限状态
     */
    @PreAuthorize("hasAuthority('system:permission')")
    @PutMapping("/changeStatus")
    public Result<Void> changeStatus(@RequestBody SysPermission permission) {
        SysPermission updatePermission = new SysPermission();
        updatePermission.setId(permission.getId());
        updatePermission.setStatus(permission.getStatus());
        sysPermissionService.updateById(updatePermission);
        return Result.success();
    }

    /**
     * 获取当前用户菜单
     */
    @GetMapping("/menus")
    public Result<List<SysPermission>> menus() {
        List<SysPermission> menus = sysPermissionService.getCurrentUserMenus();
        return Result.success(menus);
    }
}
