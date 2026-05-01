package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.dto.quality.QualityStatisticsQueryDTO;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.QualityStatisticsService;
import com.hjxh.srm.vo.quality.QualityStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 质量统计分析服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class QualityStatisticsServiceImpl implements QualityStatisticsService {

    @Autowired
    private IncomingInspectionMapper incomingInspectionMapper;

    @Autowired
    private IncomingInspectionItemMapper incomingInspectionItemMapper;

    @Autowired
    private NonConformanceReportMapper nonConformanceReportMapper;

    @Autowired
    private QualityComplaintMapper qualityComplaintMapper;

    @Override
    public QualityStatisticsVO getOverallStatistics(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = new QualityStatisticsVO();
        vo.setPeriod("综合统计");

        // 统计来料检验数据
        LambdaQueryWrapper<IncomingInspection> wrapper = buildInspectionWrapper(queryDTO);
        List<IncomingInspection> inspections = incomingInspectionMapper.selectList(wrapper);

        vo.setTotalBatchCount(inspections.size());
        vo.setInspectedBatchCount((int) inspections.stream().filter(i -> i.getStatus() >= 2).count());
        vo.setQualifiedBatchCount((int) inspections.stream().filter(i -> i.getInspectionResult() == 1).count());
        vo.setUnqualifiedBatchCount((int) inspections.stream().filter(i -> i.getInspectionResult() == 2).count());
        vo.setAcceptedBatchCount((int) inspections.stream().filter(i -> i.getInspectionResult() == 3).count());

        // 计算批次合格率
        if (vo.getInspectedBatchCount() > 0) {
            BigDecimal rate = BigDecimal.valueOf(vo.getQualifiedBatchCount())
                    .divide(BigDecimal.valueOf(vo.getInspectedBatchCount()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            vo.setBatchQualifiedRate(rate);
        }

        // 统计数量
        BigDecimal totalQuantity = inspections.stream()
                .filter(i -> i.getQuantity() != null)
                .map(IncomingInspection::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalQuantity(totalQuantity);

        BigDecimal qualifiedQuantity = inspections.stream()
                .filter(i -> i.getInspectionResult() == 1 && i.getQuantity() != null)
                .map(IncomingInspection::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setQualifiedQuantity(qualifiedQuantity);

        BigDecimal unqualifiedQuantity = inspections.stream()
                .filter(i -> i.getInspectionResult() == 2 && i.getQuantity() != null)
                .map(IncomingInspection::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setUnqualifiedQuantity(unqualifiedQuantity);

        if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal quantityRate = qualifiedQuantity.divide(totalQuantity, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            vo.setQuantityQualifiedRate(quantityRate);
        }

        // 统计不良数据
        LambdaQueryWrapper<IncomingInspectionItem> itemWrapper = buildInspectionItemWrapper(queryDTO);
        List<IncomingInspectionItem> items = incomingInspectionItemMapper.selectList(itemWrapper);

        int totalDefectCount = items.stream()
                .filter(i -> i.getDefectCount() != null)
                .mapToInt(IncomingInspectionItem::getDefectCount)
                .sum();
        vo.setTotalDefectCount(totalDefectCount);

        vo.setMinorDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 1).count());
        vo.setGeneralDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 2).count());
        vo.setMajorDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 3).count());
        vo.setCriticalDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 4).count());

        // 统计8D报告
        LambdaQueryWrapper<NonConformanceReport> reportWrapper = buildReportWrapper(queryDTO);
        List<NonConformanceReport> reports = nonConformanceReportMapper.selectList(reportWrapper);
        vo.setReportCount(reports.size());
        vo.setCompletedReportCount((int) reports.stream().filter(r -> r.getStatus() == 5 || r.getStatus() == 6).count());

        // 统计客诉
        LambdaQueryWrapper<QualityComplaint> complaintWrapper = buildComplaintWrapper(queryDTO);
        List<QualityComplaint> complaints = qualityComplaintMapper.selectList(complaintWrapper);
        vo.setTotalComplaintCount(complaints.size());
        vo.setPendingComplaintCount((int) complaints.stream().filter(c -> c.getComplaintStatus() <= 2).count());

        return vo;
    }

    @Override
    public List<QualityStatisticsVO> getStatisticsBySupplier(QualityStatisticsQueryDTO queryDTO) {
        // 按供应商分组统计
        LambdaQueryWrapper<IncomingInspection> wrapper = buildInspectionWrapper(queryDTO);
        List<IncomingInspection> inspections = incomingInspectionMapper.selectList(wrapper);

        List<QualityStatisticsVO> voList = new ArrayList<>();
        // 按供应商ID分组统计
        inspections.stream()
                .collect(java.util.stream.Collectors.groupingBy(IncomingInspection::getSupplierId))
                .forEach((supplierId, list) -> {
                    QualityStatisticsVO vo = new QualityStatisticsVO();
                    vo.setSupplierId(supplierId);
                    vo.setPeriod("供应商统计");

                    vo.setTotalBatchCount(list.size());
                    vo.setQualifiedBatchCount((int) list.stream().filter(i -> i.getInspectionResult() == 1).count());
                    vo.setUnqualifiedBatchCount((int) list.stream().filter(i -> i.getInspectionResult() == 2).count());

                    if (vo.getTotalBatchCount() > 0) {
                        BigDecimal rate = BigDecimal.valueOf(vo.getQualifiedBatchCount())
                                .divide(BigDecimal.valueOf(vo.getTotalBatchCount()), 4, RoundingMode.HALF_UP)
                                .multiply(BigDecimal.valueOf(100));
                        vo.setBatchQualifiedRate(rate);
                    }

                    voList.add(vo);
                });

        return voList;
    }

    @Override
    public List<QualityStatisticsVO> getStatisticsByCategory(QualityStatisticsQueryDTO queryDTO) {
        // 按品类统计（需要关联物料信息）
        QualityStatisticsVO vo = new QualityStatisticsVO();
        vo.setPeriod("品类统计");
        List<QualityStatisticsVO> voList = new ArrayList<>();
        voList.add(vo);
        return voList;
    }

    @Override
    public List<QualityStatisticsVO> getStatisticsByMaterial(QualityStatisticsQueryDTO queryDTO) {
        // 按物料统计
        LambdaQueryWrapper<IncomingInspection> wrapper = buildInspectionWrapper(queryDTO);
        List<IncomingInspection> inspections = incomingInspectionMapper.selectList(wrapper);

        List<QualityStatisticsVO> voList = new ArrayList<>();
        inspections.stream()
                .collect(java.util.stream.Collectors.groupingBy(IncomingInspection::getMaterialId))
                .forEach((materialId, list) -> {
                    QualityStatisticsVO vo = new QualityStatisticsVO();
                    vo.setPeriod("物料统计");

                    vo.setTotalBatchCount(list.size());
                    vo.setQualifiedBatchCount((int) list.stream().filter(i -> i.getInspectionResult() == 1).count());
                    vo.setUnqualifiedBatchCount((int) list.stream().filter(i -> i.getInspectionResult() == 2).count());

                    if (vo.getTotalBatchCount() > 0) {
                        BigDecimal rate = BigDecimal.valueOf(vo.getQualifiedBatchCount())
                                .divide(BigDecimal.valueOf(vo.getTotalBatchCount()), 4, RoundingMode.HALF_UP)
                                .multiply(BigDecimal.valueOf(100));
                        vo.setBatchQualifiedRate(rate);
                    }

                    voList.add(vo);
                });

        return voList;
    }

    @Override
    public List<QualityStatisticsVO> getStatisticsByPeriod(QualityStatisticsQueryDTO queryDTO) {
        List<QualityStatisticsVO> voList = new ArrayList<>();

        LocalDate startDate = queryDTO.getStartDate() != null ? queryDTO.getStartDate() : LocalDate.now().minusMonths(12);
        LocalDate endDate = queryDTO.getEndDate() != null ? queryDTO.getEndDate() : LocalDate.now();

        Integer statisticsType = queryDTO.getStatisticsType() != null ? queryDTO.getStatisticsType() : 3;

        // 按时间周期生成统计
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        List<LocalDate> periods = generatePeriods(startDate, endDate, statisticsType);

        for (LocalDate period : periods) {
            QualityStatisticsVO vo = new QualityStatisticsVO();
            vo.setPeriod(period.format(formatter));

            LambdaQueryWrapper<IncomingInspection> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(IncomingInspection::getCreateTime, period.atStartOfDay());
            wrapper.lt(IncomingInspection::getCreateTime, period.plusMonths(1).atStartOfDay());
            wrapper.eq(IncomingInspection::getDeleted, 0);
            if (queryDTO.getSupplierId() != null) {
                wrapper.eq(IncomingInspection::getSupplierId, queryDTO.getSupplierId());
            }

            List<IncomingInspection> inspections = incomingInspectionMapper.selectList(wrapper);
            vo.setTotalBatchCount(inspections.size());
            vo.setQualifiedBatchCount((int) inspections.stream().filter(i -> i.getInspectionResult() == 1).count());

            if (vo.getTotalBatchCount() > 0) {
                BigDecimal rate = BigDecimal.valueOf(vo.getQualifiedBatchCount())
                        .divide(BigDecimal.valueOf(vo.getTotalBatchCount()), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                vo.setBatchQualifiedRate(rate);
            }

            voList.add(vo);
        }

        return voList;
    }

    @Override
    public QualityStatisticsVO getDefectAnalysis(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = new QualityStatisticsVO();
        vo.setPeriod("不良分析");

        LambdaQueryWrapper<IncomingInspectionItem> wrapper = buildInspectionItemWrapper(queryDTO);
        List<IncomingInspectionItem> items = incomingInspectionItemMapper.selectList(wrapper);

        vo.setTotalDefectCount((int) items.stream().filter(i -> i.getResult() == 2).count());
        vo.setMinorDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 1).count());
        vo.setGeneralDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 2).count());
        vo.setMajorDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 3).count());
        vo.setCriticalDefectCount((int) items.stream().filter(i -> i.getDefectLevel() == 4).count());

        return vo;
    }

    @Override
    public QualityStatisticsVO get8DReportStatistics(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = new QualityStatisticsVO();
        vo.setPeriod("8D报告统计");

        LambdaQueryWrapper<NonConformanceReport> wrapper = buildReportWrapper(queryDTO);
        List<NonConformanceReport> reports = nonConformanceReportMapper.selectList(wrapper);

        vo.setReportCount(reports.size());
        vo.setCompletedReportCount((int) reports.stream().filter(r -> r.getStatus() == 5 || r.getStatus() == 6).count());

        return vo;
    }

    @Override
    public QualityStatisticsVO getComplaintStatistics(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = new QualityStatisticsVO();
        vo.setPeriod("客诉统计");

        LambdaQueryWrapper<QualityComplaint> wrapper = buildComplaintWrapper(queryDTO);
        List<QualityComplaint> complaints = qualityComplaintMapper.selectList(wrapper);

        vo.setTotalComplaintCount(complaints.size());
        vo.setPendingComplaintCount((int) complaints.stream().filter(c -> c.getComplaintStatus() <= 2).count());

        return vo;
    }

    private LambdaQueryWrapper<IncomingInspection> buildInspectionWrapper(QualityStatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<IncomingInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IncomingInspection::getDeleted, 0);

        if (queryDTO.getStartDate() != null) {
            wrapper.ge(IncomingInspection::getCreateTime, queryDTO.getStartDate().atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.lt(IncomingInspection::getCreateTime, queryDTO.getEndDate().plusDays(1).atStartOfDay());
        }
        if (queryDTO.getSupplierId() != null) {
            wrapper.eq(IncomingInspection::getSupplierId, queryDTO.getSupplierId());
        }

        return wrapper;
    }

    private LambdaQueryWrapper<IncomingInspectionItem> buildInspectionItemWrapper(QualityStatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<IncomingInspectionItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IncomingInspectionItem::getDeleted, 0);
        return wrapper;
    }

    private LambdaQueryWrapper<NonConformanceReport> buildReportWrapper(QualityStatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<NonConformanceReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NonConformanceReport::getDeleted, 0);

        if (queryDTO.getStartDate() != null) {
            wrapper.ge(NonConformanceReport::getCreateTime, queryDTO.getStartDate().atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.lt(NonConformanceReport::getCreateTime, queryDTO.getEndDate().plusDays(1).atStartOfDay());
        }
        if (queryDTO.getSupplierId() != null) {
            wrapper.eq(NonConformanceReport::getSupplierId, queryDTO.getSupplierId());
        }

        return wrapper;
    }

    private LambdaQueryWrapper<QualityComplaint> buildComplaintWrapper(QualityStatisticsQueryDTO queryDTO) {
        LambdaQueryWrapper<QualityComplaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityComplaint::getDeleted, 0);

        if (queryDTO.getStartDate() != null) {
            wrapper.ge(QualityComplaint::getCreateTime, queryDTO.getStartDate().atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.lt(QualityComplaint::getCreateTime, queryDTO.getEndDate().plusDays(1).atStartOfDay());
        }
        if (queryDTO.getSupplierId() != null) {
            wrapper.eq(QualityComplaint::getSupplierId, queryDTO.getSupplierId());
        }

        return wrapper;
    }

    private List<LocalDate> generatePeriods(LocalDate startDate, LocalDate endDate, Integer type) {
        List<LocalDate> periods = new ArrayList<>();
        LocalDate current = startDate;

        while (current.isBefore(endDate)) {
            periods.add(current);
            switch (type) {
                case 1: // 日
                    current = current.plusDays(1);
                    break;
                case 2: // 周
                    current = current.plusWeeks(1);
                    break;
                case 3: // 月
                    current = current.plusMonths(1);
                    break;
                case 4: // 年
                    current = current.plusYears(1);
                    break;
                default:
                    current = current.plusMonths(1);
            }
        }

        return periods;
    }
}