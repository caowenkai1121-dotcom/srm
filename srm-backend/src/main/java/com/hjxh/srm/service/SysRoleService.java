package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 删除角色
     *
     * @param ids 角色ID列表
     */
    void deleteRoles(List<Long> ids);

    /**
     * 分配权限
     *
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色的权限ID列表
     *
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    List<Long> getPermissionIdsByRoleId(Long roleId);
}
