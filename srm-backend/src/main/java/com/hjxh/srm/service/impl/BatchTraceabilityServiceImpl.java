package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.BatchTraceability;
import com.hjxh.srm.mapper.BatchTraceabilityMapper;
import com.hjxh.srm.service.BatchTraceabilityService;
import com.hjxh.srm.vo.quality.BatchTraceabilityVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 批次追溯服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class BatchTraceabilityServiceImpl extends ServiceImpl<BatchTraceabilityMapper, BatchTraceability> implements BatchTraceabilityService {

    @Override
    public Long createTraceability(String batchNo, Long supplierId, Long materialId, Long orderId, Long inspectionId) {
        BatchTraceability traceability = new BatchTraceability();
        traceability.setBatchNo(batchNo);
        traceability.setSupplierId(supplierId);
        traceability.setMaterialId(materialId);
        traceability.setOrderId(orderId);
        traceability.setInspectionId(inspectionId);
        traceability.setQualityStatus(1); // 待检
        traceability.setStatus(0); // 在库
        save(traceability);
        return traceability.getId();
    }

    @Override
    public void updateInboundInfo(String batchNo, Long inboundId, BigDecimal quantity) {
        LambdaQueryWrapper<BatchTraceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BatchTraceability::getBatchNo, batchNo);
        wrapper.eq(BatchTraceability::getDeleted, 0);
        BatchTraceability traceability = getOne(wrapper);

        if (traceability != null) {
            traceability.setInboundId(inboundId);
            traceability.setInboundQuantity(quantity);
            traceability.setStockQuantity(quantity);
            traceability.setInboundTime(java.time.LocalDateTime.now());
            updateById(traceability);
        }
    }

    @Override
    public void updateOutboundInfo(String batchNo, BigDecimal quantity) {
        LambdaQueryWrapper<BatchTraceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BatchTraceability::getBatchNo, batchNo);
        wrapper.eq(BatchTraceability::getDeleted, 0);
        BatchTraceability traceability = getOne(wrapper);

        if (traceability != null) {
            BigDecimal outboundQuantity = traceability.getOutboundQuantity() != null
                    ? traceability.getOutboundQuantity().add(quantity)
                    : quantity;
            traceability.setOutboundQuantity(outboundQuantity);

            BigDecimal stockQuantity = traceability.getInboundQuantity().subtract(outboundQuantity);
            traceability.setStockQuantity(stockQuantity);

            if (stockQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                traceability.setStatus(1); // 已出库
                traceability.setStockQuantity(BigDecimal.ZERO);
            }
            updateById(traceability);
        }
    }

    @Override
    public BatchTraceabilityVO getByBatchNo(String batchNo) {
        LambdaQueryWrapper<BatchTraceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BatchTraceability::getBatchNo, batchNo);
        wrapper.eq(BatchTraceability::getDeleted, 0);
        BatchTraceability traceability = getOne(wrapper);

        if (traceability == null) {
            return null;
        }

        BatchTraceabilityVO vo = new BatchTraceabilityVO();
        BeanUtils.copyProperties(traceability, vo);
        vo.setQualityStatusName(getQualityStatusName(traceability.getQualityStatus()));
        vo.setStatusName(getStatusName(traceability.getStatus()));
        return vo;
    }

    @Override
    public List<BatchTraceabilityVO> listBySupplierId(Long supplierId) {
        LambdaQueryWrapper<BatchTraceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BatchTraceability::getSupplierId, supplierId);
        wrapper.eq(BatchTraceability::getDeleted, 0);
        wrapper.orderByDesc(BatchTraceability::getCreateTime);
        List<BatchTraceability> list = list(wrapper);

        List<BatchTraceabilityVO> voList = new ArrayList<>();
        for (BatchTraceability traceability : list) {
            BatchTraceabilityVO vo = new BatchTraceabilityVO();
            BeanUtils.copyProperties(traceability, vo);
            vo.setQualityStatusName(getQualityStatusName(traceability.getQualityStatus()));
            vo.setStatusName(getStatusName(traceability.getStatus()));
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public List<BatchTraceabilityVO> listByMaterialId(Long materialId) {
        LambdaQueryWrapper<BatchTraceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BatchTraceability::getMaterialId, materialId);
        wrapper.eq(BatchTraceability::getDeleted, 0);
        wrapper.orderByDesc(BatchTraceability::getCreateTime);
        List<BatchTraceability> list = list(wrapper);

        List<BatchTraceabilityVO> voList = new ArrayList<>();
        for (BatchTraceability traceability : list) {
            BatchTraceabilityVO vo = new BatchTraceabilityVO();
            BeanUtils.copyProperties(traceability, vo);
            vo.setQualityStatusName(getQualityStatusName(traceability.getQualityStatus()));
            vo.setStatusName(getStatusName(traceability.getStatus()));
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public List<BatchTraceabilityVO> listExpiringBatches(Integer days) {
        LocalDate expiryThreshold = LocalDate.now().plusDays(days);
        LambdaQueryWrapper<BatchTraceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(BatchTraceability::getExpiryDate, expiryThreshold);
        wrapper.ge(BatchTraceability::getExpiryDate, LocalDate.now());
        wrapper.eq(BatchTraceability::getStatus, 0); // 在库
        wrapper.eq(BatchTraceability::getDeleted, 0);
        wrapper.orderByAsc(BatchTraceability::getExpiryDate);
        List<BatchTraceability> list = list(wrapper);

        List<BatchTraceabilityVO> voList = new ArrayList<>();
        for (BatchTraceability traceability : list) {
            BatchTraceabilityVO vo = new BatchTraceabilityVO();
            BeanUtils.copyProperties(traceability, vo);
            vo.setQualityStatusName(getQualityStatusName(traceability.getQualityStatus()));
            vo.setStatusName(getStatusName(traceability.getStatus()));
            voList.add(vo);
        }
        return voList;
    }

    private String getQualityStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "待检";
            case 2: return "合格";
            case 3: return "不合格";
            case 4: return "让步接收";
            default: return "";
        }
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "在库";
            case 1: return "已出库";
            case 2: return "已报废";
            default: return "";
        }
    }
}