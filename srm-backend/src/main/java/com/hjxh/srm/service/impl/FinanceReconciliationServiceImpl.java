package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.FinanceReconciliationService;
import com.hjxh.srm.vo.finance.FinanceDiffHandleVO;
import com.hjxh.srm.vo.finance.FinanceReconciliationVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 对账服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class FinanceReconciliationServiceImpl extends ServiceImpl<FinanceReconciliationMapper, FinanceReconciliation>
        implements FinanceReconciliationService {

    @Autowired
    private FinanceReconciliationDetailMapper detailMapper;

    @Autowired
    private FinanceDiffHandleMapper diffHandleMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Override
    public PageResult<FinanceReconciliationVO> queryPage(FinanceReconciliationQueryDTO query) {
        Page<FinanceReconciliation> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<FinanceReconciliation> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getReconciliationCode()),
                FinanceReconciliation::getReconciliationCode, query.getReconciliationCode());
        wrapper.eq(query.getSupplierId() != null, FinanceReconciliation::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getReconciliationStatus() != null,
                FinanceReconciliation::getReconciliationStatus, query.getReconciliationStatus());
        wrapper.ge(query.getPeriodStart() != null, FinanceReconciliation::getPeriodStart, query.getPeriodStart());
        wrapper.le(query.getPeriodEnd() != null, FinanceReconciliation::getPeriodEnd, query.getPeriodEnd());
        wrapper.eq(FinanceReconciliation::getDeleted, 0);
        wrapper.orderByDesc(FinanceReconciliation::getCreateTime);

        Page<FinanceReconciliation> result = page(page, wrapper);

        List<FinanceReconciliationVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public FinanceReconciliationVO getDetailById(Long id) {
        FinanceReconciliation reconciliation = getById(id);
        if (reconciliation == null) {
            throw new BusinessException("对账单不存在");
        }
        FinanceReconciliationVO vo = convertToVO(reconciliation);

        // 查询明细
        LambdaQueryWrapper<FinanceReconciliationDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(FinanceReconciliationDetail::getReconciliationId, id);
        detailWrapper.eq(FinanceReconciliationDetail::getDeleted, 0);
        List<FinanceReconciliationDetail> details = detailMapper.selectList(detailWrapper);

        List<FinanceReconciliationVO.ReconciliationDetailVO> detailVOs = details.stream()
                .map(this::convertDetailToVO)
                .collect(Collectors.toList());
        vo.setDetails(detailVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateReconciliation(FinanceReconciliationGenerateDTO dto) {
        // 创建对账单
        FinanceReconciliation reconciliation = new FinanceReconciliation();
        reconciliation.setReconciliationCode(generateReconciliationCode());
        reconciliation.setSupplierId(dto.getSupplierId());
        reconciliation.setPeriodStart(dto.getPeriodStart());
        reconciliation.setPeriodEnd(dto.getPeriodEnd());
        reconciliation.setTotalAmount(dto.getTotalAmount());
        reconciliation.setReconciliationStatus(1); // 待确认
        reconciliation.setRemark(dto.getRemark());
        save(reconciliation);

        // 保存明细
        if (dto.getDetails() != null && !dto.getDetails().isEmpty()) {
            for (FinanceReconciliationGenerateDTO.ReconciliationDetailDTO detailDTO : dto.getDetails()) {
                FinanceReconciliationDetail detail = new FinanceReconciliationDetail();
                detail.setReconciliationId(reconciliation.getId());
                detail.setOrderId(detailDTO.getOrderId());
                detail.setOrderCode(detailDTO.getOrderCode());
                detail.setOrderAmount(detailDTO.getOrderAmount());
                detail.setPaidAmount(detailDTO.getPaidAmount());
                detail.setReconcileAmount(detailDTO.getReconcileAmount());
                detail.setDiffAmount(BigDecimal.ZERO);
                detail.setDiffType(0);
                detail.setHandleStatus(0);
                detailMapper.insert(detail);
            }
        }

        return reconciliation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReconciliation(FinanceReconciliationConfirmDTO dto) {
        FinanceReconciliation reconciliation = getById(dto.getReconciliationId());
        if (reconciliation == null) {
            throw new BusinessException("对账单不存在");
        }

        reconciliation.setConfirmedAmount(dto.getConfirmedAmount());
        reconciliation.setReconciliationStatus(2); // 已确认
        reconciliation.setConfirmTime(LocalDateTime.now());
        reconciliation.setConfirmBy(dto.getConfirmBy());
        if (StringUtils.isNotBlank(dto.getSealFile())) {
            reconciliation.setSealFile(dto.getSealFile());
        }
        if (StringUtils.isNotBlank(dto.getRemark())) {
            reconciliation.setRemark(dto.getRemark());
        }
        updateById(reconciliation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void objectReconciliation(Long id, String reason) {
        FinanceReconciliation reconciliation = getById(id);
        if (reconciliation == null) {
            throw new BusinessException("对账单不存在");
        }

        reconciliation.setReconciliationStatus(3); // 有异议
        reconciliation.setRemark(reason);
        updateById(reconciliation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleDiff(FinanceDiffHandleDTO dto) {
        FinanceReconciliation reconciliation = getById(dto.getReconciliationId());
        if (reconciliation == null) {
            throw new BusinessException("对账单不存在");
        }

        // 创建差异处理记录
        FinanceDiffHandle diffHandle = new FinanceDiffHandle();
        diffHandle.setReconciliationId(dto.getReconciliationId());
        diffHandle.setDetailId(dto.getDetailId());
        diffHandle.setDiffType(dto.getDiffType());
        diffHandle.setDiffAmount(dto.getDiffAmount());
        diffHandle.setHandleType(dto.getHandleType());
        diffHandle.setHandleRemark(dto.getHandleRemark());
        diffHandle.setHandleStatus(1); // 处理中
        diffHandle.setHandleBy(dto.getHandleBy());
        diffHandle.setHandleTime(LocalDateTime.now());
        diffHandleMapper.insert(diffHandle);

        // 更新明细处理状态
        if (dto.getDetailId() != null) {
            FinanceReconciliationDetail detail = detailMapper.selectById(dto.getDetailId());
            if (detail != null) {
                detail.setHandleStatus(1);
                detail.setDiffType(dto.getDiffType());
                detail.setDiffAmount(dto.getDiffAmount());
                detail.setDiffRemark(dto.getHandleRemark());
                detailMapper.updateById(detail);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditDiffHandle(Long handleId, Boolean approved, String opinion) {
        FinanceDiffHandle diffHandle = diffHandleMapper.selectById(handleId);
        if (diffHandle == null) {
            throw new BusinessException("差异处理记录不存在");
        }

        diffHandle.setHandleStatus(approved ? 2 : 0); // 已完成或待处理
        diffHandle.setAuditBy(opinion);
        diffHandle.setAuditTime(LocalDateTime.now());
        diffHandleMapper.updateById(diffHandle);

        // 如果审核通过，更新明细处理结果
        if (approved && diffHandle.getDetailId() != null) {
            FinanceReconciliationDetail detail = detailMapper.selectById(diffHandle.getDetailId());
            if (detail != null) {
                detail.setHandleResult(opinion);
                detailMapper.updateById(detail);
            }
        }
    }

    @Override
    public List<FinanceDiffHandleVO> getDiffHandleList(Long reconciliationId) {
        LambdaQueryWrapper<FinanceDiffHandle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinanceDiffHandle::getReconciliationId, reconciliationId);
        wrapper.eq(FinanceDiffHandle::getDeleted, 0);
        wrapper.orderByDesc(FinanceDiffHandle::getCreateTime);

        List<FinanceDiffHandle> list = diffHandleMapper.selectList(wrapper);
        return list.stream().map(this::convertDiffHandleToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReconciliations(List<Long> ids) {
        for (Long id : ids) {
            FinanceReconciliation reconciliation = new FinanceReconciliation();
            reconciliation.setId(id);
            reconciliation.setDeleted(1);
            updateById(reconciliation);
        }
    }

    /**
     * 生成对账单编号
     */
    private String generateReconciliationCode() {
        return "REC" + System.currentTimeMillis();
    }

    /**
     * 转换为VO
     */
    private FinanceReconciliationVO convertToVO(FinanceReconciliation reconciliation) {
        FinanceReconciliationVO vo = new FinanceReconciliationVO();
        BeanUtils.copyProperties(reconciliation, vo);

        // 查询供应商名称
        if (reconciliation.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(reconciliation.getSupplierId());
            if (supplier != null) {
                vo.setSupplierName(supplier.getSupplierName());
            }
        }

        // 计算差异金额
        if (reconciliation.getConfirmedAmount() != null && reconciliation.getTotalAmount() != null) {
            vo.setDiffAmount(reconciliation.getTotalAmount().subtract(reconciliation.getConfirmedAmount()));
        }

        // 设置状态名称
        vo.setReconciliationStatusName(getStatusName(reconciliation.getReconciliationStatus()));

        return vo;
    }

    /**
     * 转换明细为VO
     */
    private FinanceReconciliationVO.ReconciliationDetailVO convertDetailToVO(FinanceReconciliationDetail detail) {
        FinanceReconciliationVO.ReconciliationDetailVO vo = new FinanceReconciliationVO.ReconciliationDetailVO();
        BeanUtils.copyProperties(detail, vo);
        vo.setDiffTypeName(getDiffTypeName(detail.getDiffType()));
        return vo;
    }

    /**
     * 转换差异处理为VO
     */
    private FinanceDiffHandleVO convertDiffHandleToVO(FinanceDiffHandle diffHandle) {
        FinanceDiffHandleVO vo = new FinanceDiffHandleVO();
        BeanUtils.copyProperties(diffHandle, vo);

        // 查询对账单编号
        FinanceReconciliation reconciliation = getById(diffHandle.getReconciliationId());
        if (reconciliation != null) {
            vo.setReconciliationCode(reconciliation.getReconciliationCode());
        }

        // 查询订单编号
        if (diffHandle.getDetailId() != null) {
            FinanceReconciliationDetail detail = detailMapper.selectById(diffHandle.getDetailId());
            if (detail != null) {
                vo.setOrderCode(detail.getOrderCode());
            }
        }

        vo.setDiffTypeName(getDiffTypeName(diffHandle.getDiffType()));
        vo.setHandleTypeName(getHandleTypeName(diffHandle.getHandleType()));
        vo.setHandleStatusName(getHandleStatusName(diffHandle.getHandleStatus()));

        return vo;
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "待确认";
            case 2: return "已确认";
            case 3: return "有异议";
            default: return "";
        }
    }

    /**
     * 获取差异类型名称
     */
    private String getDiffTypeName(Integer diffType) {
        if (diffType == null) return "";
        switch (diffType) {
            case 0: return "无差异";
            case 1: return "金额差异";
            case 2: return "数量差异";
            case 3: return "其他";
            default: return "";
        }
    }

    /**
     * 获取处理方式名称
     */
    private String getHandleTypeName(Integer handleType) {
        if (handleType == null) return "";
        switch (handleType) {
            case 1: return "调整对账金额";
            case 2: return "退货处理";
            case 3: return "补开票";
            case 4: return "其他";
            default: return "";
        }
    }

    /**
     * 获取处理状态名称
     */
    private String getHandleStatusName(Integer handleStatus) {
        if (handleStatus == null) return "";
        switch (handleStatus) {
            case 0: return "待处理";
            case 1: return "处理中";
            case 2: return "已完成";
            default: return "";
        }
    }
}