package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.entity.FinanceInvoice;
import com.hjxh.srm.vo.finance.FinanceInvoiceVO;
import com.hjxh.srm.vo.finance.FinanceInvoiceVerifyResultVO;

import java.util.List;

/**
 * 发票服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface FinanceInvoiceService extends IService<FinanceInvoice> {

    /**
     * 分页查询发票列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<FinanceInvoiceVO> queryPage(FinanceInvoiceQueryDTO query);

    /**
     * 根据ID查询发票详情
     *
     * @param id 发票ID
     * @return 发票详情
     */
    FinanceInvoiceVO getDetailById(Long id);

    /**
     * 登记发票
     *
     * @param dto 登记参数
     * @return 发票ID
     */
    Long registerInvoice(FinanceInvoiceRegisterDTO dto);

    /**
     * 发票验真
     *
     * @param dto 验真参数
     * @return 验真结果
     */
    FinanceInvoiceVerifyResultVO verifyInvoice(FinanceInvoiceVerifyDTO dto);

    /**
     * 发票勾稽
     *
     * @param dto 勾稽参数
     */
    void relateInvoice(FinanceInvoiceRelationDTO dto);

    /**
     * 解除勾稽
     *
     * @param relationId 关联ID
     */
    void unrelateInvoice(Long relationId);

    /**
     * 审核发票
     *
     * @param id 发票ID
     * @param auditStatus 审核状态
     * @param auditBy 审核人
     * @param opinion 审核意见
     */
    void auditInvoice(Long id, Integer auditStatus, String auditBy, String opinion);

    /**
     * 删除发票
     *
     * @param ids 发票ID列表
     */
    void deleteInvoices(List<Long> ids);

    /**
     * 根据对账单获取发票列表
     *
     * @param reconciliationId 对账单ID
     * @return 发票列表
     */
    List<FinanceInvoiceVO> getByReconciliationId(Long reconciliationId);

    /**
     * 根据供应商获取发票列表
     *
     * @param supplierId 供应商ID
     * @return 发票列表
     */
    List<FinanceInvoiceVO> getBySupplierId(Long supplierId);
}