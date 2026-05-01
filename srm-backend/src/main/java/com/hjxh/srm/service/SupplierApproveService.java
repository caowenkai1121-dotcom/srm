package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierApproveRecord;

import java.util.List;

/**
 * 供应商审批服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierApproveService extends IService<SupplierApproveRecord> {

    /**
     * 提交准入申请
     *
     * @param supplierId 供应商ID
     */
    void submitEntryApprove(Long supplierId);

    /**
     * 审批通过
     *
     * @param supplierId 供应商ID
     * @param approveType 审批类型
     * @param opinion 审批意见
     */
    void approve(Long supplierId, String approveType, String opinion);

    /**
     * 审批拒绝
     *
     * @param supplierId 供应商ID
     * @param approveType 审批类型
     * @param opinion 审批意见
     */
    void reject(Long supplierId, String approveType, String opinion);

    /**
     * 根据供应商ID获取审批记录
     *
     * @param supplierId 供应商ID
     * @return 审批记录列表
     */
    List<SupplierApproveRecord> getBySupplierId(Long supplierId);

    /**
     * 根据供应商ID和审批类型获取最新审批记录
     *
     * @param supplierId 供应商ID
     * @param approveType 审批类型
     * @return 审批记录
     */
    SupplierApproveRecord getLatestRecord(Long supplierId, String approveType);

    /**
     * 获取待审批列表（当前用户）
     *
     * @param approveType 审批类型
     * @param approveLevel 审批层级
     * @return 待审批的供应商ID列表
     */
    List<Long> getPendingApproveList(String approveType, Integer approveLevel);
}
