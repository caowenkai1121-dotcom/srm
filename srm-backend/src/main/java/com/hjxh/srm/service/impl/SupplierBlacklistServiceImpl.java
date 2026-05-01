package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.entity.SupplierBlacklist;
import com.hjxh.srm.mapper.SupplierBlacklistMapper;
import com.hjxh.srm.service.SupplierBlacklistService;
import com.hjxh.srm.service.SupplierService;
import com.hjxh.srm.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 供应商黑名单服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierBlacklistServiceImpl extends ServiceImpl<SupplierBlacklistMapper, SupplierBlacklist> implements SupplierBlacklistService {

    @Autowired
    private SupplierService supplierService;

    @Override
    public PageResult<SupplierBlacklist> queryPage(String supplierName, Integer status, Integer page, Integer pageSize) {
        Page<SupplierBlacklist> pageParam = new Page<>(page, pageSize);

        LambdaQueryWrapper<SupplierBlacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, SupplierBlacklist::getStatus, status);
        wrapper.eq(SupplierBlacklist::getDeleted, 0);
        wrapper.orderByDesc(SupplierBlacklist::getCreateTime);

        Page<SupplierBlacklist> result = page(pageParam, wrapper);

        // 填充供应商名称
        List<SupplierBlacklist> records = result.getRecords().stream().map(item -> {
            Supplier supplier = supplierService.getById(item.getSupplierId());
            if (supplier != null) {
                // 可以在这里添加供应商名称字段（需要扩展实体）
            }
            return item;
        }).collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToBlacklist(SupplierBlacklist blacklist) {
        // 检查是否已在黑名单中
        if (isInBlacklist(blacklist.getSupplierId())) {
            throw new BusinessException("该供应商已在黑名单中");
        }

        blacklist.setStatus(1);
        blacklist.setCreateTime(LocalDateTime.now());
        blacklist.setCreateBy(SecurityUtils.getUsername());
        if (blacklist.getStartDate() == null) {
            blacklist.setStartDate(LocalDate.now());
        }
        save(blacklist);

        // 更新供应商状态为黑名单
        Supplier supplier = new Supplier();
        supplier.setId(blacklist.getSupplierId());
        supplier.setSupplierStatus(6); // 黑名单
        supplierService.updateById(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromBlacklist(Long id) {
        SupplierBlacklist blacklist = getById(id);
        if (blacklist == null) {
            throw new BusinessException("黑名单记录不存在");
        }

        blacklist.setStatus(0);
        blacklist.setUpdateTime(LocalDateTime.now());
        blacklist.setUpdateBy(SecurityUtils.getUsername());
        updateById(blacklist);

        // 更新供应商状态为淘汰
        Supplier supplier = new Supplier();
        supplier.setId(blacklist.getSupplierId());
        supplier.setSupplierStatus(5); // 淘汰
        supplierService.updateById(supplier);
    }

    @Override
    public boolean isInBlacklist(Long supplierId) {
        LambdaQueryWrapper<SupplierBlacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierBlacklist::getSupplierId, supplierId)
               .eq(SupplierBlacklist::getStatus, 1)
               .eq(SupplierBlacklist::getDeleted, 0)
               .and(w -> w.isNull(SupplierBlacklist::getEndDate)
                          .or()
                          .ge(SupplierBlacklist::getEndDate, LocalDate.now()));
        return count(wrapper) > 0;
    }

    @Override
    public SupplierBlacklist getBySupplierId(Long supplierId) {
        LambdaQueryWrapper<SupplierBlacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierBlacklist::getSupplierId, supplierId)
               .eq(SupplierBlacklist::getStatus, 1)
               .eq(SupplierBlacklist::getDeleted, 0)
               .and(w -> w.isNull(SupplierBlacklist::getEndDate)
                          .or()
                          .ge(SupplierBlacklist::getEndDate, LocalDate.now()))
               .orderByDesc(SupplierBlacklist::getCreateTime)
               .last("LIMIT 1");
        return getOne(wrapper);
    }
}
