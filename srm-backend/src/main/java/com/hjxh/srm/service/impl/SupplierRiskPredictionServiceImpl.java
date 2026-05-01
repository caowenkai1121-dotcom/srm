package com.hjxh.srm.service.impl;

import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.entity.SupplierPerformance;
import com.hjxh.srm.mapper.SupplierMapper;
import com.hjxh.srm.mapper.SupplierPerformanceMapper;
import com.hjxh.srm.service.SupplierRiskPredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 供应商风险预测引擎实现
 * 基于加权评分模型：历史绩效(30%)、交付准时率(25%)、质量合格率(25%)、财务稳定性(20%)
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class SupplierRiskPredictionServiceImpl implements SupplierRiskPredictionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private SupplierPerformanceMapper performanceMapper;

    /** 历史绩效权重 */
    private static final BigDecimal PERF_WEIGHT = new BigDecimal("0.30");
    /** 交付准时率权重 */
    private static final BigDecimal DELIVERY_WEIGHT = new BigDecimal("0.25");
    /** 质量合格率权重 */
    private static final BigDecimal QUALITY_WEIGHT = new BigDecimal("0.25");
    /** 财务稳定性权重 */
    private static final BigDecimal FINANCIAL_WEIGHT = new BigDecimal("0.20");

    @Override
    public Map<String, Object> predictRisk(Long supplierId) {
        Map<String, Object> result = new HashMap<>();

        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) {
            result.put("error", "供应商不存在");
            return result;
        }

        // 1. 历史绩效评分（30%）
        BigDecimal performanceScore = calculatePerformanceScore(supplierId);

        // 2. 交付准时率评分（25%）
        BigDecimal deliveryScore = calculateDeliveryScore(supplierId);

        // 3. 质量合格率评分（25%）
        BigDecimal qualityScore = calculateQualityScore(supplierId);

        // 4. 财务稳定性评分（20%）
        BigDecimal financialScore = calculateFinancialScore(supplier);

        // 加权综合评分
        BigDecimal riskScore = performanceScore.multiply(PERF_WEIGHT)
                .add(deliveryScore.multiply(DELIVERY_WEIGHT))
                .add(qualityScore.multiply(QUALITY_WEIGHT))
                .add(financialScore.multiply(FINANCIAL_WEIGHT));

        // 归一化到0-100
        riskScore = riskScore.setScale(2, RoundingMode.HALF_UP);

        // 风险等级判定
        String riskLevel;
        String riskLevelName;
        if (riskScore.compareTo(new BigDecimal("80")) >= 0) {
            riskLevel = "LOW";
            riskLevelName = "低风险";
        } else if (riskScore.compareTo(new BigDecimal("60")) >= 0) {
            riskLevel = "MEDIUM";
            riskLevelName = "中风险";
        } else if (riskScore.compareTo(new BigDecimal("40")) >= 0) {
            riskLevel = "HIGH";
            riskLevelName = "高风险";
        } else {
            riskLevel = "CRITICAL";
            riskLevelName = "严重风险";
        }

        // 构建维度得分明细
        List<Map<String, Object>> dimensions = new ArrayList<>();
        dimensions.add(buildDimension("历史绩效", performanceScore, PERF_WEIGHT));
        dimensions.add(buildDimension("交付准时率", deliveryScore, DELIVERY_WEIGHT));
        dimensions.add(buildDimension("质量合格率", qualityScore, QUALITY_WEIGHT));
        dimensions.add(buildDimension("财务稳定性", financialScore, FINANCIAL_WEIGHT));

        result.put("supplierId", supplierId);
        result.put("supplierName", supplier.getSupplierName());
        result.put("supplierCode", supplier.getSupplierCode());
        result.put("riskScore", riskScore);
        result.put("riskLevel", riskLevel);
        result.put("riskLevelName", riskLevelName);
        result.put("dimensions", dimensions);

        // 风险建议
        List<String> suggestions = generateSuggestions(riskLevel, dimensions);
        result.put("suggestions", suggestions);

        return result;
    }

    @Override
    public Map<String, Object> batchRiskAnalysis() {
        Map<String, Object> result = new HashMap<>();

        // 获取所有合格供应商
        List<Supplier> suppliers = supplierMapper.selectList(null);
        List<Map<String, Object>> supplierRiskList = new ArrayList<>();

        int criticalCount = 0, highCount = 0, mediumCount = 0, lowCount = 0;

        for (Supplier supplier : suppliers) {
            if (supplier.getDeleted() != null && supplier.getDeleted() == 1) {
                continue;
            }

            Map<String, Object> riskResult = predictRisk(supplier.getId());
            if (riskResult.containsKey("error")) {
                continue;
            }

            String riskLevel = (String) riskResult.get("riskLevel");
            switch (riskLevel) {
                case "CRITICAL": criticalCount++; break;
                case "HIGH": highCount++; break;
                case "MEDIUM": mediumCount++; break;
                case "LOW": lowCount++; break;
            }

            Map<String, Object> item = new HashMap<>();
            item.put("supplierId", supplier.getId());
            item.put("supplierName", supplier.getSupplierName());
            item.put("supplierCode", supplier.getSupplierCode());
            item.put("riskScore", riskResult.get("riskScore"));
            item.put("riskLevel", riskLevel);
            item.put("riskLevelName", riskResult.get("riskLevelName"));
            supplierRiskList.add(item);
        }

        // 按风险评分升序排列（低分高风险在前）
        supplierRiskList.sort((a, b) -> {
            BigDecimal scoreA = (BigDecimal) a.get("riskScore");
            BigDecimal scoreB = (BigDecimal) b.get("riskScore");
            return scoreA.compareTo(scoreB);
        });

        result.put("supplierRiskList", supplierRiskList);

        Map<String, Object> distribution = new HashMap<>();
        distribution.put("critical", criticalCount);
        distribution.put("high", highCount);
        distribution.put("medium", mediumCount);
        distribution.put("low", lowCount);
        distribution.put("total", supplierRiskList.size());
        result.put("distribution", distribution);

        return result;
    }

    @Override
    public Map<String, Object> riskTrendPrediction(Long supplierId, Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 12;
        }

        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) {
            result.put("error", "供应商不存在");
            return result;
        }

        // 历史数据：按月获取质检合格率和客诉数量
        List<Map<String, Object>> historicalData = new ArrayList<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = months - 1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            String period = date.format(formatter);

            Map<String, Object> item = new HashMap<>();
            item.put("period", period);

            // 质检合格率
            String passRateSql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass " +
                    "FROM quality_inspection WHERE deleted = 0 AND supplier_id = ? " +
                    "AND DATE_FORMAT(inspection_time, '%Y-%m') = ?";
            Map<String, Object> passData = jdbcTemplate.queryForMap(passRateSql, supplierId, period);
            Long total = ((Number) passData.get("total")).longValue();
            Long pass = ((Number) passData.get("pass")).longValue();

            if (total > 0) {
                BigDecimal passRate = new BigDecimal(pass)
                        .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                item.put("passRate", passRate.setScale(2, RoundingMode.HALF_UP));
            } else {
                item.put("passRate", BigDecimal.ZERO);
            }

            // 客诉数量
            String complaintSql = "SELECT COUNT(*) FROM quality_complaint " +
                    "WHERE deleted = 0 AND supplier_id = ? " +
                    "AND DATE_FORMAT(create_time, '%Y-%m') = ?";
            Long complaintCount = jdbcTemplate.queryForObject(complaintSql, Long.class, supplierId, period);
            item.put("complaintCount", complaintCount != null ? complaintCount : 0);

            // 综合风险评分趋势（基于历史数据计算近似值）
            BigDecimal monthPassRate = (BigDecimal) item.get("passRate");
            BigDecimal complaintPenalty = new BigDecimal(complaintCount != null ? complaintCount : 0)
                    .multiply(new BigDecimal("5"));
            BigDecimal trendScore = new BigDecimal("75")
                    .add(monthPassRate.subtract(new BigDecimal("85")).multiply(new BigDecimal("0.5")))
                    .subtract(complaintPenalty);

            if (trendScore.compareTo(new BigDecimal("100")) > 0) {
                trendScore = new BigDecimal("100");
            }
            if (trendScore.compareTo(BigDecimal.ZERO) < 0) {
                trendScore = BigDecimal.ZERO;
            }

            item.put("riskScore", trendScore.setScale(2, RoundingMode.HALF_UP));
            historicalData.add(item);
        }

        result.put("supplierId", supplierId);
        result.put("supplierName", supplier.getSupplierName());
        result.put("historicalData", historicalData);

        // 简单预测：使用移动平均法计算未来风险的短期趋势
        List<Map<String, Object>> predictionData = calculateMovingAverageRisk(historicalData);

        result.put("predictionData", predictionData);

        // 整体趋势判断
        if (!historicalData.isEmpty()) {
            BigDecimal firstScore = (BigDecimal) historicalData.get(0).get("riskScore");
            BigDecimal lastScore = (BigDecimal) historicalData.get(historicalData.size() - 1).get("riskScore");
            BigDecimal trendDelta = lastScore.subtract(firstScore);

            String trend;
            if (trendDelta.compareTo(new BigDecimal("5")) >= 0) {
                trend = "改善中";
            } else if (trendDelta.compareTo(new BigDecimal("-5")) <= 0) {
                trend = "恶化中";
            } else {
                trend = "稳定";
            }
            result.put("trend", trend);
            result.put("trendDelta", trendDelta);
        }

        return result;
    }

    // ==================== 评分计算方法 ====================

    /**
     * 计算历史绩效评分
     */
    private BigDecimal calculatePerformanceScore(Long supplierId) {
        // 获取最新绩效评分
        String sql = "SELECT total_score, quality_score, delivery_score, price_score, service_score, cost_score " +
                "FROM supplier_performance WHERE deleted = 0 AND supplier_id = ? " +
                "ORDER BY create_time DESC LIMIT 12";

        List<Map<String, Object>> performances = jdbcTemplate.queryForList(sql, supplierId);

        if (performances.isEmpty()) {
            return new BigDecimal("60"); // 默认及格分
        }

        // 计算平均绩效分
        BigDecimal totalScore = BigDecimal.ZERO;
        for (Map<String, Object> perf : performances) {
            BigDecimal score = (BigDecimal) perf.get("total_score");
            if (score != null) {
                totalScore = totalScore.add(score);
            }
        }

        BigDecimal avgScore = totalScore.divide(new BigDecimal(performances.size()), 2, RoundingMode.HALF_UP);

        // 趋势加权：近期绩效权重更高
        BigDecimal weightedScore = avgScore;
        if (performances.size() >= 2) {
            BigDecimal latestScore = (BigDecimal) performances.get(0).get("total_score");
            BigDecimal prevScore = (BigDecimal) performances.get(1).get("total_score");
            if (latestScore != null && prevScore != null) {
                BigDecimal delta = latestScore.subtract(prevScore);
                weightedScore = avgScore.add(delta.multiply(new BigDecimal("0.2")));
            }
        }

        // 限制在0-100范围内
        if (weightedScore.compareTo(new BigDecimal("100")) > 0) weightedScore = new BigDecimal("100");
        if (weightedScore.compareTo(BigDecimal.ZERO) < 0) weightedScore = BigDecimal.ZERO;

        return weightedScore;
    }

    /**
     * 计算交付准时率评分
     */
    private BigDecimal calculateDeliveryScore(Long supplierId) {
        String sql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN actual_arrival_time <= estimated_arrival_time THEN 1 ELSE 0 END) as ontime " +
                "FROM delivery_order WHERE deleted = 0 AND delivery_status = 4 " +
                "AND supplier_id = ? " +
                "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)";

        Map<String, Object> deliveryData = jdbcTemplate.queryForMap(sql, supplierId);
        Long total = ((Number) deliveryData.get("total")).longValue();
        Long ontime = ((Number) deliveryData.get("ontime")).longValue();

        if (total == 0) {
            return new BigDecimal("60");
        }

        BigDecimal ontimeRate = new BigDecimal(ontime)
                .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        return ontimeRate.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 计算质量合格率评分
     */
    private BigDecimal calculateQualityScore(Long supplierId) {
        String sql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass " +
                "FROM quality_inspection WHERE deleted = 0 AND supplier_id = ? " +
                "AND inspection_time >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)";

        Map<String, Object> qualityData = jdbcTemplate.queryForMap(sql, supplierId);
        Long total = ((Number) qualityData.get("total")).longValue();
        Long pass = ((Number) qualityData.get("pass")).longValue();

        if (total == 0) {
            return new BigDecimal("60");
        }

        BigDecimal passRate = new BigDecimal(pass)
                .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        return passRate.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 计算财务稳定性评分
     * 基于供应商注册资本、年营业额等财务指标
     */
    private BigDecimal calculateFinancialScore(Supplier supplier) {
        BigDecimal score = new BigDecimal("60");

        // 注册资本评估
        if (supplier.getRegisteredCapital() != null) {
            // 注册资本 >= 1000万：+20分
            if (supplier.getRegisteredCapital().compareTo(new BigDecimal("1000")) >= 0) {
                score = score.add(new BigDecimal("20"));
            } else if (supplier.getRegisteredCapital().compareTo(new BigDecimal("500")) >= 0) {
                score = score.add(new BigDecimal("10"));
            } else if (supplier.getRegisteredCapital().compareTo(new BigDecimal("100")) >= 0) {
                score = score.add(new BigDecimal("5"));
            }
        }

        // 年营业额评估
        if (supplier.getAnnualRevenue() != null) {
            if (supplier.getAnnualRevenue().compareTo(new BigDecimal("10000")) >= 0) {
                score = score.add(new BigDecimal("15"));
            } else if (supplier.getAnnualRevenue().compareTo(new BigDecimal("5000")) >= 0) {
                score = score.add(new BigDecimal("10"));
            } else if (supplier.getAnnualRevenue().compareTo(new BigDecimal("1000")) >= 0) {
                score = score.add(new BigDecimal("5"));
            }
        }

        // 信用评级加成
        if (supplier.getCreditRating() != null) {
            switch (supplier.getCreditRating()) {
                case "AAA": score = score.add(new BigDecimal("5")); break;
                case "AA": score = score.add(new BigDecimal("3")); break;
                case "A": score = score.add(new BigDecimal("1")); break;
                case "BBB": score = score.subtract(new BigDecimal("2")); break;
                case "BB": case "B": score = score.subtract(new BigDecimal("5")); break;
                case "CCC": score = score.subtract(new BigDecimal("10")); break;
            }
        }

        if (score.compareTo(new BigDecimal("100")) > 0) score = new BigDecimal("100");
        if (score.compareTo(BigDecimal.ZERO) < 0) score = BigDecimal.ZERO;

        return score.setScale(2, RoundingMode.HALF_UP);
    }

    // ==================== 辅助方法 ====================

    private Map<String, Object> buildDimension(String name, BigDecimal score, BigDecimal weight) {
        Map<String, Object> dim = new HashMap<>();
        dim.put("name", name);
        dim.put("score", score);
        dim.put("weight", weight.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP));
        dim.put("weightedScore", score.multiply(weight).setScale(2, RoundingMode.HALF_UP));
        return dim;
    }

    private List<String> generateSuggestions(String riskLevel, List<Map<String, Object>> dimensions) {
        List<String> suggestions = new ArrayList<>();

        if ("CRITICAL".equals(riskLevel) || "HIGH".equals(riskLevel)) {
            suggestions.add("建议暂停新业务合作，启动供应商整改计划");

            // 找出最薄弱的维度
            Map<String, Object> weakest = dimensions.stream()
                    .min(Comparator.comparing(d -> (BigDecimal) d.get("score")))
                    .orElse(null);

            if (weakest != null) {
                suggestions.add("重点关注【" + weakest.get("name") + "】维度，当前评分偏低");
            }
            suggestions.add("加强供应商现场审核频率");
        } else if ("MEDIUM".equals(riskLevel)) {
            suggestions.add("持续跟踪供应商关键指标变化");
            suggestions.add("建议开展定期沟通会议，明确改进方向");
        } else {
            suggestions.add("供应商表现良好，维持现有合作模式");
            suggestions.add("可作为战略供应商培养对象");
        }

        return suggestions;
    }

    /**
     * 移动平均法预测未来风险趋势
     */
    private List<Map<String, Object>> calculateMovingAverageRisk(List<Map<String, Object>> historicalData) {
        List<Map<String, Object>> predictions = new ArrayList<>();

        if (historicalData.size() < 3) {
            return predictions;
        }

        int windowSize = 3; // 3期移动平均

        // 预测未来3个月
        for (int ahead = 1; ahead <= 3; ahead++) {
            Map<String, Object> pred = new HashMap<>();

            LocalDate predictDate = LocalDate.now().plusMonths(ahead);
            pred.put("period", predictDate.format(DateTimeFormatter.ofPattern("yyyy-MM")));

            // 取最近windowSize个数据点计算移动平均
            BigDecimal sum = BigDecimal.ZERO;
            int count = 0;
            for (int i = historicalData.size() - windowSize; i < historicalData.size(); i++) {
                if (i >= 0) {
                    BigDecimal score = (BigDecimal) historicalData.get(i).get("riskScore");
                    if (score != null) {
                        // 越近的数据权重越高
                        BigDecimal weight = new BigDecimal("0.5").add(
                                new BigDecimal("0.5").multiply(
                                        new BigDecimal(i - (historicalData.size() - windowSize) + 1)
                                                .divide(new BigDecimal(windowSize), 2, RoundingMode.HALF_UP)
                                )
                        );
                        sum = sum.add(score.multiply(weight));
                        count++;
                    }
                }
            }

            if (count > 0) {
                BigDecimal predicted = sum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP)
                        .subtract(new BigDecimal(ahead).multiply(new BigDecimal("1.5"))); // 自然衰减修正
                if (predicted.compareTo(BigDecimal.ZERO) < 0) predicted = BigDecimal.ZERO;
                pred.put("predictedScore", predicted);
            } else {
                pred.put("predictedScore", BigDecimal.ZERO);
            }

            pred.put("isPredicted", true);
            predictions.add(pred);
        }

        return predictions;
    }
}
