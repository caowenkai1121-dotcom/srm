package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.entity.SupplierQualification;
import com.hjxh.srm.mapper.SupplierQualificationMapper;
import com.hjxh.srm.service.SupplierQualificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 供应商资质服务实现
 */
@Service
public class SupplierQualificationServiceImpl extends ServiceImpl<SupplierQualificationMapper, SupplierQualification> implements SupplierQualificationService {

    @Override
    public List<SupplierQualification> getBySupplierId(Long supplierId) {
        return list(new LambdaQueryWrapper<SupplierQualification>()
                .eq(SupplierQualification::getSupplierId, supplierId)
                .eq(SupplierQualification::getDeleted, 0)
                .orderByAsc(SupplierQualification::getExpiryDate));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveQualification(SupplierQualification qualification) {
        qualification.setStatus(1);
        save(qualification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQualification(SupplierQualification qualification) {
        if (qualification.getId() == null) {
            throw new BusinessException("资质ID不能为空");
        }
        updateById(qualification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteQualification(Long id) {
        SupplierQualification qualification = new SupplierQualification();
        qualification.setId(id);
        qualification.setDeleted(1);
        updateById(qualification);
    }

    @Override
    public List<SupplierQualification> getExpiringQualifications(Integer days) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(days);

        return list(new LambdaQueryWrapper<SupplierQualification>()
                .eq(SupplierQualification::getDeleted, 0)
                .eq(SupplierQualification::getStatus, 1)
                .between(SupplierQualification::getExpiryDate, today, endDate));
    }
}
