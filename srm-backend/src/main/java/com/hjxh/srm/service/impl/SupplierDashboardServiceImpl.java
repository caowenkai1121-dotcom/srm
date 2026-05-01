package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.SupplierDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 供应商全景视图服务实现
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class SupplierDashboardServiceImpl implements SupplierDashboardService {

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private SupplierCategoryMapper categoryMapper;

    @Autowired
    private SupplierPerformanceMapper performanceMapper;

    @Autowired
    private SupplierRiskMapper riskMapper;

    @Autowired
    private SupplierContactMapper contactMapper;

    @Autowired
    private SupplierQualificationMapper qualificationMapper;

    @Autowired
    private SupplierMaterialMapper materialMapper;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private SupplierAttachmentMapper attachmentMapper;

    @Autowired
    private SupplierEvaluationResultMapper evaluationResultMapper;

    @Autowired
    private SupplierProfileTagMapper profileTagMapper;

    @Autowired
    private SupplierLifecycleMapper lifecycleMapper;

    @Autowired
    private SupplierAlertRecordMapper alertRecordMapper;

    @Override
    public Map<String, Object> getPanorama(Long supplierId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 基础信息
            Supplier supplier = supplierMapper.selectById(supplierId);
            if (supplier == null) {
                return result;
            }
            result.put("basic", supplier);

            // 联系人列表
            try {
                List<SupplierContact> contacts = contactMapper.selectList(
                    new LambdaQueryWrapper<SupplierContact>()
                        .eq(SupplierContact::getSupplierId, supplierId)
                        .eq(SupplierContact::getDeleted, 0)
                );
                result.put("contacts", contacts);
            } catch (Exception e) {
                result.put("contacts", Collections.emptyList());
            }

            // 资质信息
            try {
                List<SupplierQualification> qualifications = qualificationMapper.selectList(
                    new LambdaQueryWrapper<SupplierQualification>()
                        .eq(SupplierQualification::getSupplierId, supplierId)
                        .eq(SupplierQualification::getDeleted, 0)
                );
                result.put("qualifications", qualifications);
            } catch (Exception e) {
                result.put("qualifications", Collections.emptyList());
            }

            // 供应物料
            try {
                List<SupplierMaterial> materials = materialMapper.selectList(
                    new LambdaQueryWrapper<SupplierMaterial>()
                        .eq(SupplierMaterial::getSupplierId, supplierId)
                        .eq(SupplierMaterial::getDeleted, 0)
                );
                result.put("materials", materials);
            } catch (Exception e) {
                result.put("materials", Collections.emptyList());
            }

            // 附件列表
            try {
                List<SupplierAttachment> attachments = attachmentMapper.selectList(
                    new LambdaQueryWrapper<SupplierAttachment>()
                        .eq(SupplierAttachment::getSupplierId, supplierId)
                        .eq(SupplierAttachment::getDeleted, 0)
                );
                result.put("attachments", attachments);
            } catch (Exception e) {
                result.put("attachments", Collections.emptyList());
            }

            // 最新绩效
            try {
                SupplierPerformance latestPerformance = performanceMapper.selectOne(
                    new LambdaQueryWrapper<SupplierPerformance>()
                        .eq(SupplierPerformance::getSupplierId, supplierId)
                        .eq(SupplierPerformance::getDeleted, 0)
                        .orderByDesc(SupplierPerformance::getCreateTime)
                        .last("LIMIT 1")
                );
                result.put("latestPerformance", latestPerformance);
            } catch (Exception e) {
                result.put("latestPerformance", null);
            }

            // 风险信息
            try {
                List<SupplierRisk> risks = riskMapper.selectList(
                    new LambdaQueryWrapper<SupplierRisk>()
                        .eq(SupplierRisk::getSupplierId, supplierId)
                        .eq(SupplierRisk::getDeleted, 0)
                        .orderByDesc(SupplierRisk::getCreateTime)
                );
                result.put("risks", risks);
            } catch (Exception e) {
                result.put("risks", Collections.emptyList());
            }

            // 画像标签
            try {
                List<SupplierProfileTag> tags = profileTagMapper.selectList(
                    new LambdaQueryWrapper<SupplierProfileTag>()
                        .eq(SupplierProfileTag::getSupplierId, supplierId)
                );
                result.put("profileTags", tags);
            } catch (Exception e) {
                result.put("profileTags", Collections.emptyList());
            }

            // 计算综合指标
            Map<String, Object> indicators = new HashMap<>();
            indicators.put("compositeScore", supplier.getCompositeScore() != null ? supplier.getCompositeScore() : BigDecimal.ZERO);
            indicators.put("riskScore", supplier.getRiskScore() != null ? supplier.getRiskScore() : 50);
            indicators.put("activityLevel", supplier.getActivityLevel() != null ? supplier.getActivityLevel() : 3);
            indicators.put("orderCount", supplier.getTotalOrderCount() != null ? supplier.getTotalOrderCount() : 0);
            indicators.put("purchaseAmount", supplier.getTotalPurchaseAmount() != null ? supplier.getTotalPurchaseAmount() : BigDecimal.ZERO);
            result.put("indicators", indicators);

        } catch (Exception e) {
            // 记录错误但返回已有数据
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();

        // 供应商总数
        Long totalCount = supplierMapper.selectCount(
            new LambdaQueryWrapper<Supplier>().eq(Supplier::getDeleted, 0)
        );
        result.put("totalCount", totalCount);

        // 合格供应商数
        Long qualifiedCount = supplierMapper.selectCount(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .eq(Supplier::getSupplierStatus, 4)
        );
        result.put("qualifiedCount", qualifiedCount);

        // 战略供应商数
        Long strategicCount = supplierMapper.selectCount(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .eq(Supplier::getSupplierLevel, 1)
        );
        result.put("strategicCount", strategicCount);

        // 核心供应商数
        Long coreCount = supplierMapper.selectCount(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .eq(Supplier::getSupplierLevel, 2)
        );
        result.put("coreCount", coreCount);

        // VIP供应商数
        Long vipCount = supplierMapper.selectCount(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .eq(Supplier::getIsVip, 1)
        );
        result.put("vipCount", vipCount);

        // 本月新增
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        Long newThisMonth = supplierMapper.selectCount(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .ge(Supplier::getCreateTime, monthStart)
        );
        result.put("newThisMonth", newThisMonth);

        // 高风险供应商数
        Long highRiskCount = riskMapper.selectCount(
            new LambdaQueryWrapper<SupplierRisk>()
                .eq(SupplierRisk::getRiskLevel, 1)
                .eq(SupplierRisk::getStatus, 0)
                .eq(SupplierRisk::getDeleted, 0)
        );
        result.put("highRiskCount", highRiskCount);

        return result;
    }

    @Override
    public Map<String, Object> getRiskDistribution() {
        Map<String, Object> result = new HashMap<>();

        // 按风险等级统计
        List<Map<String, Object>> levelDistribution = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            final int level = i;
            Long count = riskMapper.selectCount(
                new LambdaQueryWrapper<SupplierRisk>()
                    .eq(SupplierRisk::getRiskLevel, level)
                    .eq(SupplierRisk::getStatus, 0)
                    .eq(SupplierRisk::getDeleted, 0)
            );
            Map<String, Object> item = new HashMap<>();
            item.put("level", level);
            item.put("levelName", level == 1 ? "高风险" : (level == 2 ? "中风险" : "低风险"));
            item.put("count", count);
            levelDistribution.add(item);
        }
        result.put("levelDistribution", levelDistribution);

        // 按风险类型统计
        List<Map<String, Object>> typeDistribution = new ArrayList<>();
        String[] types = {"财务风险", "交付风险", "质量风险", "合规风险"};
        for (int i = 1; i <= 4; i++) {
            final int type = i;
            Long count = riskMapper.selectCount(
                new LambdaQueryWrapper<SupplierRisk>()
                    .eq(SupplierRisk::getRiskType, type)
                    .eq(SupplierRisk::getStatus, 0)
                    .eq(SupplierRisk::getDeleted, 0)
            );
            Map<String, Object> item = new HashMap<>();
            item.put("type", type);
            item.put("typeName", types[i - 1]);
            item.put("count", count);
            typeDistribution.add(item);
        }
        result.put("typeDistribution", typeDistribution);

        return result;
    }

    @Override
    public Map<String, Object> getLevelDistribution() {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> distribution = new ArrayList<>();
        String[] levelNames = {"战略供应商", "核心供应商", "一般供应商", "受限供应商"};

        for (int i = 1; i <= 4; i++) {
            final int level = i;
            Long count = supplierMapper.selectCount(
                new LambdaQueryWrapper<Supplier>()
                    .eq(Supplier::getDeleted, 0)
                    .eq(Supplier::getSupplierLevel, level)
            );
            Map<String, Object> item = new HashMap<>();
            item.put("level", level);
            item.put("levelName", levelNames[i - 1]);
            item.put("count", count);
            distribution.add(item);
        }
        result.put("distribution", distribution);

        return result;
    }

    @Override
    public Map<String, Object> getCategoryDistribution() {
        Map<String, Object> result = new HashMap<>();

        // 获取所有分类
        List<SupplierCategory> categories = categoryMapper.selectList(
            new LambdaQueryWrapper<SupplierCategory>()
                .eq(SupplierCategory::getDeleted, 0)
                .eq(SupplierCategory::getStatus, 1)
        );

        List<Map<String, Object>> distribution = new ArrayList<>();
        for (SupplierCategory category : categories) {
            // 统计该分类下的供应商数量
            Long count = supplierMapper.selectCount(
                new LambdaQueryWrapper<Supplier>()
                    .eq(Supplier::getDeleted, 0)
                    .like(Supplier::getCategoryIds, category.getId())
            );
            Map<String, Object> item = new HashMap<>();
            item.put("categoryId", category.getId());
            item.put("categoryName", category.getCategoryName());
            item.put("count", count);
            distribution.add(item);
        }
        result.put("distribution", distribution);

        return result;
    }

    @Override
    public Map<String, Object> getPerformanceTrend(Long supplierId, Integer months) {
        Map<String, Object> result = new HashMap<>();

        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusMonths(months);

            List<SupplierPerformance> performances = performanceMapper.selectList(
                new LambdaQueryWrapper<SupplierPerformance>()
                    .eq(SupplierPerformance::getSupplierId, supplierId)
                    .eq(SupplierPerformance::getDeleted, 0)
                    .ge(SupplierPerformance::getCreateTime, startDate.atStartOfDay())
                    .orderByAsc(SupplierPerformance::getCreateTime)
            );

            List<String> periods = new ArrayList<>();
            List<BigDecimal> totalScores = new ArrayList<>();
            List<BigDecimal> qualityScores = new ArrayList<>();
            List<BigDecimal> deliveryScores = new ArrayList<>();
            List<BigDecimal> priceScores = new ArrayList<>();
            List<BigDecimal> serviceScores = new ArrayList<>();

            if (performances != null) {
                for (SupplierPerformance p : performances) {
                    periods.add(p.getPeriodValue());
                    totalScores.add(p.getTotalScore() != null ? p.getTotalScore() : BigDecimal.ZERO);
                    qualityScores.add(p.getQualityScore() != null ? p.getQualityScore() : BigDecimal.ZERO);
                    deliveryScores.add(p.getDeliveryScore() != null ? p.getDeliveryScore() : BigDecimal.ZERO);
                    priceScores.add(p.getPriceScore() != null ? p.getPriceScore() : BigDecimal.ZERO);
                    serviceScores.add(p.getServiceScore() != null ? p.getServiceScore() : BigDecimal.ZERO);
                }
            }

            result.put("periods", periods);
            result.put("totalScores", totalScores);
            result.put("qualityScores", qualityScores);
            result.put("deliveryScores", deliveryScores);
            result.put("priceScores", priceScores);
            result.put("serviceScores", serviceScores);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("periods", Collections.emptyList());
            result.put("totalScores", Collections.emptyList());
            result.put("qualityScores", Collections.emptyList());
            result.put("deliveryScores", Collections.emptyList());
            result.put("priceScores", Collections.emptyList());
            result.put("serviceScores", Collections.emptyList());
        }

        return result;
    }

    @Override
    public Map<String, Object> getPurchaseStats(Long supplierId) {
        Map<String, Object> result = new HashMap<>();

        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier != null) {
            result.put("totalAmount", supplier.getTotalPurchaseAmount());
            result.put("orderCount", supplier.getTotalOrderCount());
            result.put("cooperationStartDate", supplier.getCooperationStartDate());
            result.put("lastCooperationDate", supplier.getLastCooperationDate());
        }

        // 按月份统计近12个月采购金额
        List<Map<String, Object>> monthlyStats = new ArrayList<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = 11; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            String period = month.format(formatter);
            // 这里简化处理，实际应该查询订单表
            Map<String, Object> stat = new HashMap<>();
            stat.put("period", period);
            stat.put("amount", BigDecimal.ZERO);
            monthlyStats.add(stat);
        }
        result.put("monthlyStats", monthlyStats);

        return result;
    }

    @Override
    public Map<String, Object> getCooperationHistory(Long supplierId, Integer limit) {
        Map<String, Object> result = new HashMap<>();

        // 获取采购订单历史
        List<PurchaseOrder> orders = purchaseOrderMapper.selectList(
            new LambdaQueryWrapper<PurchaseOrder>()
                .eq(PurchaseOrder::getSupplierId, supplierId)
                .eq(PurchaseOrder::getDeleted, 0)
                .orderByDesc(PurchaseOrder::getCreateTime)
                .last("LIMIT " + limit)
        );
        result.put("orders", orders);

        return result;
    }

    @Override
    public Map<String, Object> getProfile(Long supplierId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取画像标签，按类型分组
            List<SupplierProfileTag> tags = profileTagMapper.selectList(
                new LambdaQueryWrapper<SupplierProfileTag>()
                    .eq(SupplierProfileTag::getSupplierId, supplierId)
            );

            Map<String, List<SupplierProfileTag>> groupedTags = tags.stream()
                .collect(Collectors.groupingBy(SupplierProfileTag::getTagType));

            result.put("abilityTags", groupedTags.getOrDefault("ability", Collections.emptyList()));
            result.put("riskTags", groupedTags.getOrDefault("risk", Collections.emptyList()));
            result.put("qualityTags", groupedTags.getOrDefault("quality", Collections.emptyList()));
            result.put("deliveryTags", groupedTags.getOrDefault("delivery", Collections.emptyList()));
        } catch (Exception e) {
            result.put("abilityTags", Collections.emptyList());
            result.put("riskTags", Collections.emptyList());
            result.put("qualityTags", Collections.emptyList());
            result.put("deliveryTags", Collections.emptyList());
        }

        return result;
    }

    @Override
    public Map<String, Object> getAlertSummary(Long supplierId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 待处理预警数量
            Long pendingCount = alertRecordMapper.selectCount(
                new LambdaQueryWrapper<SupplierAlertRecord>()
                    .eq(SupplierAlertRecord::getSupplierId, supplierId)
                    .eq(SupplierAlertRecord::getStatus, 0)
            );
            result.put("pendingCount", pendingCount);

            // 按预警类型统计
            List<Map<String, Object>> typeSummary = new ArrayList<>();
            String[] types = {"qualification_expire", "performance_decline", "delivery_delay", "quality_issue", "no_cooperation"};

            for (String type : types) {
                Long count = alertRecordMapper.selectCount(
                    new LambdaQueryWrapper<SupplierAlertRecord>()
                        .eq(SupplierAlertRecord::getSupplierId, supplierId)
                        .eq(SupplierAlertRecord::getAlertType, type)
                        .eq(SupplierAlertRecord::getStatus, 0)
                );
                Map<String, Object> item = new HashMap<>();
                item.put("type", type);
                item.put("count", count);
                typeSummary.add(item);
            }
            result.put("typeSummary", typeSummary);
        } catch (Exception e) {
            result.put("pendingCount", 0);
            result.put("typeSummary", Collections.emptyList());
        }

        return result;
    }

    @Override
    public Map<String, Object> getLifecycleTimeline(Long supplierId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<SupplierLifecycle> lifecycles = lifecycleMapper.selectList(
                new LambdaQueryWrapper<SupplierLifecycle>()
                    .eq(SupplierLifecycle::getSupplierId, supplierId)
                    .orderByAsc(SupplierLifecycle::getOperateTime)
            );
            result.put("timeline", lifecycles != null ? lifecycles : Collections.emptyList());
        } catch (Exception e) {
            e.printStackTrace();
            result.put("timeline", Collections.emptyList());
        }

        return result;
    }

    @Override
    public Map<String, Object> compareSuppliers(Long[] supplierIds) {
        Map<String, Object> result = new HashMap<>();

        if (supplierIds == null || supplierIds.length == 0) {
            return result;
        }

        List<Map<String, Object>> suppliers = new ArrayList<>();

        for (Long id : supplierIds) {
            Supplier supplier = supplierMapper.selectById(id);
            if (supplier != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", supplier.getId());
                item.put("name", supplier.getSupplierName());
                item.put("level", supplier.getSupplierLevel());
                item.put("compositeScore", supplier.getCompositeScore());
                item.put("riskScore", supplier.getRiskScore());
                item.put("totalPurchaseAmount", supplier.getTotalPurchaseAmount());
                item.put("totalOrderCount", supplier.getTotalOrderCount());
                suppliers.add(item);
            }
        }

        result.put("suppliers", suppliers);
        return result;
    }

    @Override
    public Map<String, Object> getRecommendList(Long categoryId, String keyword, Integer limit) {
        Map<String, Object> result = new HashMap<>();

        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<Supplier>()
            .eq(Supplier::getDeleted, 0)
            .eq(Supplier::getStatus, 1)
            .in(Supplier::getSupplierStatus, Arrays.asList(2, 4)); // 准入或合格状态

        if (categoryId != null) {
            wrapper.like(Supplier::getCategoryIds, categoryId);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Supplier::getSupplierName, keyword);
        }

        // 按综合评分排序
        wrapper.orderByDesc(Supplier::getCompositeScore);
        wrapper.last("LIMIT " + limit);

        List<Supplier> suppliers = supplierMapper.selectList(wrapper);
        result.put("list", suppliers);

        return result;
    }

    @Override
    public Map<String, Object> getScoreDetail(Long supplierId, String periodValue) {
        Map<String, Object> result = new HashMap<>();

        // 获取最新绩效记录
        LambdaQueryWrapper<SupplierPerformance> wrapper = new LambdaQueryWrapper<SupplierPerformance>()
            .eq(SupplierPerformance::getSupplierId, supplierId)
            .eq(SupplierPerformance::getDeleted, 0);

        if (periodValue != null && !periodValue.isEmpty()) {
            wrapper.eq(SupplierPerformance::getPeriodValue, periodValue);
        }

        wrapper.orderByDesc(SupplierPerformance::getCreateTime).last("LIMIT 1");

        SupplierPerformance performance = performanceMapper.selectOne(wrapper);
        result.put("performance", performance);

        return result;
    }
}
