package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.supplier.SupplierQueryDTO;
import com.hjxh.srm.dto.supplier.SupplierSaveDTO;
import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.vo.supplier.SupplierVO;

import java.util.List;

/**
 * 供应商服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierService extends IService<Supplier> {

    /**
     * 分页查询供应商列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<SupplierVO> queryPage(SupplierQueryDTO query);

    /**
     * 根据ID查询供应商详情
     *
     * @param id 供应商ID
     * @return 供应商详情
     */
    SupplierVO getDetailById(Long id);

    /**
     * 保存供应商
     *
     * @param dto 供应商信息
     */
    void saveSupplier(SupplierSaveDTO dto);

    /**
     * 更新供应商
     *
     * @param dto 供应商信息
     */
    void updateSupplier(SupplierSaveDTO dto);

    /**
     * 删除供应商
     *
     * @param ids 供应商ID列表
     */
    void deleteSuppliers(List<Long> ids);

    /**
     * 更新供应商状态
     *
     * @param id 供应商ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取当前供应商信息
     *
     * @return 供应商信息
     */
    SupplierVO getCurrentSupplier();

    /**
     * 供应商准入审批
     *
     * @param id 供应商ID
     * @param approved 是否通过
     * @param opinion 审批意见
     */
    void approve(Long id, Boolean approved, String opinion);
}
