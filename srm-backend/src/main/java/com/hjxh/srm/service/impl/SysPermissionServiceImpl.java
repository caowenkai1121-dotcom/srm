package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.SysPermission;
import com.hjxh.srm.entity.SysRolePermission;
import com.hjxh.srm.mapper.SysPermissionMapper;
import com.hjxh.srm.mapper.SysRolePermissionMapper;
import com.hjxh.srm.service.SysPermissionService;
import com.hjxh.srm.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Autowired
    private SysPermissionMapper sysPermissionMapper;

    @Override
    public List<SysPermission> getPermissionTree() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 1);
        wrapper.eq(SysPermission::getDeleted, 0);
        wrapper.orderByAsc(SysPermission::getSort);
        List<SysPermission> allPermissions = sysPermissionMapper.selectList(wrapper);
        return buildTree(allPermissions, 0L);
    }

    @Override
    public void deletePermission(Long id) {
        SysPermission permission = new SysPermission();
        permission.setId(id);
        permission.setDeleted(1);
        sysPermissionMapper.updateById(permission);
    }

    @Override
    public List<SysPermission> getCurrentUserMenus() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<SysPermission> menus = sysPermissionMapper.selectMenusByUserId(userId);
        return buildTree(menus, 0L);
    }

    /**
     * 构建权限树
     */
    private List<SysPermission> buildTree(List<SysPermission> permissions, Long parentId) {
        List<SysPermission> result = new ArrayList<>();
        for (SysPermission permission : permissions) {
            if (permission.getParentId().equals(parentId)) {
                List<SysPermission> children = buildTree(permissions, permission.getId());
                result.add(permission);
            }
        }
        return result;
    }
}
