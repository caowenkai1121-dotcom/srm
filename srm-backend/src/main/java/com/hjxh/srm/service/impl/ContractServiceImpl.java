package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.contract.*;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.ContractService;
import com.hjxh.srm.vo.contract.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 合同服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {

    @Autowired
    private ContractMapper contractMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private BidProjectMapper bidProjectMapper;

    @Autowired
    private ContractApprovalMapper contractApprovalMapper;

    @Autowired
    private ContractVersionMapper contractVersionMapper;

    @Autowired
    private ContractProgressMapper contractProgressMapper;

    @Autowired
    private ContractChangeMapper contractChangeMapper;

    @Autowired
    private ContractArchiveMapper contractArchiveMapper;

    @Autowired
    private ContractReminderMapper contractReminderMapper;

    @Autowired
    private ContractApprovalConfigMapper contractApprovalConfigMapper;

    @Autowired
    private ContractApprovalNodeMapper contractApprovalNodeMapper;

    // ==================== 基础功能 ====================

    @Override
    public PageResult<ContractVO> queryPage(ContractQueryDTO query) {
        Page<Contract> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getContractCode()), Contract::getContractCode, query.getContractCode());
        wrapper.like(StringUtils.isNotBlank(query.getContractName()), Contract::getContractName, query.getContractName());
        wrapper.eq(query.getSupplierId() != null, Contract::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getContractType() != null, Contract::getContractType, query.getContractType());
        wrapper.eq(query.getContractStatus() != null, Contract::getContractStatus, query.getContractStatus());
        wrapper.eq(Contract::getDeleted, 0);
        wrapper.orderByDesc(Contract::getCreateTime);

        Page<Contract> result = page(page, wrapper);

        List<ContractVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public ContractVO getDetailById(Long id) {
        Contract contract = getById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        ContractVO vo = convertToVO(contract);

        // 加载审批记录
        vo.setApprovalList(getApprovalList(id));

        // 加载版本历史
        vo.setVersionList(getVersionList(id));

        // 加载履约进度
        vo.setProgressList(getProgressList(id));

        // 加载变更记录
        vo.setChangeList(getChangeListByContractId(id));

        // 加载归档信息
        vo.setArchiveInfo(getArchiveInfo(id));

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveContract(ContractSaveDTO dto) {
        Contract contract = new Contract();
        BeanUtils.copyProperties(dto, contract);
        contract.setContractCode(generateContractCode());
        contract.setContractStatus(1); // 草稿状态
        contract.setCurrency("CNY");
        contractMapper.insert(contract);

        // 创建初始版本记录
        createInitialVersion(contract.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateContract(ContractSaveDTO dto) {
        Contract contract = getById(dto.getId());
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 1) {
            throw new BusinessException("只能修改草稿状态的合同");
        }
        BeanUtils.copyProperties(dto, contract, "contractCode", "contractStatus");
        contractMapper.updateById(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteContracts(List<Long> ids) {
        for (Long id : ids) {
            Contract contract = new Contract();
            contract.setId(id);
            contract.setDeleted(1);
            contractMapper.updateById(contract);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitApproval(Long id) {
        Contract contract = getById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 1) {
            throw new BusinessException("只能提交草稿状态的合同");
        }

        // 获取匹配的审批流程配置
        ContractApprovalConfigVO config = getMatchedApprovalConfig(id);
        if (config == null || config.getNodes() == null || config.getNodes().isEmpty()) {
            throw new BusinessException("未配置审批流程，请先配置审批流程");
        }

        // 更新合同状态为审批中
        contract.setContractStatus(2);
        contractMapper.updateById(contract);

        // 创建审批记录
        for (ContractApprovalNodeVO node : config.getNodes()) {
            ContractApproval approval = new ContractApproval();
            approval.setContractId(id);
            approval.setNodeOrder(node.getNodeOrder());
            approval.setApproverId(node.getApproverId());
            approval.setApproverName(node.getApproverName());
            approval.setApprovalStatus(1); // 待审批
            contractApprovalMapper.insert(approval);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveContract(Long id, Integer approveStatus, String approveRemark) {
        Contract contract = getById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 2) {
            throw new BusinessException("合同不在审批中");
        }

        // 获取当前审批节点
        LambdaQueryWrapper<ContractApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractApproval::getContractId, id);
        wrapper.eq(ContractApproval::getApprovalStatus, 1); // 待审批
        wrapper.orderByAsc(ContractApproval::getNodeOrder);
        List<ContractApproval> pendingApprovals = contractApprovalMapper.selectList(wrapper);

        if (pendingApprovals.isEmpty()) {
            throw new BusinessException("没有待审批的节点");
        }

        // 更新当前审批节点
        ContractApproval currentApproval = pendingApprovals.get(0);
        currentApproval.setApprovalStatus(approveStatus == 1 ? 2 : 3); // 2-通过，3-拒绝
        currentApproval.setApprovalRemark(approveRemark);
        currentApproval.setApprovalTime(LocalDateTime.now());
        contractApprovalMapper.updateById(currentApproval);

        if (approveStatus == 1) {
            // 审批通过
            if (pendingApprovals.size() == 1) {
                // 最后一个节点审批通过
                contract.setContractStatus(3); // 已签订
                contract.setSignDate(LocalDate.now());
                contractMapper.updateById(contract);
            }
        } else {
            // 审批拒绝，退回草稿
            contract.setContractStatus(1);
            contractMapper.updateById(contract);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signContract(Long id, String sealFile) {
        Contract contract = getById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 3) {
            throw new BusinessException("合同未审批通过，无法签订");
        }
        contract.setContractStatus(4); // 执行中
        contract.setSealFile(sealFile);
        contractMapper.updateById(contract);

        // 设置默认的到期预警提醒
        setupExpiryReminder(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void terminateContract(Long id, String reason) {
        Contract contract = getById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 4) {
            throw new BusinessException("只能终止执行中的合同");
        }
        contract.setContractStatus(6); // 已终止
        contract.setRemark(reason);
        contractMapper.updateById(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromProject(Long projectId) {
        BidProject project = bidProjectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() != 5) {
            throw new BusinessException("只有已定标的项目才能创建合同");
        }
        if (project.getWinningSupplierId() == null) {
            throw new BusinessException("招标项目未确定中标供应商");
        }
        if (project.getContractId() != null) {
            throw new BusinessException("该招标项目已创建合同");
        }

        Contract contract = new Contract();
        contract.setContractCode(generateContractCode());
        contract.setContractName(project.getProjectName() + "采购合同");
        contract.setSupplierId(project.getWinningSupplierId());
        contract.setContractType(1);
        contract.setContractAmount(project.getWinningAmount());
        contract.setCurrency(project.getCurrency() != null ? project.getCurrency() : "CNY");
        contract.setStartDate(LocalDate.now());
        contract.setEndDate(LocalDate.now().plusYears(1));
        contract.setContractStatus(1);
        contract.setDeliveryAddress(project.getDeliveryAddress());
        contract.setPaymentMethod(project.getPaymentTerms());
        contract.setProjectId(projectId);
        contract.setProjectCode(project.getProjectCode());

        contractMapper.insert(contract);

        project.setContractId(contract.getId());
        project.setContractCode(contract.getContractCode());
        bidProjectMapper.updateById(project);

        // 创建初始版本记录
        createInitialVersion(contract.getId());

        return contract.getId();
    }

    // ==================== 合同起草向导功能 ====================

    @Override
    public ContractWizardVO getWizardData(ContractWizardDTO dto) {
        ContractWizardVO vo = new ContractWizardVO();

        // 设置模板信息
        vo.setTemplateType(dto.getTemplateType());
        vo.setTemplateName(getTemplateName(dto.getTemplateType()));

        // 获取标准条款
        vo.setStandardTerms(getStandardTerms(dto.getTemplateType()));
        vo.setOptionalTerms(getOptionalTerms(dto.getTemplateType()));

        // 设置供应商预览
        if (dto.getSupplierId() != null) {
            vo.setSupplierPreview(getSupplierPreview(dto.getSupplierId()));
        }

        // 设置项目预览
        if (dto.getProjectId() != null) {
            vo.setProjectPreview(getProjectPreview(dto.getProjectId()));
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createByWizard(ContractWizardDTO dto) {
        ContractSaveDTO saveDTO = new ContractSaveDTO();
        saveDTO.setContractType(dto.getContractType() != null ? dto.getContractType() : 1);

        // 从项目获取信息
        if (dto.getProjectId() != null) {
            BidProject project = bidProjectMapper.selectById(dto.getProjectId());
            if (project != null && project.getWinningSupplierId() != null) {
                saveDTO.setSupplierId(project.getWinningSupplierId());
                saveDTO.setContractAmount(project.getWinningAmount());
                saveDTO.setDeliveryAddress(project.getDeliveryAddress());
                saveDTO.setPaymentMethod(project.getPaymentTerms());
            }
        } else if (dto.getSupplierId() != null) {
            saveDTO.setSupplierId(dto.getSupplierId());
        }

        saveDTO.setContractName("新建合同");
        saveDTO.setStartDate(LocalDate.now());
        saveDTO.setEndDate(LocalDate.now().plusYears(1));

        saveContract(saveDTO);
        return contractMapper.selectOne(new LambdaQueryWrapper<Contract>()
                .orderByDesc(Contract::getId)
                .last("LIMIT 1")).getId();
    }

    @Override
    public List<ContractWizardVO> getTemplateList(Integer templateType) {
        List<ContractWizardVO> list = new ArrayList<>();

        ContractWizardVO template1 = new ContractWizardVO();
        template1.setTemplateId(1L);
        template1.setTemplateType(1);
        template1.setTemplateName("采购合同模板");
        list.add(template1);

        ContractWizardVO template2 = new ContractWizardVO();
        template2.setTemplateId(2L);
        template2.setTemplateType(2);
        template2.setTemplateName("框架协议模板");
        list.add(template2);

        ContractWizardVO template3 = new ContractWizardVO();
        template3.setTemplateId(3L);
        template3.setTemplateType(3);
        template3.setTemplateName("服务合同模板");
        list.add(template3);

        return list;
    }

    // ==================== 合同审批流程配置 ====================

    @Override
    public PageResult<ContractApprovalConfigVO> queryApprovalConfigPage(ContractQueryDTO query) {
        Page<ContractApprovalConfig> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<ContractApprovalConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractApprovalConfig::getDeleted, 0);
        wrapper.orderByDesc(ContractApprovalConfig::getCreateTime);

        Page<ContractApprovalConfig> result = contractApprovalConfigMapper.selectPage(page, wrapper);
        List<ContractApprovalConfigVO> voList = result.getRecords().stream()
                .map(this::convertConfigToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public ContractApprovalConfigVO getApprovalConfigDetail(Long id) {
        ContractApprovalConfig config = contractApprovalConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException("审批配置不存在");
        }
        return convertConfigToVO(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveApprovalConfig(ContractApprovalConfigDTO dto) {
        ContractApprovalConfig config = new ContractApprovalConfig();
        BeanUtils.copyProperties(dto, config);
        config.setNodeCount(dto.getNodes() != null ? dto.getNodes().size() : 0);
        contractApprovalConfigMapper.insert(config);

        // 保存审批节点
        if (dto.getNodes() != null) {
            for (ContractApprovalNodeDTO nodeDTO : dto.getNodes()) {
                ContractApprovalNode node = new ContractApprovalNode();
                BeanUtils.copyProperties(nodeDTO, node);
                node.setConfigId(config.getId());
                contractApprovalNodeMapper.insert(node);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApprovalConfig(ContractApprovalConfigDTO dto) {
        ContractApprovalConfig config = contractApprovalConfigMapper.selectById(dto.getId());
        if (config == null) {
            throw new BusinessException("审批配置不存在");
        }
        BeanUtils.copyProperties(dto, config);
        config.setNodeCount(dto.getNodes() != null ? dto.getNodes().size() : 0);
        contractApprovalConfigMapper.updateById(config);

        // 删除原有节点
        LambdaQueryWrapper<ContractApprovalNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractApprovalNode::getConfigId, config.getId());
        contractApprovalNodeMapper.delete(wrapper);

        // 保存新审批节点
        if (dto.getNodes() != null) {
            for (ContractApprovalNodeDTO nodeDTO : dto.getNodes()) {
                ContractApprovalNode node = new ContractApprovalNode();
                BeanUtils.copyProperties(nodeDTO, node);
                node.setConfigId(config.getId());
                contractApprovalNodeMapper.insert(node);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteApprovalConfigs(List<Long> ids) {
        for (Long id : ids) {
            ContractApprovalConfig config = new ContractApprovalConfig();
            config.setId(id);
            config.setDeleted(1);
            contractApprovalConfigMapper.updateById(config);
        }
    }

    @Override
    public ContractApprovalConfigVO getMatchedApprovalConfig(Long contractId) {
        Contract contract = getById(contractId);
        if (contract == null) {
            return null;
        }

        LambdaQueryWrapper<ContractApprovalConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractApprovalConfig::getEnabled, 1);
        wrapper.eq(ContractApprovalConfig::getDeleted, 0);
        wrapper.and(w -> w.eq(ContractApprovalConfig::getContractType, contract.getContractType())
                .or().isNull(ContractApprovalConfig::getContractType));

        List<ContractApprovalConfig> configs = contractApprovalConfigMapper.selectList(wrapper);

        // 匹配金额范围
        for (ContractApprovalConfig config : configs) {
            if (config.getAmountMin() == null && config.getAmountMax() == null) {
                return convertConfigToVO(config);
            }
            if (contract.getContractAmount() != null) {
                boolean matchMin = config.getAmountMin() == null ||
                        contract.getContractAmount().compareTo(config.getAmountMin()) >= 0;
                boolean matchMax = config.getAmountMax() == null ||
                        contract.getContractAmount().compareTo(config.getAmountMax()) <= 0;
                if (matchMin && matchMax) {
                    return convertConfigToVO(config);
                }
            }
        }

        return null;
    }

    // ==================== 合同版本管理 ====================

    @Override
    public List<ContractVersionVO> getVersionList(Long contractId) {
        LambdaQueryWrapper<ContractVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractVersion::getContractId, contractId);
        wrapper.orderByDesc(ContractVersion::getVersionNumber);

        return contractVersionMapper.selectList(wrapper).stream()
                .map(this::convertVersionToVO)
                .collect(Collectors.toList());
    }

    @Override
    public ContractVersionVO getVersionDetail(Long versionId) {
        ContractVersion version = contractVersionMapper.selectById(versionId);
        if (version == null) {
            throw new BusinessException("版本不存在");
        }
        return convertVersionToVO(version);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createNewVersion(Long contractId, String changeReason) {
        Contract contract = getById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }

        // 将当前版本设为历史版本
        LambdaQueryWrapper<ContractVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractVersion::getContractId, contractId);
        wrapper.eq(ContractVersion::getVersionStatus, 2);
        List<ContractVersion> currentVersions = contractVersionMapper.selectList(wrapper);
        for (ContractVersion v : currentVersions) {
            v.setVersionStatus(1);
            contractVersionMapper.updateById(v);
        }

        // 创建新版本
        int nextVersion = currentVersions.isEmpty() ? 1 : currentVersions.get(0).getVersionNumber() + 1;
        ContractVersion newVersion = new ContractVersion();
        newVersion.setContractId(contractId);
        newVersion.setVersionNumber(nextVersion);
        newVersion.setVersionDescription("版本" + nextVersion);
        newVersion.setVersionFile(contract.getContractFile());
        newVersion.setVersionStatus(2); // 当前版本
        newVersion.setChangeReason(changeReason);
        contractVersionMapper.insert(newVersion);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackToVersion(Long contractId, Integer versionNumber) {
        ContractVersion version = contractVersionMapper.selectOne(new LambdaQueryWrapper<ContractVersion>()
                .eq(ContractVersion::getContractId, contractId)
                .eq(ContractVersion::getVersionNumber, versionNumber));

        if (version == null) {
            throw new BusinessException("版本不存在");
        }

        Contract contract = getById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }

        // 回滚文件
        contract.setContractFile(version.getVersionFile());
        contractMapper.updateById(contract);

        // 更新版本状态
        LambdaQueryWrapper<ContractVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractVersion::getContractId, contractId);
        List<ContractVersion> versions = contractVersionMapper.selectList(wrapper);
        for (ContractVersion v : versions) {
            v.setVersionStatus(v.getVersionNumber().equals(versionNumber) ? 2 : 1);
            contractVersionMapper.updateById(v);
        }
    }

    // ==================== 合同履约进度跟踪 ====================

    @Override
    public List<ContractProgressVO> getProgressList(Long contractId) {
        LambdaQueryWrapper<ContractProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractProgress::getContractId, contractId);
        wrapper.orderByAsc(ContractProgress::getProgressType);
        wrapper.orderByAsc(ContractProgress::getPlannedDate);

        return contractProgressMapper.selectList(wrapper).stream()
                .map(this::convertProgressToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProgress(ContractProgressDTO dto) {
        ContractProgress progress = new ContractProgress();
        BeanUtils.copyProperties(dto, progress);
        if (progress.getProgressStatus() == null) {
            progress.setProgressStatus(1); // 默认待执行
        }
        contractProgressMapper.insert(progress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(ContractProgressDTO dto) {
        ContractProgress progress = contractProgressMapper.selectById(dto.getId());
        if (progress == null) {
            throw new BusinessException("进度记录不存在");
        }
        BeanUtils.copyProperties(dto, progress, "id", "contractId");

        // 检查是否延期
        if (progress.getPlannedDate() != null && progress.getActualDate() != null) {
            if (progress.getActualDate().isAfter(progress.getPlannedDate())) {
                progress.setProgressStatus(4); // 已延期
            }
        }

        contractProgressMapper.updateById(progress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProgress(Long progressId) {
        contractProgressMapper.deleteById(progressId);
    }

    @Override
    public ContractProgressSummaryVO getProgressSummary(Long contractId) {
        Contract contract = getById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }

        ContractProgressSummaryVO summary = new ContractProgressSummaryVO();
        summary.setContractId(contractId);
        summary.setContractAmount(contract.getContractAmount());

        List<ContractProgressVO> progressList = getProgressList(contractId);
        summary.setTotalCount(progressList.size());
        summary.setCompletedCount((int) progressList.stream().filter(p -> p.getProgressStatus() == 3).count());
        summary.setInProgressCount((int) progressList.stream().filter(p -> p.getProgressStatus() == 2).count());
        summary.setPendingCount((int) progressList.stream().filter(p -> p.getProgressStatus() == 1).count());
        summary.setDelayedCount((int) progressList.stream().filter(p -> p.getProgressStatus() == 4).count());

        if (progressList.isEmpty()) {
            summary.setOverallPercent(BigDecimal.ZERO);
        } else {
            BigDecimal total = progressList.stream()
                    .filter(p -> p.getCompletionPercent() != null)
                    .map(ContractProgressVO::getCompletionPercent)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            summary.setOverallPercent(total.divide(BigDecimal.valueOf(progressList.size()), 2, RoundingMode.HALF_UP));
        }

        // 按类型统计
        summary.setPaymentProgress(getTypeProgress(progressList, 1));
        summary.setDeliveryProgress(getTypeProgress(progressList, 2));
        summary.setAcceptanceProgress(getTypeProgress(progressList, 3));

        return summary;
    }

    // ==================== 合同变更管理 ====================

    @Override
    public PageResult<ContractChangeVO> queryChangePage(ContractQueryDTO query) {
        Page<ContractChange> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<ContractChange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getContractId() != null, ContractChange::getContractId, query.getContractId());
        wrapper.eq(ContractChange::getDeleted, 0);
        wrapper.orderByDesc(ContractChange::getCreateTime);

        Page<ContractChange> result = contractChangeMapper.selectPage(page, wrapper);
        List<ContractChangeVO> voList = result.getRecords().stream()
                .map(this::convertChangeToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public ContractChangeVO getChangeDetail(Long changeId) {
        ContractChange change = contractChangeMapper.selectById(changeId);
        if (change == null) {
            throw new BusinessException("变更记录不存在");
        }
        return convertChangeToVO(change);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitChange(ContractChangeDTO dto) {
        Contract contract = getById(dto.getContractId());
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 4) {
            throw new BusinessException("只能对执行中的合同进行变更");
        }

        ContractChange change = new ContractChange();
        change.setContractId(dto.getContractId());
        change.setChangeType(dto.getChangeType());
        change.setChangeCode(generateChangeCode());
        change.setChangeReason(dto.getChangeReason());
        change.setOriginalAmount(contract.getContractAmount());
        change.setNewAmount(dto.getNewAmount());
        change.setChangeStatus(2); // 审批中
        change.setApplicantId(1L); // TODO: 获取当前用户
        change.setApplicantName("系统");
        contractChangeMapper.insert(change);

        return change.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveChange(Long changeId, Integer approvalStatus, String approvalRemark) {
        ContractChange change = contractChangeMapper.selectById(changeId);
        if (change == null) {
            throw new BusinessException("变更记录不存在");
        }
        if (change.getChangeStatus() != 2) {
            throw new BusinessException("变更不在审批中");
        }

        change.setApprovalRemark(approvalRemark);

        if (approvalStatus == 1) {
            // 审批通过
            change.setChangeStatus(3);
            change.setEffectiveTime(LocalDateTime.now());
            contractChangeMapper.updateById(change);

            // 应用变更
            applyChange(change);
        } else {
            // 审批拒绝
            change.setChangeStatus(4);
            contractChangeMapper.updateById(change);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelChange(Long changeId) {
        ContractChange change = contractChangeMapper.selectById(changeId);
        if (change == null) {
            throw new BusinessException("变更记录不存在");
        }
        if (change.getChangeStatus() != 1 && change.getChangeStatus() != 2) {
            throw new BusinessException("只能撤销草稿或审批中的变更");
        }

        change.setChangeStatus(6); // 已撤销
        contractChangeMapper.updateById(change);
    }

    // ==================== 合同续签提醒 ====================

    @Override
    public List<ContractReminderVO> getRenewalReminders() {
        LambdaQueryWrapper<ContractReminder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractReminder::getReminderType, 1); // 续签提醒
        wrapper.eq(ContractReminder::getReminderStatus, 2); // 已提醒
        wrapper.eq(ContractReminder::getDeleted, 0);
        wrapper.orderByAsc(ContractReminder::getReminderDate);

        return contractReminderMapper.selectList(wrapper).stream()
                .map(this::convertReminderToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setRenewalReminder(ContractReminderDTO dto) {
        Contract contract = getById(dto.getContractId());
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }

        ContractReminder reminder = new ContractReminder();
        reminder.setContractId(dto.getContractId());
        reminder.setReminderType(1); // 续签提醒
        reminder.setReminderDate(dto.getReminderDate() != null ?
                dto.getReminderDate() : contract.getEndDate().minusDays(30));
        reminder.setReminderStatus(1); // 待提醒
        reminder.setReminderMethod(dto.getReminderMethod() != null ? dto.getReminderMethod() : 1);
        reminder.setReceiverId(dto.getReceiverId());
        reminder.setReminderContent(dto.getReminderContent() != null ?
                dto.getReminderContent() : "合同即将到期，请考虑续签");
        contractReminderMapper.insert(reminder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleRenewalReminder(Long reminderId, Integer handleType) {
        ContractReminder reminder = contractReminderMapper.selectById(reminderId);
        if (reminder == null) {
            throw new BusinessException("提醒记录不存在");
        }

        reminder.setReminderStatus(3); // 已处理
        reminder.setHandleTime(LocalDateTime.now());
        contractReminderMapper.updateById(reminder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRenewalContract(Long contractId) {
        Contract original = getById(contractId);
        if (original == null) {
            throw new BusinessException("原合同不存在");
        }

        Contract renewal = new Contract();
        renewal.setContractCode(generateContractCode());
        renewal.setContractName(original.getContractName() + "(续签)");
        renewal.setSupplierId(original.getSupplierId());
        renewal.setContractType(original.getContractType());
        renewal.setContractAmount(original.getContractAmount());
        renewal.setCurrency(original.getCurrency());
        renewal.setStartDate(original.getEndDate().plusDays(1));
        renewal.setEndDate(original.getEndDate().plusYears(1));
        renewal.setContractStatus(1); // 草稿
        renewal.setPaymentMethod(original.getPaymentMethod());
        renewal.setDeliveryAddress(original.getDeliveryAddress());
        contractMapper.insert(renewal);

        // 创建初始版本
        createInitialVersion(renewal.getId());

        return renewal.getId();
    }

    // ==================== 合同到期预警 ====================

    @Override
    public List<ContractReminderVO> getExpiryWarnings(Integer days) {
        int warningDays = days != null ? days : 30;
        LocalDate warningDate = LocalDate.now().plusDays(warningDays);

        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Contract::getContractStatus, 4); // 执行中
        wrapper.between(Contract::getEndDate, LocalDate.now(), warningDate);
        wrapper.eq(Contract::getDeleted, 0);

        return contractMapper.selectList(wrapper).stream()
                .map(contract -> {
                    ContractReminderVO vo = new ContractReminderVO();
                    vo.setContractId(contract.getId());
                    vo.setContractCode(contract.getContractCode());
                    vo.setContractName(contract.getContractName());
                    vo.setReminderType(2);
                    vo.setReminderTypeName("到期预警");
                    vo.setReminderDate(contract.getEndDate());
                    long remaining = ChronoUnit.DAYS.between(LocalDate.now(), contract.getEndDate());
                    vo.setReminderContent("合同将于" + remaining + "天后到期");
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ContractVO> getExpiringContracts(Integer days) {
        int warningDays = days != null ? days : 30;
        LocalDate warningDate = LocalDate.now().plusDays(warningDays);

        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Contract::getContractStatus, 4); // 执行中
        wrapper.between(Contract::getEndDate, LocalDate.now(), warningDate);
        wrapper.eq(Contract::getDeleted, 0);

        return contractMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendExpiryNotification(Long contractId) {
        Contract contract = getById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }

        ContractReminder reminder = new ContractReminder();
        reminder.setContractId(contractId);
        reminder.setReminderType(2); // 到期预警
        reminder.setReminderDate(contract.getEndDate());
        reminder.setReminderStatus(2); // 已提醒
        reminder.setReminderMethod(1); // 系统消息
        reminder.setActualReminderTime(LocalDateTime.now());
        long remaining = ChronoUnit.DAYS.between(LocalDate.now(), contract.getEndDate());
        reminder.setReminderContent("合同将于" + remaining + "天后到期，请及时处理");
        contractReminderMapper.insert(reminder);
    }

    // ==================== 合同归档管理 ====================

    @Override
    public PageResult<ContractArchiveVO> queryArchivePage(ContractQueryDTO query) {
        Page<ContractArchive> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<ContractArchive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractArchive::getDeleted, 0);
        wrapper.orderByDesc(ContractArchive::getCreateTime);

        Page<ContractArchive> result = contractArchiveMapper.selectPage(page, wrapper);
        List<ContractArchiveVO> voList = result.getRecords().stream()
                .map(this::convertArchiveToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public ContractArchiveVO getArchiveDetail(Long contractId) {
        ContractArchive archive = contractArchiveMapper.selectOne(new LambdaQueryWrapper<ContractArchive>()
                .eq(ContractArchive::getContractId, contractId));
        if (archive == null) {
            return null;
        }
        return convertArchiveToVO(archive);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitArchive(ContractArchiveDTO dto) {
        Contract contract = getById(dto.getContractId());
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 5 && contract.getContractStatus() != 6) {
            throw new BusinessException("只能归档已完成或已终止的合同");
        }

        // 检查是否已归档
        ContractArchive existing = contractArchiveMapper.selectOne(new LambdaQueryWrapper<ContractArchive>()
                .eq(ContractArchive::getContractId, dto.getContractId()));
        if (existing != null && existing.getArchiveStatus() == 2) {
            throw new BusinessException("合同已归档");
        }

        ContractArchive archive = new ContractArchive();
        archive.setContractId(dto.getContractId());
        archive.setArchiveCode(generateArchiveCode());
        archive.setArchiveStatus(2); // 已归档
        archive.setArchiveLocation(dto.getArchiveLocation());
        archive.setArchiveDate(dto.getArchiveDate() != null ? dto.getArchiveDate() : LocalDate.now());
        archive.setArchiverId(1L); // TODO: 获取当前用户
        archive.setArchiverName("系统");
        archive.setArchiveRemark(dto.getArchiveRemark());
        contractArchiveMapper.insert(archive);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelArchive(Long contractId) {
        ContractArchive archive = contractArchiveMapper.selectOne(new LambdaQueryWrapper<ContractArchive>()
                .eq(ContractArchive::getContractId, contractId));
        if (archive == null) {
            throw new BusinessException("归档记录不存在");
        }

        archive.setArchiveStatus(1); // 待归档
        contractArchiveMapper.updateById(archive);
    }

    // ==================== 合同查询检索优化 ====================

    @Override
    public PageResult<ContractVO> advancedSearch(ContractQueryDTO query) {
        // 高级搜索支持更多条件
        Page<Contract> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getContractCode()), Contract::getContractCode, query.getContractCode());
        wrapper.like(StringUtils.isNotBlank(query.getContractName()), Contract::getContractName, query.getContractName());
        wrapper.eq(query.getSupplierId() != null, Contract::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getContractType() != null, Contract::getContractType, query.getContractType());
        wrapper.eq(query.getContractStatus() != null, Contract::getContractStatus, query.getContractStatus());

        // 支持日期范围查询
        if (query instanceof ContractQueryDTO) {
            // 可以扩展ContractQueryDTO添加更多查询条件
        }

        wrapper.eq(Contract::getDeleted, 0);
        wrapper.orderByDesc(Contract::getCreateTime);

        Page<Contract> result = page(page, wrapper);
        List<ContractVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public PageResult<ContractVO> fullTextSearch(String keyword, Integer page, Integer pageSize) {
        if (StringUtils.isBlank(keyword)) {
            return new PageResult<>(0L, new ArrayList<>());
        }

        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .like(Contract::getContractCode, keyword)
                .or().like(Contract::getContractName, keyword)
                .or().like(Contract::getRemark, keyword));
        wrapper.eq(Contract::getDeleted, 0);
        wrapper.orderByDesc(Contract::getCreateTime);

        Page<Contract> pageParam = new Page<>(page, pageSize);
        Page<Contract> result = page(pageParam, wrapper);

        List<ContractVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public ContractStatisticsVO getStatistics() {
        ContractStatisticsVO stats = new ContractStatisticsVO();

        // 统计各状态数量
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Contract::getDeleted, 0);
        List<Contract> allContracts = contractMapper.selectList(wrapper);

        stats.setTotalContracts((long) allContracts.size());
        stats.setDraftCount(allContracts.stream().filter(c -> c.getContractStatus() == 1).count());
        stats.setApprovalCount(allContracts.stream().filter(c -> c.getContractStatus() == 2).count());
        stats.setExecutingCount(allContracts.stream().filter(c -> c.getContractStatus() == 4).count());
        stats.setCompletedCount(allContracts.stream().filter(c -> c.getContractStatus() == 5).count());
        stats.setTerminatedCount(allContracts.stream().filter(c -> c.getContractStatus() == 6).count());

        // 统计金额
        stats.setTotalAmount(allContracts.stream()
                .filter(c -> c.getContractAmount() != null)
                .map(Contract::getContractAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 统计本月新增
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        List<Contract> monthlyNew = allContracts.stream()
                .filter(c -> c.getCreateTime() != null &&
                        c.getCreateTime().toLocalDate().isAfter(startOfMonth) ||
                        c.getCreateTime().toLocalDate().isEqual(startOfMonth))
                .collect(Collectors.toList());
        stats.setMonthlyNewCount((long) monthlyNew.size());
        stats.setMonthlyNewAmount(monthlyNew.stream()
                .filter(c -> c.getContractAmount() != null)
                .map(Contract::getContractAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 统计即将到期
        LocalDate warningDate = LocalDate.now().plusDays(30);
        stats.setExpiringCount(allContracts.stream()
                .filter(c -> c.getContractStatus() == 4 &&
                        c.getEndDate() != null &&
                        !c.getEndDate().isAfter(warningDate) &&
                        !c.getEndDate().isBefore(LocalDate.now()))
                .count());

        // 统计待归档
        stats.setPendingArchiveCount(allContracts.stream()
                .filter(c -> c.getContractStatus() == 5 || c.getContractStatus() == 6)
                .count());

        // 统计待处理变更
        LambdaQueryWrapper<ContractChange> changeWrapper = new LambdaQueryWrapper<>();
        changeWrapper.eq(ContractChange::getChangeStatus, 2); // 审批中
        stats.setPendingChangeCount(contractChangeMapper.selectCount(changeWrapper));

        return stats;
    }

    @Override
    public byte[] exportContracts(ContractQueryDTO query) {
        // TODO: 实现导出功能
        throw new BusinessException("导出功能待实现");
    }

    @Override
    public void importContracts(byte[] data) {
        // TODO: 实现导入功能
        throw new BusinessException("导入功能待实现");
    }

    // ==================== 私有辅助方法 ====================

    private String generateContractCode() {
        return "CON" + System.currentTimeMillis();
    }

    private String generateChangeCode() {
        return "CHG" + System.currentTimeMillis();
    }

    private String generateArchiveCode() {
        return "ARC" + System.currentTimeMillis();
    }

    private void createInitialVersion(Long contractId) {
        Contract contract = getById(contractId);
        ContractVersion version = new ContractVersion();
        version.setContractId(contractId);
        version.setVersionNumber(1);
        version.setVersionDescription("初始版本");
        version.setVersionFile(contract.getContractFile());
        version.setVersionStatus(2); // 当前版本
        contractVersionMapper.insert(version);
    }

    private void setupExpiryReminder(Contract contract) {
        if (contract.getEndDate() != null) {
            ContractReminder reminder = new ContractReminder();
            reminder.setContractId(contract.getId());
            reminder.setReminderType(2); // 到期预警
            reminder.setReminderDate(contract.getEndDate().minusDays(30));
            reminder.setReminderStatus(1); // 待提醒
            reminder.setReminderMethod(1); // 系统消息
            reminder.setReminderContent("合同将于30天后到期");
            contractReminderMapper.insert(reminder);
        }
    }

    private void applyChange(ContractChange change) {
        Contract contract = getById(change.getContractId());
        if (contract != null && change.getNewAmount() != null) {
            contract.setContractAmount(change.getNewAmount());
            contractMapper.updateById(contract);

            // 更新变更状态为已生效
            change.setChangeStatus(5);
            contractChangeMapper.updateById(change);

            // 创建新版本
            createNewVersion(change.getContractId(), change.getChangeReason());
        }
    }

    private ContractVO convertToVO(Contract contract) {
        ContractVO vo = new ContractVO();
        BeanUtils.copyProperties(contract, vo);

        if (contract.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(contract.getSupplierId());
            if (supplier != null) {
                vo.setSupplierName(supplier.getSupplierName());
                vo.setSupplierCode(supplier.getSupplierCode());
            }
        }

        vo.setContractTypeName(getContractTypeName(contract.getContractType()));
        vo.setContractStatusName(getStatusName(contract.getContractStatus()));

        // 计算剩余天数和即将到期标识
        if (contract.getEndDate() != null && contract.getContractStatus() == 4) {
            long remaining = ChronoUnit.DAYS.between(LocalDate.now(), contract.getEndDate());
            vo.setRemainingDays(remaining);
            vo.setExpiringSoon(remaining <= 30 && remaining >= 0);
        }

        // 获取当前版本号
        ContractVersion currentVersion = contractVersionMapper.selectOne(new LambdaQueryWrapper<ContractVersion>()
                .eq(ContractVersion::getContractId, contract.getId())
                .eq(ContractVersion::getVersionStatus, 2));
        if (currentVersion != null) {
            vo.setCurrentVersion(currentVersion.getVersionNumber());
        }

        return vo;
    }

    private ContractApprovalConfigVO convertConfigToVO(ContractApprovalConfig config) {
        ContractApprovalConfigVO vo = new ContractApprovalConfigVO();
        BeanUtils.copyProperties(config, vo);
        vo.setContractTypeName(getContractTypeName(config.getContractType()));

        // 加载审批节点
        LambdaQueryWrapper<ContractApprovalNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractApprovalNode::getConfigId, config.getId());
        wrapper.orderByAsc(ContractApprovalNode::getNodeOrder);

        List<ContractApprovalNodeVO> nodes = contractApprovalNodeMapper.selectList(wrapper).stream()
                .map(this::convertNodeToVO)
                .collect(Collectors.toList());
        vo.setNodes(nodes);

        return vo;
    }

    private ContractApprovalNodeVO convertNodeToVO(ContractApprovalNode node) {
        ContractApprovalNodeVO vo = new ContractApprovalNodeVO();
        BeanUtils.copyProperties(node, vo);
        vo.setApproverTypeName(getApproverTypeName(node.getApproverType()));
        return vo;
    }

    private ContractVersionVO convertVersionToVO(ContractVersion version) {
        ContractVersionVO vo = new ContractVersionVO();
        BeanUtils.copyProperties(version, vo);
        vo.setVersionStatusName(version.getVersionStatus() == 2 ? "当前版本" : "历史版本");
        return vo;
    }

    private ContractProgressVO convertProgressToVO(ContractProgress progress) {
        ContractProgressVO vo = new ContractProgressVO();
        BeanUtils.copyProperties(progress, vo);
        vo.setProgressTypeName(getProgressTypeName(progress.getProgressType()));
        vo.setProgressStatusName(getProgressStatusName(progress.getProgressStatus()));

        // 判断是否延期
        if (progress.getPlannedDate() != null && progress.getActualDate() != null) {
            vo.setIsDelayed(progress.getActualDate().isAfter(progress.getPlannedDate()));
        } else if (progress.getPlannedDate() != null && progress.getProgressStatus() != 3) {
            vo.setIsDelayed(LocalDate.now().isAfter(progress.getPlannedDate()));
        } else {
            vo.setIsDelayed(false);
        }

        return vo;
    }

    private ContractChangeVO convertChangeToVO(ContractChange change) {
        ContractChangeVO vo = new ContractChangeVO();
        BeanUtils.copyProperties(change, vo);
        vo.setChangeTypeName(getChangeTypeName(change.getChangeType()));
        vo.setChangeStatusName(getChangeStatusName(change.getChangeStatus()));

        if (change.getOriginalAmount() != null && change.getNewAmount() != null) {
            vo.setAmountDifference(change.getNewAmount().subtract(change.getOriginalAmount()));
        }

        return vo;
    }

    private ContractArchiveVO convertArchiveToVO(ContractArchive archive) {
        ContractArchiveVO vo = new ContractArchiveVO();
        BeanUtils.copyProperties(archive, vo);

        Contract contract = getById(archive.getContractId());
        if (contract != null) {
            vo.setContractCode(contract.getContractCode());
            vo.setContractName(contract.getContractName());
        }

        vo.setArchiveStatusName(archive.getArchiveStatus() == 2 ? "已归档" : "待归档");
        return vo;
    }

    private ContractReminderVO convertReminderToVO(ContractReminder reminder) {
        ContractReminderVO vo = new ContractReminderVO();
        BeanUtils.copyProperties(reminder, vo);

        Contract contract = getById(reminder.getContractId());
        if (contract != null) {
            vo.setContractCode(contract.getContractCode());
            vo.setContractName(contract.getContractName());
        }

        vo.setReminderTypeName(getReminderTypeName(reminder.getReminderType()));
        vo.setReminderStatusName(getReminderStatusName(reminder.getReminderStatus()));
        vo.setReminderMethodName(getReminderMethodName(reminder.getReminderMethod()));

        return vo;
    }

    private List<ContractApprovalVO> getApprovalList(Long contractId) {
        LambdaQueryWrapper<ContractApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractApproval::getContractId, contractId);
        wrapper.orderByAsc(ContractApproval::getNodeOrder);

        return contractApprovalMapper.selectList(wrapper).stream()
                .map(a -> {
                    ContractApprovalVO vo = new ContractApprovalVO();
                    BeanUtils.copyProperties(a, vo);
                    vo.setApprovalStatusName(getApprovalStatusName(a.getApprovalStatus()));
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private List<ContractChangeVO> getChangeListByContractId(Long contractId) {
        LambdaQueryWrapper<ContractChange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractChange::getContractId, contractId);
        wrapper.eq(ContractChange::getDeleted, 0);
        wrapper.orderByDesc(ContractChange::getCreateTime);

        return contractChangeMapper.selectList(wrapper).stream()
                .map(this::convertChangeToVO)
                .collect(Collectors.toList());
    }

    private ContractArchiveVO getArchiveInfo(Long contractId) {
        ContractArchive archive = contractArchiveMapper.selectOne(new LambdaQueryWrapper<ContractArchive>()
                .eq(ContractArchive::getContractId, contractId));
        if (archive == null) {
            return null;
        }
        return convertArchiveToVO(archive);
    }

    private String getContractTypeName(Integer contractType) {
        if (contractType == null) return "";
        switch (contractType) {
            case 1: return "采购合同";
            case 2: return "框架协议";
            default: return "";
        }
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "草稿";
            case 2: return "审批中";
            case 3: return "已签订";
            case 4: return "执行中";
            case 5: return "已完成";
            case 6: return "已终止";
            default: return "";
        }
    }

    private String getApprovalStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "待审批";
            case 2: return "已通过";
            case 3: return "已拒绝";
            default: return "";
        }
    }

    private String getProgressTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "付款进度";
            case 2: return "交货进度";
            case 3: return "验收进度";
            default: return "";
        }
    }

    private String getProgressStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "待执行";
            case 2: return "执行中";
            case 3: return "已完成";
            case 4: return "已延期";
            default: return "";
        }
    }

    private String getChangeTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "金额变更";
            case 2: return "期限变更";
            case 3: return "条款变更";
            case 4: return "其他变更";
            default: return "";
        }
    }

    private String getChangeStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "草稿";
            case 2: return "审批中";
            case 3: return "已通过";
            case 4: return "已拒绝";
            case 5: return "已生效";
            case 6: return "已撤销";
            default: return "";
        }
    }

    private String getReminderTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "续签提醒";
            case 2: return "到期预警";
            case 3: return "付款提醒";
            default: return "";
        }
    }

    private String getReminderStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "待提醒";
            case 2: return "已提醒";
            case 3: return "已处理";
            default: return "";
        }
    }

    private String getReminderMethodName(Integer method) {
        if (method == null) return "";
        switch (method) {
            case 1: return "系统消息";
            case 2: return "邮件";
            case 3: return "短信";
            default: return "";
        }
    }

    private String getApproverTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "指定人员";
            case 2: return "部门负责人";
            case 3: return "角色审批";
            default: return "";
        }
    }

    private String getTemplateName(Integer templateType) {
        if (templateType == null) return "默认模板";
        switch (templateType) {
            case 1: return "采购合同模板";
            case 2: return "框架协议模板";
            case 3: return "服务合同模板";
            default: return "默认模板";
        }
    }

    private List<ContractTermVO> getStandardTerms(Integer templateType) {
        List<ContractTermVO> terms = new ArrayList<>();
        terms.add(createTerm(1L, "T001", "合同标的", "明确采购商品/服务的名称、规格、数量", 1, true, 1));
        terms.add(createTerm(2L, "T002", "合同金额", "明确合同总金额及付款方式", 1, true, 2));
        terms.add(createTerm(3L, "T003", "交付条款", "明确交付时间、地点及方式", 1, true, 3));
        terms.add(createTerm(4L, "T004", "质量标准", "明确商品/服务的质量要求及验收标准", 1, true, 4));
        return terms;
    }

    private List<ContractTermVO> getOptionalTerms(Integer templateType) {
        List<ContractTermVO> terms = new ArrayList<>();
        terms.add(createTerm(5L, "T005", "保密条款", "双方对商业信息保密的约定", 2, false, 1));
        terms.add(createTerm(6L, "T006", "违约责任", "明确违约情形及责任承担", 2, false, 2));
        terms.add(createTerm(7L, "T007", "争议解决", "明确争议解决方式及管辖法院", 2, false, 3));
        return terms;
    }

    private ContractTermVO createTerm(Long id, String code, String name, String content,
            Integer type, Boolean required, Integer sortOrder) {
        ContractTermVO term = new ContractTermVO();
        term.setTermId(id);
        term.setTermCode(code);
        term.setTermName(name);
        term.setTermContent(content);
        term.setTermType(type);
        term.setRequired(required);
        term.setSortOrder(sortOrder);
        return term;
    }

    private SupplierPreviewVO getSupplierPreview(Long supplierId) {
        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) return null;

        SupplierPreviewVO vo = new SupplierPreviewVO();
        vo.setSupplierId(supplier.getId());
        vo.setSupplierName(supplier.getSupplierName());
        vo.setSupplierCode(supplier.getSupplierCode());
        vo.setContactName(supplier.getContactPerson());
        vo.setContactPhone(supplier.getContactPhone());
        vo.setAddress(supplier.getAddress());
        return vo;
    }

    private ProjectPreviewVO getProjectPreview(Long projectId) {
        BidProject project = bidProjectMapper.selectById(projectId);
        if (project == null) return null;

        ProjectPreviewVO vo = new ProjectPreviewVO();
        vo.setProjectId(project.getId());
        vo.setProjectCode(project.getProjectCode());
        vo.setProjectName(project.getProjectName());
        vo.setWinningSupplierId(project.getWinningSupplierId());
        vo.setWinningAmount(project.getWinningAmount());
        vo.setDeliveryAddress(project.getDeliveryAddress());
        vo.setPaymentTerms(project.getPaymentTerms());

        if (project.getWinningSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(project.getWinningSupplierId());
            if (supplier != null) {
                vo.setWinningSupplierName(supplier.getSupplierName());
            }
        }

        return vo;
    }

    private ContractProgressSummaryVO.ProgressDetail getTypeProgress(List<ContractProgressVO> list, Integer type) {
        List<ContractProgressVO> filtered = list.stream()
                .filter(p -> p.getProgressType().equals(type))
                .collect(Collectors.toList());

        ContractProgressSummaryVO.ProgressDetail detail = new ContractProgressSummaryVO.ProgressDetail();
        detail.setCount(filtered.size());
        detail.setPlannedAmount(filtered.stream()
                .filter(p -> p.getPlannedAmount() != null)
                .map(ContractProgressVO::getPlannedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        detail.setActualAmount(filtered.stream()
                .filter(p -> p.getActualAmount() != null)
                .map(ContractProgressVO::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        detail.setDelayed(filtered.stream().anyMatch(p -> Boolean.TRUE.equals(p.getIsDelayed())));

        if (!filtered.isEmpty()) {
            BigDecimal total = filtered.stream()
                    .filter(p -> p.getCompletionPercent() != null)
                    .map(ContractProgressVO::getCompletionPercent)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            detail.setCompletionPercent(total.divide(BigDecimal.valueOf(filtered.size()), 2, RoundingMode.HALF_UP));
        } else {
            detail.setCompletionPercent(BigDecimal.ZERO);
        }

        return detail;
    }
}