package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierAttachment;

import java.util.List;

/**
 * 供应商附件服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierAttachmentService extends IService<SupplierAttachment> {

    /**
     * 根据供应商ID获取附件列表
     *
     * @param supplierId 供应商ID
     * @return 附件列表
     */
    List<SupplierAttachment> getBySupplierId(Long supplierId);

    /**
     * 根据供应商ID和分类获取附件列表
     *
     * @param supplierId 供应商ID
     * @param category 分类
     * @return 附件列表
     */
    List<SupplierAttachment> getBySupplierIdAndCategory(Long supplierId, String category);

    /**
     * 保存附件
     *
     * @param attachment 附件信息
     */
    void saveAttachment(SupplierAttachment attachment);

    /**
     * 删除附件
     *
     * @param id 附件ID
     */
    void deleteAttachment(Long id);

    /**
     * 增加下载次数
     *
     * @param id 附件ID
     */
    void incrementDownloadCount(Long id);

    /**
     * 根据ID获取附件
     *
     * @param id 附件ID
     * @return 附件信息
     */
    SupplierAttachment getAttachmentById(Long id);
}
