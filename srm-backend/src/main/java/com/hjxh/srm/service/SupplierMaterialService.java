package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierMaterial;

import java.util.List;

/**
 * 供应物料服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierMaterialService extends IService<SupplierMaterial> {

    /**
     * 分页查询供应物料
     *
     * @param supplierId 供应商ID
     * @param materialName 物料名称
     * @param materialCode 物料编码
     * @param status 状态
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<SupplierMaterial> queryPage(Long supplierId, String materialName, String materialCode, Integer status, Integer page, Integer pageSize);

    /**
     * 根据供应商ID获取物料列表
     *
     * @param supplierId 供应商ID
     * @return 物料列表
     */
    List<SupplierMaterial> getBySupplierId(Long supplierId);

    /**
     * 保存物料
     *
     * @param material 物料信息
     */
    void saveMaterial(SupplierMaterial material);

    /**
     * 更新物料
     *
     * @param material 物料信息
     */
    void updateMaterial(SupplierMaterial material);

    /**
     * 删除物料
     *
     * @param id 物料ID
     */
    void deleteMaterial(Long id);

    /**
     * 更新状态
     *
     * @param id 物料ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 根据物料编码获取物料
     *
     * @param materialCode 物料编码
     * @return 物料列表
     */
    List<SupplierMaterial> getByMaterialCode(String materialCode);
}
