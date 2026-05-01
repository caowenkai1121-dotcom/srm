package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.performance.*;
import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.entity.SupplierEvaluationConfig;
import com.hjxh.srm.entity.SupplierEvaluationDimension;
import com.hjxh.srm.entity.SupplierPerformance;
import com.hjxh.srm.mapper.SupplierEvaluationConfigMapper;
import com.hjxh.srm.mapper.SupplierEvaluationDimensionMapper;
import com.hjxh.srm.mapper.SupplierPerformanceMapper;
import com.hjxh.srm.service.SupplierPerformanceService;
import com.hjxh.srm.service.SupplierService;
import com.hjxh.srm.utils.SecurityUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 供应商绩效评估服务实现
 */
@Service
public class SupplierPerformanceServiceImpl extends ServiceImpl<SupplierPerformanceMapper, SupplierPerformance>
        implements SupplierPerformanceService {

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private SupplierEvaluationConfigMapper configMapper;

    @Autowired
    private SupplierEvaluationDimensionMapper dimensionMapper;

    @Override
    public PageResult<SupplierPerformance> getPerformanceList(String supplierName, String year, Integer supplierLevel,
                                                               Integer page, Integer pageSize) {
        List<SupplierPerformance> list = baseMapper.selectPerformanceList(supplierName, year, supplierLevel);

        // 填充数据
        list.forEach(this::fillPerformanceData);

        // 简单分页
        int total = list.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<SupplierPerformance> pageList = fromIndex < total ? list.subList(fromIndex, toIndex) : List.of();

        return PageResult.of(pageList, (long) page, (long) pageSize, (long) total);
    }

    @Override
    public void submitPerformance(SupplierPerformance performance) {
        // 计算总分（四项得分的平均值）
        BigDecimal totalScore = BigDecimal.ZERO;
        int count = 0;

        if (performance.getQualityScore() != null) {
            totalScore = totalScore.add(performance.getQualityScore());
            count++;
        }
        if (performance.getDeliveryScore() != null) {
            totalScore = totalScore.add(performance.getDeliveryScore());
            count++;
        }
        if (performance.getServiceScore() != null) {
            totalScore = totalScore.add(performance.getServiceScore());
            count++;
        }
        if (performance.getPriceScore() != null) {
            totalScore = totalScore.add(performance.getPriceScore());
            count++;
        }

        if (count > 0) {
            performance.setTotalScore(totalScore.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
        }

        // 设置等级
        if (performance.getTotalScore() != null) {
            double score = performance.getTotalScore().doubleValue();
            if (score >= 90) {
                performance.setLevel(1); // A
            } else if (score >= 80) {
                performance.setLevel(2); // B
            } else if (score >= 60) {
                performance.setLevel(3); // C
            } else {
                performance.setLevel(4); // D
            }
        }

        // 设置周期类型为年度
        performance.setPeriodType(3);
        performance.setPeriodValue(performance.getYear());

        // 设置创建信息
        performance.setCreateTime(LocalDateTime.now());
        performance.setCreateBy(SecurityUtils.getUsername());

        save(performance);
    }

    @Override
    public SupplierPerformance getPerformanceDetail(Long id) {
        // 使用mapper查询，关联供应商信息
        SupplierPerformance performance = baseMapper.selectPerformanceDetailById(id);
        if (performance != null) {
            fillPerformanceData(performance);
        }
        return performance;
    }

    @Override
    public List<SupplierPerformance> getHistoryBySupplierId(Long supplierId) {
        List<SupplierPerformance> list = baseMapper.selectHistoryBySupplierId(supplierId);
        list.forEach(this::fillPerformanceData);
        return list;
    }

    @Override
    public SupplierEvaluationConfig getEvaluationConfig(Long configId) {
        if (configId == null) {
            return getDefaultEvaluationConfig();
        }
        SupplierEvaluationConfig config = configMapper.selectById(configId);
        return config != null && config.getStatus() == 1 ? config : null;
    }

    @Override
    public SupplierEvaluationConfig getDefaultEvaluationConfig() {
        SupplierEvaluationConfig config = configMapper.selectDefaultConfig();
        if (config == null) {
            // 如果没有默认配置，创建一个默认配置
            config = createDefaultConfig();
        }
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEvaluationConfig(EvaluationConfigSaveDTO dto) {
        SupplierEvaluationConfig config;
        if (dto.getId() != null) {
            config = configMapper.selectById(dto.getId());
            if (config == null) {
                throw new RuntimeException("配置不存在");
            }
        } else {
            config = new SupplierEvaluationConfig();
        }

        BeanUtils.copyProperties(dto, config, "dimensions");
        config.setCreateTime(LocalDateTime.now());
        config.setCreateBy(SecurityUtils.getUsername());

        // 如果设置为默认，取消其他默认配置
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearOtherDefaultConfigs();
        }

        if (dto.getId() != null) {
            configMapper.updateById(config);
        } else {
            configMapper.insert(config);
        }

        // 保存维度配置
        if (dto.getDimensions() != null && !dto.getDimensions().isEmpty()) {
            // 先删除旧的维度配置
            LambdaQueryWrapper<SupplierEvaluationDimension> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SupplierEvaluationDimension::getConfigId, config.getId());
            dimensionMapper.delete(wrapper);

            // 保存新的维度配置
            for (DimensionSaveDTO dimDto : dto.getDimensions()) {
                SupplierEvaluationDimension dimension = new SupplierEvaluationDimension();
                BeanUtils.copyProperties(dimDto, dimension);
                dimension.setConfigId(config.getId());
                dimension.setCreateTime(LocalDateTime.now());
                dimension.setCreateBy(SecurityUtils.getUsername());
                dimensionMapper.insert(dimension);
            }
        }
    }

    @Override
    public List<SupplierEvaluationDimension> getConfigDimensions(Long configId) {
        return dimensionMapper.selectByConfigId(configId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitMultiDimensionEvaluation(MultiDimensionEvaluationDTO dto) {
        SupplierEvaluationConfig config = getEvaluationConfig(dto.getConfigId());
        if (config == null) {
            throw new RuntimeException("评估配置不存在");
        }

        SupplierPerformance performance = new SupplierPerformance();
        BeanUtils.copyProperties(dto, performance);
        performance.setConfigId(config.getId());

        // 计算加权总分
        BigDecimal totalScore = calculateWeightedScore(dto, config);
        performance.setTotalScore(totalScore);

        // 自动评分等级判定
        Integer level = determineLevel(totalScore, config);
        performance.setLevel(level);

        // 设置创建信息
        performance.setCreateTime(LocalDateTime.now());
        performance.setCreateBy(SecurityUtils.getUsername());

        save(performance);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchStartEvaluation(BatchEvaluationDTO dto) {
        SupplierEvaluationConfig config = getEvaluationConfig(dto.getConfigId());

        for (Long supplierId : dto.getSupplierIds()) {
            SupplierPerformance performance = new SupplierPerformance();
            performance.setSupplierId(supplierId);
            performance.setPeriodType(dto.getPeriodType());
            performance.setPeriodValue(dto.getPeriodValue());
            performance.setConfigId(config != null ? config.getId() : null);

            // 设置创建信息
            performance.setCreateTime(LocalDateTime.now());
            performance.setCreateBy(SecurityUtils.getUsername());

            save(performance);
        }
    }

    @Override
    public List<EvaluationCompareDTO> getEvaluationCompare(Long supplierId, Integer periodType) {
        List<SupplierPerformance> historyList = getHistoryBySupplierId(supplierId);

        // 按周期类型过滤
        if (periodType != null) {
            historyList = historyList.stream()
                    .filter(p -> p.getPeriodType() != null && p.getPeriodType().equals(periodType))
                    .collect(Collectors.toList());
        }

        if (historyList.size() < 2) {
            return Collections.emptyList();
        }

        // 按时间排序（最新在前）
        historyList.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));

        List<EvaluationCompareDTO> compareList = new ArrayList<>();
        for (int i = 0; i < historyList.size() - 1; i++) {
            SupplierPerformance current = historyList.get(i);
            SupplierPerformance previous = historyList.get(i + 1);

            EvaluationCompareDTO compareDTO = new EvaluationCompareDTO();
            compareDTO.setSupplierId(supplierId);
            compareDTO.setSupplierName(current.getSupplierName());
            compareDTO.setCurrentTotalScore(current.getTotalScore());
            compareDTO.setCurrentLevel(current.getLevel());
            compareDTO.setPreviousTotalScore(previous.getTotalScore());
            compareDTO.setPreviousLevel(previous.getLevel());
            compareDTO.setCurrentPeriodValue(current.getPeriodValue());
            compareDTO.setPreviousPeriodValue(previous.getPeriodValue());

            // 计算分数变化
            if (current.getTotalScore() != null && previous.getTotalScore() != null) {
                compareDTO.setScoreChange(current.getTotalScore().subtract(previous.getTotalScore()));
            }

            // 计算等级变化
            if (current.getLevel() != null && previous.getLevel() != null) {
                int levelDiff = previous.getLevel() - current.getLevel(); // 等级越小越好
                compareDTO.setLevelChange(levelDiff > 0 ? 1 : (levelDiff < 0 ? -1 : 0));
            }

            // 设置各维度得分
            compareDTO.setCurrentQualityScore(current.getQualityScore());
            compareDTO.setCurrentCostScore(current.getCostScore());
            compareDTO.setCurrentDeliveryScore(current.getDeliveryScore());
            compareDTO.setCurrentServiceScore(current.getServiceScore());
            compareDTO.setCurrentTechnologyScore(current.getTechnologyScore());
            compareDTO.setPreviousQualityScore(previous.getQualityScore());
            compareDTO.setPreviousCostScore(previous.getCostScore());
            compareDTO.setPreviousDeliveryScore(previous.getDeliveryScore());
            compareDTO.setPreviousServiceScore(previous.getServiceScore());
            compareDTO.setPreviousTechnologyScore(previous.getTechnologyScore());

            compareList.add(compareDTO);
        }

        return compareList;
    }

    @Override
    public List<String> getPeriodHistoryList(Integer periodType) {
        LambdaQueryWrapper<SupplierPerformance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierPerformance::getDeleted, 0);
        if (periodType != null) {
            wrapper.eq(SupplierPerformance::getPeriodType, periodType);
        }
        wrapper.orderByDesc(SupplierPerformance::getCreateTime);

        List<SupplierPerformance> list = list(wrapper);
        return list.stream()
                .map(SupplierPerformance::getPeriodValue)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 填充绩效数据
     */
    private void fillPerformanceData(SupplierPerformance performance) {
        // 设置评估时间
        if (performance.getCreateTime() != null && performance.getEvaluateTime() == null) {
            performance.setEvaluateTime(performance.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        // 设置供应商等级名称
        if (performance.getSupplierLevel() != null) {
            String[] levelNames = {"", "战略供应商", "核心供应商", "一般供应商", "受限供应商"};
            if (performance.getSupplierLevel() > 0 && performance.getSupplierLevel() < levelNames.length) {
                // 等级名称已在列表中
            }
        }

        // 如果没有供应商信息，从供应商表查询
        if (performance.getSupplierId() != null && performance.getSupplierName() == null) {
            Supplier supplier = supplierService.getById(performance.getSupplierId());
            if (supplier != null) {
                performance.setSupplierName(supplier.getSupplierName());
                performance.setSupplierCode(supplier.getSupplierCode());
                performance.setSupplierLevel(supplier.getSupplierLevel());
            }
        }

        // 设置评估年度（从period_value提取）
        if (performance.getPeriodValue() != null && performance.getYear() == null) {
            performance.setYear(performance.getPeriodValue());
        }
    }

    /**
     * 计算加权总分
     */
    private BigDecimal calculateWeightedScore(MultiDimensionEvaluationDTO dto, SupplierEvaluationConfig config) {
        BigDecimal totalScore = BigDecimal.ZERO;
        BigDecimal weightSum = BigDecimal.ZERO;

        // 质量维度
        if (dto.getQualityScore() != null && config.getQualityWeight() != null) {
            BigDecimal weight = config.getQualityWeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            totalScore = totalScore.add(dto.getQualityScore().multiply(weight));
            weightSum = weightSum.add(config.getQualityWeight());
        }

        // 成本维度
        if (dto.getCostScore() != null && config.getCostWeight() != null) {
            BigDecimal weight = config.getCostWeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            totalScore = totalScore.add(dto.getCostScore().multiply(weight));
            weightSum = weightSum.add(config.getCostWeight());
        }

        // 交付维度
        if (dto.getDeliveryScore() != null && config.getDeliveryWeight() != null) {
            BigDecimal weight = config.getDeliveryWeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            totalScore = totalScore.add(dto.getDeliveryScore().multiply(weight));
            weightSum = weightSum.add(config.getDeliveryWeight());
        }

        // 服务维度
        if (dto.getServiceScore() != null && config.getServiceWeight() != null) {
            BigDecimal weight = config.getServiceWeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            totalScore = totalScore.add(dto.getServiceScore().multiply(weight));
            weightSum = weightSum.add(config.getServiceWeight());
        }

        // 技术维度
        if (dto.getTechnologyScore() != null && config.getTechnologyWeight() != null) {
            BigDecimal weight = config.getTechnologyWeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            totalScore = totalScore.add(dto.getTechnologyScore().multiply(weight));
            weightSum = weightSum.add(config.getTechnologyWeight());
        }

        return totalScore.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 根据分数判定等级
     */
    private Integer determineLevel(BigDecimal totalScore, SupplierEvaluationConfig config) {
        if (totalScore == null) {
            return 4; // D级
        }

        double score = totalScore.doubleValue();

        // 使用配置中的等级分数阈值
        BigDecimal levelA = config.getLevelAScore() != null ? config.getLevelAScore() : new BigDecimal("90");
        BigDecimal levelB = config.getLevelBScore() != null ? config.getLevelBScore() : new BigDecimal("80");
        BigDecimal levelC = config.getLevelCScore() != null ? config.getLevelCScore() : new BigDecimal("60");

        if (score >= levelA.doubleValue()) {
            return 1; // A级
        } else if (score >= levelB.doubleValue()) {
            return 2; // B级
        } else if (score >= levelC.doubleValue()) {
            return 3; // C级
        } else {
            return 4; // D级
        }
    }

    /**
     * 创建默认配置
     */
    private SupplierEvaluationConfig createDefaultConfig() {
        SupplierEvaluationConfig config = new SupplierEvaluationConfig();
        config.setConfigName("默认评估配置");
        config.setConfigCode("DEFAULT");
        config.setPeriodType(3); // 年度
        config.setQualityWeight(new BigDecimal("25"));
        config.setCostWeight(new BigDecimal("20"));
        config.setDeliveryWeight(new BigDecimal("25"));
        config.setServiceWeight(new BigDecimal("15"));
        config.setTechnologyWeight(new BigDecimal("15"));
        config.setLevelAScore(new BigDecimal("90"));
        config.setLevelBScore(new BigDecimal("80"));
        config.setLevelCScore(new BigDecimal("60"));
        config.setIsDefault(1);
        config.setStatus(1);
        config.setDescription("系统默认评估配置，包含质量、成本、交付、服务、技术五个维度");
        config.setCreateTime(LocalDateTime.now());
        config.setCreateBy("system");

        configMapper.insert(config);

        // 创建默认维度
        createDefaultDimensions(config.getId());

        return config;
    }

    /**
     * 创建默认维度配置
     */
    private void createDefaultDimensions(Long configId) {
        String[][] dimensions = {
                {"QUALITY", "质量", "1", "25", "产品质量合格率、退货率等指标"},
                {"COST", "成本", "2", "20", "价格竞争力、成本控制能力"},
                {"DELIVERY", "交付", "3", "25", "交付及时率、订单完成率"},
                {"SERVICE", "服务", "4", "15", "响应速度、服务态度、售后支持"},
                {"TECHNOLOGY", "技术", "5", "15", "技术创新、技术支持能力"}
        };

        for (int i = 0; i < dimensions.length; i++) {
            SupplierEvaluationDimension dimension = new SupplierEvaluationDimension();
            dimension.setConfigId(configId);
            dimension.setDimensionCode(dimensions[i][0]);
            dimension.setDimensionName(dimensions[i][1]);
            dimension.setDimensionType(Integer.parseInt(dimensions[i][2]));
            dimension.setWeight(new BigDecimal(dimensions[i][3]));
            dimension.setScoringRule(dimensions[i][4]);
            dimension.setMaxScore(new BigDecimal("100"));
            dimension.setMinScore(new BigDecimal("0"));
            dimension.setSort(i + 1);
            dimension.setStatus(1);
            dimension.setCreateTime(LocalDateTime.now());
            dimension.setCreateBy("system");
            dimensionMapper.insert(dimension);
        }
    }

    /**
     * 清除其他默认配置
     */
    private void clearOtherDefaultConfigs() {
        List<SupplierEvaluationConfig> configs = configMapper.selectActiveConfigs();
        for (SupplierEvaluationConfig c : configs) {
            if (c.getIsDefault() == 1) {
                c.setIsDefault(0);
                configMapper.updateById(c);
            }
        }
    }
}