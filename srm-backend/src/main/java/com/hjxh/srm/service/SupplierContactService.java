package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierContact;

import java.util.List;

/**
 * 供应商联系人服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierContactService extends IService<SupplierContact> {

    /**
     * 根据供应商ID获取联系人列表
     *
     * @param supplierId 供应商ID
     * @return 联系人列表
     */
    List<SupplierContact> getBySupplierId(Long supplierId);

    /**
     * 保存联系人
     *
     * @param contact 联系人信息
     */
    void saveContact(SupplierContact contact);

    /**
     * 更新联系人
     *
     * @param contact 联系人信息
     */
    void updateContact(SupplierContact contact);

    /**
     * 删除联系人
     *
     * @param id 联系人ID
     */
    void deleteContact(Long id);

    /**
     * 设置默认联系人
     *
     * @param supplierId 供应商ID
     * @param contactId 联系人ID
     */
    void setDefault(Long supplierId, Long contactId);

    /**
     * 获取默认联系人
     *
     * @param supplierId 供应商ID
     * @return 默认联系人
     */
    SupplierContact getDefaultContact(Long supplierId);
}
