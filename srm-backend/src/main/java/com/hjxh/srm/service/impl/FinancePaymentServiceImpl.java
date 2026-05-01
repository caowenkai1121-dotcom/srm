package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.FinancePaymentService;
import com.hjxh.srm.vo.finance.FinancePaymentStatisticsVO;
import com.hjxh.srm.vo.finance.FinancePaymentVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 付款服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class FinancePaymentServiceImpl extends ServiceImpl<FinancePaymentMapper, FinancePayment>
        implements FinancePaymentService {

    @Autowired
    private FinancePaymentApprovalMapper approvalMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private FinanceInvoiceMapper invoiceMapper;

    @Autowired
    private FinanceReconciliationMapper reconciliationMapper;

    @Override
    public PageResult<FinancePaymentVO> queryPage(FinancePaymentQueryDTO query) {
        Page<FinancePayment> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<FinancePayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getPaymentCode()), FinancePayment::getPaymentCode, query.getPaymentCode());
        wrapper.eq(query.getSupplierId() != null, FinancePayment::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getPaymentStatus() != null, FinancePayment::getPaymentStatus, query.getPaymentStatus());
        wrapper.eq(query.getAuditStatus() != null, FinancePayment::getAuditStatus, query.getAuditStatus());
        wrapper.eq(query.getPaymentMethod() != null, FinancePayment::getPaymentMethod, query.getPaymentMethod());
        wrapper.ge(query.getApplyDateStart() != null, FinancePayment::getApplyTime, query.getApplyDateStart() != null ? query.getApplyDateStart().atStartOfDay() : null);
        wrapper.le(query.getApplyDateEnd() != null, FinancePayment::getApplyTime, query.getApplyDateEnd() != null ? query.getApplyDateEnd().atTime(23, 59, 59) : null);
        wrapper.eq(FinancePayment::getDeleted, 0);
        wrapper.orderByDesc(FinancePayment::getCreateTime);

        Page<FinancePayment> result = page(page, wrapper);

        List<FinancePaymentVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public FinancePaymentVO getDetailById(Long id) {
        FinancePayment payment = getById(id);
        if (payment == null) {
            throw new BusinessException("付款单不存在");
        }
        FinancePaymentVO vo = convertToVO(payment);

        // 查询审批记录
        LambdaQueryWrapper<FinancePaymentApproval> approvalWrapper = new LambdaQueryWrapper<>();
        approvalWrapper.eq(FinancePaymentApproval::getPaymentId, id);
        approvalWrapper.eq(FinancePaymentApproval::getDeleted, 0);
        approvalWrapper.orderByAsc(FinancePaymentApproval::getApprovalNode);
        List<FinancePaymentApproval> approvals = approvalMapper.selectList(approvalWrapper);

        List<FinancePaymentVO.PaymentApprovalVO> approvalVOs = approvals.stream()
                .map(this::convertApprovalToVO)
                .collect(Collectors.toList());
        vo.setApprovals(approvalVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyPayment(FinancePaymentApplyDTO dto) {
        FinancePayment payment = new FinancePayment();
        BeanUtils.copyProperties(dto, payment);
        payment.setPaymentCode(generatePaymentCode());
        payment.setPaymentStatus(1); // 待付款
        payment.setAuditStatus(0);  // 待审核
        payment.setApplyTime(LocalDateTime.now());
        save(payment);

        // 创建初始审批节点
        createApprovals(payment.getId());

        return payment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvePayment(FinancePaymentApprovalDTO dto) {
        FinancePayment payment = getById(dto.getPaymentId());
        if (payment == null) {
            throw new BusinessException("付款单不存在");
        }

        // 查询当前审批节点
        LambdaQueryWrapper<FinancePaymentApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePaymentApproval::getPaymentId, dto.getPaymentId());
        wrapper.eq(FinancePaymentApproval::getApprovalStatus, 0); // 待审批
        wrapper.orderByAsc(FinancePaymentApproval::getApprovalNode);
        wrapper.last("LIMIT 1");
        FinancePaymentApproval approval = approvalMapper.selectOne(wrapper);

        if (approval == null) {
            throw new BusinessException("没有待审批的节点");
        }

        // 更新审批记录
        approval.setApprovalStatus(dto.getApprovalStatus());
        approval.setApprovalOpinion(dto.getApprovalOpinion());
        approval.setApproverName(dto.getApproverName());
        approval.setApprovalTime(LocalDateTime.now());
        approvalMapper.updateById(approval);

        // 如果拒绝，更新付款单状态
        if (dto.getApprovalStatus() == 2) {
            payment.setAuditStatus(2);
            payment.setPaymentStatus(4); // 已拒绝
            payment.setRemark(dto.getApprovalOpinion());
            updateById(payment);
            return;
        }

        // 检查是否还有待审批节点
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePaymentApproval::getPaymentId, dto.getPaymentId());
        wrapper.eq(FinancePaymentApproval::getApprovalStatus, 0);
        Long count = approvalMapper.selectCount(wrapper);

        if (count == 0) {
            // 所有节点都已审批通过
            payment.setAuditStatus(1);
            payment.setAuditTime(LocalDateTime.now());
            payment.setAuditBy(dto.getApproverName());
            payment.setPaymentStatus(2); // 付款中
            updateById(payment);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPayment(Long id, String paymentVoucher) {
        FinancePayment payment = getById(id);
        if (payment == null) {
            throw new BusinessException("付款单不存在");
        }

        if (payment.getAuditStatus() != 1) {
            throw new BusinessException("付款单未审批通过，无法确认付款");
        }

        payment.setPaymentStatus(3); // 已付款
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentVoucher(paymentVoucher);
        updateById(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectPayment(Long id, String reason) {
        FinancePayment payment = getById(id);
        if (payment == null) {
            throw new BusinessException("付款单不存在");
        }

        payment.setPaymentStatus(4); // 已拒绝
        payment.setRemark(reason);
        updateById(payment);
    }

    @Override
    public FinancePaymentStatisticsVO getStatistics(Long supplierId, LocalDate startDate, LocalDate endDate) {
        FinancePaymentStatisticsVO statistics = new FinancePaymentStatisticsVO();

        // 基础统计
        LambdaQueryWrapper<FinancePayment> baseWrapper = new LambdaQueryWrapper<>();
        baseWrapper.eq(FinancePayment::getDeleted, 0);
        if (supplierId != null) {
            baseWrapper.eq(FinancePayment::getSupplierId, supplierId);
        }

        // 总申请金额
        List<FinancePayment> allPayments = list(baseWrapper);
        statistics.setTotalApplyAmount(allPayments.stream()
                .map(FinancePayment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 待付款金额和笔数
        LambdaQueryWrapper<FinancePayment> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(FinancePayment::getDeleted, 0);
        pendingWrapper.in(FinancePayment::getPaymentStatus, 1, 2); // 待付款、付款中
        if (supplierId != null) {
            pendingWrapper.eq(FinancePayment::getSupplierId, supplierId);
        }
        List<FinancePayment> pendingPayments = list(pendingWrapper);
        statistics.setPendingAmount(pendingPayments.stream()
                .map(FinancePayment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        statistics.setPendingCount(pendingPayments.size());

        // 已付款金额和笔数
        LambdaQueryWrapper<FinancePayment> paidWrapper = new LambdaQueryWrapper<>();
        paidWrapper.eq(FinancePayment::getDeleted, 0);
        paidWrapper.eq(FinancePayment::getPaymentStatus, 3); // 已付款
        if (supplierId != null) {
            paidWrapper.eq(FinancePayment::getSupplierId, supplierId);
        }
        List<FinancePayment> paidPayments = list(paidWrapper);
        statistics.setPaidAmount(paidPayments.stream()
                .map(FinancePayment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        statistics.setPaidCount(paidPayments.size());

        // 已拒绝金额和笔数
        LambdaQueryWrapper<FinancePayment> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(FinancePayment::getDeleted, 0);
        rejectedWrapper.eq(FinancePayment::getPaymentStatus, 4); // 已拒绝
        if (supplierId != null) {
            rejectedWrapper.eq(FinancePayment::getSupplierId, supplierId);
        }
        List<FinancePayment> rejectedPayments = list(rejectedWrapper);
        statistics.setRejectedAmount(rejectedPayments.stream()
                .map(FinancePayment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        statistics.setRejectedCount(rejectedPayments.size());

        // 本月付款统计
        YearMonth currentMonth = YearMonth.now();
        LocalDate monthStart = currentMonth.atDay(1);
        LocalDate monthEnd = currentMonth.atEndOfMonth();

        LambdaQueryWrapper<FinancePayment> monthWrapper = new LambdaQueryWrapper<>();
        monthWrapper.eq(FinancePayment::getDeleted, 0);
        monthWrapper.eq(FinancePayment::getPaymentStatus, 3);
        monthWrapper.ge(FinancePayment::getPaymentTime, monthStart.atStartOfDay());
        monthWrapper.le(FinancePayment::getPaymentTime, monthEnd.atTime(23, 59, 59));
        if (supplierId != null) {
            monthWrapper.eq(FinancePayment::getSupplierId, supplierId);
        }
        List<FinancePayment> monthPayments = list(monthWrapper);
        statistics.setMonthPaidAmount(monthPayments.stream()
                .map(FinancePayment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        statistics.setMonthPaidCount(monthPayments.size());

        // 本年付款统计
        YearMonth currentYear = YearMonth.now();
        LocalDate yearStart = LocalDate.of(currentYear.getYear(), 1, 1);
        LocalDate yearEnd = LocalDate.of(currentYear.getYear(), 12, 31);

        LambdaQueryWrapper<FinancePayment> yearWrapper = new LambdaQueryWrapper<>();
        yearWrapper.eq(FinancePayment::getDeleted, 0);
        yearWrapper.eq(FinancePayment::getPaymentStatus, 3);
        yearWrapper.ge(FinancePayment::getPaymentTime, yearStart.atStartOfDay());
        yearWrapper.le(FinancePayment::getPaymentTime, yearEnd.atTime(23, 59, 59));
        if (supplierId != null) {
            yearWrapper.eq(FinancePayment::getSupplierId, supplierId);
        }
        List<FinancePayment> yearPayments = list(yearWrapper);
        statistics.setYearPaidAmount(yearPayments.stream()
                .map(FinancePayment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        statistics.setYearPaidCount(yearPayments.size());

        // 供应商付款排行（前10）
        statistics.setSupplierRanks(getSupplierPaymentRank(10));

        return statistics;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePayments(List<Long> ids) {
        for (Long id : ids) {
            FinancePayment payment = new FinancePayment();
            payment.setId(id);
            payment.setDeleted(1);
            updateById(payment);
        }
    }

    /**
     * 生成付款单编号
     */
    private String generatePaymentCode() {
        return "PAY" + System.currentTimeMillis();
    }

    /**
     * 创建审批节点
     */
    private void createApprovals(Long paymentId) {
        // 默认创建三级审批
        for (int i = 1; i <= 3; i++) {
            FinancePaymentApproval approval = new FinancePaymentApproval();
            approval.setPaymentId(paymentId);
            approval.setApprovalNode(i);
            approval.setApprovalStatus(0); // 待审批
            approvalMapper.insert(approval);
        }
    }

    /**
     * 获取供应商付款排行
     */
    private List<FinancePaymentStatisticsVO.SupplierPaymentRank> getSupplierPaymentRank(int limit) {
        LambdaQueryWrapper<FinancePayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePayment::getDeleted, 0);
        wrapper.eq(FinancePayment::getPaymentStatus, 3); // 已付款
        wrapper.orderByDesc(FinancePayment::getPaymentAmount);

        List<FinancePayment> payments = list(wrapper);

        // 按供应商分组统计
        Map<Long, List<FinancePayment>> supplierPayments = payments.stream()
                .collect(Collectors.groupingBy(FinancePayment::getSupplierId));

        List<FinancePaymentStatisticsVO.SupplierPaymentRank> ranks = new ArrayList<>();
        supplierPayments.forEach((supplierId, paymentList) -> {
            Supplier supplier = supplierMapper.selectById(supplierId);
            if (supplier != null) {
                FinancePaymentStatisticsVO.SupplierPaymentRank rank = new FinancePaymentStatisticsVO.SupplierPaymentRank();
                rank.setSupplierId(supplierId);
                rank.setSupplierName(supplier.getSupplierName());
                rank.setPaymentAmount(paymentList.stream()
                        .map(FinancePayment::getPaymentAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                rank.setPaymentCount(paymentList.size());
                ranks.add(rank);
            }
        });

        // 按金额排序并限制数量
        return ranks.stream()
                .sorted((a, b) -> b.getPaymentAmount().compareTo(a.getPaymentAmount()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private FinancePaymentVO convertToVO(FinancePayment payment) {
        FinancePaymentVO vo = new FinancePaymentVO();
        BeanUtils.copyProperties(payment, vo);

        // 查询供应商名称
        if (payment.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(payment.getSupplierId());
            if (supplier != null) {
                vo.setSupplierName(supplier.getSupplierName());
            }
        }

        // 查询发票编号
        if (payment.getInvoiceId() != null) {
            FinanceInvoice invoice = invoiceMapper.selectById(payment.getInvoiceId());
            if (invoice != null) {
                vo.setInvoiceCode(invoice.getInvoiceCode());
            }
        }

        // 查询对账单编号
        if (payment.getReconciliationId() != null) {
            FinanceReconciliation reconciliation = reconciliationMapper.selectById(payment.getReconciliationId());
            if (reconciliation != null) {
                vo.setReconciliationCode(reconciliation.getReconciliationCode());
            }
        }

        // 设置状态名称
        vo.setPaymentMethodName(getPaymentMethodName(payment.getPaymentMethod()));
        vo.setPaymentStatusName(getPaymentStatusName(payment.getPaymentStatus()));
        vo.setAuditStatusName(getAuditStatusName(payment.getAuditStatus()));

        return vo;
    }

    /**
     * 转换审批为VO
     */
    private FinancePaymentVO.PaymentApprovalVO convertApprovalToVO(FinancePaymentApproval approval) {
        FinancePaymentVO.PaymentApprovalVO vo = new FinancePaymentVO.PaymentApprovalVO();
        BeanUtils.copyProperties(approval, vo);
        vo.setApprovalStatusName(getApprovalStatusName(approval.getApprovalStatus()));
        return vo;
    }

    /**
     * 获取付款方式名称
     */
    private String getPaymentMethodName(Integer paymentMethod) {
        if (paymentMethod == null) return "";
        switch (paymentMethod) {
            case 1: return "银行转账";
            case 2: return "承兑汇票";
            case 3: return "现金";
            default: return "";
        }
    }

    /**
     * 获取付款状态名称
     */
    private String getPaymentStatusName(Integer paymentStatus) {
        if (paymentStatus == null) return "";
        switch (paymentStatus) {
            case 1: return "待付款";
            case 2: return "付款中";
            case 3: return "已付款";
            case 4: return "已拒绝";
            default: return "";
        }
    }

    /**
     * 获取审核状态名称
     */
    private String getAuditStatusName(Integer auditStatus) {
        if (auditStatus == null) return "";
        switch (auditStatus) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            default: return "";
        }
    }

    /**
     * 获取审批状态名称
     */
    private String getApprovalStatusName(Integer approvalStatus) {
        if (approvalStatus == null) return "";
        switch (approvalStatus) {
            case 0: return "待审批";
            case 1: return "已通过";
            case 2: return "已拒绝";
            default: return "";
        }
    }
}