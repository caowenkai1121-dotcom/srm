package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierRisk;
import com.hjxh.srm.entity.SupplierRiskAlert;
import com.hjxh.srm.entity.SupplierRiskRule;

import java.util.List;
import java.util.Map;

/**
 * 供应商风险预警服务接口
 */
public interface SupplierRiskService extends IService<SupplierRisk> {

    /**
     * 获取风险预警列表
     */
    PageResult<SupplierRisk> getRiskList(String supplierName, Integer riskLevel, Integer riskType, Integer page, Integer pageSize);

    /**
     * 获取风险概览
     */
    Map<String, Object> getRiskOverview();

    /**
     * 添加风险预警
     */
    void addRisk(SupplierRisk risk);

    /**
     * 处理风险预警
     */
    void processRisk(Long id, String processType, String processContent);

    /**
     * 忽略风险预警
     */
    void ignoreRisk(Long id);

    /**
     * 获取风险详情
     */
    SupplierRisk getRiskDetail(Long id);

    // ==================== 风险规则配置相关 ====================

    /**
     * 获取所有启用的风险规则
     */
    List<SupplierRiskRule> getEnabledRiskRules();

    /**
     * 初始化默认风险规则
     */
    void initDefaultRiskRules();

    /**
     * 根据规则执行风险扫描
     */
    int executeRiskScanByRule(SupplierRiskRule rule);

    // ==================== 风险预警记录相关 ====================

    /**
     * 获取风险预警记录列表
     */
    PageResult<SupplierRiskAlert> getAlertList(String supplierName, Integer riskLevel, Integer riskType, Integer alertStatus, Integer page, Integer pageSize);

    /**
     * 获取预警详情
     */
    SupplierRiskAlert getAlertDetail(Long id);

    /**
     * 处理风险预警
     */
    void processAlert(Long id, String processType, String handleResult, Long handlerId, String handlerName);

    /**
     * 忽略风险预警
     */
    void ignoreAlert(Long id, Long handlerId, String handlerName);

    /**
     * 批量处理预警
     */
    void batchProcessAlerts(List<Long> ids, String processType, String handleResult, Long handlerId, String handlerName);

    // ==================== 风险通知相关 ====================

    /**
     * 发送风险预警通知
     */
    void sendRiskNotification(SupplierRiskAlert alert);

    /**
     * 批量发送待发送的通知
     */
    int sendPendingNotifications();

    // ==================== 风险画像相关 ====================

    /**
     * 获取供应商风险画像
     */
    Map<String, Object> getSupplierRiskProfile(Long supplierId);

    /**
     * 获取供应商历史预警统计
     */
    List<Map<String, Object>> getSupplierAlertStats(Long supplierId);

    /**
     * 计算供应商综合风险评分
     */
    Integer calculateSupplierRiskScore(Long supplierId);

    /**
     * 更新供应商风险评分
     */
    void updateSupplierRiskScore(Long supplierId);

    // ==================== 风险处理跟踪相关 ====================

    /**
     * 获取风险处理跟踪列表
     */
    PageResult<Map<String, Object>> getRiskHandlingList(Integer page, Integer pageSize);

    /**
     * 获取风险处理统计
     */
    Map<String, Object> getRiskHandlingStats();
}
