package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierBankAccount;

import java.util.List;

/**
 * 供应商银行账户服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierBankAccountService extends IService<SupplierBankAccount> {

    /**
     * 根据供应商ID获取银行账户列表
     *
     * @param supplierId 供应商ID
     * @return 银行账户列表
     */
    List<SupplierBankAccount> getBySupplierId(Long supplierId);

    /**
     * 保存银行账户
     *
     * @param account 银行账户信息
     */
    void saveAccount(SupplierBankAccount account);

    /**
     * 更新银行账户
     *
     * @param account 银行账户信息
     */
    void updateAccount(SupplierBankAccount account);

    /**
     * 删除银行账户
     *
     * @param id 银行账户ID
     */
    void deleteAccount(Long id);

    /**
     * 设置默认账户
     *
     * @param supplierId 供应商ID
     * @param accountId 银行账户ID
     */
    void setDefault(Long supplierId, Long accountId);

    /**
     * 获取默认银行账户
     *
     * @param supplierId 供应商ID
     * @return 默认银行账户
     */
    SupplierBankAccount getDefaultAccount(Long supplierId);
}
