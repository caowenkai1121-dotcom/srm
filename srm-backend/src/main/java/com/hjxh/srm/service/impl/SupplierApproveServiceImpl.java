package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.entity.SupplierApproveRecord;
import com.hjxh.srm.mapper.SupplierApproveRecordMapper;
import com.hjxh.srm.service.SupplierApproveService;
import com.hjxh.srm.service.SupplierService;
import com.hjxh.srm.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商审批服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierApproveServiceImpl extends ServiceImpl<SupplierApproveRecordMapper, SupplierApproveRecord> implements SupplierApproveService {

    @Autowired
    private SupplierService supplierService;

    /**
     * 最大审批层级（两级审批）
     */
    private static final int MAX_APPROVE_LEVEL = 2;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitEntryApprove(Long supplierId) {
        Supplier supplier = supplierService.getById(supplierId);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        // 更新供应商审批状态
        supplier.setApproveStatus(1); // 审批中
        supplier.setCurrentApproveLevel(1); // 第一级审批
        supplierService.updateById(supplier);

        // 创建审批记录
        SupplierApproveRecord record = new SupplierApproveRecord();
        record.setSupplierId(supplierId);
        record.setApproveType("entry");
        record.setApproveLevel(1);
        record.setApproveStatus(0); // 待审批
        record.setCreateTime(LocalDateTime.now());
        save(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long supplierId, String approveType, String opinion) {
        Supplier supplier = supplierService.getById(supplierId);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        Integer currentLevel = supplier.getCurrentApproveLevel();
        if (currentLevel == null) {
            currentLevel = 1;
        }

        // 更新当前审批记录
        SupplierApproveRecord record = getLatestRecord(supplierId, approveType);
        if (record != null && record.getApproveLevel().equals(currentLevel)) {
            record.setApproveStatus(1); // 通过
            record.setApproverId(SecurityUtils.getCurrentUserId());
            record.setApproverName(SecurityUtils.getUsername());
            record.setApproveTime(LocalDateTime.now());
            record.setOpinion(opinion);
            updateById(record);
        }

        // 准入审批直接完成，不需要多级审批
        // 更新供应商状态
        supplier.setApproveStatus(2); // 通过
        supplier.setSupplierStatus(4); // 合格供应商
        supplier.setSupplierLevel(3); // 一般等级
        supplierService.updateById(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long supplierId, String approveType, String opinion) {
        Supplier supplier = supplierService.getById(supplierId);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        Integer currentLevel = supplier.getCurrentApproveLevel();
        if (currentLevel == null) {
            currentLevel = 1;
        }

        // 更新当前审批记录
        SupplierApproveRecord record = getLatestRecord(supplierId, approveType);
        if (record != null && record.getApproveLevel().equals(currentLevel)) {
            record.setApproveStatus(2); // 拒绝
            record.setApproverId(SecurityUtils.getCurrentUserId());
            record.setApproverName(SecurityUtils.getUsername());
            record.setApproveTime(LocalDateTime.now());
            record.setOpinion(opinion);
            updateById(record);
        }

        // 更新供应商状态
        supplier.setApproveStatus(3); // 已拒绝
        supplier.setSupplierStatus(5); // 淘汰
        supplierService.updateById(supplier);
    }

    @Override
    public List<SupplierApproveRecord> getBySupplierId(Long supplierId) {
        LambdaQueryWrapper<SupplierApproveRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierApproveRecord::getSupplierId, supplierId)
               .orderByDesc(SupplierApproveRecord::getCreateTime);
        return list(wrapper);
    }

    @Override
    public SupplierApproveRecord getLatestRecord(Long supplierId, String approveType) {
        LambdaQueryWrapper<SupplierApproveRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierApproveRecord::getSupplierId, supplierId)
               .eq(SupplierApproveRecord::getApproveType, approveType)
               .orderByDesc(SupplierApproveRecord::getCreateTime)
               .last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<Long> getPendingApproveList(String approveType, Integer approveLevel) {
        // 查询指定审批类型和层级待审批的供应商ID
        LambdaQueryWrapper<SupplierApproveRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierApproveRecord::getApproveType, approveType)
               .eq(SupplierApproveRecord::getApproveLevel, approveLevel)
               .eq(SupplierApproveRecord::getApproveStatus, 0);
        List<SupplierApproveRecord> records = list(wrapper);
        return records.stream().map(SupplierApproveRecord::getSupplierId).distinct().toList();
    }
}
