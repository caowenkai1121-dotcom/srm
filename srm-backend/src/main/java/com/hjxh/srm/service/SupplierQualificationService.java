package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierQualification;

import java.util.List;

/**
 * 供应商资质服务接口
 */
public interface SupplierQualificationService extends IService<SupplierQualification> {

    /**
     * 根据供应商ID获取资质列表
     */
    List<SupplierQualification> getBySupplierId(Long supplierId);

    /**
     * 保存资质
     */
    void saveQualification(SupplierQualification qualification);

    /**
     * 更新资质
     */
    void updateQualification(SupplierQualification qualification);

    /**
     * 删除资质
     */
    void deleteQualification(Long id);

    /**
     * 获取即将到期的资质列表
     */
    List<SupplierQualification> getExpiringQualifications(Integer days);
}
