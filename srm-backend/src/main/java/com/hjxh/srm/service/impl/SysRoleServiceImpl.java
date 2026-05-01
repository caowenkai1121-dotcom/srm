package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.SysRole;
import com.hjxh.srm.entity.SysRolePermission;
import com.hjxh.srm.mapper.SysRoleMapper;
import com.hjxh.srm.mapper.SysRolePermissionMapper;
import com.hjxh.srm.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoles(List<Long> ids) {
        for (Long id : ids) {
            SysRole role = new SysRole();
            role.setId(id);
            role.setDeleted(1);
            sysRoleMapper.updateById(role);
            // 删除角色权限关联
            LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysRolePermission::getRoleId, id);
            sysRolePermissionMapper.delete(wrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 删除原有权限关联
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId);
        sysRolePermissionMapper.delete(wrapper);

        // 保存新的权限关联
        for (Long permissionId : permissionIds) {
            SysRolePermission rolePermission = new SysRolePermission();
            rolePermission.setRoleId(roleId);
            rolePermission.setPermissionId(permissionId);
            sysRolePermissionMapper.insert(rolePermission);
        }
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId);
        List<SysRolePermission> list = sysRolePermissionMapper.selectList(wrapper);
        return list.stream().map(SysRolePermission::getPermissionId).collect(Collectors.toList());
    }
}
