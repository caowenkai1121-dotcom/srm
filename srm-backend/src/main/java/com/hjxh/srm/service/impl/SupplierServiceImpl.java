package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.supplier.SupplierQueryDTO;
import com.hjxh.srm.dto.supplier.SupplierSaveDTO;
import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.entity.SupplierCategory;
import com.hjxh.srm.mapper.SupplierMapper;
import com.hjxh.srm.entity.SupplierApproveRecord;
import com.hjxh.srm.mapper.SupplierApproveRecordMapper;
import com.hjxh.srm.service.SupplierCategoryService;
import com.hjxh.srm.service.SupplierService;
import cn.hutool.core.util.IdUtil;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.vo.supplier.SupplierVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 供应商服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    @Autowired
    private SupplierCategoryService supplierCategoryService;

    @Autowired
    private SupplierApproveRecordMapper supplierApproveRecordMapper;

    @Override
    public PageResult<SupplierVO> queryPage(SupplierQueryDTO query) {
        Page<Supplier> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getSupplierName()), Supplier::getSupplierName, query.getSupplierName());
        wrapper.like(StringUtils.isNotBlank(query.getSupplierCode()), Supplier::getSupplierCode, query.getSupplierCode());
        if (query.getCategoryId() != null) {
            wrapper.like(Supplier::getCategoryIds, query.getCategoryId());
        }
        wrapper.eq(query.getSupplierLevel() != null, Supplier::getSupplierLevel, query.getSupplierLevel());
        wrapper.eq(query.getSupplierStatus() != null, Supplier::getSupplierStatus, query.getSupplierStatus());
        wrapper.eq(query.getStatus() != null, Supplier::getStatus, query.getStatus());
        wrapper.eq(StringUtils.isNotBlank(query.getCompanyNature()), Supplier::getCompanyNature, query.getCompanyNature());
        wrapper.eq(query.getIsVip() != null, Supplier::getIsVip, query.getIsVip());
        wrapper.eq(query.getApproveStatus() != null, Supplier::getApproveStatus, query.getApproveStatus());
        wrapper.eq(Supplier::getDeleted, 0);
        wrapper.orderByDesc(Supplier::getCreateTime);

        Page<Supplier> result = page(page, wrapper);

        List<SupplierVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public SupplierVO getDetailById(Long id) {
        Supplier supplier = getById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        return convertToVO(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSupplier(SupplierSaveDTO dto) {
        Supplier supplier = new Supplier();
        BeanUtils.copyProperties(dto, supplier);
        // 生成供应商编码
        supplier.setSupplierCode(generateSupplierCode());
        // 处理品类IDs
        if (dto.getCategoryIds() != null && !dto.getCategoryIds().isEmpty()) {
            supplier.setCategoryIds(dto.getCategoryIds().stream().map(String::valueOf).collect(Collectors.joining(",")));
        }
        supplier.setSupplierStatus(1); // 默认注册状态
        supplier.setSupplierLevel(4); // 默认受限等级
        supplier.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        save(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSupplier(SupplierSaveDTO dto) {
        Supplier supplier = getById(dto.getId());
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        BeanUtils.copyProperties(dto, supplier, "supplierCode", "supplierStatus");
        // 处理品类IDs
        if (dto.getCategoryIds() != null && !dto.getCategoryIds().isEmpty()) {
            supplier.setCategoryIds(dto.getCategoryIds().stream().map(String::valueOf).collect(Collectors.joining(",")));
        }
        updateById(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSuppliers(List<Long> ids) {
        for (Long id : ids) {
            removeById(id);
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setStatus(status);
        updateById(supplier);
    }

    @Override
    public SupplierVO getCurrentSupplier() {
        Long supplierId = SecurityUtils.getCurrentSupplierId();
        if (supplierId == null) {
            throw new BusinessException("当前用户不是供应商用户");
        }
        return getDetailById(supplierId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, Boolean approved, String opinion) {
        Supplier supplier = getById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        // 更新审批记录
        LambdaQueryWrapper<SupplierApproveRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierApproveRecord::getSupplierId, id)
               .eq(SupplierApproveRecord::getApproveType, "entry")
               .orderByDesc(SupplierApproveRecord::getCreateTime)
               .last("LIMIT 1");
        SupplierApproveRecord record = supplierApproveRecordMapper.selectOne(wrapper);

        if (record != null) {
            record.setApproveStatus(approved ? 1 : 2);
            record.setApproverId(SecurityUtils.getCurrentUserId());
            record.setApproverName(SecurityUtils.getUsername());
            record.setApproveTime(LocalDateTime.now());
            record.setOpinion(opinion);
            supplierApproveRecordMapper.updateById(record);
        }

        // 更新供应商状态
        if (approved) {
            supplier.setSupplierStatus(4); // 准入通过变更为合格
            supplier.setSupplierLevel(3); // 默认一般等级
            supplier.setApproveStatus(2); // 已通过
        } else {
            supplier.setSupplierStatus(5); // 淘汰
            supplier.setApproveStatus(3); // 已拒绝
        }
        updateById(supplier);
    }

    /**
     * 生成供应商编码
     */
    private String generateSupplierCode() {
        return "SUP" + IdUtil.getSnowflake().nextIdStr();
    }

    /**
     * 转换为VO
     */
    private SupplierVO convertToVO(Supplier supplier) {
        SupplierVO vo = new SupplierVO();
        BeanUtils.copyProperties(supplier, vo);

        // 获取品类名称
        if (StringUtils.isNotBlank(supplier.getCategoryIds())) {
            List<Long> categoryIds = Arrays.stream(supplier.getCategoryIds().split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            List<SupplierCategory> categories = supplierCategoryService.listByIds(categoryIds);
            vo.setCategoryNames(categories.stream().map(SupplierCategory::getCategoryName).collect(Collectors.toList()));
        }

        // 设置等级名称
        vo.setSupplierLevelName(getLevelName(supplier.getSupplierLevel()));
        // 设置状态名称
        vo.setSupplierStatusName(getStatusName(supplier.getSupplierStatus()));

        return vo;
    }

    /**
     * 获取等级名称
     */
    private String getLevelName(Integer level) {
        if (level == null) return "";
        switch (level) {
            case 1: return "战略";
            case 2: return "核心";
            case 3: return "一般";
            case 4: return "受限";
            default: return "";
        }
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "注册";
            case 2: return "准入";
            case 3: return "潜在";
            case 4: return "合格";
            case 5: return "淘汰";
            case 6: return "黑名单";
            default: return "";
        }
    }
}
