package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.SupplierBankAccount;
import com.hjxh.srm.mapper.SupplierBankAccountMapper;
import com.hjxh.srm.service.SupplierBankAccountService;
import com.hjxh.srm.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商银行账户服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierBankAccountServiceImpl extends ServiceImpl<SupplierBankAccountMapper, SupplierBankAccount> implements SupplierBankAccountService {

    @Override
    public List<SupplierBankAccount> getBySupplierId(Long supplierId) {
        LambdaQueryWrapper<SupplierBankAccount> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierBankAccount::getSupplierId, supplierId)
               .eq(SupplierBankAccount::getDeleted, 0)
               .orderByDesc(SupplierBankAccount::getIsDefault)
               .orderByDesc(SupplierBankAccount::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAccount(SupplierBankAccount account) {
        account.setStatus(1);
        account.setCreateTime(LocalDateTime.now());
        account.setCreateBy(SecurityUtils.getUsername());
        if (account.getIsDefault() == null) {
            account.setIsDefault(0);
        }
        if (account.getCurrency() == null) {
            account.setCurrency("CNY");
        }
        // 如果设置为默认，先清除其他默认
        if (account.getIsDefault() == 1) {
            clearDefault(account.getSupplierId());
        }
        save(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAccount(SupplierBankAccount account) {
        account.setUpdateTime(LocalDateTime.now());
        account.setUpdateBy(SecurityUtils.getUsername());
        // 如果设置为默认，先清除其他默认
        if (account.getIsDefault() != null && account.getIsDefault() == 1) {
            clearDefault(account.getSupplierId());
        }
        updateById(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccount(Long id) {
        SupplierBankAccount account = new SupplierBankAccount();
        account.setId(id);
        account.setDeleted(1);
        account.setUpdateTime(LocalDateTime.now());
        updateById(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long supplierId, Long accountId) {
        // 先清除所有默认
        clearDefault(supplierId);
        // 设置新的默认
        LambdaUpdateWrapper<SupplierBankAccount> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SupplierBankAccount::getId, accountId)
               .set(SupplierBankAccount::getIsDefault, 1)
               .set(SupplierBankAccount::getUpdateTime, LocalDateTime.now())
               .set(SupplierBankAccount::getUpdateBy, SecurityUtils.getUsername());
        update(wrapper);
    }

    @Override
    public SupplierBankAccount getDefaultAccount(Long supplierId) {
        LambdaQueryWrapper<SupplierBankAccount> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierBankAccount::getSupplierId, supplierId)
               .eq(SupplierBankAccount::getIsDefault, 1)
               .eq(SupplierBankAccount::getDeleted, 0);
        return getOne(wrapper);
    }

    /**
     * 清除默认账户
     */
    private void clearDefault(Long supplierId) {
        LambdaUpdateWrapper<SupplierBankAccount> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SupplierBankAccount::getSupplierId, supplierId)
               .set(SupplierBankAccount::getIsDefault, 0);
        update(wrapper);
    }
}
