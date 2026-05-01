package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.contract.*;
import com.hjxh.srm.service.ContractService;
import com.hjxh.srm.vo.contract.*;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 合同管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/contract")
public class ContractController {

    @Autowired
    private ContractService contractService;

    // ==================== 基础功能 ====================

    /**
     * 分页查询合同列表
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/list")
    public Result<PageResult<ContractVO>> list(ContractQueryDTO query) {
        PageResult<ContractVO> result = contractService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 根据ID查询合同详情
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/{id}")
    public Result<ContractVO> getInfo(@PathVariable Long id) {
        ContractVO vo = contractService.getDetailById(id);
        return Result.success(vo);
    }

    /**
     * 新增合同
     */
    @PreAuthorize("hasAuthority('contract:add')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody ContractSaveDTO dto) {
        contractService.saveContract(dto);
        return Result.success();
    }

    /**
     * 修改合同
     */
    @PreAuthorize("hasAuthority('contract:edit')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody ContractSaveDTO dto) {
        if (dto.getId() == null) {
            return Result.error("合同ID不能为空");
        }
        contractService.updateContract(dto);
        return Result.success();
    }

    /**
     * 删除合同
     */
    @PreAuthorize("hasAuthority('contract:remove')")
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        contractService.deleteContracts(ids);
        return Result.success();
    }

    /**
     * 提交审批
     */
    @PreAuthorize("hasAuthority('contract:submit')")
    @PostMapping("/submit/{id}")
    public Result<Void> submit(@PathVariable Long id) {
        contractService.submitApproval(id);
        return Result.success();
    }

    /**
     * 审批合同
     */
    @PreAuthorize("hasAuthority('contract:approve')")
    @PostMapping("/approve")
    public Result<Void> approve(@Validated @RequestBody ContractApprovalDTO dto) {
        contractService.approveContract(dto.getContractId(), dto.getApprovalStatus(), dto.getApprovalRemark());
        return Result.success();
    }

    /**
     * 签订合同
     */
    @PreAuthorize("hasAuthority('contract:sign')")
    @PostMapping("/sign/{id}")
    public Result<Void> sign(@PathVariable Long id, @RequestParam String sealFile) {
        contractService.signContract(id, sealFile);
        return Result.success();
    }

    /**
     * 终止合同
     */
    @PreAuthorize("hasAuthority('contract:terminate')")
    @PostMapping("/terminate/{id}")
    public Result<Void> terminate(@PathVariable Long id, @RequestParam String reason) {
        contractService.terminateContract(id, reason);
        return Result.success();
    }

    /**
     * 从招标项目创建合同
     */
    @PreAuthorize("hasAuthority('contract:add')")
    @PostMapping("/createFromProject/{projectId}")
    public Result<Long> createFromProject(@PathVariable Long projectId) {
        Long contractId = contractService.createFromProject(projectId);
        return Result.success(contractId);
    }

    // ==================== 合同起草向导功能 ====================

    /**
     * 获取合同起草向导数据
     */
    @PreAuthorize("hasAuthority('contract:add')")
    @GetMapping("/wizard/data")
    public Result<ContractWizardVO> getWizardData(ContractWizardDTO dto) {
        ContractWizardVO vo = contractService.getWizardData(dto);
        return Result.success(vo);
    }

    /**
     * 根据向导创建合同草稿
     */
    @PreAuthorize("hasAuthority('contract:add')")
    @PostMapping("/wizard/create")
    public Result<Long> createByWizard(@RequestBody ContractWizardDTO dto) {
        Long contractId = contractService.createByWizard(dto);
        return Result.success(contractId);
    }

    /**
     * 获取合同模板列表
     */
    @GetMapping("/wizard/templates")
    public Result<List<ContractWizardVO>> getTemplates(@RequestParam(required = false) Integer templateType) {
        List<ContractWizardVO> list = contractService.getTemplateList(templateType);
        return Result.success(list);
    }

    // ==================== 合同审批流程配置 ====================

    /**
     * 分页查询审批流程配置
     */
    @PreAuthorize("hasAuthority('contract:config')")
    @GetMapping("/approval/config/list")
    public Result<PageResult<ContractApprovalConfigVO>> queryApprovalConfigPage(ContractQueryDTO query) {
        PageResult<ContractApprovalConfigVO> result = contractService.queryApprovalConfigPage(query);
        return Result.success(result);
    }

    /**
     * 获取审批流程配置详情
     */
    @PreAuthorize("hasAuthority('contract:config')")
    @GetMapping("/approval/config/{id}")
    public Result<ContractApprovalConfigVO> getApprovalConfigDetail(@PathVariable Long id) {
        ContractApprovalConfigVO vo = contractService.getApprovalConfigDetail(id);
        return Result.success(vo);
    }

    /**
     * 新增审批流程配置
     */
    @PreAuthorize("hasAuthority('contract:config:add')")
    @PostMapping("/approval/config")
    public Result<Void> addApprovalConfig(@Validated @RequestBody ContractApprovalConfigDTO dto) {
        contractService.saveApprovalConfig(dto);
        return Result.success();
    }

    /**
     * 修改审批流程配置
     */
    @PreAuthorize("hasAuthority('contract:config:edit')")
    @PutMapping("/approval/config")
    public Result<Void> editApprovalConfig(@Validated @RequestBody ContractApprovalConfigDTO dto) {
        if (dto.getId() == null) {
            return Result.error("配置ID不能为空");
        }
        contractService.updateApprovalConfig(dto);
        return Result.success();
    }

    /**
     * 删除审批流程配置
     */
    @PreAuthorize("hasAuthority('contract:config:remove')")
    @DeleteMapping("/approval/config/{ids}")
    public Result<Void> removeApprovalConfig(@PathVariable List<Long> ids) {
        contractService.deleteApprovalConfigs(ids);
        return Result.success();
    }

    // ==================== 合同版本管理 ====================

    /**
     * 获取合同版本列表
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/version/list/{contractId}")
    public Result<List<ContractVersionVO>> getVersionList(@PathVariable Long contractId) {
        List<ContractVersionVO> list = contractService.getVersionList(contractId);
        return Result.success(list);
    }

    /**
     * 获取版本详情
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/version/{versionId}")
    public Result<ContractVersionVO> getVersionDetail(@PathVariable Long versionId) {
        ContractVersionVO vo = contractService.getVersionDetail(versionId);
        return Result.success(vo);
    }

    /**
     * 创建新版本
     */
    @PreAuthorize("hasAuthority('contract:version:add')")
    @PostMapping("/version/create/{contractId}")
    public Result<Void> createNewVersion(@PathVariable Long contractId, @RequestParam String changeReason) {
        contractService.createNewVersion(contractId, changeReason);
        return Result.success();
    }

    /**
     * 回滚到指定版本
     */
    @PreAuthorize("hasAuthority('contract:version:rollback')")
    @PostMapping("/version/rollback/{contractId}/{versionNumber}")
    public Result<Void> rollbackToVersion(@PathVariable Long contractId, @PathVariable Integer versionNumber) {
        contractService.rollbackToVersion(contractId, versionNumber);
        return Result.success();
    }

    // ==================== 合同履约进度跟踪 ====================

    /**
     * 获取履约进度列表
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/progress/list/{contractId}")
    public Result<List<ContractProgressVO>> getProgressList(@PathVariable Long contractId) {
        List<ContractProgressVO> list = contractService.getProgressList(contractId);
        return Result.success(list);
    }

    /**
     * 获取履约进度汇总
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/progress/summary/{contractId}")
    public Result<ContractProgressSummaryVO> getProgressSummary(@PathVariable Long contractId) {
        ContractProgressSummaryVO summary = contractService.getProgressSummary(contractId);
        return Result.success(summary);
    }

    /**
     * 添加履约进度
     */
    @PreAuthorize("hasAuthority('contract:progress:add')")
    @PostMapping("/progress")
    public Result<Void> addProgress(@Validated @RequestBody ContractProgressDTO dto) {
        contractService.addProgress(dto);
        return Result.success();
    }

    /**
     * 更新履约进度
     */
    @PreAuthorize("hasAuthority('contract:progress:edit')")
    @PutMapping("/progress")
    public Result<Void> updateProgress(@Validated @RequestBody ContractProgressDTO dto) {
        if (dto.getId() == null) {
            return Result.error("进度ID不能为空");
        }
        contractService.updateProgress(dto);
        return Result.success();
    }

    /**
     * 删除履约进度
     */
    @PreAuthorize("hasAuthority('contract:progress:remove')")
    @DeleteMapping("/progress/{progressId}")
    public Result<Void> deleteProgress(@PathVariable Long progressId) {
        contractService.deleteProgress(progressId);
        return Result.success();
    }

    // ==================== 合同变更管理 ====================

    /**
     * 分页查询变更记录
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/change/list")
    public Result<PageResult<ContractChangeVO>> queryChangePage(ContractQueryDTO query) {
        PageResult<ContractChangeVO> result = contractService.queryChangePage(query);
        return Result.success(result);
    }

    /**
     * 获取变更详情
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/change/{changeId}")
    public Result<ContractChangeVO> getChangeDetail(@PathVariable Long changeId) {
        ContractChangeVO vo = contractService.getChangeDetail(changeId);
        return Result.success(vo);
    }

    /**
     * 提交变更申请
     */
    @PreAuthorize("hasAuthority('contract:change:add')")
    @PostMapping("/change")
    public Result<Long> submitChange(@Validated @RequestBody ContractChangeDTO dto) {
        Long changeId = contractService.submitChange(dto);
        return Result.success(changeId);
    }

    /**
     * 审批变更申请
     */
    @PreAuthorize("hasAuthority('contract:change:approve')")
    @PostMapping("/change/approve/{changeId}")
    public Result<Void> approveChange(@PathVariable Long changeId,
            @RequestParam Integer approvalStatus,
            @RequestParam(required = false) String approvalRemark) {
        contractService.approveChange(changeId, approvalStatus, approvalRemark);
        return Result.success();
    }

    /**
     * 撤销变更申请
     */
    @PreAuthorize("hasAuthority('contract:change:cancel')")
    @PostMapping("/change/cancel/{changeId}")
    public Result<Void> cancelChange(@PathVariable Long changeId) {
        contractService.cancelChange(changeId);
        return Result.success();
    }

    // ==================== 合同续签提醒 ====================

    /**
     * 获取续签提醒列表
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/reminder/renewal")
    public Result<List<ContractReminderVO>> getRenewalReminders() {
        List<ContractReminderVO> list = contractService.getRenewalReminders();
        return Result.success(list);
    }

    /**
     * 设置续签提醒
     */
    @PreAuthorize("hasAuthority('contract:reminder:add')")
    @PostMapping("/reminder/renewal")
    public Result<Void> setRenewalReminder(@Validated @RequestBody ContractReminderDTO dto) {
        contractService.setRenewalReminder(dto);
        return Result.success();
    }

    /**
     * 处理续签提醒
     */
    @PreAuthorize("hasAuthority('contract:reminder:handle')")
    @PostMapping("/reminder/handle/{reminderId}")
    public Result<Void> handleRenewalReminder(@PathVariable Long reminderId, @RequestParam Integer handleType) {
        contractService.handleRenewalReminder(reminderId, handleType);
        return Result.success();
    }

    /**
     * 创建续签合同
     */
    @PreAuthorize("hasAuthority('contract:renewal')")
    @PostMapping("/renewal/{contractId}")
    public Result<Long> createRenewalContract(@PathVariable Long contractId) {
        Long newContractId = contractService.createRenewalContract(contractId);
        return Result.success(newContractId);
    }

    // ==================== 合同到期预警 ====================

    /**
     * 获取到期预警列表
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/expiry/warnings")
    public Result<List<ContractReminderVO>> getExpiryWarnings(@RequestParam(required = false) Integer days) {
        List<ContractReminderVO> list = contractService.getExpiryWarnings(days);
        return Result.success(list);
    }

    /**
     * 获取即将到期合同列表
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/expiry/contracts")
    public Result<List<ContractVO>> getExpiringContracts(@RequestParam(required = false) Integer days) {
        List<ContractVO> list = contractService.getExpiringContracts(days);
        return Result.success(list);
    }

    /**
     * 发送到期预警通知
     */
    @PreAuthorize("hasAuthority('contract:expiry:notify')")
    @PostMapping("/expiry/notify/{contractId}")
    public Result<Void> sendExpiryNotification(@PathVariable Long contractId) {
        contractService.sendExpiryNotification(contractId);
        return Result.success();
    }

    // ==================== 合同归档管理 ====================

    /**
     * 分页查询归档记录
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/archive/list")
    public Result<PageResult<ContractArchiveVO>> queryArchivePage(ContractQueryDTO query) {
        PageResult<ContractArchiveVO> result = contractService.queryArchivePage(query);
        return Result.success(result);
    }

    /**
     * 获取归档详情
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/archive/{contractId}")
    public Result<ContractArchiveVO> getArchiveDetail(@PathVariable Long contractId) {
        ContractArchiveVO vo = contractService.getArchiveDetail(contractId);
        return Result.success(vo);
    }

    /**
     * 提交归档
     */
    @PreAuthorize("hasAuthority('contract:archive')")
    @PostMapping("/archive")
    public Result<Void> submitArchive(@Validated @RequestBody ContractArchiveDTO dto) {
        contractService.submitArchive(dto);
        return Result.success();
    }

    /**
     * 取消归档
     */
    @PreAuthorize("hasAuthority('contract:archive:cancel')")
    @PostMapping("/archive/cancel/{contractId}")
    public Result<Void> cancelArchive(@PathVariable Long contractId) {
        contractService.cancelArchive(contractId);
        return Result.success();
    }

    // ==================== 合同查询检索优化 ====================

    /**
     * 高级搜索合同
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/search/advanced")
    public Result<PageResult<ContractVO>> advancedSearch(ContractQueryDTO query) {
        PageResult<ContractVO> result = contractService.advancedSearch(query);
        return Result.success(result);
    }

    /**
     * 全文检索合同
     */
    @GetMapping("/search/fulltext")
    public Result<PageResult<ContractVO>> fullTextSearch(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ContractVO> result = contractService.fullTextSearch(keyword, page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取合同统计数据
     */
    @PreAuthorize("hasAuthority('purchase:contract')")
    @GetMapping("/statistics")
    public Result<ContractStatisticsVO> getStatistics() {
        ContractStatisticsVO stats = contractService.getStatistics();
        return Result.success(stats);
    }

    /**
     * 导出合同列表
     */
    @PreAuthorize("hasAuthority('contract:export')")
    @GetMapping("/export")
    public Result<byte[]> exportContracts(ContractQueryDTO query) {
        byte[] data = contractService.exportContracts(query);
        return Result.success(data);
    }

    /**
     * 批量导入合同
     */
    @PreAuthorize("hasAuthority('contract:import')")
    @PostMapping("/import")
    public Result<Void> importContracts(@RequestBody byte[] data) {
        contractService.importContracts(data);
        return Result.success();
    }
}