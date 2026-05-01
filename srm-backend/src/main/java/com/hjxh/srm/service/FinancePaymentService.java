package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.entity.FinancePayment;
import com.hjxh.srm.vo.finance.FinancePaymentStatisticsVO;
import com.hjxh.srm.vo.finance.FinancePaymentVO;

import java.time.LocalDate;

/**
 * 付款服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface FinancePaymentService extends IService<FinancePayment> {

    /**
     * 分页查询付款单列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<FinancePaymentVO> queryPage(FinancePaymentQueryDTO query);

    /**
     * 根据ID查询付款单详情
     *
     * @param id 付款单ID
     * @return 付款单详情
     */
    FinancePaymentVO getDetailById(Long id);

    /**
     * 申请付款
     *
     * @param dto 申请参数
     * @return 付款单ID
     */
    Long applyPayment(FinancePaymentApplyDTO dto);

    /**
     * 审批付款
     *
     * @param dto 审批参数
     */
    void approvePayment(FinancePaymentApprovalDTO dto);

    /**
     * 确认付款
     *
     * @param id 付款单ID
     * @param paymentVoucher 付款凭证
     */
    void confirmPayment(Long id, String paymentVoucher);

    /**
     * 拒绝付款
     *
     * @param id 付款单ID
     * @param reason 拒绝原因
     */
    void rejectPayment(Long id, String reason);

    /**
     * 获取付款统计
     *
     * @param supplierId 供应商ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 付款统计
     */
    FinancePaymentStatisticsVO getStatistics(Long supplierId, LocalDate startDate, LocalDate endDate);

    /**
     * 删除付款单
     *
     * @param ids 付款单ID列表
     */
    void deletePayments(java.util.List<Long> ids);
}