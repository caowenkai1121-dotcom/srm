package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.dto.quality.IncomingInspectionDTO;
import com.hjxh.srm.entity.IncomingInspection;
import com.hjxh.srm.vo.quality.IncomingInspectionVO;

import java.util.List;

/**
 * 来料检验服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface IncomingInspectionService extends IService<IncomingInspection> {

    /**
     * 创建来料检验单
     *
     * @param dto 来料检验DTO
     * @return 检验单ID
     */
    Long createInspection(IncomingInspectionDTO dto);

    /**
     * 提交检验结果
     *
     * @param dto 来料检验DTO
     */
    void submitInspection(IncomingInspectionDTO dto);

    /**
     * 审核检验单
     *
     * @param id 检验单ID
     * @param approved 是否通过
     * @param remark 备注
     */
    void reviewInspection(Long id, Boolean approved, String remark);

    /**
     * 获取检验单详情
     *
     * @param id 检验单ID
     * @return 检验单详情
     */
    IncomingInspectionVO getInspectionDetail(Long id);

    /**
     * 根据供应商ID查询检验单列表
     *
     * @param supplierId 供应商ID
     * @return 检验单列表
     */
    List<IncomingInspectionVO> listBySupplierId(Long supplierId);

    /**
     * 根据批次号查询检验单
     *
     * @param batchNo 批次号
     * @return 检验单
     */
    IncomingInspectionVO getByBatchNo(String batchNo);
}