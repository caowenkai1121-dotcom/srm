package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.AnalysisService;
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
 * 数据分析服务实现
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class AnalysisServiceImpl implements AnalysisService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private PurchaseOrderItemMapper purchaseOrderItemMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private SupplierCategoryMapper categoryMapper;

    @Autowired
    private SupplierPerformanceMapper performanceMapper;

    @Autowired
    private SupplierRiskMapper riskMapper;

    @Autowired
    private QualityInspectionMapper qualityInspectionMapper;

    @Autowired
    private QualityComplaintMapper qualityComplaintMapper;

    @Autowired
    private ContractMapper contractMapper;

    // ==================== 采购分析 ====================

    @Override
    public Map<String, Object> getPurchaseTrend(Integer periodType, Integer periods) {
        Map<String, Object> result = new HashMap<>();

        if (periodType == null) {
            periodType = 1; // 默认月度
        }
        if (periods == null) {
            periods = 12; // 默认12个周期
        }

        String dateFormat;
        String periodLabel;
        switch (periodType) {
            case 2: // 季度
                dateFormat = "CONCAT(YEAR(create_time), '-Q', QUARTER(create_time))";
                periodLabel = "quarter";
                break;
            case 3: // 年度
                dateFormat = "YEAR(create_time)";
                periodLabel = "year";
                break;
            default: // 月度
                dateFormat = "DATE_FORMAT(create_time, '%Y-%m')";
                periodLabel = "month";
        }

        String sql = "SELECT " + dateFormat + " as period, " +
                "COUNT(*) as order_count, " +
                "COALESCE(SUM(total_amount), 0) as total_amount, " +
                "COALESCE(AVG(total_amount), 0) as avg_amount " +
                "FROM purchase_order " +
                "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                "AND create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "GROUP BY " + dateFormat + " " +
                "ORDER BY period DESC " +
                "LIMIT ?";

        List<Map<String, Object>> trendData = jdbcTemplate.queryForList(sql, periods * 31, periods);

        // 计算环比增长
        List<Map<String, Object>> trendWithGrowth = new ArrayList<>();
        BigDecimal lastAmount = BigDecimal.ZERO;

        for (int i = trendData.size() - 1; i >= 0; i--) {
            Map<String, Object> item = new HashMap<>(trendData.get(i));
            BigDecimal currentAmount = (BigDecimal) item.get("total_amount");

            if (lastAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal growth = currentAmount.subtract(lastAmount)
                        .divide(lastAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                item.put("growthRate", growth.setScale(2, RoundingMode.HALF_UP));
            } else {
                item.put("growthRate", BigDecimal.ZERO);
            }

            lastAmount = currentAmount;
            trendWithGrowth.add(0, item);
        }

        result.put("periodType", periodType);
        result.put("periodLabel", periodLabel);
        result.put("trendData", trendWithGrowth);

        // 汇总统计
        String summarySql = "SELECT " +
                "COUNT(*) as total_orders, " +
                "COALESCE(SUM(total_amount), 0) as total_amount, " +
                "COALESCE(AVG(total_amount), 0) as avg_amount " +
                "FROM purchase_order " +
                "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                "AND create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH)";
        Map<String, Object> summary = jdbcTemplate.queryForMap(summarySql, periods * 31);
        result.put("summary", summary);

        return result;
    }

    @Override
    public Map<String, Object> getCategoryPurchaseAnalysis() {
        Map<String, Object> result = new HashMap<>();

        // 按品类统计采购金额
        String sql = "SELECT c.id as category_id, c.category_name, " +
                "COUNT(DISTINCT po.id) as order_count, " +
                "COALESCE(SUM(po.total_amount), 0) as total_amount, " +
                "COALESCE(SUM(poi.quantity), 0) as total_quantity " +
                "FROM supplier_category c " +
                "LEFT JOIN supplier s ON FIND_IN_SET(c.id, s.category_ids) > 0 AND s.deleted = 0 " +
                "LEFT JOIN purchase_order po ON po.supplier_id = s.id AND po.deleted = 0 AND po.order_status IN (2,3,4,5) " +
                "LEFT JOIN purchase_order_item poi ON poi.order_id = po.id AND poi.deleted = 0 " +
                "WHERE c.deleted = 0 AND c.status = 1 " +
                "GROUP BY c.id, c.category_name " +
                "ORDER BY total_amount DESC";

        List<Map<String, Object>> categoryData = jdbcTemplate.queryForList(sql);

        // 计算占比
        BigDecimal totalAmount = categoryData.stream()
                .map(m -> (BigDecimal) m.get("total_amount"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Map<String, Object>> categoryWithShare = new ArrayList<>();
        for (Map<String, Object> item : categoryData) {
            Map<String, Object> newItem = new HashMap<>(item);
            BigDecimal amount = (BigDecimal) item.get("total_amount");
            if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal share = amount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                newItem.put("share", share.setScale(2, RoundingMode.HALF_UP));
            } else {
                newItem.put("share", BigDecimal.ZERO);
            }
            categoryWithShare.add(newItem);
        }

        result.put("categoryData", categoryWithShare);
        result.put("totalAmount", totalAmount);
        result.put("categoryCount", categoryWithShare.size());

        return result;
    }

    @Override
    public Map<String, Object> getCostAnalysis(Integer year, Integer month) {
        Map<String, Object> result = new HashMap<>();

        if (year == null) {
            year = LocalDate.now().getYear();
        }

        // 同比分析 - 按年对比
        String yoySql = "SELECT YEAR(create_time) as year, " +
                "COUNT(*) as order_count, " +
                "COALESCE(SUM(total_amount), 0) as total_amount, " +
                "COALESCE(AVG(total_amount), 0) as avg_amount " +
                "FROM purchase_order " +
                "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                "AND YEAR(create_time) IN (?, ?) " +
                "GROUP BY YEAR(create_time) " +
                "ORDER BY year";

        List<Map<String, Object>> yoyData = jdbcTemplate.queryForList(yoySql, year - 1, year);

        // 计算同比增长率
        Map<String, Object> yoyAnalysis = new HashMap<>();
        if (yoyData.size() == 2) {
            BigDecimal lastYearAmount = (BigDecimal) yoyData.get(0).get("total_amount");
            BigDecimal thisYearAmount = (BigDecimal) yoyData.get(1).get("total_amount");

            yoyAnalysis.put("lastYear", yoyData.get(0));
            yoyAnalysis.put("thisYear", yoyData.get(1));

            if (lastYearAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal yoyGrowth = thisYearAmount.subtract(lastYearAmount)
                        .divide(lastYearAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                yoyAnalysis.put("yoyGrowthRate", yoyGrowth.setScale(2, RoundingMode.HALF_UP));
            }
        }
        result.put("yoyAnalysis", yoyAnalysis);

        // 环比分析 - 按月对比
        String momSql;
        List<Map<String, Object>> momData;

        if (month != null) {
            // 指定月份与上月对比
            momSql = "SELECT DATE_FORMAT(create_time, '%Y-%m') as month, " +
                    "COUNT(*) as order_count, " +
                    "COALESCE(SUM(total_amount), 0) as total_amount " +
                    "FROM purchase_order " +
                    "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                    "AND DATE_FORMAT(create_time, '%Y-%m') IN (?, ?) " +
                    "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                    "ORDER BY month";

            String thisMonth = String.format("%d-%02d", year, month);
            String lastMonth;
            if (month == 1) {
                lastMonth = String.format("%d-12", year - 1);
            } else {
                lastMonth = String.format("%d-%02d", year, month - 1);
            }
            momData = jdbcTemplate.queryForList(momSql, thisMonth, lastMonth);
        } else {
            // 当前月份与上月对比
            momSql = "SELECT DATE_FORMAT(create_time, '%Y-%m') as month, " +
                    "COUNT(*) as order_count, " +
                    "COALESCE(SUM(total_amount), 0) as total_amount " +
                    "FROM purchase_order " +
                    "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                    "AND DATE_FORMAT(create_time, '%Y-%m') >= DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m') " +
                    "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                    "ORDER BY month";
            momData = jdbcTemplate.queryForList(momSql);
        }

        Map<String, Object> momAnalysis = new HashMap<>();
        if (momData.size() >= 2) {
            BigDecimal lastMonthAmount = (BigDecimal) momData.get(momData.size() - 2).get("total_amount");
            BigDecimal thisMonthAmount = (BigDecimal) momData.get(momData.size() - 1).get("total_amount");

            momAnalysis.put("lastMonth", momData.get(momData.size() - 2));
            momAnalysis.put("thisMonth", momData.get(momData.size() - 1));

            if (lastMonthAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal momGrowth = thisMonthAmount.subtract(lastMonthAmount)
                        .divide(lastMonthAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                momAnalysis.put("momGrowthRate", momGrowth.setScale(2, RoundingMode.HALF_UP));
            }
        }
        result.put("momAnalysis", momAnalysis);

        // 月度趋势
        String monthlyTrendSql = "SELECT DATE_FORMAT(create_time, '%Y-%m') as month, " +
                "COUNT(*) as order_count, " +
                "COALESCE(SUM(total_amount), 0) as total_amount, " +
                "COALESCE(AVG(total_amount), 0) as avg_amount " +
                "FROM purchase_order " +
                "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                "AND YEAR(create_time) = ? " +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                "ORDER BY month";
        List<Map<String, Object>> monthlyTrend = jdbcTemplate.queryForList(monthlyTrendSql, year);
        result.put("monthlyTrend", monthlyTrend);

        return result;
    }

    @Override
    public Map<String, Object> getSupplierConcentration() {
        Map<String, Object> result = new HashMap<>();

        // 按供应商统计采购金额
        String sql = "SELECT s.id, s.supplier_name, s.supplier_level, " +
                "COUNT(po.id) as order_count, " +
                "COALESCE(SUM(po.total_amount), 0) as total_amount " +
                "FROM supplier s " +
                "LEFT JOIN purchase_order po ON po.supplier_id = s.id AND po.deleted = 0 AND po.order_status IN (2,3,4,5) " +
                "WHERE s.deleted = 0 AND s.supplier_status = 4 " +
                "GROUP BY s.id, s.supplier_name, s.supplier_level " +
                "ORDER BY total_amount DESC";

        List<Map<String, Object>> supplierData = jdbcTemplate.queryForList(sql);

        // 计算总金额
        BigDecimal totalAmount = supplierData.stream()
                .map(m -> (BigDecimal) m.get("total_amount"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算每个供应商占比和累计占比
        List<Map<String, Object>> supplierWithShare = new ArrayList<>();
        BigDecimal cumulativeAmount = BigDecimal.ZERO;

        for (Map<String, Object> item : supplierData) {
            Map<String, Object> newItem = new HashMap<>(item);
            BigDecimal amount = (BigDecimal) item.get("total_amount");

            if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal share = amount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                newItem.put("share", share.setScale(2, RoundingMode.HALF_UP));

                cumulativeAmount = cumulativeAmount.add(amount);
                BigDecimal cumulativeShare = cumulativeAmount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                newItem.put("cumulativeShare", cumulativeShare.setScale(2, RoundingMode.HALF_UP));
            } else {
                newItem.put("share", BigDecimal.ZERO);
                newItem.put("cumulativeShare", BigDecimal.ZERO);
            }

            supplierWithShare.add(newItem);
        }

        result.put("supplierData", supplierWithShare);
        result.put("totalAmount", totalAmount);
        result.put("supplierCount", supplierWithShare.size());

        // 集中度指标
        Map<String, Object> concentration = new HashMap<>();

        // CR3 - 前三大供应商占比
        if (supplierWithShare.size() >= 3) {
            BigDecimal cr3 = BigDecimal.ZERO;
            for (int i = 0; i < Math.min(3, supplierWithShare.size()); i++) {
                cr3 = cr3.add((BigDecimal) supplierWithShare.get(i).get("share"));
            }
            concentration.put("cr3", cr3);
        }

        // CR5 - 前五大供应商占比
        if (supplierWithShare.size() >= 5) {
            BigDecimal cr5 = BigDecimal.ZERO;
            for (int i = 0; i < Math.min(5, supplierWithShare.size()); i++) {
                cr5 = cr5.add((BigDecimal) supplierWithShare.get(i).get("share"));
            }
            concentration.put("cr5", cr5);
        }

        // CR10 - 前十大供应商占比
        if (supplierWithShare.size() >= 10) {
            BigDecimal cr10 = BigDecimal.ZERO;
            for (int i = 0; i < Math.min(10, supplierWithShare.size()); i++) {
                cr10 = cr10.add((BigDecimal) supplierWithShare.get(i).get("share"));
            }
            concentration.put("cr10", cr10);
        }

        // HHI指数（赫芬达尔-赫希曼指数）
        BigDecimal hhi = BigDecimal.ZERO;
        for (Map<String, Object> item : supplierWithShare) {
            BigDecimal share = (BigDecimal) item.get("share");
            hhi = hhi.add(share.multiply(share));
        }
        concentration.put("hhi", hhi.setScale(2, RoundingMode.HALF_UP));

        // 集中度等级判定
        String concentrationLevel;
        BigDecimal cr3Value = (BigDecimal) concentration.getOrDefault("cr3", BigDecimal.ZERO);
        if (cr3Value.compareTo(new BigDecimal("75")) >= 0) {
            concentrationLevel = "极高集中";
        } else if (cr3Value.compareTo(new BigDecimal("50")) >= 0) {
            concentrationLevel = "高集中";
        } else if (cr3Value.compareTo(new BigDecimal("30")) >= 0) {
            concentrationLevel = "中度集中";
        } else {
            concentrationLevel = "低集中";
        }
        concentration.put("level", concentrationLevel);

        result.put("concentration", concentration);

        return result;
    }

    // ==================== 供应商分析 ====================

    @Override
    public Map<String, Object> getSupplierPerformanceRanking(Long categoryId, String periodValue, Integer limit) {
        Map<String, Object> result = new HashMap<>();

        if (limit == null) {
            limit = 20;
        }

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT s.id, s.supplier_name, s.supplier_code, s.supplier_level, " +
                "COALESCE(p.total_score, 0) as total_score, " +
                "COALESCE(p.quality_score, 0) as quality_score, " +
                "COALESCE(p.delivery_score, 0) as delivery_score, " +
                "COALESCE(p.price_score, 0) as price_score, " +
                "COALESCE(p.service_score, 0) as service_score, " +
                "COALESCE(p.ranking, 0) as ranking, " +
                "s.total_purchase_amount, s.total_order_count " +
                "FROM supplier s " +
                "LEFT JOIN supplier_performance p ON s.id = p.supplier_id ");

        List<Object> params = new ArrayList<>();

        if (periodValue != null && !periodValue.isEmpty()) {
            sqlBuilder.append("AND p.period_value = ? AND p.deleted = 0 ");
            params.add(periodValue);
        } else {
            // 获取最新周期
            String latestPeriodSql = "SELECT period_value FROM supplier_performance WHERE deleted = 0 ORDER BY create_time DESC LIMIT 1";
            List<Map<String, Object>> latestPeriods = jdbcTemplate.queryForList(latestPeriodSql);
            if (!latestPeriods.isEmpty()) {
                String latestPeriod = (String) latestPeriods.get(0).get("period_value");
                sqlBuilder.append("AND p.period_value = ? AND p.deleted = 0 ");
                params.add(latestPeriod);
            }
        }

        sqlBuilder.append("WHERE s.deleted = 0 AND s.supplier_status = 4 ");

        if (categoryId != null) {
            sqlBuilder.append("AND FIND_IN_SET(?, s.category_ids) > 0 ");
            params.add(categoryId);
        }

        sqlBuilder.append("ORDER BY p.total_score DESC LIMIT ?");
        params.add(limit);

        List<Map<String, Object>> rankingList = jdbcTemplate.queryForList(sqlBuilder.toString(), params.toArray());

        // 计算排名
        int rank = 1;
        for (Map<String, Object> item : rankingList) {
            item.put("rank", rank++);
        }

        result.put("rankingList", rankingList);
        result.put("periodValue", periodValue);
        result.put("categoryId", categoryId);

        // 统计信息
        Map<String, Object> stats = new HashMap<>();
        stats.put("avgScore", rankingList.stream()
                .map(m -> (BigDecimal) m.get("total_score"))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(rankingList.size()), 2, RoundingMode.HALF_UP));

        BigDecimal maxScore = rankingList.stream()
                .map(m -> (BigDecimal) m.get("total_score"))
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        stats.put("maxScore", maxScore);

        BigDecimal minScore = rankingList.stream()
                .map(m -> (BigDecimal) m.get("total_score"))
                .filter(Objects::nonNull)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        stats.put("minScore", minScore);

        result.put("stats", stats);

        return result;
    }

    @Override
    public Map<String, Object> getSupplierRiskDistribution() {
        Map<String, Object> result = new HashMap<>();

        // 按风险等级统计
        String levelSql = "SELECT r.risk_level, " +
                "CASE r.risk_level " +
                "WHEN 1 THEN '高风险' " +
                "WHEN 2 THEN '中风险' " +
                "WHEN 3 THEN '低风险' " +
                "END as level_name, " +
                "COUNT(DISTINCT r.supplier_id) as supplier_count, " +
                "COUNT(*) as risk_count " +
                "FROM supplier_risk r " +
                "WHERE r.deleted = 0 AND r.status = 0 " +
                "GROUP BY r.risk_level " +
                "ORDER BY r.risk_level";

        List<Map<String, Object>> levelDistribution = jdbcTemplate.queryForList(levelSql);
        result.put("levelDistribution", levelDistribution);

        // 按风险类型统计
        String typeSql = "SELECT r.risk_type, " +
                "CASE r.risk_type " +
                "WHEN 1 THEN '财务风险' " +
                "WHEN 2 THEN '交付风险' " +
                "WHEN 3 THEN '质量风险' " +
                "WHEN 4 THEN '合规风险' " +
                "END as type_name, " +
                "COUNT(DISTINCT r.supplier_id) as supplier_count, " +
                "COUNT(*) as risk_count " +
                "FROM supplier_risk r " +
                "WHERE r.deleted = 0 AND r.status = 0 " +
                "GROUP BY r.risk_type " +
                "ORDER BY risk_count DESC";

        List<Map<String, Object>> typeDistribution = jdbcTemplate.queryForList(typeSql);
        result.put("typeDistribution", typeDistribution);

        // 高风险供应商列表
        String highRiskSql = "SELECT s.id, s.supplier_name, s.supplier_code, " +
                "GROUP_CONCAT(DISTINCT CASE r.risk_type " +
                "WHEN 1 THEN '财务风险' " +
                "WHEN 2 THEN '交付风险' " +
                "WHEN 3 THEN '质量风险' " +
                "WHEN 4 THEN '合规风险' " +
                "END) as risk_types, " +
                "MAX(r.risk_level) as max_risk_level " +
                "FROM supplier s " +
                "INNER JOIN supplier_risk r ON r.supplier_id = s.id AND r.deleted = 0 AND r.status = 0 AND r.risk_level = 1 " +
                "WHERE s.deleted = 0 " +
                "GROUP BY s.id, s.supplier_name, s.supplier_code " +
                "ORDER BY max_risk_level, s.supplier_name " +
                "LIMIT 20";

        List<Map<String, Object>> highRiskSuppliers = jdbcTemplate.queryForList(highRiskSql);
        result.put("highRiskSuppliers", highRiskSuppliers);

        // 统计摘要
        String summarySql = "SELECT " +
                "COUNT(DISTINCT CASE WHEN risk_level = 1 THEN supplier_id END) as high_risk_count, " +
                "COUNT(DISTINCT CASE WHEN risk_level = 2 THEN supplier_id END) as medium_risk_count, " +
                "COUNT(DISTINCT CASE WHEN risk_level = 3 THEN supplier_id END) as low_risk_count, " +
                "COUNT(DISTINCT supplier_id) as total_risk_suppliers " +
                "FROM supplier_risk WHERE deleted = 0 AND status = 0";

        Map<String, Object> summary = jdbcTemplate.queryForMap(summarySql);
        result.put("summary", summary);

        return result;
    }

    @Override
    public Map<String, Object> getSupplierSupplyShare(Long categoryId) {
        Map<String, Object> result = new HashMap<>();

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT s.id, s.supplier_name, s.supplier_code, s.supplier_level, " +
                "COUNT(po.id) as order_count, " +
                "COALESCE(SUM(po.total_amount), 0) as total_amount, " +
                "COALESCE(SUM(poi.quantity), 0) as total_quantity " +
                "FROM supplier s " +
                "LEFT JOIN purchase_order po ON po.supplier_id = s.id AND po.deleted = 0 AND po.order_status IN (2,3,4,5) " +
                "LEFT JOIN purchase_order_item poi ON poi.order_id = po.id AND poi.deleted = 0 " +
                "WHERE s.deleted = 0 AND s.supplier_status = 4 ");

        List<Object> params = new ArrayList<>();

        if (categoryId != null) {
            sqlBuilder.append("AND FIND_IN_SET(?, s.category_ids) > 0 ");
            params.add(categoryId);
        }

        sqlBuilder.append("GROUP BY s.id, s.supplier_name, s.supplier_code, s.supplier_level " +
                "ORDER BY total_amount DESC");

        List<Map<String, Object>> supplierData = jdbcTemplate.queryForList(sqlBuilder.toString(), params.toArray());

        // 计算总金额
        BigDecimal totalAmount = supplierData.stream()
                .map(m -> (BigDecimal) m.get("total_amount"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算占比
        List<Map<String, Object>> supplierWithShare = new ArrayList<>();
        for (Map<String, Object> item : supplierData) {
            Map<String, Object> newItem = new HashMap<>(item);
            BigDecimal amount = (BigDecimal) item.get("total_amount");

            if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal share = amount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                newItem.put("share", share.setScale(2, RoundingMode.HALF_UP));
            } else {
                newItem.put("share", BigDecimal.ZERO);
            }

            supplierWithShare.add(newItem);
        }

        result.put("supplierData", supplierWithShare);
        result.put("totalAmount", totalAmount);
        result.put("supplierCount", supplierWithShare.size());
        result.put("categoryId", categoryId);

        // Top供应商（按采购金额）
        int topN = Math.min(10, supplierWithShare.size());
        result.put("topSuppliers", supplierWithShare.subList(0, topN));

        return result;
    }

    @Override
    public Map<String, Object> getSupplierCooperationTrend(Long supplierId, Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 12;
        }

        // 按月统计采购订单
        String sql = "SELECT DATE_FORMAT(create_time, '%Y-%m') as month, " +
                "COUNT(*) as order_count, " +
                "COALESCE(SUM(total_amount), 0) as total_amount " +
                "FROM purchase_order " +
                "WHERE deleted = 0 AND supplier_id = ? " +
                "AND create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                "ORDER BY month";

        List<Map<String, Object>> monthlyData = jdbcTemplate.queryForList(sql, supplierId, months);

        // 填充缺失月份
        List<Map<String, Object>> filledData = new ArrayList<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        Map<String, Map<String, Object>> dataMap = monthlyData.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("month"),
                        m -> m
                ));

        for (int i = months - 1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            String period = date.format(formatter);

            Map<String, Object> item = new HashMap<>();
            item.put("month", period);

            if (dataMap.containsKey(period)) {
                item.put("order_count", dataMap.get(period).get("order_count"));
                item.put("total_amount", dataMap.get(period).get("total_amount"));
            } else {
                item.put("order_count", 0);
                item.put("total_amount", BigDecimal.ZERO);
            }

            filledData.add(item);
        }

        result.put("monthlyData", filledData);

        // 供应商基本信息
        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier != null) {
            Map<String, Object> basicInfo = new HashMap<>();
            basicInfo.put("supplierName", supplier.getSupplierName());
            basicInfo.put("supplierCode", supplier.getSupplierCode());
            basicInfo.put("supplierLevel", supplier.getSupplierLevel());
            basicInfo.put("totalOrderCount", supplier.getTotalOrderCount());
            basicInfo.put("totalPurchaseAmount", supplier.getTotalPurchaseAmount());
            basicInfo.put("cooperationStartDate", supplier.getCooperationStartDate());
            basicInfo.put("lastCooperationDate", supplier.getLastCooperationDate());
            result.put("supplierInfo", basicInfo);
        }

        // 统计摘要
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalOrders", filledData.stream()
                .mapToLong(m -> ((Number) m.get("order_count")).longValue())
                .sum());
        summary.put("totalAmount", filledData.stream()
                .map(m -> (BigDecimal) m.get("total_amount"))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put("summary", summary);

        return result;
    }

    // ==================== 质量分析 ====================

    @Override
    public Map<String, Object> getQualityPassRateTrend(Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 12;
        }

        // 按月统计质检合格率
        String sql = "SELECT DATE_FORMAT(inspection_time, '%Y-%m') as month, " +
                "COUNT(*) as total_count, " +
                "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass_count, " +
                "SUM(CASE WHEN inspection_result = 2 THEN 1 ELSE 0 END) as fail_count, " +
                "SUM(CASE WHEN inspection_result = 3 THEN 1 ELSE 0 END) as conditional_count " +
                "FROM quality_inspection " +
                "WHERE deleted = 0 " +
                "AND inspection_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "GROUP BY DATE_FORMAT(inspection_time, '%Y-%m') " +
                "ORDER BY month";

        List<Map<String, Object>> trendData = jdbcTemplate.queryForList(sql, months);

        // 计算合格率
        List<Map<String, Object>> trendWithRate = new ArrayList<>();
        for (Map<String, Object> item : trendData) {
            Map<String, Object> newItem = new HashMap<>(item);
            Long totalCount = ((Number) item.get("total_count")).longValue();
            Long passCount = ((Number) item.get("pass_count")).longValue();

            if (totalCount > 0) {
                BigDecimal passRate = new BigDecimal(passCount)
                        .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                newItem.put("passRate", passRate.setScale(2, RoundingMode.HALF_UP));
            } else {
                newItem.put("passRate", BigDecimal.ZERO);
            }

            trendWithRate.add(newItem);
        }

        result.put("trendData", trendWithRate);

        // 填充缺失月份
        List<Map<String, Object>> filledData = fillMissingMonths(trendWithRate, months, "month");
        result.put("filledTrendData", filledData);

        // 总体合格率
        String overallSql = "SELECT " +
                "COUNT(*) as total_count, " +
                "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass_count " +
                "FROM quality_inspection " +
                "WHERE deleted = 0 " +
                "AND inspection_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH)";

        Map<String, Object> overall = jdbcTemplate.queryForMap(overallSql, months);
        Long totalCount = ((Number) overall.get("total_count")).longValue();
        Long passCount = ((Number) overall.get("pass_count")).longValue();

        if (totalCount > 0) {
            BigDecimal overallRate = new BigDecimal(passCount)
                    .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            overall.put("overallPassRate", overallRate.setScale(2, RoundingMode.HALF_UP));
        }
        result.put("overall", overall);

        return result;
    }

    @Override
    public Map<String, Object> getQualityDefectStats(Long supplierId, Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 12;
        }

        StringBuilder whereClause = new StringBuilder("WHERE deleted = 0 AND create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) ");
        List<Object> params = new ArrayList<>();
        params.add(months);

        if (supplierId != null) {
            whereClause.append("AND supplier_id = ? ");
            params.add(supplierId);
        }

        // 按投诉类型统计
        String typeSql = "SELECT complaint_type, " +
                "CASE complaint_type " +
                "WHEN 1 THEN '质量问题' " +
                "WHEN 2 THEN '包装问题' " +
                "WHEN 3 THEN '数量问题' " +
                "WHEN 4 THEN '其他' " +
                "END as type_name, " +
                "COUNT(*) as count " +
                "FROM quality_complaint " +
                whereClause.toString() +
                "GROUP BY complaint_type " +
                "ORDER BY count DESC";

        List<Map<String, Object>> typeStats = jdbcTemplate.queryForList(typeSql, params.toArray());
        result.put("typeStats", typeStats);

        // 按供应商统计（如果未指定供应商）
        if (supplierId == null) {
            String supplierSql = "SELECT s.id, s.supplier_name, " +
                    "COUNT(qc.id) as complaint_count, " +
                    "SUM(CASE WHEN qc.complaint_status IN (1, 2) THEN 1 ELSE 0 END) as pending_count " +
                    "FROM supplier s " +
                    "INNER JOIN quality_complaint qc ON qc.supplier_id = s.id AND qc.deleted = 0 " +
                    "AND qc.create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                    "WHERE s.deleted = 0 " +
                    "GROUP BY s.id, s.supplier_name " +
                    "ORDER BY complaint_count DESC " +
                    "LIMIT 20";

            List<Map<String, Object>> supplierStats = jdbcTemplate.queryForList(supplierSql, months);
            result.put("supplierStats", supplierStats);
        }

        // 按月统计趋势
        String trendSql = "SELECT DATE_FORMAT(create_time, '%Y-%m') as month, " +
                "COUNT(*) as complaint_count, " +
                "SUM(CASE WHEN complaint_status = 1 THEN 1 ELSE 0 END) as pending_count, " +
                "SUM(CASE WHEN complaint_status = 3 THEN 1 ELSE 0 END) as resolved_count " +
                "FROM quality_complaint " +
                whereClause.toString() +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                "ORDER BY month";

        List<Map<String, Object>> trendData = jdbcTemplate.queryForList(trendSql, params.toArray());
        result.put("trendData", trendData);

        // 汇总统计
        String summarySql = "SELECT " +
                "COUNT(*) as total_count, " +
                "SUM(CASE WHEN complaint_status = 1 THEN 1 ELSE 0 END) as pending_count, " +
                "SUM(CASE WHEN complaint_status = 2 THEN 1 ELSE 0 END) as processing_count, " +
                "SUM(CASE WHEN complaint_status = 3 THEN 1 ELSE 0 END) as resolved_count, " +
                "SUM(CASE WHEN complaint_status = 4 THEN 1 ELSE 0 END) as closed_count " +
                "FROM quality_complaint " +
                whereClause.toString();

        Map<String, Object> summary = jdbcTemplate.queryForMap(summarySql, params.toArray());
        result.put("summary", summary);

        // 不良率计算
        Long totalComplaints = ((Number) summary.get("total_count")).longValue();
        String orderCountSql = "SELECT COUNT(DISTINCT id) FROM purchase_order WHERE deleted = 0 " +
                "AND create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH)";
        if (supplierId != null) {
            orderCountSql += " AND supplier_id = " + supplierId;
        }
        Long totalOrders = jdbcTemplate.queryForObject(orderCountSql, Long.class, months);

        if (totalOrders > 0) {
            BigDecimal defectRate = new BigDecimal(totalComplaints)
                    .divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            result.put("defectRate", defectRate.setScale(2, RoundingMode.HALF_UP));
        }

        return result;
    }

    @Override
    public Map<String, Object> compareSupplierQuality(Long[] supplierIds) {
        Map<String, Object> result = new HashMap<>();

        if (supplierIds == null || supplierIds.length == 0) {
            return result;
        }

        List<Map<String, Object>> comparisonData = new ArrayList<>();

        for (Long supplierId : supplierIds) {
            Supplier supplier = supplierMapper.selectById(supplierId);
            if (supplier == null) {
                continue;
            }

            Map<String, Object> item = new HashMap<>();
            item.put("supplierId", supplierId);
            item.put("supplierName", supplier.getSupplierName());
            item.put("supplierCode", supplier.getSupplierCode());
            item.put("supplierLevel", supplier.getSupplierLevel());

            // 质检合格率
            String passRateSql = "SELECT " +
                    "COUNT(*) as total_count, " +
                    "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass_count " +
                    "FROM quality_inspection " +
                    "WHERE deleted = 0 AND supplier_id = ? " +
                    "AND inspection_time >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)";
            Map<String, Object> passRateData = jdbcTemplate.queryForMap(passRateSql, supplierId);

            Long totalCount = ((Number) passRateData.get("total_count")).longValue();
            Long passCount = ((Number) passRateData.get("pass_count")).longValue();

            if (totalCount > 0) {
                BigDecimal passRate = new BigDecimal(passCount)
                        .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                item.put("passRate", passRate.setScale(2, RoundingMode.HALF_UP));
            } else {
                item.put("passRate", BigDecimal.ZERO);
            }
            item.put("totalInspections", totalCount);

            // 客诉数量
            String complaintSql = "SELECT COUNT(*) FROM quality_complaint " +
                    "WHERE deleted = 0 AND supplier_id = ? " +
                    "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)";
            Long complaintCount = jdbcTemplate.queryForObject(complaintSql, Long.class, supplierId);
            item.put("complaintCount", complaintCount);

            // 获取最新绩效评分
            String performanceSql = "SELECT total_score, quality_score FROM supplier_performance " +
                    "WHERE deleted = 0 AND supplier_id = ? " +
                    "ORDER BY create_time DESC LIMIT 1";
            List<Map<String, Object>> performanceData = jdbcTemplate.queryForList(performanceSql, supplierId);
            if (!performanceData.isEmpty()) {
                item.put("totalScore", performanceData.get(0).get("total_score"));
                item.put("qualityScore", performanceData.get(0).get("quality_score"));
            } else {
                item.put("totalScore", BigDecimal.ZERO);
                item.put("qualityScore", BigDecimal.ZERO);
            }

            comparisonData.add(item);
        }

        result.put("comparisonData", comparisonData);

        // 排名
        List<Map<String, Object>> sortedByPassRate = new ArrayList<>(comparisonData);
        sortedByPassRate.sort((a, b) -> {
            BigDecimal rateA = (BigDecimal) a.get("passRate");
            BigDecimal rateB = (BigDecimal) b.get("passRate");
            return rateB.compareTo(rateA);
        });

        for (int i = 0; i < sortedByPassRate.size(); i++) {
            sortedByPassRate.get(i).put("passRateRank", i + 1);
        }

        result.put("rankedByPassRate", sortedByPassRate);

        return result;
    }

    // ==================== 综合看板 ====================

    @Override
    public Map<String, Object> getComprehensiveOverview() {
        Map<String, Object> result = new HashMap<>();

        LocalDate now = LocalDate.now();
        String thisMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String lastMonth = now.minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));
        int thisYear = now.getYear();

        // ===== 采购概览 =====
        Map<String, Object> purchaseOverview = new HashMap<>();

        // 总采购金额
        String totalAmountSql = "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order WHERE deleted = 0 AND order_status IN (2,3,4,5)";
        BigDecimal totalAmount = jdbcTemplate.queryForObject(totalAmountSql, BigDecimal.class);
        purchaseOverview.put("totalAmount", totalAmount);

        // 本月采购金额
        String monthlyAmountSql = "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order WHERE deleted = 0 AND order_status IN (2,3,4,5) AND DATE_FORMAT(create_time, '%Y-%m') = ?";
        BigDecimal thisMonthAmount = jdbcTemplate.queryForObject(monthlyAmountSql, BigDecimal.class, thisMonth);
        BigDecimal lastMonthAmount = jdbcTemplate.queryForObject(monthlyAmountSql, BigDecimal.class, lastMonth);
        purchaseOverview.put("thisMonthAmount", thisMonthAmount);
        purchaseOverview.put("lastMonthAmount", lastMonthAmount);

        // 环比增长
        if (lastMonthAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal momGrowth = thisMonthAmount.subtract(lastMonthAmount)
                    .divide(lastMonthAmount, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            purchaseOverview.put("momGrowth", momGrowth.setScale(2, RoundingMode.HALF_UP));
        }

        // 本年采购金额
        String yearlyAmountSql = "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order WHERE deleted = 0 AND order_status IN (2,3,4,5) AND YEAR(create_time) = ?";
        BigDecimal thisYearAmount = jdbcTemplate.queryForObject(yearlyAmountSql, BigDecimal.class, thisYear);
        purchaseOverview.put("thisYearAmount", thisYearAmount);

        // 订单数量统计
        String orderCountSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0";
        Long totalOrders = jdbcTemplate.queryForObject(orderCountSql, Long.class);
        purchaseOverview.put("totalOrders", totalOrders);

        String pendingOrdersSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0 AND order_status = 1";
        Long pendingOrders = jdbcTemplate.queryForObject(pendingOrdersSql, Long.class);
        purchaseOverview.put("pendingOrders", pendingOrders);

        result.put("purchaseOverview", purchaseOverview);

        // ===== 供应商概览 =====
        Map<String, Object> supplierOverview = new HashMap<>();

        String supplierCountSql = "SELECT COUNT(*) FROM supplier WHERE deleted = 0";
        Long totalSuppliers = jdbcTemplate.queryForObject(supplierCountSql, Long.class);
        supplierOverview.put("totalSuppliers", totalSuppliers);

        String qualifiedSuppliersSql = "SELECT COUNT(*) FROM supplier WHERE deleted = 0 AND supplier_status = 4";
        Long qualifiedSuppliers = jdbcTemplate.queryForObject(qualifiedSuppliersSql, Long.class);
        supplierOverview.put("qualifiedSuppliers", qualifiedSuppliers);

        String strategicSuppliersSql = "SELECT COUNT(*) FROM supplier WHERE deleted = 0 AND supplier_level = 1";
        Long strategicSuppliers = jdbcTemplate.queryForObject(strategicSuppliersSql, Long.class);
        supplierOverview.put("strategicSuppliers", strategicSuppliers);

        // 高风险供应商
        String highRiskSuppliersSql = "SELECT COUNT(DISTINCT supplier_id) FROM supplier_risk WHERE deleted = 0 AND status = 0 AND risk_level = 1";
        Long highRiskSuppliers = jdbcTemplate.queryForObject(highRiskSuppliersSql, Long.class);
        supplierOverview.put("highRiskSuppliers", highRiskSuppliers);

        result.put("supplierOverview", supplierOverview);

        // ===== 质量概览 =====
        Map<String, Object> qualityOverview = new HashMap<>();

        // 质检合格率
        String passRateSql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass " +
                "FROM quality_inspection WHERE deleted = 0 AND YEAR(inspection_time) = ?";
        Map<String, Object> passRateData = jdbcTemplate.queryForMap(passRateSql, thisYear);
        Long totalInspections = passRateData.get("total") != null ? ((Number) passRateData.get("total")).longValue() : 0L;
        Long passInspections = passRateData.get("pass") != null ? ((Number) passRateData.get("pass")).longValue() : 0L;

        qualityOverview.put("totalInspections", totalInspections);
        if (totalInspections > 0) {
            BigDecimal passRate = new BigDecimal(passInspections)
                    .divide(new BigDecimal(totalInspections), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            qualityOverview.put("passRate", passRate.setScale(2, RoundingMode.HALF_UP));
        } else {
            qualityOverview.put("passRate", BigDecimal.ZERO);
        }

        // 客诉统计
        String complaintSql = "SELECT COUNT(*) FROM quality_complaint WHERE deleted = 0";
        Long totalComplaints = jdbcTemplate.queryForObject(complaintSql, Long.class);
        qualityOverview.put("totalComplaints", totalComplaints);

        String pendingComplaintsSql = "SELECT COUNT(*) FROM quality_complaint WHERE deleted = 0 AND complaint_status IN (1, 2)";
        Long pendingComplaints = jdbcTemplate.queryForObject(pendingComplaintsSql, Long.class);
        qualityOverview.put("pendingComplaints", pendingComplaints);

        result.put("qualityOverview", qualityOverview);

        // ===== 合同概览 =====
        Map<String, Object> contractOverview = new HashMap<>();

        String contractCountSql = "SELECT COUNT(*) FROM contract WHERE deleted = 0";
        Long totalContracts = jdbcTemplate.queryForObject(contractCountSql, Long.class);
        contractOverview.put("totalContracts", totalContracts);

        String activeContractsSql = "SELECT COUNT(*) FROM contract WHERE deleted = 0 AND contract_status = 2";
        Long activeContracts = jdbcTemplate.queryForObject(activeContractsSql, Long.class);
        contractOverview.put("activeContracts", activeContracts);

        String expiringContractsSql = "SELECT COUNT(*) FROM contract WHERE deleted = 0 AND contract_status = 2 " +
                "AND end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 3 MONTH)";
        Long expiringContracts = jdbcTemplate.queryForObject(expiringContractsSql, Long.class);
        contractOverview.put("expiringContracts", expiringContracts);

        result.put("contractOverview", contractOverview);

        // ===== 待办事项统计 =====
        Map<String, Object> todoOverview = new HashMap<>();
        todoOverview.put("pendingOrders", pendingOrders);
        todoOverview.put("pendingComplaints", pendingComplaints);
        todoOverview.put("highRiskSuppliers", highRiskSuppliers);
        todoOverview.put("expiringContracts", expiringContracts);

        Long totalTodos = pendingOrders + pendingComplaints + highRiskSuppliers + expiringContracts;
        todoOverview.put("totalTodos", totalTodos);

        result.put("todoOverview", todoOverview);

        return result;
    }

    @Override
    public Map<String, Object> getKeyIndicatorTrend(Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 12;
        }

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        List<String> periods = new ArrayList<>();
        List<Map<String, Object>> indicatorData = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            String period = date.format(formatter);
            periods.add(period);

            Map<String, Object> item = new HashMap<>();
            item.put("period", period);

            // 采购金额
            String amountSql = "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order " +
                    "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                    "AND DATE_FORMAT(create_time, '%Y-%m') = ?";
            BigDecimal amount = jdbcTemplate.queryForObject(amountSql, BigDecimal.class, period);
            item.put("purchaseAmount", amount);

            // 订单数量
            String orderSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0 " +
                    "AND DATE_FORMAT(create_time, '%Y-%m') = ?";
            Long orderCount = jdbcTemplate.queryForObject(orderSql, Long.class, period);
            item.put("orderCount", orderCount);

            // 质检合格率
            String passRateSql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass " +
                    "FROM quality_inspection WHERE deleted = 0 " +
                    "AND DATE_FORMAT(inspection_time, '%Y-%m') = ?";
            Map<String, Object> passData = jdbcTemplate.queryForMap(passRateSql, period);
            Long total = ((Number) passData.get("total")).longValue();
            Long pass = ((Number) passData.get("pass")).longValue();

            if (total > 0) {
                BigDecimal passRate = new BigDecimal(pass)
                        .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                item.put("qualityPassRate", passRate.setScale(2, RoundingMode.HALF_UP));
            } else {
                item.put("qualityPassRate", BigDecimal.ZERO);
            }

            // 客诉数量
            String complaintSql = "SELECT COUNT(*) FROM quality_complaint WHERE deleted = 0 " +
                    "AND DATE_FORMAT(create_time, '%Y-%m') = ?";
            Long complaintCount = jdbcTemplate.queryForObject(complaintSql, Long.class, period);
            item.put("complaintCount", complaintCount);

            // 新增供应商数量
            String newSupplierSql = "SELECT COUNT(*) FROM supplier WHERE deleted = 0 " +
                    "AND DATE_FORMAT(create_time, '%Y-%m') = ?";
            Long newSupplierCount = jdbcTemplate.queryForObject(newSupplierSql, Long.class, period);
            item.put("newSupplierCount", newSupplierCount);

            indicatorData.add(item);
        }

        result.put("periods", periods);
        result.put("indicatorData", indicatorData);

        // 指标列表
        List<Map<String, Object>> indicators = new ArrayList<>();

        Map<String, Object> indicator1 = new HashMap<>();
        indicator1.put("key", "purchaseAmount");
        indicator1.put("name", "采购金额");
        indicator1.put("unit", "元");
        indicators.add(indicator1);

        Map<String, Object> indicator2 = new HashMap<>();
        indicator2.put("key", "orderCount");
        indicator2.put("name", "订单数量");
        indicator2.put("unit", "单");
        indicators.add(indicator2);

        Map<String, Object> indicator3 = new HashMap<>();
        indicator3.put("key", "qualityPassRate");
        indicator3.put("name", "质检合格率");
        indicator3.put("unit", "%");
        indicators.add(indicator3);

        Map<String, Object> indicator4 = new HashMap<>();
        indicator4.put("key", "complaintCount");
        indicator4.put("name", "客诉数量");
        indicator4.put("unit", "件");
        indicators.add(indicator4);

        Map<String, Object> indicator5 = new HashMap<>();
        indicator5.put("key", "newSupplierCount");
        indicator5.put("name", "新增供应商");
        indicator5.put("unit", "家");
        indicators.add(indicator5);

        result.put("indicators", indicators);

        return result;
    }

    // ==================== 高级数据分析 ====================

    @Override
    public Map<String, Object> getPurchaseForecast(Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 6;
        }

        // 获取历史月度采购数据
        String historySql = "SELECT DATE_FORMAT(create_time, '%Y-%m') as month, " +
                "COALESCE(SUM(total_amount), 0) as total_amount " +
                "FROM purchase_order " +
                "WHERE deleted = 0 AND order_status IN (2,3,4,5) " +
                "AND create_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
                "ORDER BY month";
        List<Map<String, Object>> historyData = jdbcTemplate.queryForList(historySql, months * 2);

        // 提取金额序列
        List<BigDecimal> amounts = new ArrayList<>();
        for (Map<String, Object> item : historyData) {
            BigDecimal amount = (BigDecimal) item.get("total_amount");
            amounts.add(amount != null ? amount : BigDecimal.ZERO);
        }

        // 移动平均法预测（3期移动平均）
        int windowSize = Math.min(3, amounts.size());
        List<Map<String, Object>> predictions = new ArrayList<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        // 历史数据
        for (Map<String, Object> item : historyData) {
            Map<String, Object> predItem = new HashMap<>();
            predItem.put("period", item.get("month"));
            predItem.put("amount", item.get("total_amount"));
            predItem.put("isPredicted", false);
            predictions.add(predItem);
        }

        // 预测未来N个月
        for (int i = 1; i <= months; i++) {
            Map<String, Object> predItem = new HashMap<>();
            LocalDate predictDate = now.plusMonths(i);
            predItem.put("period", predictDate.format(formatter));
            predItem.put("isPredicted", true);

            // 简单移动平均
            BigDecimal sum = BigDecimal.ZERO;
            int count = 0;
            int startIdx = Math.max(0, amounts.size() - windowSize);
            for (int j = startIdx; j < amounts.size(); j++) {
                sum = sum.add(amounts.get(j));
                count++;
            }

            if (count > 0) {
                BigDecimal predicted = sum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
                predItem.put("amount", predicted);
                predItem.put("confidence", "medium");

                // 置信区间：+/-15%
                BigDecimal upperBound = predicted.multiply(new BigDecimal("1.15")).setScale(2, RoundingMode.HALF_UP);
                BigDecimal lowerBound = predicted.multiply(new BigDecimal("0.85")).setScale(2, RoundingMode.HALF_UP);
                predItem.put("upperBound", upperBound);
                predItem.put("lowerBound", lowerBound);
            } else {
                predItem.put("amount", BigDecimal.ZERO);
                predItem.put("confidence", "low");
            }

            predictions.add(predItem);

            // 将预测值加入序列用于后续预测
            if (!predictions.isEmpty()) {
                amounts.add((BigDecimal) predItem.get("amount"));
            }
        }

        result.put("predictions", predictions);
        result.put("historyData", historyData);
        result.put("predictMonths", months);

        // 总采购额汇总
        BigDecimal totalHistorical = BigDecimal.ZERO;
        for (Map<String, Object> item : historyData) {
            BigDecimal amount = (BigDecimal) item.get("total_amount");
            if (amount != null) totalHistorical = totalHistorical.add(amount);
        }
        result.put("totalHistorical", totalHistorical);

        return result;
    }

    @Override
    public Map<String, Object> getAnomalyDetection() {
        Map<String, Object> result = new HashMap<>();

        // 获取所有合格供应商的绩效数据
        String performanceSql = "SELECT s.id, s.supplier_name, s.supplier_code, " +
                "COALESCE(p.total_score, 0) as total_score, " +
                "COALESCE(p.quality_score, 0) as quality_score, " +
                "COALESCE(p.delivery_score, 0) as delivery_score, " +
                "COALESCE(p.price_score, 0) as price_score " +
                "FROM supplier s " +
                "LEFT JOIN (SELECT supplier_id, total_score, quality_score, delivery_score, price_score " +
                "FROM supplier_performance WHERE deleted = 0 " +
                "AND id IN (SELECT MAX(id) FROM supplier_performance WHERE deleted = 0 GROUP BY supplier_id)) p " +
                "ON s.id = p.supplier_id " +
                "WHERE s.deleted = 0 AND s.supplier_status = 4";

        List<Map<String, Object>> supplierData = jdbcTemplate.queryForList(performanceSql);

        // 提取分数列表用于统计计算
        List<BigDecimal> scores = new ArrayList<>();
        for (Map<String, Object> item : supplierData) {
            BigDecimal score = (BigDecimal) item.get("total_score");
            if (score != null) {
                scores.add(score);
            }
        }

        // 计算统计量
        BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal mean = scores.isEmpty() ? BigDecimal.ZERO :
                sum.divide(new BigDecimal(scores.size()), 2, RoundingMode.HALF_UP);

        // 计算标准差
        BigDecimal varianceSum = BigDecimal.ZERO;
        for (BigDecimal score : scores) {
            BigDecimal diff = score.subtract(mean);
            varianceSum = varianceSum.add(diff.multiply(diff));
        }
        BigDecimal variance = scores.isEmpty() ? BigDecimal.ZERO :
                varianceSum.divide(new BigDecimal(scores.size()), 4, RoundingMode.HALF_UP);
        BigDecimal stdDev = new BigDecimal(Math.sqrt(variance.doubleValue())).setScale(2, RoundingMode.HALF_UP);

        // 异常检测：超过2个标准差为严重异常，超过1.5个标准差为一般异常
        BigDecimal upperBound2Sigma = mean.add(stdDev.multiply(new BigDecimal("2")));
        BigDecimal lowerBound2Sigma = mean.subtract(stdDev.multiply(new BigDecimal("2")));
        BigDecimal upperBound15Sigma = mean.add(stdDev.multiply(new BigDecimal("1.5")));
        BigDecimal lowerBound15Sigma = mean.subtract(stdDev.multiply(new BigDecimal("1.5")));

        List<Map<String, Object>> anomalies = new ArrayList<>();
        List<Map<String, Object>> warnings = new ArrayList<>();

        for (Map<String, Object> item : supplierData) {
            BigDecimal score = (BigDecimal) item.get("total_score");
            if (score == null) continue;

            if (score.compareTo(upperBound2Sigma) > 0 || score.compareTo(lowerBound2Sigma) < 0) {
                Map<String, Object> anomaly = new HashMap<>(item);
                anomaly.put("anomalyLevel", "严重异常");
                anomaly.put("deviation", score.subtract(mean).setScale(2, RoundingMode.HALF_UP));
                anomaly.put("deviationSigma", score.subtract(mean)
                        .divide(stdDev.compareTo(BigDecimal.ZERO) > 0 ? stdDev : BigDecimal.ONE, 2, RoundingMode.HALF_UP));
                anomaly.put("direction", score.compareTo(mean) > 0 ? "偏高" : "偏低");
                anomalies.add(anomaly);
            } else if (score.compareTo(upperBound15Sigma) > 0 || score.compareTo(lowerBound15Sigma) < 0) {
                Map<String, Object> warning = new HashMap<>(item);
                warning.put("anomalyLevel", "一般异常");
                warning.put("deviation", score.subtract(mean).setScale(2, RoundingMode.HALF_UP));
                warning.put("direction", score.compareTo(mean) > 0 ? "偏高" : "偏低");
                warnings.add(warning);
            }
        }

        result.put("statistics", Map.of(
                "mean", mean,
                "stdDev", stdDev,
                "upperBound", upperBound2Sigma,
                "lowerBound", lowerBound2Sigma,
                "sampleSize", scores.size()
        ));
        result.put("anomalies", anomalies);
        result.put("warnings", warnings);
        result.put("anomalyCount", anomalies.size());
        result.put("warningCount", warnings.size());
        result.put("totalAnalyzed", supplierData.size());

        return result;
    }

    @Override
    public Map<String, Object> getQualityTrend(Integer months) {
        Map<String, Object> result = new HashMap<>();

        if (months == null) {
            months = 12;
        }

        // 历史质量数据趋势
        String historySql = "SELECT DATE_FORMAT(qi.inspection_time, '%Y-%m') as month, " +
                "COUNT(*) as total_count, " +
                "SUM(CASE WHEN qi.inspection_result = 1 THEN 1 ELSE 0 END) as pass_count, " +
                "COUNT(DISTINCT qi.supplier_id) as supplier_count " +
                "FROM quality_inspection qi " +
                "WHERE qi.deleted = 0 " +
                "AND qi.inspection_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH) " +
                "GROUP BY DATE_FORMAT(qi.inspection_time, '%Y-%m') " +
                "ORDER BY month";
        List<Map<String, Object>> historyData = jdbcTemplate.queryForList(historySql, months);

        // 计算合格率并提取序列
        List<BigDecimal> passRates = new ArrayList<>();
        List<Map<String, Object>> trendData = new ArrayList<>();

        for (Map<String, Object> item : historyData) {
            Map<String, Object> trendItem = new HashMap<>();
            trendItem.put("period", item.get("month"));
            trendItem.put("totalCount", item.get("total_count"));

            Long totalCount = ((Number) item.get("total_count")).longValue();
            Long passCount = ((Number) item.get("pass_count")).longValue();

            BigDecimal passRate;
            if (totalCount > 0) {
                passRate = new BigDecimal(passCount)
                        .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
            } else {
                passRate = BigDecimal.ZERO;
            }

            trendItem.put("passRate", passRate.setScale(2, RoundingMode.HALF_UP));
            trendItem.put("passCount", passCount);
            trendData.add(trendItem);
            passRates.add(passRate);
        }

        // 预测未来3个月质量趋势（线性回归法）
        List<Map<String, Object>> predictions = new ArrayList<>();
        if (passRates.size() >= 3) {
            // 简单线性回归
            int n = passRates.size();
            double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

            for (int i = 0; i < n; i++) {
                sumX += i;
                sumY += passRates.get(i).doubleValue();
                sumXY += i * passRates.get(i).doubleValue();
                sumX2 += i * i;
            }

            double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
            double intercept = (sumY - slope * sumX) / n;

            // 预测未来3个月
            LocalDate now = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

            for (int i = 0; i < 3; i++) {
                Map<String, Object> predItem = new HashMap<>();
                LocalDate predictDate = now.plusMonths(i + 1);
                predItem.put("period", predictDate.format(formatter));
                predItem.put("isPredicted", true);

                double predicted = intercept + slope * (n + i);
                if (predicted > 100) predicted = 100;
                if (predicted < 0) predicted = 0;

                predItem.put("passRate", new BigDecimal(predicted).setScale(2, RoundingMode.HALF_UP));
                predictions.add(predItem);
            }

            result.put("trendDirection", slope >= 0 ? "上升" : "下降");
            result.put("trendSlope", new BigDecimal(slope).setScale(4, RoundingMode.HALF_UP));
        } else {
            result.put("trendDirection", "数据不足");
            result.put("trendSlope", BigDecimal.ZERO);
        }

        result.put("historyData", trendData);
        result.put("predictions", predictions);

        // 总体质量统计
        String overallSql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN inspection_result = 1 THEN 1 ELSE 0 END) as pass " +
                "FROM quality_inspection WHERE deleted = 0 " +
                "AND inspection_time >= DATE_SUB(CURDATE(), INTERVAL ? MONTH)";
        Map<String, Object> overall = jdbcTemplate.queryForMap(overallSql, months);
        Long total = ((Number) overall.get("total")).longValue();
        Long pass = ((Number) overall.get("pass")).longValue();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalInspections", total);
        summary.put("passInspections", pass);
        if (total > 0) {
            BigDecimal overallRate = new BigDecimal(pass)
                    .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            summary.put("overallPassRate", overallRate.setScale(2, RoundingMode.HALF_UP));
        }
        result.put("summary", summary);

        return result;
    }

    // ==================== 私有方法 ====================

    private List<Map<String, Object>> fillMissingMonths(List<Map<String, Object>> data, int months, String periodKey) {
        List<Map<String, Object>> filledData = new ArrayList<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        Map<String, Map<String, Object>> dataMap = data.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get(periodKey),
                        m -> m
                ));

        for (int i = months - 1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            String period = date.format(formatter);

            if (dataMap.containsKey(period)) {
                filledData.add(dataMap.get(period));
            } else {
                Map<String, Object> item = new HashMap<>();
                item.put(periodKey, period);
                item.put("total_count", 0);
                item.put("pass_count", 0);
                item.put("fail_count", 0);
                item.put("conditional_count", 0);
                item.put("passRate", BigDecimal.ZERO);
                filledData.add(item);
            }
        }

        return filledData;
    }
}
