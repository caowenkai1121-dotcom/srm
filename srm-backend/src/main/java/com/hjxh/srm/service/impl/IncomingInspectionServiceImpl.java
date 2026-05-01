package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.dto.quality.IncomingInspectionDTO;
import com.hjxh.srm.dto.quality.IncomingInspectionItemDTO;
import com.hjxh.srm.entity.IncomingInspection;
import com.hjxh.srm.entity.IncomingInspectionItem;
import com.hjxh.srm.mapper.IncomingInspectionMapper;
import com.hjxh.srm.mapper.IncomingInspectionItemMapper;
import com.hjxh.srm.service.IncomingInspectionService;
import com.hjxh.srm.vo.quality.IncomingInspectionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 来料检验服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class IncomingInspectionServiceImpl extends ServiceImpl<IncomingInspectionMapper, IncomingInspection> implements IncomingInspectionService {

    @Autowired
    private IncomingInspectionItemMapper inspectionItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInspection(IncomingInspectionDTO dto) {
        IncomingInspection inspection = new IncomingInspection();
        BeanUtils.copyProperties(dto, inspection);
        inspection.setInspectionCode("II" + System.currentTimeMillis());
        inspection.setStatus(0); // 待检
        inspection.setInspectionResult(4); // 待检
        save(inspection);

        // 保存检验明细
        if (dto.getItemList() != null && !dto.getItemList().isEmpty()) {
            for (IncomingInspectionItemDTO itemDTO : dto.getItemList()) {
                IncomingInspectionItem item = new IncomingInspectionItem();
                BeanUtils.copyProperties(itemDTO, item);
                item.setInspectionId(inspection.getId());
                inspectionItemMapper.insert(item);
            }
        }

        return inspection.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitInspection(IncomingInspectionDTO dto) {
        IncomingInspection inspection = getById(dto.getId());
        if (inspection == null) {
            throw new RuntimeException("检验单不存在");
        }

        // 计算不良数量和不良率
        int totalDefectCount = 0;
        int unqualifiedItemCount = 0;
        if (dto.getItemList() != null && !dto.getItemList().isEmpty()) {
            for (IncomingInspectionItemDTO itemDTO : dto.getItemList()) {
                if (itemDTO.getResult() != null && itemDTO.getResult() == 2) {
                    unqualifiedItemCount++;
                    if (itemDTO.getDefectCount() != null) {
                        totalDefectCount += itemDTO.getDefectCount();
                    }
                }
                // 更新检验明细
                IncomingInspectionItem item = new IncomingInspectionItem();
                BeanUtils.copyProperties(itemDTO, item);
                item.setInspectionId(dto.getId());
                if (item.getId() != null) {
                    inspectionItemMapper.updateById(item);
                } else {
                    inspectionItemMapper.insert(item);
                }
            }
        }

        // 更新检验单
        inspection.setInspector(dto.getInspector());
        inspection.setInspectionTime(LocalDateTime.now());
        inspection.setDefectQuantity(BigDecimal.valueOf(totalDefectCount));

        // 计算不良率
        if (inspection.getSampleQuantity() != null && inspection.getSampleQuantity().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal defectRate = BigDecimal.valueOf(totalDefectCount)
                    .divide(inspection.getSampleQuantity(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            inspection.setDefectRate(defectRate);
        }

        // 判定结果
        inspection.setInspectionResult(dto.getInspectionResult());
        inspection.setStatus(2); // 待审核

        updateById(inspection);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewInspection(Long id, Boolean approved, String remark) {
        IncomingInspection inspection = getById(id);
        if (inspection == null) {
            throw new RuntimeException("检验单不存在");
        }

        if (approved) {
            inspection.setStatus(3); // 已完成
        } else {
            inspection.setStatus(1); // 检验中，需要重新检验
        }

        inspection.setRemark(remark);
        inspection.setReviewTime(LocalDateTime.now());
        updateById(inspection);
    }

    @Override
    public IncomingInspectionVO getInspectionDetail(Long id) {
        IncomingInspection inspection = getById(id);
        if (inspection == null) {
            return null;
        }

        IncomingInspectionVO vo = new IncomingInspectionVO();
        BeanUtils.copyProperties(inspection, vo);

        // 设置名称
        vo.setInspectionTypeName(getInspectionTypeName(inspection.getInspectionType()));
        vo.setInspectionResultName(getInspectionResultName(inspection.getInspectionResult()));
        vo.setStatusName(getStatusName(inspection.getStatus()));

        // 查询检验明细
        LambdaQueryWrapper<IncomingInspectionItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IncomingInspectionItem::getInspectionId, id);
        wrapper.eq(IncomingInspectionItem::getDeleted, 0);
        List<IncomingInspectionItem> items = inspectionItemMapper.selectList(wrapper);

        List<IncomingInspectionVO.IncomingInspectionItemVO> itemVOs = new ArrayList<>();
        for (IncomingInspectionItem item : items) {
            IncomingInspectionVO.IncomingInspectionItemVO itemVO = new IncomingInspectionVO.IncomingInspectionItemVO();
            BeanUtils.copyProperties(item, itemVO);
            itemVO.setResultName(item.getResult() == 1 ? "合格" : "不合格");
            itemVO.setDefectLevelName(getDefectLevelName(item.getDefectLevel()));
            itemVOs.add(itemVO);
        }
        vo.setItemList(itemVOs);

        return vo;
    }

    @Override
    public List<IncomingInspectionVO> listBySupplierId(Long supplierId) {
        LambdaQueryWrapper<IncomingInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IncomingInspection::getSupplierId, supplierId);
        wrapper.eq(IncomingInspection::getDeleted, 0);
        wrapper.orderByDesc(IncomingInspection::getCreateTime);
        List<IncomingInspection> list = list(wrapper);

        List<IncomingInspectionVO> voList = new ArrayList<>();
        for (IncomingInspection inspection : list) {
            IncomingInspectionVO vo = new IncomingInspectionVO();
            BeanUtils.copyProperties(inspection, vo);
            vo.setInspectionTypeName(getInspectionTypeName(inspection.getInspectionType()));
            vo.setInspectionResultName(getInspectionResultName(inspection.getInspectionResult()));
            vo.setStatusName(getStatusName(inspection.getStatus()));
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public IncomingInspectionVO getByBatchNo(String batchNo) {
        LambdaQueryWrapper<IncomingInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IncomingInspection::getBatchNo, batchNo);
        wrapper.eq(IncomingInspection::getDeleted, 0);
        IncomingInspection inspection = getOne(wrapper);

        if (inspection == null) {
            return null;
        }
        return getInspectionDetail(inspection.getId());
    }

    private String getInspectionTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "正常检验";
            case 2: return "加严检验";
            case 3: return "放宽检验";
            default: return "";
        }
    }

    private String getInspectionResultName(Integer result) {
        if (result == null) return "";
        switch (result) {
            case 1: return "合格";
            case 2: return "不合格";
            case 3: return "让步接收";
            case 4: return "待检";
            default: return "";
        }
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待检";
            case 1: return "检验中";
            case 2: return "待审核";
            case 3: return "已完成";
            default: return "";
        }
    }

    private String getDefectLevelName(Integer level) {
        if (level == null) return "";
        switch (level) {
            case 1: return "轻微";
            case 2: return "一般";
            case 3: return "严重";
            case 4: return "致命";
            default: return "";
        }
    }
}