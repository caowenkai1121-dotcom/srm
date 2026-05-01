package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.SupplierRiskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 供应商风险预警服务实现
 */
@Slf4j
@Service
public class SupplierRiskServiceImpl extends ServiceImpl<SupplierRiskMapper, SupplierRisk> implements SupplierRiskService {

    @Resource
    private SupplierRiskMapper supplierRiskMapper;

    @Resource
    private SupplierRiskAlertMapper riskAlertMapper;

    @Resource
    private SupplierRiskRuleMapper riskRuleMapper;

    @Resource
    private SupplierMapper supplierMapper;

    @Resource
    private SupplierQualificationMapper qualificationMapper;

    @Override
    public PageResult<SupplierRisk> getRiskList(String supplierName, Integer riskLevel, Integer riskType, Integer page, Integer pageSize) {
        List<SupplierRisk> allRecords = supplierRiskMapper.selectRiskWithSupplier(supplierName, riskLevel, riskType);

        int total = allRecords.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<SupplierRisk> pageRecords = fromIndex < total ? allRecords.subList(fromIndex, toIndex) : List.of();

        return new PageResult<>((long) total, pageRecords);
    }

    @Override
    public Map<String, Object> getRiskOverview() {
        Map<String, Object> overview = new HashMap<>();

        // 高风险数量（未处理的）
        long highCount = count(new LambdaQueryWrapper<SupplierRisk>()
                .eq(SupplierRisk::getRiskLevel, 1)
                .eq(SupplierRisk::getHandleStatus, 0)
                .eq(SupplierRisk::getDeleted, 0));

        // 中风险数量（未处理的）
        long mediumCount = count(new LambdaQueryWrapper<SupplierRisk>()
                .eq(SupplierRisk::getRiskLevel, 2)
                .eq(SupplierRisk::getHandleStatus, 0)
                .eq(SupplierRisk::getDeleted, 0));

        // 低风险数量（未处理的）
        long lowCount = count(new LambdaQueryWrapper<SupplierRisk>()
                .eq(SupplierRisk::getRiskLevel, 3)
                .eq(SupplierRisk::getHandleStatus, 0)
                .eq(SupplierRisk::getDeleted, 0));

        // 总监控数量
        long totalCount = count(new LambdaQueryWrapper<SupplierRisk>()
                .eq(SupplierRisk::getDeleted, 0));

        overview.put("highCount", highCount);
        overview.put("mediumCount", mediumCount);
        overview.put("lowCount", lowCount);
        overview.put("totalCount", totalCount);

        return overview;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRisk(SupplierRisk risk) {
        risk.setHandleStatus(0);
        if (risk.getRiskScore() == null) {
            risk.setRiskScore(calculateRiskScore(risk.getRiskLevel()));
        }
        save(risk);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processRisk(Long id, String processType, String processContent) {
        SupplierRisk risk = getById(id);
        if (risk == null) {
            throw new BusinessException("风险预警不存在");
        }
        risk.setHandleStatus(2);
        risk.setProcessType(processType);
        risk.setHandleResult(processContent);
        risk.setHandleTime(LocalDateTime.now());
        updateById(risk);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ignoreRisk(Long id) {
        SupplierRisk risk = getById(id);
        if (risk == null) {
            throw new BusinessException("风险预警不存在");
        }
        risk.setHandleStatus(3);
        risk.setHandleTime(LocalDateTime.now());
        updateById(risk);
    }

    @Override
    public SupplierRisk getRiskDetail(Long id) {
        SupplierRisk risk = supplierRiskMapper.selectRiskDetailById(id);
        if (risk == null) {
            throw new BusinessException("风险预警不存在");
        }
        return risk;
    }

    // ==================== 风险规则配置相关 ====================

    @Override
    public List<SupplierRiskRule> getEnabledRiskRules() {
        return riskRuleMapper.selectList(
                new LambdaQueryWrapper<SupplierRiskRule>()
                        .eq(SupplierRiskRule::getIsEnabled, 1)
                        .eq(SupplierRiskRule::getDeleted, 0)
                        .orderByAsc(SupplierRiskRule::getRiskType)
                        .orderByAsc(SupplierRiskRule::getRiskLevel)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initDefaultRiskRules() {
        // 检查是否已初始化
        Long count = riskRuleMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskRule>()
                        .eq(SupplierRiskRule::getDeleted, 0)
        );
        if (count > 0) {
            log.info("风险规则已存在，跳过初始化");
            return;
        }

        List<SupplierRiskRule> defaultRules = new ArrayList<>();

        // 资质到期风险规则
        defaultRules.add(createRule("资质即将到期（30天内）", "QUAL_EXPIRY_30", 1, 2,
                "expiry_days <= 30 AND expiry_days > 0", "30", "资质将在30天内到期，请及时处理"));
        defaultRules.add(createRule("资质已过期", "QUAL_EXPIRED", 1, 1,
                "expiry_days <= 0", "0", "资质已过期，请立即处理"));
        defaultRules.add(createRule("资质即将到期（7天内）", "QUAL_EXPIRY_7", 1, 1,
                "expiry_days <= 7 AND expiry_days > 0", "7", "资质将在7天内到期，紧急处理"));

        // 交付风险规则
        defaultRules.add(createRule("交付延迟预警", "DELIVERY_DELAY", 2, 2,
                "delivery_delay_days > 3", "3", "交付延迟超过3天"));
        defaultRules.add(createRule("交付严重延迟", "DELIVERY_SERIOUS_DELAY", 2, 1,
                "delivery_delay_days > 7", "7", "交付延迟超过7天，严重影响生产"));
        defaultRules.add(createRule("订单取消率高", "ORDER_CANCEL_RATE_HIGH", 2, 2,
                "cancel_rate > 0.1", "0.1", "订单取消率超过10%"));

        // 质量风险规则
        defaultRules.add(createRule("质量合格率低", "QUALITY_PASS_RATE_LOW", 3, 2,
                "pass_rate < 0.95", "0.95", "质量合格率低于95%"));
        defaultRules.add(createRule("质量合格率严重偏低", "QUALITY_PASS_RATE_CRITICAL", 3, 1,
                "pass_rate < 0.9", "0.9", "质量合格率低于90%，存在严重质量问题"));
        defaultRules.add(createRule("退货率高", "RETURN_RATE_HIGH", 3, 2,
                "return_rate > 0.05", "0.05", "退货率超过5%"));

        // 财务风险规则
        defaultRules.add(createRule("注册资本偏低", "FINANCE_CAPITAL_LOW", 4, 3,
                "registered_capital < 100", "100", "注册资本低于100万"));
        defaultRules.add(createRule("长期未合作", "FINANCE_NO_COOP", 4, 2,
                "no_coop_months > 6", "6", "超过6个月无合作记录"));

        // 合规风险规则
        defaultRules.add(createRule("新供应商待审批", "COMPLIANCE_PENDING_APPROVAL", 5, 3,
                "pending_approval_days > 7", "7", "新供应商注册超过7天未审批"));
        defaultRules.add(createRule("黑名单供应商", "COMPLIANCE_BLACKLIST", 5, 1,
                "in_blacklist = 1", "1", "供应商已被列入黑名单"));

        for (SupplierRiskRule rule : defaultRules) {
            riskRuleMapper.insert(rule);
        }

        log.info("初始化默认风险规则完成，共{}条", defaultRules.size());
    }

    private SupplierRiskRule createRule(String ruleName, String ruleCode, Integer riskType, Integer riskLevel,
                                         String ruleExpression, String thresholdValue, String description) {
        SupplierRiskRule rule = new SupplierRiskRule();
        rule.setRuleName(ruleName);
        rule.setRuleCode(ruleCode);
        rule.setRiskType(riskType);
        rule.setRiskLevel(riskLevel);
        rule.setRuleExpression(ruleExpression);
        rule.setThresholdValue(thresholdValue);
        rule.setDescription(description);
        rule.setIsEnabled(1);
        rule.setCreateTime(LocalDateTime.now());
        rule.setCreateBy("system");
        rule.setDeleted(0);
        return rule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int executeRiskScanByRule(SupplierRiskRule rule) {
        int alertCount = 0;
        String ruleCode = rule.getRuleCode();

        switch (ruleCode) {
            case "QUAL_EXPIRY_30":
            case "QUAL_EXPIRY_7":
            case "QUAL_EXPIRED":
                alertCount = scanQualificationExpiry(rule);
                break;
            case "DELIVERY_DELAY":
            case "DELIVERY_SERIOUS_DELAY":
                alertCount = scanDeliveryRisk(rule);
                break;
            case "ORDER_CANCEL_RATE_HIGH":
                alertCount = scanOrderCancelRate(rule);
                break;
            case "QUALITY_PASS_RATE_LOW":
            case "QUALITY_PASS_RATE_CRITICAL":
                alertCount = scanQualityPassRate(rule);
                break;
            case "RETURN_RATE_HIGH":
                alertCount = scanReturnRate(rule);
                break;
            case "FINANCE_CAPITAL_LOW":
                alertCount = scanFinanceCapital(rule);
                break;
            case "FINANCE_NO_COOP":
                alertCount = scanNoCooperation(rule);
                break;
            case "COMPLIANCE_PENDING_APPROVAL":
                alertCount = scanPendingApproval(rule);
                break;
            case "COMPLIANCE_BLACKLIST":
                alertCount = scanBlacklist(rule);
                break;
            default:
                log.warn("未知的风险规则编码：{}", ruleCode);
        }

        return alertCount;
    }

    // ==================== 风险预警记录相关 ====================

    @Override
    public PageResult<SupplierRiskAlert> getAlertList(String supplierName, Integer riskLevel, Integer riskType, Integer alertStatus, Integer page, Integer pageSize) {
        Page<SupplierRiskAlert> pageParam = new Page<>(page, pageSize);
        IPage<SupplierRiskAlert> result = riskAlertMapper.selectAlertWithSupplier(pageParam, supplierName, riskLevel, riskType, alertStatus);
        return PageResult.of(result);
    }

    @Override
    public SupplierRiskAlert getAlertDetail(Long id) {
        SupplierRiskAlert alert = riskAlertMapper.selectAlertDetailById(id);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }
        return alert;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processAlert(Long id, String processType, String handleResult, Long handlerId, String handlerName) {
        SupplierRiskAlert alert = riskAlertMapper.selectById(id);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }

        alert.setAlertStatus(2); // 已处理
        alert.setProcessType(processType);
        alert.setHandleResult(handleResult);
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandlerId(handlerId);
        alert.setHandlerName(handlerName);

        riskAlertMapper.updateById(alert);

        // 更新供应商风险评分
        updateSupplierRiskScore(alert.getSupplierId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ignoreAlert(Long id, Long handlerId, String handlerName) {
        SupplierRiskAlert alert = riskAlertMapper.selectById(id);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }

        alert.setAlertStatus(3); // 已忽略
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandlerId(handlerId);
        alert.setHandlerName(handlerName);
        alert.setHandleResult("已忽略");

        riskAlertMapper.updateById(alert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchProcessAlerts(List<Long> ids, String processType, String handleResult, Long handlerId, String handlerName) {
        for (Long id : ids) {
            try {
                processAlert(id, processType, handleResult, handlerId, handlerName);
            } catch (Exception e) {
                log.error("批量处理预警失败，ID: {}", id, e);
            }
        }
    }

    // ==================== 风险通知相关 ====================

    @Override
    public void sendRiskNotification(SupplierRiskAlert alert) {
        // 这里可以集成邮件、短信、站内信等通知方式
        // 目前先标记为已发送
        log.info("发送风险预警通知：供应商ID={}, 预警标题={}", alert.getSupplierId(), alert.getAlertTitle());

        // 更新通知状态
        riskAlertMapper.update(null, new LambdaUpdateWrapper<SupplierRiskAlert>()
                .eq(SupplierRiskAlert::getId, alert.getId())
                .set(SupplierRiskAlert::getNotificationSent, 1)
                .set(SupplierRiskAlert::getNotificationTime, LocalDateTime.now())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int sendPendingNotifications() {
        List<SupplierRiskAlert> pendingAlerts = riskAlertMapper.selectPendingNotifications();
        int sentCount = 0;

        for (SupplierRiskAlert alert : pendingAlerts) {
            try {
                sendRiskNotification(alert);
                sentCount++;
            } catch (Exception e) {
                log.error("发送预警通知失败，ID: {}", alert.getId(), e);
            }
        }

        log.info("发送待发送通知完成，共发送{}条", sentCount);
        return sentCount;
    }

    // ==================== 风险画像相关 ====================

    @Override
    public Map<String, Object> getSupplierRiskProfile(Long supplierId) {
        Map<String, Object> profile = riskAlertMapper.selectSupplierRiskProfile(supplierId);
        if (profile == null || profile.isEmpty()) {
            throw new BusinessException("供应商不存在");
        }

        // 计算风险等级
        Integer riskScore = (Integer) profile.get("riskScore");
        if (riskScore == null) {
            riskScore = calculateSupplierRiskScore(supplierId);
            profile.put("riskScore", riskScore);
        }

        String riskLevel = getRiskLevelName(riskScore);
        profile.put("riskLevel", riskLevel);

        return profile;
    }

    @Override
    public List<Map<String, Object>> getSupplierAlertStats(Long supplierId) {
        return riskAlertMapper.selectSupplierAlertStats(supplierId);
    }

    @Override
    public Integer calculateSupplierRiskScore(Long supplierId) {
        int score = 0;

        // 统计未处理的预警
        Long highCount = riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getSupplierId, supplierId)
                        .eq(SupplierRiskAlert::getRiskLevel, 1)
                        .in(SupplierRiskAlert::getAlertStatus, 0, 1)
                        .eq(SupplierRiskAlert::getDeleted, 0)
        );
        Long mediumCount = riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getSupplierId, supplierId)
                        .eq(SupplierRiskAlert::getRiskLevel, 2)
                        .in(SupplierRiskAlert::getAlertStatus, 0, 1)
                        .eq(SupplierRiskAlert::getDeleted, 0)
        );
        Long lowCount = riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getSupplierId, supplierId)
                        .eq(SupplierRiskAlert::getRiskLevel, 3)
                        .in(SupplierRiskAlert::getAlertStatus, 0, 1)
                        .eq(SupplierRiskAlert::getDeleted, 0)
        );

        // 高风险每个+20分，中风险每个+10分，低风险每个+5分
        score += highCount * 20;
        score += mediumCount * 10;
        score += lowCount * 5;

        // 检查资质过期情况
        Long expiredQualCount = qualificationMapper.selectCount(
                new LambdaQueryWrapper<SupplierQualification>()
                        .eq(SupplierQualification::getSupplierId, supplierId)
                        .lt(SupplierQualification::getExpiryDate, java.time.LocalDate.now())
                        .eq(SupplierQualification::getDeleted, 0)
        );
        score += expiredQualCount * 15;

        // 基础分50分
        score = Math.min(100, 50 + score);

        return score;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSupplierRiskScore(Long supplierId) {
        Integer riskScore = calculateSupplierRiskScore(supplierId);

        supplierMapper.update(null, new LambdaUpdateWrapper<Supplier>()
                .eq(Supplier::getId, supplierId)
                .set(Supplier::getRiskScore, riskScore)
                .set(Supplier::getUpdateTime, LocalDateTime.now())
        );

        log.info("更新供应商风险评分：ID={}, score={}", supplierId, riskScore);
    }

    // ==================== 风险处理跟踪相关 ====================

    @Override
    public PageResult<Map<String, Object>> getRiskHandlingList(Integer page, Integer pageSize) {
        Page<SupplierRiskAlert> pageParam = new Page<>(page, pageSize);
        IPage<SupplierRiskAlert> result = riskAlertMapper.selectAlertWithSupplier(pageParam, null, null, null, null);

        List<Map<String, Object>> handlingList = new ArrayList<>();
        for (SupplierRiskAlert alert : result.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", alert.getId());
            item.put("supplierId", alert.getSupplierId());
            item.put("supplierName", alert.getSupplierName());
            item.put("alertTitle", alert.getAlertTitle());
            item.put("riskTypeName", alert.getRiskTypeName());
            item.put("riskLevelName", alert.getRiskLevelName());
            item.put("alertStatusName", alert.getAlertStatusName());
            item.put("alertTime", alert.getAlertTime());
            item.put("handleTime", alert.getHandleTime());
            item.put("handlerName", alert.getHandlerName());
            item.put("handleResult", alert.getHandleResult());
            item.put("processType", alert.getProcessType());
            handlingList.add(item);
        }

        return PageResult.of(handlingList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public Map<String, Object> getRiskHandlingStats() {
        Map<String, Object> stats = new HashMap<>();

        // 待处理数量
        Long pendingCount = riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getAlertStatus, 0)
                        .eq(SupplierRiskAlert::getDeleted, 0)
        );

        // 处理中数量
        Long processingCount = riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getAlertStatus, 1)
                        .eq(SupplierRiskAlert::getDeleted, 0)
        );

        // 已处理数量
        Long processedCount = riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getAlertStatus, 2)
                        .eq(SupplierRiskAlert::getDeleted, 0)
        );

        // 已忽略数量
        Long ignoredCount = riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getAlertStatus, 3)
                        .eq(SupplierRiskAlert::getDeleted, 0)
        );

        // 平均处理时长（小时）
        Double avgHandleTime = calculateAvgHandleTime();

        stats.put("pendingCount", pendingCount);
        stats.put("processingCount", processingCount);
        stats.put("processedCount", processedCount);
        stats.put("ignoredCount", ignoredCount);
        stats.put("avgHandleTime", avgHandleTime);

        return stats;
    }

    // ==================== 私有方法 ====================

    private Integer calculateRiskScore(Integer riskLevel) {
        if (riskLevel == null) return 50;
        switch (riskLevel) {
            case 1: return 80;
            case 2: return 50;
            case 3: return 20;
            default: return 50;
        }
    }

    private String getRiskLevelName(Integer riskScore) {
        if (riskScore == null) return "未知";
        if (riskScore >= 80) return "高风险";
        if (riskScore >= 50) return "中风险";
        return "低风险";
    }

    private Double calculateAvgHandleTime() {
        // 简化实现，实际应该从数据库计算
        return 24.0; // 默认24小时
    }

    // ==================== 风险扫描具体实现 ====================

    private int scanQualificationExpiry(SupplierRiskRule rule) {
        int count = 0;
        String ruleCode = rule.getRuleCode();
        int days = Integer.parseInt(rule.getThresholdValue());

        java.time.LocalDate startDate;
        java.time.LocalDate endDate = java.time.LocalDate.now().plusDays(days);

        if (ruleCode.equals("QUAL_EXPIRED")) {
            // 已过期
            startDate = null;
            endDate = java.time.LocalDate.now().minusDays(1);
        } else {
            startDate = java.time.LocalDate.now();
        }

        LambdaQueryWrapper<SupplierQualification> wrapper = new LambdaQueryWrapper<SupplierQualification>()
                .eq(SupplierQualification::getDeleted, 0)
                .isNotNull(SupplierQualification::getExpiryDate);

        if (startDate != null) {
            wrapper.between(SupplierQualification::getExpiryDate, startDate, endDate);
        } else {
            wrapper.lt(SupplierQualification::getExpiryDate, java.time.LocalDate.now());
        }

        List<SupplierQualification> qualifications = qualificationMapper.selectList(wrapper);

        for (SupplierQualification qual : qualifications) {
            if (!hasActiveAlert(qual.getSupplierId(), 1, "资质到期：" + qual.getQualificationName())) {
                createAlert(qual.getSupplierId(), 1, rule.getRiskLevel(),
                        "资质到期预警：" + qual.getQualificationName(),
                        "资质【" + qual.getQualificationName() + "】将于" + qual.getExpiryDate() + "到期，请及时处理。",
                        rule.getId(), "auto");
                count++;
            }
        }

        return count;
    }

    private int scanDeliveryRisk(SupplierRiskRule rule) {
        // 交付风险扫描 - 需要根据实际业务数据实现
        log.info("执行交付风险扫描：{}", rule.getRuleName());
        return 0;
    }

    private int scanOrderCancelRate(SupplierRiskRule rule) {
        // 订单取消率扫描 - 需要根据实际业务数据实现
        log.info("执行订单取消率扫描：{}", rule.getRuleName());
        return 0;
    }

    private int scanQualityPassRate(SupplierRiskRule rule) {
        // 质量合格率扫描 - 需要根据实际业务数据实现
        log.info("执行质量合格率扫描：{}", rule.getRuleName());
        return 0;
    }

    private int scanReturnRate(SupplierRiskRule rule) {
        // 退货率扫描 - 需要根据实际业务数据实现
        log.info("执行退货率扫描：{}", rule.getRuleName());
        return 0;
    }

    private int scanFinanceCapital(SupplierRiskRule rule) {
        // 注册资本扫描
        int count = 0;
        double threshold = Double.parseDouble(rule.getThresholdValue());

        List<Supplier> suppliers = supplierMapper.selectList(
                new LambdaQueryWrapper<Supplier>()
                        .eq(Supplier::getDeleted, 0)
                        .lt(Supplier::getRegisteredCapital, threshold)
                        .isNotNull(Supplier::getRegisteredCapital)
        );

        for (Supplier supplier : suppliers) {
            if (!hasActiveAlert(supplier.getId(), 4, "注册资本偏低")) {
                createAlert(supplier.getId(), 4, rule.getRiskLevel(),
                        "注册资本偏低预警",
                        "供应商【" + supplier.getSupplierName() + "】注册资本为" + supplier.getRegisteredCapital() + "万元，低于阈值" + threshold + "万元。",
                        rule.getId(), "auto");
                count++;
            }
        }

        return count;
    }

    private int scanNoCooperation(SupplierRiskRule rule) {
        int count = 0;
        int months = Integer.parseInt(rule.getThresholdValue());
        java.time.LocalDate thresholdDate = java.time.LocalDate.now().minusMonths(months);

        List<Supplier> suppliers = supplierMapper.selectList(
                new LambdaQueryWrapper<Supplier>()
                        .eq(Supplier::getDeleted, 0)
                        .eq(Supplier::getSupplierStatus, 4) // 合格供应商
                        .isNotNull(Supplier::getLastCooperationDate)
                        .lt(Supplier::getLastCooperationDate, thresholdDate)
        );

        for (Supplier supplier : suppliers) {
            if (!hasActiveAlert(supplier.getId(), 4, "长期未合作")) {
                long noCoopMonths = java.time.temporal.ChronoUnit.MONTHS.between(
                        supplier.getLastCooperationDate(), java.time.LocalDate.now());
                createAlert(supplier.getId(), 4, rule.getRiskLevel(),
                        "长期未合作预警",
                        "供应商【" + supplier.getSupplierName() + "】已" + noCoopMonths + "个月无合作记录，最后合作日期：" + supplier.getLastCooperationDate(),
                        rule.getId(), "auto");
                count++;
            }
        }

        return count;
    }

    private int scanPendingApproval(SupplierRiskRule rule) {
        int count = 0;
        int days = Integer.parseInt(rule.getThresholdValue());
        LocalDateTime thresholdTime = LocalDateTime.now().minusDays(days);

        List<Supplier> suppliers = supplierMapper.selectList(
                new LambdaQueryWrapper<Supplier>()
                        .eq(Supplier::getDeleted, 0)
                        .eq(Supplier::getSupplierStatus, 1) // 注册状态
                        .eq(Supplier::getApproveStatus, 0) // 待提交审批
                        .lt(Supplier::getCreateTime, thresholdTime)
        );

        for (Supplier supplier : suppliers) {
            if (!hasActiveAlert(supplier.getId(), 5, "待审批")) {
                createAlert(supplier.getId(), 5, rule.getRiskLevel(),
                        "新供应商待审批预警",
                        "新供应商【" + supplier.getSupplierName() + "】注册已超过" + days + "天，仍未提交审批，请及时处理。",
                        rule.getId(), "auto");
                count++;
            }
        }

        return count;
    }

    private int scanBlacklist(SupplierRiskRule rule) {
        // 黑名单供应商扫描 - 需要根据实际业务数据实现
        log.info("执行黑名单扫描：{}", rule.getRuleName());
        return 0;
    }

    private boolean hasActiveAlert(Long supplierId, Integer riskType, String keyword) {
        return riskAlertMapper.selectCount(
                new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getSupplierId, supplierId)
                        .eq(SupplierRiskAlert::getRiskType, riskType)
                        .like(SupplierRiskAlert::getAlertContent, keyword)
                        .in(SupplierRiskAlert::getAlertStatus, 0, 1) // 待处理或处理中
                        .eq(SupplierRiskAlert::getDeleted, 0)
        ) > 0;
    }

    private void createAlert(Long supplierId, Integer riskType, Integer riskLevel, String title, String content, Long ruleId, String source) {
        SupplierRiskAlert alert = new SupplierRiskAlert();
        alert.setSupplierId(supplierId);
        alert.setRiskType(riskType);
        alert.setRiskLevel(riskLevel);
        alert.setRiskScore(calculateRiskScore(riskLevel));
        alert.setAlertTitle(title);
        alert.setAlertContent(content);
        alert.setRuleId(ruleId);
        alert.setAlertSource(source);
        alert.setAlertStatus(0);
        alert.setNotificationSent(0);
        alert.setAlertTime(LocalDateTime.now());
        alert.setCreateTime(LocalDateTime.now());
        alert.setCreateBy("system");
        alert.setDeleted(0);

        riskAlertMapper.insert(alert);
        log.info("创建风险预警：供应商ID={}, 类型={}, 标题={}", supplierId, riskType, title);
    }
}
