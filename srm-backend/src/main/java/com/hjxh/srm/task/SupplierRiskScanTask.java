package com.hjxh.srm.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.entity.Supplier;
import com.hjxh.srm.entity.SupplierBlacklist;
import com.hjxh.srm.entity.SupplierQualification;
import com.hjxh.srm.entity.SupplierRiskAlert;
import com.hjxh.srm.entity.SupplierRiskRule;
import com.hjxh.srm.mapper.SupplierBlacklistMapper;
import com.hjxh.srm.mapper.SupplierMapper;
import com.hjxh.srm.mapper.SupplierQualificationMapper;
import com.hjxh.srm.mapper.SupplierRiskAlertMapper;
import com.hjxh.srm.mapper.SupplierRiskMapper;
import com.hjxh.srm.mapper.SupplierRiskRuleMapper;
import com.hjxh.srm.service.SupplierRiskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 供应商风险自动扫描定时任务
 *
 * @author hjxh
 * @date 2024
 */
@Slf4j
@Component
public class SupplierRiskScanTask {

    @Resource
    private SupplierMapper supplierMapper;

    @Resource
    private SupplierQualificationMapper qualificationMapper;

    @Resource
    private SupplierRiskMapper riskMapper;

    @Resource
    private SupplierRiskRuleMapper riskRuleMapper;

    @Resource
    private SupplierRiskAlertMapper riskAlertMapper;

    @Resource
    private SupplierBlacklistMapper blacklistMapper;

    @Resource
    private SupplierRiskService riskService;

    /**
     * 每天凌晨1点执行风险扫描
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void scanSupplierRisks() {
        log.info("========== 开始执行供应商风险扫描 ==========");

        int riskCount = 0;

        try {
            // 1. 扫描资质到期风险
            riskCount += scanQualificationExpiring();

            // 2. 扫描资质已过期风险
            riskCount += scanQualificationExpired();

            // 3. 扫描长期未合作供应商
            riskCount += scanNoCooperation();

            // 4. 扫描高风险供应商
            riskCount += scanHighRiskSuppliers();

            // 5. 扫描待审批供应商
            riskCount += scanPendingApproval();

            // 6. 扫描黑名单供应商
            riskCount += scanBlacklistedSuppliers();

            // 7. 根据风险规则扫描
            riskCount += scanByRiskRules();

            // 8. 发送待发送的通知
            int sentCount = riskService.sendPendingNotifications();

            log.info("========== 供应商风险扫描完成，共发现 {} 个风险，发送 {} 条通知 ==========", riskCount, sentCount);
        } catch (Exception e) {
            log.error("风险扫描任务执行失败", e);
        }
    }

    /**
     * 手动触发风险扫描
     */
    public int manualScan() {
        log.info("手动触发供应商风险扫描");
        int riskCount = 0;

        riskCount += scanQualificationExpiring();
        riskCount += scanQualificationExpired();
        riskCount += scanNoCooperation();
        riskCount += scanHighRiskSuppliers();
        riskCount += scanPendingApproval();
        riskCount += scanBlacklistedSuppliers();
        riskCount += scanByRiskRules();

        // 发送通知
        riskService.sendPendingNotifications();

        return riskCount;
    }

    /**
     * 执行基于风险规则的扫描
     */
    public int scanByRiskRules() {
        int count = 0;

        List<SupplierRiskRule> enabledRules = riskService.getEnabledRiskRules();
        for (SupplierRiskRule rule : enabledRules) {
            try {
                count += riskService.executeRiskScanByRule(rule);
            } catch (Exception e) {
                log.error("执行风险规则扫描失败：{}", rule.getRuleName(), e);
            }
        }

        return count;
    }

    /**
     * 扫描资质即将到期风险（30天内）
     */
    private int scanQualificationExpiring() {
        LocalDate today = LocalDate.now();
        LocalDate warningDate30 = today.plusDays(30);
        LocalDate warningDate7 = today.plusDays(7);

        // 30天内即将到期（不包括7天内）
        List<SupplierQualification> expiring30 = qualificationMapper.selectList(
            new LambdaQueryWrapper<SupplierQualification>()
                .eq(SupplierQualification::getDeleted, 0)
                .isNotNull(SupplierQualification::getExpiryDate)
                .between(SupplierQualification::getExpiryDate, warningDate7, warningDate30)
        );

        // 7天内即将到期（高风险）
        List<SupplierQualification> expiring7 = qualificationMapper.selectList(
            new LambdaQueryWrapper<SupplierQualification>()
                .eq(SupplierQualification::getDeleted, 0)
                .isNotNull(SupplierQualification::getExpiryDate)
                .between(SupplierQualification::getExpiryDate, today, warningDate7)
        );

        int count = 0;

        // 处理30天内到期（中风险）
        for (SupplierQualification qual : expiring30) {
            if (!hasActiveAlert(qual.getSupplierId(), 1, "资质即将到期")) {
                createAlert(qual.getSupplierId(), 1, 2,
                    "资质即将到期预警",
                    "资质【" + qual.getQualificationName() + "】将于" + qual.getExpiryDate() + "到期（30天内），请及时安排续期。",
                    "QUAL_EXPIRY_30");
                count++;
                log.info("发现资质即将到期风险：供应商ID={}, 资质={}", qual.getSupplierId(), qual.getQualificationName());
            }
        }

        // 处理7天内到期（高风险）
        for (SupplierQualification qual : expiring7) {
            if (!hasActiveAlert(qual.getSupplierId(), 1, "资质即将到期")) {
                createAlert(qual.getSupplierId(), 1, 1,
                    "资质即将到期紧急预警",
                    "资质【" + qual.getQualificationName() + "】将于" + qual.getExpiryDate() + "到期（7天内），请立即处理！",
                    "QUAL_EXPIRY_7");
                count++;
                log.info("发现资质即将到期紧急风险：供应商ID={}, 资质={}", qual.getSupplierId(), qual.getQualificationName());
            }
        }

        return count;
    }

    /**
     * 扫描资质已过期风险
     */
    private int scanQualificationExpired() {
        LocalDate today = LocalDate.now();

        List<SupplierQualification> expired = qualificationMapper.selectList(
            new LambdaQueryWrapper<SupplierQualification>()
                .eq(SupplierQualification::getDeleted, 0)
                .isNotNull(SupplierQualification::getExpiryDate)
                .lt(SupplierQualification::getExpiryDate, today)
        );

        int count = 0;
        for (SupplierQualification qual : expired) {
            if (!hasActiveAlert(qual.getSupplierId(), 1, "资质已过期")) {
                long expiredDays = ChronoUnit.DAYS.between(qual.getExpiryDate(), today);
                createAlert(qual.getSupplierId(), 1, 1,
                    "资质已过期预警",
                    "资质【" + qual.getQualificationName() + "】已于" + qual.getExpiryDate() + "过期，已过期" + expiredDays + "天，请立即处理！",
                    "QUAL_EXPIRED");
                count++;
                log.info("发现资质已过期风险：供应商ID={}, 资质={}, 过期天数={}", qual.getSupplierId(), qual.getQualificationName(), expiredDays);
            }
        }

        return count;
    }

    /**
     * 扫描长期未合作供应商
     */
    private int scanNoCooperation() {
        // 超过6个月无合作的合格供应商
        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);

        List<Supplier> suppliers = supplierMapper.selectList(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .eq(Supplier::getSupplierStatus, 4) // 合格供应商
                .isNotNull(Supplier::getLastCooperationDate)
                .lt(Supplier::getLastCooperationDate, sixMonthsAgo)
        );

        int count = 0;
        for (Supplier supplier : suppliers) {
            if (!hasActiveAlert(supplier.getId(), 4, "合作中断")) {
                long months = ChronoUnit.MONTHS.between(supplier.getLastCooperationDate(), LocalDate.now());
                createAlert(supplier.getId(), 4, 2,
                    "长期未合作预警",
                    "供应商【" + supplier.getSupplierName() + "】已" + months + "个月无合作记录，最后合作日期：" + supplier.getLastCooperationDate() + "，请关注供应商状态。",
                    "NO_COOP");
                count++;
                log.info("发现长期未合作风险：供应商ID={}, 名称={}, 中断月数={}", supplier.getId(), supplier.getSupplierName(), months);
            }
        }

        return count;
    }

    /**
     * 扫描高风险供应商
     */
    private int scanHighRiskSuppliers() {
        // 查询风险评分高于80的供应商
        List<Supplier> highRiskSuppliers = supplierMapper.selectList(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .ge(Supplier::getRiskScore, 80)
                .isNotNull(Supplier::getRiskScore)
        );

        int count = 0;
        for (Supplier supplier : highRiskSuppliers) {
            if (!hasActiveAlert(supplier.getId(), 4, "高风险供应商")) {
                // 统计该供应商未处理的预警数量
                Long alertCount = riskAlertMapper.selectCount(
                    new LambdaQueryWrapper<SupplierRiskAlert>()
                        .eq(SupplierRiskAlert::getSupplierId, supplier.getId())
                        .in(SupplierRiskAlert::getAlertStatus, 0, 1)
                        .eq(SupplierRiskAlert::getDeleted, 0)
                );

                createAlert(supplier.getId(), 4, 1,
                    "高风险供应商预警",
                    "供应商【" + supplier.getSupplierName() + "】当前风险评分" + supplier.getRiskScore() + "分，存在" + alertCount + "个未处理预警，请重点关注。",
                    "HIGH_RISK");
                count++;
                log.info("发现高风险供应商：ID={}, 名称={}, 风险评分={}", supplier.getId(), supplier.getSupplierName(), supplier.getRiskScore());
            }
        }

        return count;
    }

    /**
     * 扫描待审批供应商
     */
    private int scanPendingApproval() {
        // 注册超过7天仍未审批的供应商
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        List<Supplier> suppliers = supplierMapper.selectList(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getDeleted, 0)
                .eq(Supplier::getSupplierStatus, 1) // 注册状态
                .eq(Supplier::getApproveStatus, 0) // 待提交审批
                .lt(Supplier::getCreateTime, sevenDaysAgo)
        );

        int count = 0;
        for (Supplier supplier : suppliers) {
            if (!hasActiveAlert(supplier.getId(), 5, "待审批")) {
                long days = ChronoUnit.DAYS.between(supplier.getCreateTime(), LocalDateTime.now());
                createAlert(supplier.getId(), 5, 3,
                    "新供应商待审批预警",
                    "新供应商【" + supplier.getSupplierName() + "】注册已超过" + days + "天，仍未提交审批，请及时处理。",
                    "PENDING_APPROVAL");
                count++;
                log.info("发现待审批风险：供应商ID={}, 名称={}, 待审批天数={}", supplier.getId(), supplier.getSupplierName(), days);
            }
        }

        return count;
    }

    /**
     * 扫描黑名单供应商
     */
    private int scanBlacklistedSuppliers() {
        // 查询黑名单中的供应商
        List<SupplierBlacklist> blacklists = blacklistMapper.selectList(
            new LambdaQueryWrapper<SupplierBlacklist>()
                .eq(SupplierBlacklist::getDeleted, 0)
                .eq(SupplierBlacklist::getStatus, 1) // 启用状态
        );

        int count = 0;
        for (SupplierBlacklist blacklist : blacklists) {
            Supplier supplier = supplierMapper.selectById(blacklist.getSupplierId());
            if (supplier != null && !hasActiveAlert(supplier.getId(), 5, "黑名单")) {
                createAlert(supplier.getId(), 5, 1,
                    "黑名单供应商预警",
                    "供应商【" + supplier.getSupplierName() + "】已被列入黑名单，列入原因：" + blacklist.getReason() + "，列入日期：" + blacklist.getCreateTime(),
                    "BLACKLIST");
                count++;
                log.info("发现黑名单供应商：ID={}, 名称={}, 原因={}", supplier.getId(), supplier.getSupplierName(), blacklist.getReason());
            }
        }

        return count;
    }

    /**
     * 检查是否存在活跃的预警
     */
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

    /**
     * 创建预警记录
     */
    private void createAlert(Long supplierId, Integer riskType, Integer riskLevel, String title, String content, String ruleCode) {
        SupplierRiskAlert alert = new SupplierRiskAlert();
        alert.setSupplierId(supplierId);
        alert.setRiskType(riskType);
        alert.setRiskLevel(riskLevel);
        alert.setRiskScore(calculateRiskScore(riskLevel));
        alert.setAlertTitle(title);
        alert.setAlertContent(content);
        alert.setAlertSource("auto");
        alert.setAlertStatus(0);
        alert.setNotificationSent(0);
        alert.setAlertTime(LocalDateTime.now());
        alert.setCreateTime(LocalDateTime.now());
        alert.setCreateBy("system");
        alert.setDeleted(0);

        // 查找对应的规则ID
        SupplierRiskRule rule = riskRuleMapper.selectOne(
            new LambdaQueryWrapper<SupplierRiskRule>()
                .eq(SupplierRiskRule::getRuleCode, ruleCode)
                .eq(SupplierRiskRule::getDeleted, 0)
        );
        if (rule != null) {
            alert.setRuleId(rule.getId());
        }

        riskAlertMapper.insert(alert);

        // 更新供应商风险评分
        try {
            riskService.updateSupplierRiskScore(supplierId);
        } catch (Exception e) {
            log.error("更新供应商风险评分失败：supplierId={}", supplierId, e);
        }
    }

    /**
     * 根据风险等级计算风险分值
     */
    private Integer calculateRiskScore(Integer riskLevel) {
        if (riskLevel == null) return 50;
        switch (riskLevel) {
            case 1: return 80; // 高风险 80-100
            case 2: return 50; // 中风险 40-70
            case 3: return 20; // 低风险 0-30
            default: return 50;
        }
    }
}