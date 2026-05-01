package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.CarbonRecord;
import com.hjxh.srm.mapper.CarbonRecordMapper;
import com.hjxh.srm.service.CarbonRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 碳排放记录服务实现
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class CarbonRecordServiceImpl extends ServiceImpl<CarbonRecordMapper, CarbonRecord> implements CarbonRecordService {

    @Autowired
    private CarbonRecordMapper carbonRecordMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> submitRecord(CarbonRecord record) {
        Map<String, Object> result = new HashMap<>();

        // 自动计算总排放量
        BigDecimal direct = record.getDirectEmission() != null ? record.getDirectEmission() : BigDecimal.ZERO;
        BigDecimal indirect = record.getIndirectEmission() != null ? record.getIndirectEmission() : BigDecimal.ZERO;
        BigDecimal supplyChain = record.getSupplyChainEmission() != null ? record.getSupplyChainEmission() : BigDecimal.ZERO;

        BigDecimal totalEmission = direct.add(indirect).add(supplyChain);
        record.setTotalEmission(totalEmission);

        carbonRecordMapper.insert(record);

        result.put("message", "碳排放记录提交成功");
        result.put("record", record);
        result.put("totalEmission", totalEmission);
        return result;
    }

    @Override
    public Map<String, Object> getRecordList(Long supplierId, String period, Integer pageNum, Integer pageSize) {
        Page<CarbonRecord> page = new Page<>(
                pageNum != null ? pageNum : 1,
                pageSize != null ? pageSize : 20
        );

        LambdaQueryWrapper<CarbonRecord> wrapper = new LambdaQueryWrapper<>();
        if (supplierId != null) {
            wrapper.eq(CarbonRecord::getSupplierId, supplierId);
        }
        if (period != null && !period.isEmpty()) {
            wrapper.eq(CarbonRecord::getRecordPeriod, period);
        }
        wrapper.orderByDesc(CarbonRecord::getCreateTime);

        Page<CarbonRecord> result = carbonRecordMapper.selectPage(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("total", result.getTotal());
        data.put("records", result.getRecords());
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        return data;
    }

    @Override
    public Map<String, Object> getCarbonTrend(Long supplierId, Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 12;
        }

        LambdaQueryWrapper<CarbonRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarbonRecord::getSupplierId, supplierId)
                .orderByAsc(CarbonRecord::getRecordPeriod);
        List<CarbonRecord> records = carbonRecordMapper.selectList(wrapper);

        // 构建趋势数据
        List<Map<String, Object>> trendData = new ArrayList<>();
        for (CarbonRecord record : records) {
            if (trendData.size() >= months) break;

            Map<String, Object> item = new HashMap<>();
            item.put("period", record.getRecordPeriod());
            item.put("totalEmission", record.getTotalEmission());
            item.put("directEmission", record.getDirectEmission());
            item.put("indirectEmission", record.getIndirectEmission());
            item.put("supplyChainEmission", record.getSupplyChainEmission());
            item.put("emissionIntensity", record.getEmissionIntensity());
            item.put("reductionAchieved", record.getReductionAchieved());
            trendData.add(item);
        }

        result.put("supplierId", supplierId);
        result.put("trendData", trendData);

        // 汇总统计
        BigDecimal totalEmission = records.stream()
                .map(CarbonRecord::getTotalEmission)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalReduction = records.stream()
                .map(CarbonRecord::getReductionAchieved)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalEmission", totalEmission);
        summary.put("totalReduction", totalReduction);
        summary.put("recordCount", records.size());
        result.put("summary", summary);

        return result;
    }

    @Override
    public Map<String, Object> getCarbonSummary(Long supplierId) {
        Map<String, Object> result = new HashMap<>();

        LambdaQueryWrapper<CarbonRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarbonRecord::getSupplierId, supplierId);
        List<CarbonRecord> records = carbonRecordMapper.selectList(wrapper);

        // Scope1/2/3 统计
        BigDecimal scope1 = records.stream()
                .map(CarbonRecord::getDirectEmission).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal scope2 = records.stream()
                .map(CarbonRecord::getIndirectEmission).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal scope3 = records.stream()
                .map(CarbonRecord::getSupplyChainEmission).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        result.put("supplierId", supplierId);
        result.put("scope1Emission", scope1);
        result.put("scope2Emission", scope2);
        result.put("scope3Emission", scope3);
        result.put("totalEmission", scope1.add(scope2).add(scope3));
        result.put("recordCount", records.size());

        // 减碳指标
        BigDecimal reductionAchieved = records.stream()
                .map(CarbonRecord::getReductionAchieved).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal reductionTarget = records.isEmpty() ? BigDecimal.ZERO :
                records.get(0).getReductionTarget() != null ? records.get(0).getReductionTarget() : BigDecimal.ZERO;

        result.put("reductionAchieved", reductionAchieved);
        result.put("reductionTarget", reductionTarget);

        if (reductionTarget.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal progress = reductionAchieved.divide(reductionTarget, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            result.put("reductionProgress", progress.setScale(2, RoundingMode.HALF_UP));
        }

        return result;
    }
}
