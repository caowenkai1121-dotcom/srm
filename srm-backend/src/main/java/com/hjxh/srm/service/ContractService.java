package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.contract.*;
import com.hjxh.srm.entity.Contract;
import com.hjxh.srm.vo.contract.*;

import java.util.List;

/**
 * 合同服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface ContractService extends IService<Contract> {

    // ==================== 基础功能 ====================

    /**
     * 分页查询合同
     */
    PageResult<ContractVO> queryPage(ContractQueryDTO query);

    /**
     * 获取合同详情
     */
    ContractVO getDetailById(Long id);

    /**
     * 保存合同
     */
    void saveContract(ContractSaveDTO dto);

    /**
     * 更新合同
     */
    void updateContract(ContractSaveDTO dto);

    /**
     * 删除合同
     */
    void deleteContracts(List<Long> ids);

    /**
     * 提交审批
     */
    void submitApproval(Long id);

    /**
     * 审批合同
     */
    void approveContract(Long id, Integer approveStatus, String approveRemark);

    /**
     * 签订合同
     */
    void signContract(Long id, String sealFile);

    /**
     * 终止合同
     */
    void terminateContract(Long id, String reason);

    /**
     * 根据招标项目创建合同
     */
    Long createFromProject(Long projectId);

    // ==================== 合同起草向导功能 ====================

    /**
     * 获取合同起草向导数据
     *
     * @param dto 向导参数
     * @return 向导数据
     */
    ContractWizardVO getWizardData(ContractWizardDTO dto);

    /**
     * 根据向导创建合同草稿
     *
     * @param dto 向导参数
     * @return 合同ID
     */
    Long createByWizard(ContractWizardDTO dto);

    /**
     * 获取合同模板列表
     *
     * @param templateType 模板类型
     * @return 模板列表
     */
    List<ContractWizardVO> getTemplateList(Integer templateType);

    // ==================== 合同审批流程配置 ====================

    /**
     * 分页查询审批流程配置
     */
    PageResult<ContractApprovalConfigVO> queryApprovalConfigPage(ContractQueryDTO query);

    /**
     * 获取审批流程配置详情
     */
    ContractApprovalConfigVO getApprovalConfigDetail(Long id);

    /**
     * 保存审批流程配置
     */
    void saveApprovalConfig(ContractApprovalConfigDTO dto);

    /**
     * 更新审批流程配置
     */
    void updateApprovalConfig(ContractApprovalConfigDTO dto);

    /**
     * 删除审批流程配置
     */
    void deleteApprovalConfigs(List<Long> ids);

    /**
     * 根据合同获取匹配的审批流程配置
     */
    ContractApprovalConfigVO getMatchedApprovalConfig(Long contractId);

    // ==================== 合同版本管理 ====================

    /**
     * 获取合同版本列表
     */
    List<ContractVersionVO> getVersionList(Long contractId);

    /**
     * 获取版本详情
     */
    ContractVersionVO getVersionDetail(Long versionId);

    /**
     * 创建新版本
     */
    void createNewVersion(Long contractId, String changeReason);

    /**
     * 回滚到指定版本
     */
    void rollbackToVersion(Long contractId, Integer versionNumber);

    // ==================== 合同履约进度跟踪 ====================

    /**
     * 获取履约进度列表
     */
    List<ContractProgressVO> getProgressList(Long contractId);

    /**
     * 添加履约进度
     */
    void addProgress(ContractProgressDTO dto);

    /**
     * 更新履约进度
     */
    void updateProgress(ContractProgressDTO dto);

    /**
     * 删除履约进度
     */
    void deleteProgress(Long progressId);

    /**
     * 获取履约进度统计
     */
    ContractProgressSummaryVO getProgressSummary(Long contractId);

    // ==================== 合同变更管理 ====================

    /**
     * 分页查询变更记录
     */
    PageResult<ContractChangeVO> queryChangePage(ContractQueryDTO query);

    /**
     * 获取变更详情
     */
    ContractChangeVO getChangeDetail(Long changeId);

    /**
     * 提交变更申请
     */
    Long submitChange(ContractChangeDTO dto);

    /**
     * 审批变更申请
     */
    void approveChange(Long changeId, Integer approvalStatus, String approvalRemark);

    /**
     * 撤销变更申请
     */
    void cancelChange(Long changeId);

    // ==================== 合同续签提醒 ====================

    /**
     * 获取续签提醒列表
     */
    List<ContractReminderVO> getRenewalReminders();

    /**
     * 设置续签提醒
     */
    void setRenewalReminder(ContractReminderDTO dto);

    /**
     * 处理续签提醒
     */
    void handleRenewalReminder(Long reminderId, Integer handleType);

    /**
     * 创建续签合同
     */
    Long createRenewalContract(Long contractId);

    // ==================== 合同到期预警 ====================

    /**
     * 获取到期预警列表
     */
    List<ContractReminderVO> getExpiryWarnings(Integer days);

    /**
     * 获取即将到期合同列表
     */
    List<ContractVO> getExpiringContracts(Integer days);

    /**
     * 发送到期预警通知
     */
    void sendExpiryNotification(Long contractId);

    // ==================== 合同归档管理 ====================

    /**
     * 分页查询归档记录
     */
    PageResult<ContractArchiveVO> queryArchivePage(ContractQueryDTO query);

    /**
     * 获取归档详情
     */
    ContractArchiveVO getArchiveDetail(Long contractId);

    /**
     * 提交归档
     */
    void submitArchive(ContractArchiveDTO dto);

    /**
     * 取消归档
     */
    void cancelArchive(Long contractId);

    // ==================== 合同查询检索优化 ====================

    /**
     * 高级搜索合同
     */
    PageResult<ContractVO> advancedSearch(ContractQueryDTO query);

    /**
     * 全文检索合同
     */
    PageResult<ContractVO> fullTextSearch(String keyword, Integer page, Integer pageSize);

    /**
     * 获取合同统计数据
     */
    ContractStatisticsVO getStatistics();

    /**
     * 导出合同列表
     */
    byte[] exportContracts(ContractQueryDTO query);

    /**
     * 批量导入合同
     */
    void importContracts(byte[] data);
}