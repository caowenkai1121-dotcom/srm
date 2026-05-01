package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierBlacklist;

import java.util.List;

/**
 * 供应商黑名单服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierBlacklistService extends IService<SupplierBlacklist> {

    /**
     * 分页查询黑名单列表
     *
     * @param supplierName 供应商名称
     * @param status 状态
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<SupplierBlacklist> queryPage(String supplierName, Integer status, Integer page, Integer pageSize);

    /**
     * 添加到黑名单
     *
     * @param blacklist 黑名单信息
     */
    void addToBlacklist(SupplierBlacklist blacklist);

    /**
     * 解除黑名单
     *
     * @param id 黑名单ID
     */
    void removeFromBlacklist(Long id);

    /**
     * 检查供应商是否在黑名单中
     *
     * @param supplierId 供应商ID
     * @return 是否在黑名单中
     */
    boolean isInBlacklist(Long supplierId);

    /**
     * 根据供应商ID获取黑名单记录
     *
     * @param supplierId 供应商ID
     * @return 黑名单记录
     */
    SupplierBlacklist getBySupplierId(Long supplierId);
}
