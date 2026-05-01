package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.SupplierAttachment;
import com.hjxh.srm.mapper.SupplierAttachmentMapper;
import com.hjxh.srm.service.SupplierAttachmentService;
import com.hjxh.srm.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商附件服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierAttachmentServiceImpl extends ServiceImpl<SupplierAttachmentMapper, SupplierAttachment> implements SupplierAttachmentService {

    @Override
    public List<SupplierAttachment> getBySupplierId(Long supplierId) {
        LambdaQueryWrapper<SupplierAttachment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierAttachment::getSupplierId, supplierId)
               .eq(SupplierAttachment::getDeleted, 0)
               .orderByDesc(SupplierAttachment::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<SupplierAttachment> getBySupplierIdAndCategory(Long supplierId, String category) {
        LambdaQueryWrapper<SupplierAttachment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierAttachment::getSupplierId, supplierId)
               .eq(SupplierAttachment::getCategory, category)
               .eq(SupplierAttachment::getDeleted, 0)
               .orderByDesc(SupplierAttachment::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAttachment(SupplierAttachment attachment) {
        attachment.setDownloadCount(0);
        attachment.setCreateTime(LocalDateTime.now());
        attachment.setCreateBy(SecurityUtils.getUsername());
        save(attachment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttachment(Long id) {
        SupplierAttachment attachment = new SupplierAttachment();
        attachment.setId(id);
        attachment.setDeleted(1);
        updateById(attachment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementDownloadCount(Long id) {
        SupplierAttachment attachment = getById(id);
        if (attachment != null) {
            attachment.setDownloadCount(attachment.getDownloadCount() + 1);
            updateById(attachment);
        }
    }

    @Override
    public SupplierAttachment getAttachmentById(Long id) {
        LambdaQueryWrapper<SupplierAttachment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierAttachment::getId, id)
               .eq(SupplierAttachment::getDeleted, 0);
        return getOne(wrapper);
    }
}
