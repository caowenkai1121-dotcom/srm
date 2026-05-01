package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierMaterial;
import com.hjxh.srm.mapper.SupplierMaterialMapper;
import com.hjxh.srm.service.SupplierMaterialService;
import com.hjxh.srm.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应物料服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierMaterialServiceImpl extends ServiceImpl<SupplierMaterialMapper, SupplierMaterial> implements SupplierMaterialService {

    @Override
    public PageResult<SupplierMaterial> queryPage(Long supplierId, String materialName, String materialCode, Integer status, Integer page, Integer pageSize) {
        Page<SupplierMaterial> pageParam = new Page<>(page, pageSize);

        LambdaQueryWrapper<SupplierMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(supplierId != null, SupplierMaterial::getSupplierId, supplierId);
        wrapper.like(StringUtils.isNotBlank(materialName), SupplierMaterial::getMaterialName, materialName);
        wrapper.like(StringUtils.isNotBlank(materialCode), SupplierMaterial::getMaterialCode, materialCode);
        wrapper.eq(status != null, SupplierMaterial::getStatus, status);
        wrapper.eq(SupplierMaterial::getDeleted, 0);
        wrapper.orderByDesc(SupplierMaterial::getCreateTime);

        Page<SupplierMaterial> result = page(pageParam, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public List<SupplierMaterial> getBySupplierId(Long supplierId) {
        LambdaQueryWrapper<SupplierMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierMaterial::getSupplierId, supplierId)
               .eq(SupplierMaterial::getStatus, 1)
               .eq(SupplierMaterial::getDeleted, 0)
               .orderByDesc(SupplierMaterial::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMaterial(SupplierMaterial material) {
        material.setStatus(1);
        material.setCreateTime(LocalDateTime.now());
        material.setCreateBy(SecurityUtils.getUsername());
        if (material.getCurrency() == null) {
            material.setCurrency("CNY");
        }
        save(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMaterial(SupplierMaterial material) {
        material.setUpdateTime(LocalDateTime.now());
        material.setUpdateBy(SecurityUtils.getUsername());
        updateById(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterial(Long id) {
        SupplierMaterial material = new SupplierMaterial();
        material.setId(id);
        material.setDeleted(1);
        material.setUpdateTime(LocalDateTime.now());
        updateById(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        SupplierMaterial material = new SupplierMaterial();
        material.setId(id);
        material.setStatus(status);
        material.setUpdateTime(LocalDateTime.now());
        updateById(material);
    }

    @Override
    public List<SupplierMaterial> getByMaterialCode(String materialCode) {
        LambdaQueryWrapper<SupplierMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierMaterial::getMaterialCode, materialCode)
               .eq(SupplierMaterial::getStatus, 1)
               .eq(SupplierMaterial::getDeleted, 0);
        return list(wrapper);
    }
}
