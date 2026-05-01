package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.CarbonRecord;
import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.entity.SupplierEsg;
import com.hjxh.srm.mapper.CarbonRecordMapper;
import com.hjxh.srm.mapper.SupplierEsgMapper;
import com.hjxh.srm.mapper.SupplierMapper;
import com.hjxh.srm.service.SupplierEsgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * 供应商ESG评分服务实现
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class SupplierEsgServiceImpl extends ServiceImpl<SupplierEsgMapper, SupplierEsg> implements SupplierEsgService {

    @Autowired
    private SupplierEsgMapper esgMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private CarbonRecordMapper carbonRecordMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> submitScore(SupplierEsg esg) {
        Map<String, Object> result = new HashMap<>();

        // 自动计算ESG总分（E: 40%, S: 30%, G: 30%）
        BigDecimal envScore = esg.getEnvironmentalScore() != null ? esg.getEnvironmentalScore() : BigDecimal.ZERO;
        BigDecimal socialScore = esg.getSocialScore() != null ? esg.getSocialScore() : BigDecimal.ZERO;
        BigDecimal govScore = esg.getGovernanceScore() != null ? esg.getGovernanceScore() : BigDecimal.ZERO;

        BigDecimal totalScore = envScore.multiply(new BigDecimal("0.4"))
                .add(socialScore.multiply(new BigDecimal("0.3")))
                .add(govScore.multiply(new BigDecimal("0.3")))
                .setScale(2, RoundingMode.HALF_UP);
        esg.setTotalScore(totalScore);

        // 自动判定ESG风险等级
        if (totalScore.compareTo(new BigDecimal("80")) >= 0) {
            esg.setRiskLevel(1);
        } else if (totalScore.compareTo(new BigDecimal("60")) >= 0) {
            esg.setRiskLevel(2);
        } else if (totalScore.compareTo(new BigDecimal("40")) >= 0) {
            esg.setRiskLevel(3);
        } else {
            esg.setRiskLevel(4);
        }

        if (esg.getReportYear() == null) {
            esg.setReportYear(LocalDate.now().getYear());
        }

        esgMapper.insert(esg);

        // 更新供应商的综合评分
        Supplier supplier = supplierMapper.selectById(esg.getSupplierId());
        if (supplier != null) {
            supplier.setCompositeScore(totalScore);
            supplierMapper.updateById(supplier);
        }

        result.put("message", "ESG评分提交成功");
        result.put("esg", esg);
        result.put("totalScore", totalScore);
        result.put("riskLevel", esg.getRiskLevel());
        return result;
    }

    @Override
    public Map<String, Object> getEsgList(Long supplierId, Integer year, Integer pageNum, Integer pageSize) {
        Page<SupplierEsg> page = new Page<>(
                pageNum != null ? pageNum : 1,
                pageSize != null ? pageSize : 20
        );

        LambdaQueryWrapper<SupplierEsg> wrapper = new LambdaQueryWrapper<>();
        if (supplierId != null) {
            wrapper.eq(SupplierEsg::getSupplierId, supplierId);
        }
        if (year != null) {
            wrapper.eq(SupplierEsg::getReportYear, year);
        }
        wrapper.orderByDesc(SupplierEsg::getCreateTime);

        Page<SupplierEsg> result = esgMapper.selectPage(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("total", result.getTotal());
        data.put("records", result.getRecords());
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        return data;
    }

    @Override
    public SupplierEsg getLatestEsg(Long supplierId) {
        LambdaQueryWrapper<SupplierEsg> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierEsg::getSupplierId, supplierId)
                .orderByDesc(SupplierEsg::getCreateTime)
                .last("LIMIT 1");
        return esgMapper.selectOne(wrapper);
    }

    @Override
    public Map<String, Object> getSustainabilityReport(Long supplierId) {
        Map<String, Object> report = new HashMap<>();

        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) {
            report.put("error", "供应商不存在");
            return report;
        }

        report.put("supplierId", supplierId);
        report.put("supplierName", supplier.getSupplierName());
        report.put("supplierCode", supplier.getSupplierCode());

        // 最新ESG评分
        SupplierEsg latestEsg = getLatestEsg(supplierId);
        if (latestEsg != null) {
            Map<String, Object> esgData = new HashMap<>();
            esgData.put("environmentalScore", latestEsg.getEnvironmentalScore());
            esgData.put("socialScore", latestEsg.getSocialScore());
            esgData.put("governanceScore", latestEsg.getGovernanceScore());
            esgData.put("totalScore", latestEsg.getTotalScore());
            esgData.put("riskLevel", latestEsg.getRiskLevel());
            esgData.put("auditDate", latestEsg.getAuditDate());
            esgData.put("reportYear", latestEsg.getReportYear());
            report.put("esgScore", esgData);
        }

        // 碳排放汇总
        LambdaQueryWrapper<CarbonRecord> carbonWrapper = new LambdaQueryWrapper<>();
        carbonWrapper.eq(CarbonRecord::getSupplierId, supplierId);
        List<CarbonRecord> carbonRecords = carbonRecordMapper.selectList(carbonWrapper);

        Map<String, Object> carbonData = new HashMap<>();
        BigDecimal totalEmission = carbonRecords.stream()
                .map(CarbonRecord::getTotalEmission)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        carbonData.put("totalEmission", totalEmission);
        carbonData.put("recordCount", carbonRecords.size());

        BigDecimal latestEmission = carbonRecords.isEmpty() ? BigDecimal.ZERO :
                carbonRecords.stream()
                        .sorted(Comparator.comparing(CarbonRecord::getCreateTime).reversed())
                        .findFirst()
                        .map(CarbonRecord::getTotalEmission)
                        .orElse(BigDecimal.ZERO);
        carbonData.put("latestEmission", latestEmission);
        report.put("carbonData", carbonData);

        // ESG历史趋势（按年度）
        List<Map<String, Object>> esgHistory = new ArrayList<>();
        LambdaQueryWrapper<SupplierEsg> historyWrapper = new LambdaQueryWrapper<>();
        historyWrapper.eq(SupplierEsg::getSupplierId, supplierId)
                .orderByAsc(SupplierEsg::getReportYear);
        List<SupplierEsg> historyList = esgMapper.selectList(historyWrapper);
        for (SupplierEsg esg : historyList) {
            Map<String, Object> item = new HashMap<>();
            item.put("year", esg.getReportYear());
            item.put("totalScore", esg.getTotalScore());
            item.put("environmentalScore", esg.getEnvironmentalScore());
            item.put("socialScore", esg.getSocialScore());
            item.put("governanceScore", esg.getGovernanceScore());
            item.put("riskLevel", esg.getRiskLevel());
            esgHistory.add(item);
        }
        report.put("esgHistory", esgHistory);

        // 可持续性评估等级
        String sustainabilityLevel;
        if (latestEsg != null) {
            BigDecimal totalScore = latestEsg.getTotalScore();
            if (totalScore.compareTo(new BigDecimal("85")) >= 0) {
                sustainabilityLevel = "行业领先";
            } else if (totalScore.compareTo(new BigDecimal("70")) >= 0) {
                sustainabilityLevel = "良好";
            } else if (totalScore.compareTo(new BigDecimal("55")) >= 0) {
                sustainabilityLevel = "需要改进";
            } else {
                sustainabilityLevel = "不合格";
            }
        } else {
            sustainabilityLevel = "未评估";
        }
        report.put("sustainabilityLevel", sustainabilityLevel);

        return report;
    }
}
