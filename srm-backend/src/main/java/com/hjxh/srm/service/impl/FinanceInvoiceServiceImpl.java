package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.FinanceInvoiceService;
import com.hjxh.srm.vo.finance.FinanceInvoiceVO;
import com.hjxh.srm.vo.finance.FinanceInvoiceVerifyResultVO;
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
 * 发票服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class FinanceInvoiceServiceImpl extends ServiceImpl<FinanceInvoiceMapper, FinanceInvoice>
        implements FinanceInvoiceService {

    @Autowired
    private FinanceInvoiceRelationMapper relationMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private FinanceReconciliationMapper reconciliationMapper;

    @Override
    public PageResult<FinanceInvoiceVO> queryPage(FinanceInvoiceQueryDTO query) {
        Page<FinanceInvoice> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<FinanceInvoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getInvoiceCode()), FinanceInvoice::getInvoiceCode, query.getInvoiceCode());
        wrapper.like(StringUtils.isNotBlank(query.getInvoiceNumber()), FinanceInvoice::getInvoiceNumber, query.getInvoiceNumber());
        wrapper.eq(query.getSupplierId() != null, FinanceInvoice::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getInvoiceType() != null, FinanceInvoice::getInvoiceType, query.getInvoiceType());
        wrapper.eq(query.getVerifyStatus() != null, FinanceInvoice::getVerifyStatus, query.getVerifyStatus());
        wrapper.eq(query.getAuditStatus() != null, FinanceInvoice::getAuditStatus, query.getAuditStatus());
        wrapper.ge(query.getInvoiceDateStart() != null, FinanceInvoice::getInvoiceDate, query.getInvoiceDateStart());
        wrapper.le(query.getInvoiceDateEnd() != null, FinanceInvoice::getInvoiceDate, query.getInvoiceDateEnd());
        wrapper.eq(FinanceInvoice::getDeleted, 0);
        wrapper.orderByDesc(FinanceInvoice::getCreateTime);

        Page<FinanceInvoice> result = page(page, wrapper);

        List<FinanceInvoiceVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public FinanceInvoiceVO getDetailById(Long id) {
        FinanceInvoice invoice = getById(id);
        if (invoice == null) {
            throw new BusinessException("发票不存在");
        }
        FinanceInvoiceVO vo = convertToVO(invoice);

        // 查询关联明细
        LambdaQueryWrapper<FinanceInvoiceRelation> relationWrapper = new LambdaQueryWrapper<>();
        relationWrapper.eq(FinanceInvoiceRelation::getInvoiceId, id);
        relationWrapper.eq(FinanceInvoiceRelation::getDeleted, 0);
        List<FinanceInvoiceRelation> relations = relationMapper.selectList(relationWrapper);

        List<FinanceInvoiceVO.InvoiceRelationVO> relationVOs = relations.stream()
                .map(this::convertRelationToVO)
                .collect(Collectors.toList());
        vo.setRelations(relationVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long registerInvoice(FinanceInvoiceRegisterDTO dto) {
        FinanceInvoice invoice = new FinanceInvoice();
        BeanUtils.copyProperties(dto, invoice);
        invoice.setInvoiceCode(generateInvoiceCode());
        invoice.setVerifyStatus(0); // 待校验
        invoice.setAuditStatus(0);  // 待审核

        // 计算价税合计
        if (invoice.getInvoiceAmount() != null) {
            BigDecimal taxAmount = invoice.getTaxAmount() != null ? invoice.getTaxAmount() : BigDecimal.ZERO;
            invoice.setTaxAmount(taxAmount);
        }

        save(invoice);
        return invoice.getId();
    }

    @Override
    public FinanceInvoiceVerifyResultVO verifyInvoice(FinanceInvoiceVerifyDTO dto) {
        FinanceInvoice invoice = getById(dto.getInvoiceId());
        if (invoice == null) {
            throw new BusinessException("发票不存在");
        }

        // 模拟发票验真（实际应调用税务接口）
        FinanceInvoiceVerifyResultVO result = mockVerifyInvoice(dto);

        // 更新发票验证状态
        invoice.setVerifyStatus(result.getVerified() ? 1 : 2);
        invoice.setVerifyResult(result.getVerifyMessage());
        invoice.setVerifyTime(LocalDateTime.now());
        updateById(invoice);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void relateInvoice(FinanceInvoiceRelationDTO dto) {
        FinanceInvoice invoice = getById(dto.getInvoiceId());
        if (invoice == null) {
            throw new BusinessException("发票不存在");
        }

        // 删除原有关联
        LambdaQueryWrapper<FinanceInvoiceRelation> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(FinanceInvoiceRelation::getInvoiceId, dto.getInvoiceId());
        relationMapper.delete(deleteWrapper);

        // 创建新关联
        BigDecimal totalRelatedAmount = BigDecimal.ZERO;
        if (dto.getRelations() != null) {
            for (FinanceInvoiceRelationDTO.RelationDetailDTO relationDTO : dto.getRelations()) {
                FinanceInvoiceRelation relation = new FinanceInvoiceRelation();
                relation.setInvoiceId(dto.getInvoiceId());
                relation.setRelationType(relationDTO.getRelationType());
                relation.setRelationId(relationDTO.getRelationId());
                relation.setRelationCode(relationDTO.getRelationCode());
                relation.setRelationAmount(relationDTO.getRelationAmount());
                relation.setRelationStatus(1); // 已确认
                relation.setConfirmTime(LocalDateTime.now());
                relationMapper.insert(relation);

                totalRelatedAmount = totalRelatedAmount.add(relationDTO.getRelationAmount());
            }
        }

        // 更新发票勾稽状态
        invoice.setRelationStatus(calculateRelationStatus(invoice.getInvoiceAmount(), totalRelatedAmount));
        updateById(invoice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unrelateInvoice(Long relationId) {
        FinanceInvoiceRelation relation = relationMapper.selectById(relationId);
        if (relation == null) {
            throw new BusinessException("关联记录不存在");
        }

        relationMapper.deleteById(relationId);

        // 更新发票勾稽状态
        FinanceInvoice invoice = getById(relation.getInvoiceId());
        if (invoice != null) {
            // 重新计算已勾稽金额
            LambdaQueryWrapper<FinanceInvoiceRelation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FinanceInvoiceRelation::getInvoiceId, invoice.getId());
            wrapper.eq(FinanceInvoiceRelation::getDeleted, 0);
            List<FinanceInvoiceRelation> relations = relationMapper.selectList(wrapper);

            BigDecimal totalRelatedAmount = relations.stream()
                    .map(FinanceInvoiceRelation::getRelationAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            invoice.setRelationStatus(calculateRelationStatus(invoice.getInvoiceAmount(), totalRelatedAmount));
            updateById(invoice);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditInvoice(Long id, Integer auditStatus, String auditBy, String opinion) {
        FinanceInvoice invoice = getById(id);
        if (invoice == null) {
            throw new BusinessException("发票不存在");
        }

        invoice.setAuditStatus(auditStatus);
        invoice.setAuditBy(auditBy);
        invoice.setAuditTime(LocalDateTime.now());
        updateById(invoice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInvoices(List<Long> ids) {
        for (Long id : ids) {
            FinanceInvoice invoice = new FinanceInvoice();
            invoice.setId(id);
            invoice.setDeleted(1);
            updateById(invoice);
        }
    }

    @Override
    public List<FinanceInvoiceVO> getByReconciliationId(Long reconciliationId) {
        LambdaQueryWrapper<FinanceInvoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinanceInvoice::getReconciliationId, reconciliationId);
        wrapper.eq(FinanceInvoice::getDeleted, 0);
        wrapper.orderByDesc(FinanceInvoice::getCreateTime);

        List<FinanceInvoice> list = list(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<FinanceInvoiceVO> getBySupplierId(Long supplierId) {
        LambdaQueryWrapper<FinanceInvoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinanceInvoice::getSupplierId, supplierId);
        wrapper.eq(FinanceInvoice::getDeleted, 0);
        wrapper.orderByDesc(FinanceInvoice::getCreateTime);

        List<FinanceInvoice> list = list(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 生成发票编号
     */
    private String generateInvoiceCode() {
        return "INV" + System.currentTimeMillis();
    }

    /**
     * 计算勾稽状态
     */
    private Integer calculateRelationStatus(BigDecimal invoiceAmount, BigDecimal relatedAmount) {
        if (relatedAmount.compareTo(BigDecimal.ZERO) == 0) {
            return 0; // 未勾稽
        } else if (relatedAmount.compareTo(invoiceAmount) >= 0) {
            return 2; // 全部勾稽
        } else {
            return 1; // 部分勾稽
        }
    }

    /**
     * 模拟发票验真（实际应调用税务接口）
     */
    private FinanceInvoiceVerifyResultVO mockVerifyInvoice(FinanceInvoiceVerifyDTO dto) {
        FinanceInvoiceVerifyResultVO result = new FinanceInvoiceVerifyResultVO();
        result.setInvoiceNumber(dto.getInvoiceNumber());
        result.setInvoiceCodeNum(dto.getInvoiceCodeNum());
        result.setCheckCode(dto.getCheckCode());

        // 模拟验证结果
        if (StringUtils.isNotBlank(dto.getInvoiceNumber()) && StringUtils.isNotBlank(dto.getInvoiceCodeNum())) {
            result.setVerified(true);
            result.setVerifyStatus(1);
            result.setVerifyMessage("发票信息验证通过");
            result.setInvoiceType("增值税专用发票");
            result.setBuyerName("采购方公司");
            result.setBuyerTaxNumber("91110000XXXXXXXXXX");
            result.setSellerName("供应商公司");
            result.setSellerTaxNumber("91110000XXXXXXXXXX");
            result.setAmount(dto.getAmount() != null ? dto.getAmount() : BigDecimal.ZERO);
            result.setTaxAmount(BigDecimal.ZERO);
            result.setTotalAmount(result.getAmount().add(result.getTaxAmount()));
        } else {
            result.setVerified(false);
            result.setVerifyStatus(2);
            result.setVerifyMessage("发票信息不完整，无法验证");
        }

        return result;
    }

    /**
     * 转换为VO
     */
    private FinanceInvoiceVO convertToVO(FinanceInvoice invoice) {
        FinanceInvoiceVO vo = new FinanceInvoiceVO();
        BeanUtils.copyProperties(invoice, vo);

        // 查询供应商名称
        if (invoice.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(invoice.getSupplierId());
            if (supplier != null) {
                vo.setSupplierName(supplier.getSupplierName());
            }
        }

        // 查询对账单编号
        if (invoice.getReconciliationId() != null) {
            FinanceReconciliation reconciliation = reconciliationMapper.selectById(invoice.getReconciliationId());
            if (reconciliation != null) {
                vo.setReconciliationCode(reconciliation.getReconciliationCode());
            }
        }

        // 计算价税合计
        if (invoice.getInvoiceAmount() != null) {
            BigDecimal taxAmount = invoice.getTaxAmount() != null ? invoice.getTaxAmount() : BigDecimal.ZERO;
            vo.setTotalAmount(invoice.getInvoiceAmount().add(taxAmount));
        }

        // 计算已勾稽金额
        LambdaQueryWrapper<FinanceInvoiceRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinanceInvoiceRelation::getInvoiceId, invoice.getId());
        wrapper.eq(FinanceInvoiceRelation::getDeleted, 0);
        List<FinanceInvoiceRelation> relations = relationMapper.selectList(wrapper);
        BigDecimal relatedAmount = relations.stream()
                .map(FinanceInvoiceRelation::getRelationAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setRelatedAmount(relatedAmount);

        // 计算未勾稽金额
        if (vo.getTotalAmount() != null) {
            vo.setUnrelateAmount(vo.getTotalAmount().subtract(relatedAmount));
        }

        // 设置状态名称
        vo.setInvoiceTypeName(getInvoiceTypeName(invoice.getInvoiceType()));
        vo.setVerifyStatusName(getVerifyStatusName(invoice.getVerifyStatus()));
        vo.setAuditStatusName(getAuditStatusName(invoice.getAuditStatus()));
        vo.setRelationStatusName(getRelationStatusName(invoice.getRelationStatus()));

        return vo;
    }

    /**
     * 转换关联为VO
     */
    private FinanceInvoiceVO.InvoiceRelationVO convertRelationToVO(FinanceInvoiceRelation relation) {
        FinanceInvoiceVO.InvoiceRelationVO vo = new FinanceInvoiceVO.InvoiceRelationVO();
        BeanUtils.copyProperties(relation, vo);
        vo.setRelationTypeName(getRelationTypeName(relation.getRelationType()));
        return vo;
    }

    /**
     * 获取发票类型名称
     */
    private String getInvoiceTypeName(Integer invoiceType) {
        if (invoiceType == null) return "";
        switch (invoiceType) {
            case 1: return "增值税专用发票";
            case 2: return "增值税普通发票";
            default: return "";
        }
    }

    /**
     * 获取校验状态名称
     */
    private String getVerifyStatusName(Integer verifyStatus) {
        if (verifyStatus == null) return "";
        switch (verifyStatus) {
            case 0: return "待校验";
            case 1: return "校验通过";
            case 2: return "校验失败";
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
     * 获取勾稽状态名称
     */
    private String getRelationStatusName(Integer relationStatus) {
        if (relationStatus == null) return "未勾稽";
        switch (relationStatus) {
            case 0: return "未勾稽";
            case 1: return "部分勾稽";
            case 2: return "全部勾稽";
            default: return "";
        }
    }

    /**
     * 获取关联类型名称
     */
    private String getRelationTypeName(Integer relationType) {
        if (relationType == null) return "";
        switch (relationType) {
            case 1: return "对账单";
            case 2: return "付款单";
            case 3: return "采购订单";
            default: return "";
        }
    }
}