package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SysRole;
import com.hjxh.srm.service.SysRoleService;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/system/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 查询角色列表
     */
    @PreAuthorize("hasAuthority('system:role')")
    @GetMapping("/list")
    public Result<List<SysRole>> list(SysRole role) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(role.getRoleName()), SysRole::getRoleName, role.getRoleName());
        wrapper.like(StringUtils.isNotBlank(role.getRoleCode()), SysRole::getRoleCode, role.getRoleCode());
        wrapper.eq(role.getRoleType() != null, SysRole::getRoleType, role.getRoleType());
        wrapper.eq(role.getStatus() != null, SysRole::getStatus, role.getStatus());
        wrapper.eq(SysRole::getDeleted, 0);
        wrapper.orderByAsc(SysRole::getSort);
        List<SysRole> list = sysRoleService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 分页查询角色列表
     */
    @PreAuthorize("hasAuthority('system:role')")
    @GetMapping("/page")
    public Result<Page<SysRole>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            SysRole role) {
        Page<SysRole> pageObj = new Page<>(page, pageSize);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(role.getRoleName()), SysRole::getRoleName, role.getRoleName());
        wrapper.like(StringUtils.isNotBlank(role.getRoleCode()), SysRole::getRoleCode, role.getRoleCode());
        wrapper.eq(role.getRoleType() != null, SysRole::getRoleType, role.getRoleType());
        wrapper.eq(role.getStatus() != null, SysRole::getStatus, role.getStatus());
        wrapper.eq(SysRole::getDeleted, 0);
        wrapper.orderByAsc(SysRole::getSort);
        Page<SysRole> result = sysRoleService.page(pageObj, wrapper);
        return Result.success(result);
    }

    /**
     * 根据ID查询角色详情
     */
    @PreAuthorize("hasAuthority('system:role')")
    @GetMapping("/{id}")
    public Result<SysRole> getInfo(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return Result.success(role);
    }

    /**
     * 新增角色
     */
    @PreAuthorize("hasAuthority('system:role')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody SysRole role) {
        // 检查角色编码是否已存在
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, role.getRoleCode());
        wrapper.eq(SysRole::getDeleted, 0);
        if (sysRoleService.count(wrapper) > 0) {
            return Result.error("角色编码已存在");
        }
        sysRoleService.save(role);
        return Result.success();
    }

    /**
     * 修改角色
     */
    @PreAuthorize("hasAuthority('system:role')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody SysRole role) {
        if (role.getId() == null) {
            return Result.error("角色ID不能为空");
        }
        // 检查角色编码是否已存在
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, role.getRoleCode());
        wrapper.eq(SysRole::getDeleted, 0);
        wrapper.ne(SysRole::getId, role.getId());
        if (sysRoleService.count(wrapper) > 0) {
            return Result.error("角色编码已存在");
        }
        sysRoleService.updateById(role);
        return Result.success();
    }

    /**
     * 删除角色
     */
    @PreAuthorize("hasAuthority('system:role')")
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        sysRoleService.deleteRoles(ids);
        return Result.success();
    }

    /**
     * 修改角色状态
     */
    @PreAuthorize("hasAuthority('system:role')")
    @PutMapping("/changeStatus")
    public Result<Void> changeStatus(@RequestBody SysRole role) {
        SysRole updateRole = new SysRole();
        updateRole.setId(role.getId());
        updateRole.setStatus(role.getStatus());
        sysRoleService.updateById(updateRole);
        return Result.success();
    }

    /**
     * 分配权限
     */
    @PreAuthorize("hasAuthority('system:role')")
    @PutMapping("/assignPermission")
    public Result<Void> assignPermission(@RequestParam Long roleId, @RequestParam List<Long> permissionIds) {
        sysRoleService.assignPermissions(roleId, permissionIds);
        return Result.success();
    }

    /**
     * 获取角色权限
     */
    @PreAuthorize("hasAuthority('system:role')")
    @GetMapping("/permissions/{roleId}")
    public Result<List<Long>> getPermissions(@PathVariable Long roleId) {
        List<Long> permissionIds = sysRoleService.getPermissionIdsByRoleId(roleId);
        return Result.success(permissionIds);
    }

    /**
     * 获取平台端角色列表
     */
    @GetMapping("/platform")
    public Result<List<SysRole>> listPlatform() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleType, 1);
        wrapper.eq(SysRole::getStatus, 1);
        wrapper.eq(SysRole::getDeleted, 0);
        wrapper.orderByAsc(SysRole::getSort);
        List<SysRole> list = sysRoleService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 获取供应商端角色列表
     */
    @GetMapping("/supplier")
    public Result<List<SysRole>> listSupplier() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleType, 2);
        wrapper.eq(SysRole::getStatus, 1);
        wrapper.eq(SysRole::getDeleted, 0);
        wrapper.orderByAsc(SysRole::getSort);
        List<SysRole> list = sysRoleService.list(wrapper);
        return Result.success(list);
    }
}
