package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.entity.SupplierContact;
import com.hjxh.srm.mapper.SupplierContactMapper;
import com.hjxh.srm.service.SupplierContactService;
import com.hjxh.srm.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商联系人服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierContactServiceImpl extends ServiceImpl<SupplierContactMapper, SupplierContact> implements SupplierContactService {

    @Override
    public List<SupplierContact> getBySupplierId(Long supplierId) {
        LambdaQueryWrapper<SupplierContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierContact::getSupplierId, supplierId)
               .eq(SupplierContact::getDeleted, 0)
               .orderByDesc(SupplierContact::getIsDefault)
               .orderByDesc(SupplierContact::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveContact(SupplierContact contact) {
        contact.setStatus(1);
        contact.setCreateTime(LocalDateTime.now());
        contact.setCreateBy(SecurityUtils.getUsername());
        if (contact.getIsDefault() == null) {
            contact.setIsDefault(0);
        }
        // 如果设置为默认，先清除其他默认
        if (contact.getIsDefault() == 1) {
            clearDefault(contact.getSupplierId());
        }
        save(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateContact(SupplierContact contact) {
        contact.setUpdateTime(LocalDateTime.now());
        contact.setUpdateBy(SecurityUtils.getUsername());
        // 如果设置为默认，先清除其他默认
        if (contact.getIsDefault() != null && contact.getIsDefault() == 1) {
            clearDefault(contact.getSupplierId());
        }
        updateById(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteContact(Long id) {
        SupplierContact contact = new SupplierContact();
        contact.setId(id);
        contact.setDeleted(1);
        contact.setUpdateTime(LocalDateTime.now());
        updateById(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long supplierId, Long contactId) {
        // 先清除所有默认
        clearDefault(supplierId);
        // 设置新的默认
        LambdaUpdateWrapper<SupplierContact> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SupplierContact::getId, contactId)
               .set(SupplierContact::getIsDefault, 1)
               .set(SupplierContact::getUpdateTime, LocalDateTime.now())
               .set(SupplierContact::getUpdateBy, SecurityUtils.getUsername());
        update(wrapper);
    }

    @Override
    public SupplierContact getDefaultContact(Long supplierId) {
        LambdaQueryWrapper<SupplierContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierContact::getSupplierId, supplierId)
               .eq(SupplierContact::getIsDefault, 1)
               .eq(SupplierContact::getDeleted, 0);
        return getOne(wrapper);
    }

    /**
     * 清除默认联系人
     */
    private void clearDefault(Long supplierId) {
        LambdaUpdateWrapper<SupplierContact> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SupplierContact::getSupplierId, supplierId)
               .set(SupplierContact::getIsDefault, 0);
        update(wrapper);
    }
}
