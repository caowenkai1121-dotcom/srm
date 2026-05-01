package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SysPermission;

import java.util.List;

/**
 * 权限服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 获取权限树
     *
     * @return 权限树
     */
    List<SysPermission> getPermissionTree();

    /**
     * 删除权限
     *
     * @param id 权限ID
     */
    void deletePermission(Long id);

    /**
     * 获取当前用户菜单
     *
     * @return 菜单列表
     */
    List<SysPermission> getCurrentUserMenus();
}
