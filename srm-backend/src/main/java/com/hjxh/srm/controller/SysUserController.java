package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.user.UserQueryDTO;
import com.hjxh.srm.dto.user.UserSaveDTO;
import com.hjxh.srm.dto.user.UserUpdatePasswordDTO;
import com.hjxh.srm.entity.SysUser;
import com.hjxh.srm.service.SysUserService;
import com.hjxh.srm.vo.user.UserVO;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     */
    @PreAuthorize("hasAuthority('system:user')")
    @GetMapping("/list")
    public Result<PageResult<UserVO>> list(UserQueryDTO query) {
        PageResult<UserVO> result = sysUserService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 根据ID查询用户详情
     */
    @PreAuthorize("hasAuthority('system:user')")
    @GetMapping("/{id}")
    public Result<UserVO> getInfo(@PathVariable Long id) {
        UserVO vo = sysUserService.getDetailById(id);
        return Result.success(vo);
    }

    /**
     * 新增用户
     */
    @PreAuthorize("hasAuthority('system:user')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody UserSaveDTO dto) {
        // 检查用户名是否已存在
        SysUser existUser = sysUserService.getByUsername(dto.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }
        // 加密密码
        if (StringUtils.isNotBlank(dto.getPassword())) {
            dto.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            // 默认密码123456
            dto.setPassword(passwordEncoder.encode("123456"));
        }
        sysUserService.saveUser(dto);
        return Result.success();
    }

    /**
     * 修改用户
     */
    @PreAuthorize("hasAuthority('system:user')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody UserSaveDTO dto) {
        if (dto.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        // 检查用户名是否已存在
        SysUser existUser = sysUserService.getByUsername(dto.getUsername());
        if (existUser != null && !existUser.getId().equals(dto.getId())) {
            return Result.error("用户名已存在");
        }
        sysUserService.updateUser(dto);
        return Result.success();
    }

    /**
     * 删除用户
     */
    @PreAuthorize("hasAuthority('system:user')")
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        sysUserService.deleteUsers(ids);
        return Result.success();
    }

    /**
     * 重置密码
     */
    @PreAuthorize("hasAuthority('system:user')")
    @PutMapping("/resetPwd/{id}")
    public Result<Void> resetPwd(@PathVariable Long id) {
        sysUserService.resetPassword(id, passwordEncoder.encode("123456"));
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/updatePwd")
    public Result<Void> updatePwd(@Validated @RequestBody UserUpdatePasswordDTO dto) {
        sysUserService.updatePassword(dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }

    /**
     * 修改用户状态
     */
    @PreAuthorize("hasAuthority('system:user')")
    @PutMapping("/changeStatus")
    public Result<Void> changeStatus(@RequestBody SysUser user) {
        sysUserService.updateStatus(user.getId(), user.getStatus());
        return Result.success();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public Result<UserVO> profile() {
        UserVO vo = sysUserService.getCurrentUser();
        return Result.success(vo);
    }

    /**
     * 用户统计
     */
    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> statistics() {
        return Result.success(sysUserService.getStatistics());
    }

    /**
     * 获取供应商用户列表（供应商数据隔离）
     */
    @GetMapping("/supplier/{supplierId}")
    public Result<List<UserVO>> listBySupplier(@PathVariable Long supplierId) {
        List<UserVO> list = sysUserService.listBySupplierId(supplierId);
        return Result.success(list);
    }
}
