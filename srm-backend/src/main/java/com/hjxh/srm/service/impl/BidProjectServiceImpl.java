package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.bidding.*;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.BidProjectService;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.vo.bidding.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 招标项目服务实现（增强版）
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class BidProjectServiceImpl extends ServiceImpl<BidProjectMapper, BidProject> implements BidProjectService {

    @Autowired
    private BidProjectMapper bidProjectMapper;

    @Autowired
    private BidProjectItemMapper bidProjectItemMapper;

    @Autowired
    private BidProjectFileMapper bidProjectFileMapper;

    @Autowired
    private BidInviteSupplierMapper bidInviteSupplierMapper;

    @Autowired
    private BidRecordMapper bidRecordMapper;

    @Autowired
    private BidTenderItemMapper bidTenderItemMapper;

    @Autowired
    private BidEvaluationCommitteeMapper bidEvaluationCommitteeMapper;

    @Autowired
    private BidEvaluationCriteriaMapper bidEvaluationCriteriaMapper;

    @Autowired
    private BidEvaluationScoreMapper bidEvaluationScoreMapper;

    @Autowired
    private BidEvaluationResultMapper bidEvaluationResultMapper;

    @Autowired
    private BidAnnouncementMapper bidAnnouncementMapper;

    @Autowired
    private BidOpeningRecordMapper bidOpeningRecordMapper;

    @Autowired
    private BidAwardRecordMapper bidAwardRecordMapper;

    @Autowired
    private BidTemplateMapper bidTemplateMapper;

    @Autowired
    private BidHistoryPriceMapper bidHistoryPriceMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private SupplierCategoryMapper supplierCategoryMapper;

    // ==================== 招标项目管理 ====================

    @Override
    public PageResult<BidProjectVO> queryPage(BidProjectQueryDTO query) {
        LambdaQueryWrapper<BidProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getProjectCode()), BidProject::getProjectCode, query.getProjectCode());
        wrapper.like(StringUtils.isNotBlank(query.getProjectName()), BidProject::getProjectName, query.getProjectName());
        wrapper.eq(query.getBidType() != null, BidProject::getBidType, query.getBidType());
        wrapper.eq(query.getProjectStatus() != null, BidProject::getProjectStatus, query.getProjectStatus());
        // 注意：不要手动添加deleted条件，@TableLogic注解会自动处理逻辑删除
        wrapper.orderByDesc(BidProject::getCreateTime);

        // 先查询总数
        Long total = this.count(wrapper);
        System.out.println("======== BidProject count query result: " + total + " ========");

        // 再分页查询数据
        Page<BidProject> page = new Page<>(query.getPage(), query.getPageSize(), false);
        Page<BidProject> result = page(page, wrapper);

        List<BidProjectVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());

        return PageResult.of(voList, result.getCurrent(), result.getSize(), total);
    }

    @Override
    public BidProjectVO getDetailById(Long id) {
        BidProject project = getById(id);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        BidProjectVO vo = convertToVO(project);

        // 获取物料明细
        List<BidProjectItem> items = bidProjectItemMapper.selectByProjectId(id);
        vo.setItems(items.stream().map(this::convertToItemVO).collect(Collectors.toList()));

        // 获取文件列表
        List<BidProjectFile> files = bidProjectFileMapper.selectByProjectId(id);
        vo.setFiles(files.stream().map(this::convertToFileVO).collect(Collectors.toList()));

        // 获取邀请供应商列表
        List<BidInviteSupplier> inviteSuppliers = bidInviteSupplierMapper.selectByProjectId(id);
        vo.setInviteSuppliers(inviteSuppliers.stream().map(this::convertToInviteSupplierVO).collect(Collectors.toList()));

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProject(BidProjectSaveDTO dto) {
        BidProject project = new BidProject();
        BeanUtils.copyProperties(dto, project);
        project.setProjectCode(generateProjectCode());
        project.setProjectStatus(1); // 草稿状态
        project.setCurrency("CNY");
        project.setFlowStatus(0); // 未提交审批

        // 设置默认值
        if (project.getProcurementType() == null) project.setProcurementType(1);
        if (project.getProcurementMethod() == null) project.setProcurementMethod(1);
        if (project.getEvaluationMethod() == null) project.setEvaluationMethod(1);
        if (project.getBondRequired() == null) project.setBondRequired(0);
        if (project.getMaxRounds() == null) project.setMaxRounds(1);
        if (project.getCurrentRound() == null) project.setCurrentRound(1);
        if (project.getAllowPartialBid() == null) project.setAllowPartialBid(1);
        if (project.getInvitedSupplierCount() == null) project.setInvitedSupplierCount(0);
        if (project.getSubmittedSupplierCount() == null) project.setSubmittedSupplierCount(0);

        bidProjectMapper.insert(project);

        // 保存物料明细
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            saveProjectItemsInternal(project.getId(), dto.getItems());
        }

        // 保存邀请供应商（邀请招标时）
        if (dto.getBidType() == 2 && dto.getInviteSupplierIds() != null && !dto.getInviteSupplierIds().isEmpty()) {
            addInviteSuppliersInternal(project.getId(), dto.getInviteSupplierIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProject(BidProjectSaveDTO dto) {
        BidProject project = getById(dto.getId());
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() != 1) {
            throw new BusinessException("只能修改草稿状态的招标项目");
        }
        BeanUtils.copyProperties(dto, project, "projectCode", "projectStatus", "createTime", "createBy");
        bidProjectMapper.updateById(project);

        // 更新物料明细
        if (dto.getItems() != null) {
            // 删除原有物料明细
            bidProjectItemMapper.deleteByProjectId(dto.getId());
            // 保存新物料明细
            if (!dto.getItems().isEmpty()) {
                saveProjectItemsInternal(dto.getId(), dto.getItems());
            }
        }

        // 更新邀请供应商
        if (dto.getBidType() == 2 && dto.getInviteSupplierIds() != null) {
            // 删除原有邀请
            new LambdaQueryWrapper<BidInviteSupplier>()
                .eq(BidInviteSupplier::getProjectId, dto.getId());
            bidInviteSupplierMapper.delete(new LambdaQueryWrapper<BidInviteSupplier>()
                .eq(BidInviteSupplier::getProjectId, dto.getId()));
            // 添加新邀请
            if (!dto.getInviteSupplierIds().isEmpty()) {
                addInviteSuppliersInternal(dto.getId(), dto.getInviteSupplierIds());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProjects(List<Long> ids) {
        for (Long id : ids) {
            BidProject project = new BidProject();
            project.setId(id);
            project.setDeleted(1);
            bidProjectMapper.updateById(project);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishProject(Long id) {
        BidProject project = getById(id);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() != 1) {
            throw new BusinessException("只能发布草稿状态的招标项目");
        }

        // 检查是否需要审批
        // if (project.getFlowStatus() != 2) {
        //     throw new BusinessException("项目未通过审批，不能发布");
        // }

        project.setProjectStatus(2); // 发布中
        bidProjectMapper.updateById(project);

        // 自动发送邀请通知
        if (project.getBidType() == 2) {
            sendInviteNotifications(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeProject(Long id) {
        BidProject project = getById(id);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() != 2) {
            throw new BusinessException("只能撤销发布中状态的招标项目");
        }
        project.setProjectStatus(1); // 回到草稿
        bidProjectMapper.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long cloneProject(Long id) {
        BidProject source = getById(id);
        if (source == null) {
            throw new BusinessException("招标项目不存在");
        }

        // 复制项目基本信息
        BidProject newProject = new BidProject();
        BeanUtils.copyProperties(source, newProject, "id", "projectCode", "projectStatus", "createTime", "createBy");
        newProject.setProjectCode(generateProjectCode());
        newProject.setProjectStatus(1); // 草稿状态
        newProject.setFlowStatus(0);
        newProject.setInvitedSupplierCount(0);
        newProject.setSubmittedSupplierCount(0);
        newProject.setLowestBidAmount(null);
        newProject.setHighestBidAmount(null);
        newProject.setWinningSupplierId(null);
        newProject.setWinningAmount(null);

        bidProjectMapper.insert(newProject);

        // 复制物料明细
        List<BidProjectItem> items = bidProjectItemMapper.selectByProjectId(id);
        if (!items.isEmpty()) {
            List<BidProjectItem> newItems = items.stream().map(item -> {
                BidProjectItem newItem = new BidProjectItem();
                BeanUtils.copyProperties(item, newItem, "id", "createTime", "createBy");
                newItem.setProjectId(newProject.getId());
                return newItem;
            }).collect(Collectors.toList());
            bidProjectItemMapper.batchInsert(newItems);
        }

        return newProject.getId();
    }

    // ==================== 物料明细管理 ====================

    @Override
    public List<BidProjectItemVO> getProjectItems(Long projectId) {
        List<BidProjectItem> items = bidProjectItemMapper.selectByProjectId(projectId);
        return items.stream().map(this::convertToItemVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProjectItems(Long projectId, List<BidProjectSaveDTO.BidItemDTO> items) {
        saveProjectItemsInternal(projectId, items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProjectItems(List<Long> itemIds) {
        for (Long itemId : itemIds) {
            BidProjectItem item = new BidProjectItem();
            item.setId(itemId);
            item.setDeleted(1);
            bidProjectItemMapper.updateById(item);
        }
    }

    private void saveProjectItemsInternal(Long projectId, List<BidProjectSaveDTO.BidItemDTO> items) {
        int sortOrder = 1;
        for (BidProjectSaveDTO.BidItemDTO dto : items) {
            BidProjectItem item = new BidProjectItem();
            item.setProjectId(projectId);
            item.setItemCode(dto.getMaterialCode());
            item.setItemName(dto.getMaterialName());
            item.setSpecification(dto.getSpecification());
            item.setUnit(dto.getUnit());
            item.setQuantity(dto.getQuantity());
            item.setEstimatedPrice(dto.getReferencePrice());
            item.setEstimatedAmount(dto.getReferenceAmount());
            if (dto.getDeliveryDate() != null && !dto.getDeliveryDate().isEmpty()) {
                item.setDeliveryDate(LocalDate.parse(dto.getDeliveryDate()));
            }
            item.setQualityRequirement(dto.getQualityRequirement());
            item.setTechnicalParams(dto.getTechnicalParams());
            item.setRemark(dto.getRemark());
            item.setSortOrder(sortOrder++);
            bidProjectItemMapper.insert(item);
        }
    }

    // ==================== 文件管理 ====================

    @Override
    public List<BidProjectFileVO> getProjectFiles(Long projectId) {
        List<BidProjectFile> files = bidProjectFileMapper.selectByProjectId(projectId);
        return files.stream().map(this::convertToFileVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadProjectFile(Long projectId, Integer fileType, String fileName, String filePath, Long fileSize) {
        BidProjectFile file = new BidProjectFile();
        file.setProjectId(projectId);
        file.setFileType(fileType);
        file.setFileName(fileName);
        file.setFilePath(filePath);
        file.setFileSize(fileSize);
        file.setUploadTime(LocalDateTime.now());
        file.setUploadUser(SecurityUtils.getCurrentUsername());
        file.setDownloadCount(0);
        file.setIsPublic(1);
        bidProjectFileMapper.insert(file);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProjectFile(Long fileId) {
        BidProjectFile file = new BidProjectFile();
        file.setId(fileId);
        file.setDeleted(1);
        bidProjectFileMapper.updateById(file);
    }

    @Override
    public BidProjectFileVO downloadProjectFile(Long fileId) {
        BidProjectFile file = bidProjectFileMapper.selectById(fileId);
        if (file == null) {
            throw new BusinessException("文件不存在");
        }
        // 增加下载次数
        file.setDownloadCount(file.getDownloadCount() + 1);
        bidProjectFileMapper.updateById(file);
        return convertToFileVO(file);
    }

    // ==================== 邀请供应商管理 ====================

    @Override
    public List<BidInviteSupplierVO> getInviteSuppliers(Long projectId) {
        List<BidInviteSupplier> inviteSuppliers = bidInviteSupplierMapper.selectByProjectId(projectId);
        return inviteSuppliers.stream().map(this::convertToInviteSupplierVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addInviteSuppliers(Long projectId, List<Long> supplierIds) {
        addInviteSuppliersInternal(projectId, supplierIds);
    }

    private void addInviteSuppliersInternal(Long projectId, List<Long> supplierIds) {
        BidProject project = getById(projectId);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }

        for (Long supplierId : supplierIds) {
            // 检查是否已邀请
            BidInviteSupplier existing = bidInviteSupplierMapper.selectByProjectAndSupplier(projectId, supplierId);
            if (existing != null) {
                continue;
            }

            Supplier supplier = supplierMapper.selectById(supplierId);
            if (supplier == null) {
                continue;
            }

            BidInviteSupplier invite = new BidInviteSupplier();
            invite.setProjectId(projectId);
            invite.setSupplierId(supplierId);
            invite.setSupplierName(supplier.getSupplierName());
            invite.setInviteStatus(0); // 待发送
            invite.setIsBid(0);
            bidInviteSupplierMapper.insert(invite);
        }

        // 更新邀请供应商数量
        Long count = bidInviteSupplierMapper.selectCount(new LambdaQueryWrapper<BidInviteSupplier>()
            .eq(BidInviteSupplier::getProjectId, projectId)
            .eq(BidInviteSupplier::getDeleted, 0));
        project.setInvitedSupplierCount(count.intValue());
        bidProjectMapper.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendInviteNotification(Long projectId, Long supplierId) {
        BidInviteSupplier invite = bidInviteSupplierMapper.selectByProjectAndSupplier(projectId, supplierId);
        if (invite == null) {
            throw new BusinessException("邀请记录不存在");
        }
        invite.setInviteStatus(1); // 已发送
        invite.setInviteTime(LocalDateTime.now());
        bidInviteSupplierMapper.updateById(invite);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendInviteNotifications(Long projectId) {
        List<BidInviteSupplier> invites = bidInviteSupplierMapper.selectByProjectId(projectId);
        for (BidInviteSupplier invite : invites) {
            if (invite.getInviteStatus() == 0) {
                invite.setInviteStatus(1); // 已发送
                invite.setInviteTime(LocalDateTime.now());
                bidInviteSupplierMapper.updateById(invite);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInvite(Long projectId, Long supplierId) {
        BidInviteSupplier invite = bidInviteSupplierMapper.selectByProjectAndSupplier(projectId, supplierId);
        if (invite == null) {
            throw new BusinessException("邀请记录不存在");
        }
        invite.setDeleted(1);
        bidInviteSupplierMapper.updateById(invite);

        // 更新邀请供应商数量
        BidProject project = getById(projectId);
        Long count = bidInviteSupplierMapper.selectCount(new LambdaQueryWrapper<BidInviteSupplier>()
            .eq(BidInviteSupplier::getProjectId, projectId)
            .eq(BidInviteSupplier::getDeleted, 0));
        project.setInvitedSupplierCount(count.intValue());
        bidProjectMapper.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void respondInvite(Long projectId, Integer accept, String refuseReason) {
        Long supplierId = SecurityUtils.getCurrentSupplierId();
        if (supplierId == null) {
            throw new BusinessException("当前用户不是供应商用户");
        }

        BidInviteSupplier invite = bidInviteSupplierMapper.selectByProjectAndSupplier(projectId, supplierId);
        if (invite == null) {
            throw new BusinessException("邀请记录不存在");
        }

        if (accept == 1) {
            invite.setInviteStatus(2); // 已接受
            invite.setAcceptTime(LocalDateTime.now());
        } else {
            invite.setInviteStatus(3); // 已拒绝
            invite.setRefuseReason(refuseReason);
        }
        bidInviteSupplierMapper.updateById(invite);
    }

    // ==================== 投标管理 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitBid(Long projectId, BidSubmitDTO dto) {
        BidProject project = getById(projectId);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() != 2) {
            throw new BusinessException("招标项目未开放投标");
        }

        Long supplierId = SecurityUtils.getCurrentSupplierId();
        if (supplierId == null) {
            throw new BusinessException("当前用户不是供应商用户");
        }

        // 检查是否已投标
        LambdaQueryWrapper<BidRecord> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(BidRecord::getProjectId, projectId);
        checkWrapper.eq(BidRecord::getSupplierId, supplierId);
        if (bidRecordMapper.selectCount(checkWrapper) > 0) {
            throw new BusinessException("您已投标，不能重复投标");
        }

        // 保存投标记录
        BidRecord record = new BidRecord();
        record.setProjectId(projectId);
        record.setSupplierId(supplierId);
        record.setTenderCode(generateTenderCode());
        record.setTenderAmount(dto.getTotalAmount());
        record.setSubmitTime(LocalDateTime.now());
        record.setTenderStatus(1); // 已提交
        record.setBidRound(project.getCurrentRound());
        bidRecordMapper.insert(record);

        // 保存投标物料明细
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (BidSubmitDTO.BidQuoteItemDTO itemDTO : dto.getItems()) {
                BidTenderItem item = new BidTenderItem();
                item.setTenderId(record.getId());
                item.setProjectId(projectId);
                item.setProjectItemId(itemDTO.getBidItemId());
                item.setUnitPrice(itemDTO.getQuotePrice());
                // 计算金额（需要获取物料数量）
                BidProjectItem projectItem = bidProjectItemMapper.selectById(itemDTO.getBidItemId());
                if (projectItem != null) {
                    item.setItemCode(projectItem.getItemCode());
                    item.setItemName(projectItem.getItemName());
                    item.setSpecification(projectItem.getSpecification());
                    item.setUnit(projectItem.getUnit());
                    item.setQuantity(projectItem.getQuantity());
                    item.setAmount(projectItem.getQuantity().multiply(itemDTO.getQuotePrice()));
                    totalAmount = totalAmount.add(item.getAmount());
                }
                bidTenderItemMapper.insert(item);
            }
            // 更新投标总金额
            record.setTenderAmount(totalAmount);
            bidRecordMapper.updateById(record);
        }

        // 更新项目投标统计
        updateProjectBidStats(projectId);

        // 更新邀请供应商投标状态
        BidInviteSupplier invite = bidInviteSupplierMapper.selectByProjectAndSupplier(projectId, supplierId);
        if (invite != null) {
            invite.setIsBid(1);
            bidInviteSupplierMapper.updateById(invite);
        }
    }

    private void updateProjectBidStats(Long projectId) {
        List<BidRecord> records = bidRecordMapper.selectList(new LambdaQueryWrapper<BidRecord>()
            .eq(BidRecord::getProjectId, projectId)
            .eq(BidRecord::getDeleted, 0));

        if (!records.isEmpty()) {
            BigDecimal minAmount = records.stream()
                .map(BidRecord::getTenderAmount)
                .filter(Objects::nonNull)
                .min(BigDecimal::compareTo)
                .orElse(null);
            BigDecimal maxAmount = records.stream()
                .map(BidRecord::getTenderAmount)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(null);

            BidProject project = new BidProject();
            project.setId(projectId);
            project.setSubmittedSupplierCount(records.size());
            project.setLowestBidAmount(minAmount);
            project.setHighestBidAmount(maxAmount);
            bidProjectMapper.updateById(project);
        }
    }

    @Override
    public List<BidProjectVO> listForSupplier(Long supplierId) {
        LambdaQueryWrapper<BidProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BidProject::getProjectStatus, 2); // 发布中
        wrapper.eq(BidProject::getDeleted, 0);
        wrapper.orderByDesc(BidProject::getCreateTime);
        List<BidProject> projects = list(wrapper);
        return projects.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<BidRecordVO> getBidRecords(Long projectId) {
        LambdaQueryWrapper<BidRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BidRecord::getProjectId, projectId);
        wrapper.eq(BidRecord::getDeleted, 0);
        wrapper.orderByDesc(BidRecord::getSubmitTime);
        List<BidRecord> records = bidRecordMapper.selectList(wrapper);
        return records.stream().map(this::convertToBidRecordVO).collect(Collectors.toList());
    }

    @Override
    public List<BidRecordVO> getSupplierBidRecords(Long supplierId) {
        LambdaQueryWrapper<BidRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BidRecord::getSupplierId, supplierId);
        wrapper.eq(BidRecord::getDeleted, 0);
        wrapper.orderByDesc(BidRecord::getSubmitTime);
        List<BidRecord> records = bidRecordMapper.selectList(wrapper);
        return records.stream().map(this::convertToBidRecordVO).collect(Collectors.toList());
    }

    @Override
    public BidRecordVO getTenderDetail(Long tenderId) {
        BidRecord record = bidRecordMapper.selectById(tenderId);
        if (record == null) {
            throw new BusinessException("投标记录不存在");
        }
        BidRecordVO vo = convertToBidRecordVO(record);

        // 获取投标物料明细
        List<BidTenderItem> items = bidTenderItemMapper.selectByTenderId(tenderId);
        vo.setItems(items.stream().map(this::convertToTenderItemVO).collect(Collectors.toList()));

        return vo;
    }

    // ==================== 开标管理 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void openBid(Long id) {
        BidProject project = getById(id);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() != 2) {
            throw new BusinessException("只能开标发布中状态的招标项目");
        }
        project.setProjectStatus(3); // 开标中
        bidProjectMapper.updateById(project);

        // 创建开标记录
        List<BidRecord> records = bidRecordMapper.selectList(new LambdaQueryWrapper<BidRecord>()
            .eq(BidRecord::getProjectId, id)
            .eq(BidRecord::getDeleted, 0));

        String currentUser = SecurityUtils.getCurrentUsername();
        for (BidRecord record : records) {
            BidOpeningRecord opening = new BidOpeningRecord();
            opening.setProjectId(id);
            opening.setTenderId(record.getId());
            opening.setSupplierId(record.getSupplierId());
            opening.setSupplierName(getSupplierName(record.getSupplierId()));
            opening.setTenderAmount(record.getTenderAmount());
            opening.setOpenTime(LocalDateTime.now());
            opening.setOpenUser(currentUser);
            opening.setIsValid(1);
            bidOpeningRecordMapper.insert(opening);

            // 更新投标记录状态
            record.setTenderStatus(2); // 已开标
            bidRecordMapper.updateById(record);
        }
    }

    @Override
    public List<BidOpeningRecordVO> getOpeningRecords(Long projectId) {
        List<BidOpeningRecord> records = bidOpeningRecordMapper.selectByProjectId(projectId);
        return records.stream().map(this::convertToOpeningRecordVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidBid(Long tenderId, String invalidReason) {
        BidRecord record = bidRecordMapper.selectById(tenderId);
        if (record == null) {
            throw new BusinessException("投标记录不存在");
        }
        record.setIsValid(0);
        record.setInvalidReason(invalidReason);
        bidRecordMapper.updateById(record);

        // 更新开标记录
        BidOpeningRecord opening = bidOpeningRecordMapper.selectByTenderId(tenderId);
        if (opening != null) {
            opening.setIsValid(0);
            opening.setInvalidReason(invalidReason);
            bidOpeningRecordMapper.updateById(opening);
        }
    }

    // ==================== 评标管理 ====================

    @Override
    public List<BidCommitteeVO> getEvaluationCommittee(Long projectId) {
        List<BidEvaluationCommittee> committee = bidEvaluationCommitteeMapper.selectByProjectId(projectId);
        return committee.stream().map(this::convertToCommitteeVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setEvaluationCommittee(BidCommitteeDTO dto) {
        // 删除原有评委
        bidEvaluationCommitteeMapper.delete(new LambdaQueryWrapper<BidEvaluationCommittee>()
            .eq(BidEvaluationCommittee::getProjectId, dto.getProjectId()));

        // 添加新评委
        if (dto.getEvaluators() != null && !dto.getEvaluators().isEmpty()) {
            for (BidCommitteeDTO.EvaluatorDTO evaluator : dto.getEvaluators()) {
                BidEvaluationCommittee committee = new BidEvaluationCommittee();
                committee.setProjectId(dto.getProjectId());
                committee.setUserId(evaluator.getUserId());
                committee.setUserName(evaluator.getUserName());
                committee.setDepartment(evaluator.getDepartment());
                committee.setRoleType(evaluator.getRoleType());
                committee.setExpertise(evaluator.getExpertise());
                committee.setIsEvaluated(0);
                bidEvaluationCommitteeMapper.insert(committee);
            }
        }
    }

    @Override
    public List<BidCriteriaVO> getEvaluationCriteria(Long projectId) {
        List<BidEvaluationCriteria> criteria = bidEvaluationCriteriaMapper.selectByProjectId(projectId);
        return criteria.stream().map(this::convertToCriteriaVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setEvaluationCriteria(BidCriteriaDTO dto) {
        // 删除原有标准
        bidEvaluationCriteriaMapper.delete(new LambdaQueryWrapper<BidEvaluationCriteria>()
            .eq(BidEvaluationCriteria::getProjectId, dto.getProjectId()));

        // 添加新标准
        if (dto.getCriteriaList() != null && !dto.getCriteriaList().isEmpty()) {
            for (BidCriteriaDTO.CriteriaItemDTO item : dto.getCriteriaList()) {
                BidEvaluationCriteria criteria = new BidEvaluationCriteria();
                criteria.setProjectId(dto.getProjectId());
                criteria.setCriteriaType(item.getCriteriaType());
                criteria.setCriteriaName(item.getCriteriaName());
                criteria.setCriteriaDesc(item.getCriteriaDesc());
                criteria.setMaxScore(item.getMaxScore());
                criteria.setWeight(item.getWeight());
                criteria.setScoringRule(item.getScoringRule());
                criteria.setScoringMethod(item.getScoringMethod());
                criteria.setFormula(item.getFormula());
                criteria.setSortOrder(item.getSortOrder());
                criteria.setIsRequired(item.getIsRequired());
                bidEvaluationCriteriaMapper.insert(criteria);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitEvaluationScore(List<BidEvaluationScoreDTO> scores) {
        Long evaluatorId = SecurityUtils.getCurrentUserId();
        if (evaluatorId == null) {
            throw new BusinessException("获取当前用户失败");
        }

        for (BidEvaluationScoreDTO scoreDTO : scores) {
            // 检查是否已评分
            BidEvaluationScore existing = bidEvaluationScoreMapper.selectOne(new LambdaQueryWrapper<BidEvaluationScore>()
                .eq(BidEvaluationScore::getTenderId, scoreDTO.getTenderId())
                .eq(BidEvaluationScore::getCriteriaId, scoreDTO.getCriteriaId())
                .eq(BidEvaluationScore::getEvaluatorId, evaluatorId));

            if (existing != null) {
                // 更新评分
                existing.setScore(scoreDTO.getScore());
                existing.setScoreReason(scoreDTO.getScoreReason());
                bidEvaluationScoreMapper.updateById(existing);
            } else {
                // 新增评分
                BidEvaluationScore score = new BidEvaluationScore();
                score.setProjectId(scoreDTO.getProjectId());
                score.setTenderId(scoreDTO.getTenderId());
                score.setCriteriaId(scoreDTO.getCriteriaId());
                score.setEvaluatorId(evaluatorId);
                score.setScore(scoreDTO.getScore());
                score.setScoreReason(scoreDTO.getScoreReason());
                bidEvaluationScoreMapper.insert(score);
            }
        }

        // 更新评委评标状态
        if (!scores.isEmpty()) {
            BidEvaluationCommittee committee = bidEvaluationCommitteeMapper.selectOne(new LambdaQueryWrapper<BidEvaluationCommittee>()
                .eq(BidEvaluationCommittee::getProjectId, scores.get(0).getProjectId())
                .eq(BidEvaluationCommittee::getUserId, evaluatorId));
            if (committee != null) {
                committee.setIsEvaluated(1);
                committee.setEvaluateTime(LocalDateTime.now());
                bidEvaluationCommitteeMapper.updateById(committee);
            }
        }
    }

    @Override
    public List<BidEvaluationScoreVO> getEvaluatorScores(Long projectId, Long evaluatorId) {
        List<BidEvaluationScore> scores = bidEvaluationScoreMapper.selectList(new LambdaQueryWrapper<BidEvaluationScore>()
            .eq(BidEvaluationScore::getProjectId, projectId)
            .eq(BidEvaluationScore::getEvaluatorId, evaluatorId));
        return scores.stream().map(this::convertToScoreVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateEvaluationResult(Long projectId) {
        // 获取所有有效投标
        List<BidRecord> tenders = bidRecordMapper.selectList(new LambdaQueryWrapper<BidRecord>()
            .eq(BidRecord::getProjectId, projectId)
            .eq(BidRecord::getIsValid, 1)
            .eq(BidRecord::getDeleted, 0));

        // 获取评标标准
        List<BidEvaluationCriteria> criteriaList = bidEvaluationCriteriaMapper.selectByProjectId(projectId);

        // 获取评委数量
        Long evaluatorCount = bidEvaluationCommitteeMapper.selectCount(new LambdaQueryWrapper<BidEvaluationCommittee>()
            .eq(BidEvaluationCommittee::getProjectId, projectId)
            .eq(BidEvaluationCommittee::getDeleted, 0));

        // 删除原有结果
        bidEvaluationResultMapper.delete(new LambdaQueryWrapper<BidEvaluationResult>()
            .eq(BidEvaluationResult::getProjectId, projectId));

        // 计算每个投标的综合得分
        List<BidEvaluationResult> results = new ArrayList<>();
        for (BidRecord tender : tenders) {
            BidEvaluationResult result = new BidEvaluationResult();
            result.setProjectId(projectId);
            result.setTenderId(tender.getId());
            result.setSupplierId(tender.getSupplierId());
            result.setSupplierName(getSupplierName(tender.getSupplierId()));
            result.setEvaluatorCount(evaluatorCount.intValue());

            BigDecimal technicalScore = BigDecimal.ZERO;
            BigDecimal businessScore = BigDecimal.ZERO;
            BigDecimal priceScore = BigDecimal.ZERO;

            for (BidEvaluationCriteria criteria : criteriaList) {
                // 获取该投标、该标准的所有评委评分平均值
                List<BidEvaluationScore> scores = bidEvaluationScoreMapper.selectByTenderId(tender.getId());
                BigDecimal avgScore = scores.stream()
                    .filter(s -> s.getCriteriaId().equals(criteria.getId()))
                    .map(BidEvaluationScore::getScore)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(scores.stream()
                        .filter(s -> s.getCriteriaId().equals(criteria.getId()))
                        .count()), 2, RoundingMode.HALF_UP);

                if (criteria.getCriteriaType() == 1) {
                    technicalScore = technicalScore.add(avgScore);
                } else if (criteria.getCriteriaType() == 2) {
                    businessScore = businessScore.add(avgScore);
                } else if (criteria.getCriteriaType() == 3) {
                    priceScore = priceScore.add(avgScore);
                }
            }

            result.setTechnicalScore(technicalScore);
            result.setBusinessScore(businessScore);
            result.setPriceScore(priceScore);
            result.setTotalScore(technicalScore.add(businessScore).add(priceScore));

            results.add(result);
        }

        // 按综合得分排序并设置排名
        results.sort((a, b) -> b.getTotalScore().compareTo(a.getTotalScore()));
        int ranking = 1;
        for (BidEvaluationResult result : results) {
            result.setRanking(ranking++);
            if (ranking == 2) {
                result.setIsRecommend(1); // 推荐第一名中标
            }
            bidEvaluationResultMapper.insert(result);
        }

        // 更新项目状态为评标中
        BidProject project = getById(projectId);
        if (project.getProjectStatus() == 3) {
            project.setProjectStatus(4); // 评标中
            bidProjectMapper.updateById(project);
        }
    }

    @Override
    public List<BidEvaluationResultVO> getEvaluationResults(Long projectId) {
        List<BidEvaluationResult> results = bidEvaluationResultMapper.selectByProjectIdOrderByRanking(projectId);
        return results.stream().map(this::convertToResultVO).collect(Collectors.toList());
    }

    // ==================== 定标管理 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void awardBid(Long projectId, BidAwardDTO dto) {
        BidProject project = getById(projectId);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() < 3) {
            throw new BusinessException("请先完成开标");
        }

        // 更新项目状态
        project.setProjectStatus(5); // 已定标
        project.setWinningSupplierId(dto.getSupplierId());
        project.setWinningAmount(dto.getAwardAmount());
        bidProjectMapper.updateById(project);

        // 创建定标记录
        BidAwardRecord awardRecord = new BidAwardRecord();
        awardRecord.setProjectId(projectId);
        awardRecord.setSupplierId(dto.getSupplierId());
        awardRecord.setSupplierName(getSupplierName(dto.getSupplierId()));
        awardRecord.setAwardAmount(dto.getAwardAmount());
        awardRecord.setAwardDate(LocalDate.now());
        awardRecord.setAwardMethod(project.getEvaluationMethod());
        awardRecord.setAwardReason(dto.getAwardReason());
        awardRecord.setNoticeSent(0);
        awardRecord.setBondRefundStatus(0);
        bidAwardRecordMapper.insert(awardRecord);

        // 更新中标供应商的投标记录
        LambdaQueryWrapper<BidRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BidRecord::getProjectId, projectId);
        wrapper.eq(BidRecord::getSupplierId, dto.getSupplierId());
        BidRecord winRecord = bidRecordMapper.selectOne(wrapper);
        if (winRecord != null) {
            winRecord.setTenderStatus(3); // 中标
            bidRecordMapper.updateById(winRecord);
        }

        // 更新其他供应商为未中标
        LambdaQueryWrapper<BidRecord> otherWrapper = new LambdaQueryWrapper<>();
        otherWrapper.eq(BidRecord::getProjectId, projectId);
        otherWrapper.ne(BidRecord::getSupplierId, dto.getSupplierId());
        List<BidRecord> otherRecords = bidRecordMapper.selectList(otherWrapper);
        for (BidRecord record : otherRecords) {
            record.setTenderStatus(4); // 未中标
            bidRecordMapper.updateById(record);
        }

        // 保存历史价格
        saveHistoryPrice(projectId, dto.getSupplierId(), dto.getAwardAmount());
    }

    private void saveHistoryPrice(Long projectId, Long supplierId, BigDecimal awardAmount) {
        BidProject project = getById(projectId);
        List<BidProjectItem> items = bidProjectItemMapper.selectByProjectId(projectId);
        String supplierName = getSupplierName(supplierId);

        for (BidProjectItem item : items) {
            BidHistoryPrice history = new BidHistoryPrice();
            history.setItemCode(item.getItemCode());
            history.setItemName(item.getItemName());
            history.setSpecification(item.getSpecification());
            history.setProjectId(projectId);
            history.setProjectName(project.getProjectName());
            history.setSupplierId(supplierId);
            history.setSupplierName(supplierName);
            if (item.getQuantity() != null && item.getQuantity().compareTo(BigDecimal.ZERO) > 0) {
                history.setWinningPrice(awardAmount.divide(item.getQuantity(), 2, RoundingMode.HALF_UP));
            }
            history.setWinningDate(LocalDate.now());
            history.setQuantity(item.getQuantity());
            bidHistoryPriceMapper.insert(history);
        }
    }

    @Override
    public BidAwardRecordVO getAwardRecord(Long projectId) {
        BidAwardRecord record = bidAwardRecordMapper.selectByProjectId(projectId);
        if (record == null) {
            return null;
        }
        return convertToAwardRecordVO(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAwardNotice(Long projectId) {
        BidAwardRecord record = bidAwardRecordMapper.selectByProjectId(projectId);
        if (record == null) {
            throw new BusinessException("定标记录不存在");
        }
        record.setNoticeSent(1);
        record.setNoticeSendTime(LocalDateTime.now());
        bidAwardRecordMapper.updateById(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundBond(Long projectId, Long supplierId) {
        // 更新投标记录保证金状态
        BidRecord record = bidRecordMapper.selectOne(new LambdaQueryWrapper<BidRecord>()
            .eq(BidRecord::getProjectId, projectId)
            .eq(BidRecord::getSupplierId, supplierId));
        if (record != null) {
            record.setBondStatus(2); // 已退还
            record.setBondRefundTime(LocalDateTime.now());
            bidRecordMapper.updateById(record);
        }
    }

    // ==================== 公告管理 ====================

    @Override
    public List<BidAnnouncementVO> getAnnouncements(Long projectId) {
        List<BidAnnouncement> announcements = bidAnnouncementMapper.selectByProjectId(projectId);
        return announcements.stream().map(this::convertToAnnouncementVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAnnouncement(BidAnnouncementSaveDTO dto) {
        BidAnnouncement announcement;
        if (dto.getId() != null) {
            announcement = bidAnnouncementMapper.selectById(dto.getId());
            if (announcement == null) {
                throw new BusinessException("公告不存在");
            }
        } else {
            announcement = new BidAnnouncement();
            announcement.setPublishStatus(0);
            announcement.setViewCount(0);
        }
        announcement.setProjectId(dto.getProjectId());
        announcement.setAnnouncementType(dto.getAnnouncementType());
        announcement.setAnnouncementTitle(dto.getAnnouncementTitle());
        announcement.setAnnouncementContent(dto.getAnnouncementContent());
        announcement.setFiles(dto.getFiles());

        if (dto.getId() != null) {
            bidAnnouncementMapper.updateById(announcement);
        } else {
            bidAnnouncementMapper.insert(announcement);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishAnnouncement(Long announcementId) {
        BidAnnouncement announcement = bidAnnouncementMapper.selectById(announcementId);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        announcement.setPublishStatus(1);
        announcement.setPublishTime(LocalDateTime.now());
        bidAnnouncementMapper.updateById(announcement);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAnnouncement(Long announcementId) {
        BidAnnouncement announcement = new BidAnnouncement();
        announcement.setId(announcementId);
        announcement.setDeleted(1);
        bidAnnouncementMapper.updateById(announcement);
    }

    // ==================== 历史价格 ====================

    @Override
    public List<BidHistoryPriceVO> getHistoryPrices(String itemCode, String itemName) {
        List<BidHistoryPrice> prices;
        if (StringUtils.isNotBlank(itemCode)) {
            prices = bidHistoryPriceMapper.selectByItemCode(itemCode);
        } else if (StringUtils.isNotBlank(itemName)) {
            prices = bidHistoryPriceMapper.selectByItemName(itemName);
        } else {
            return Collections.emptyList();
        }
        return prices.stream().map(this::convertToHistoryPriceVO).collect(Collectors.toList());
    }

    // ==================== 模板管理 ====================

    @Override
    public List<BidTemplateVO> getTemplates(Integer templateType) {
        List<BidTemplate> templates;
        if (templateType != null) {
            templates = bidTemplateMapper.selectByTemplateType(templateType);
        } else {
            templates = bidTemplateMapper.selectList(new LambdaQueryWrapper<BidTemplate>()
                .eq(BidTemplate::getDeleted, 0));
        }
        return templates.stream().map(this::convertToTemplateVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTemplate(BidTemplateVO dto) {
        BidTemplate template;
        if (dto.getId() != null) {
            template = bidTemplateMapper.selectById(dto.getId());
            if (template == null) {
                throw new BusinessException("模板不存在");
            }
        } else {
            template = new BidTemplate();
            template.setUseCount(0);
        }
        template.setTemplateName(dto.getTemplateName());
        template.setTemplateType(dto.getTemplateType());
        template.setBidType(dto.getBidType());
        template.setEvaluationMethod(dto.getEvaluationMethod());
        template.setDescription(dto.getDescription());
        template.setContent(dto.getContent());
        template.setIsDefault(dto.getIsDefault());

        if (dto.getId() != null) {
            bidTemplateMapper.updateById(template);
        } else {
            bidTemplateMapper.insert(template);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long templateId) {
        BidTemplate template = new BidTemplate();
        template.setId(templateId);
        template.setDeleted(1);
        bidTemplateMapper.updateById(template);
    }

    // ==================== 辅助方法 ====================

    private String generateProjectCode() {
        return "BID" + System.currentTimeMillis();
    }

    private String generateTenderCode() {
        return "TDR" + System.currentTimeMillis();
    }

    private String getSupplierName(Long supplierId) {
        if (supplierId == null) return null;
        Supplier supplier = supplierMapper.selectById(supplierId);
        return supplier != null ? supplier.getSupplierName() : null;
    }

    // ==================== VO转换方法 ====================

    private BidProjectVO convertToVO(BidProject project) {
        BidProjectVO vo = new BidProjectVO();
        BeanUtils.copyProperties(project, vo);

        if (project.getCategoryId() != null) {
            SupplierCategory category = supplierCategoryMapper.selectById(project.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getCategoryName());
            }
        }

        vo.setBidTypeName(getBidTypeName(project.getBidType()));
        vo.setProjectStatusName(getStatusName(project.getProjectStatus()));
        vo.setProcurementTypeName(getProcurementTypeName(project.getProcurementType()));
        vo.setEvaluationMethodName(getEvaluationMethodName(project.getEvaluationMethod()));

        return vo;
    }

    private BidProjectItemVO convertToItemVO(BidProjectItem item) {
        BidProjectItemVO vo = new BidProjectItemVO();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }

    private BidProjectFileVO convertToFileVO(BidProjectFile file) {
        BidProjectFileVO vo = new BidProjectFileVO();
        BeanUtils.copyProperties(file, vo);
        vo.setFileTypeName(getFileTypeName(file.getFileType()));
        return vo;
    }

    private BidInviteSupplierVO convertToInviteSupplierVO(BidInviteSupplier invite) {
        BidInviteSupplierVO vo = new BidInviteSupplierVO();
        BeanUtils.copyProperties(invite, vo);
        vo.setInviteStatusName(getInviteStatusName(invite.getInviteStatus()));
        return vo;
    }

    private BidRecordVO convertToBidRecordVO(BidRecord record) {
        BidRecordVO vo = new BidRecordVO();
        BeanUtils.copyProperties(record, vo);

        BidProject project = getById(record.getProjectId());
        if (project != null) {
            vo.setProjectName(project.getProjectName());
            vo.setProjectCode(project.getProjectCode());
        }

        vo.setSupplierName(getSupplierName(record.getSupplierId()));
        vo.setBidStatusName(getBidStatusName(record.getTenderStatus()));
        vo.setBidAmount(record.getTenderAmount());
        vo.setBidTime(record.getSubmitTime());

        return vo;
    }

    private BidTenderItemVO convertToTenderItemVO(BidTenderItem item) {
        BidTenderItemVO vo = new BidTenderItemVO();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }

    private BidOpeningRecordVO convertToOpeningRecordVO(BidOpeningRecord record) {
        BidOpeningRecordVO vo = new BidOpeningRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }

    private BidCommitteeVO convertToCommitteeVO(BidEvaluationCommittee committee) {
        BidCommitteeVO vo = new BidCommitteeVO();
        BeanUtils.copyProperties(committee, vo);
        vo.setRoleTypeName(getRoleTypeName(committee.getRoleType()));
        return vo;
    }

    private BidCriteriaVO convertToCriteriaVO(BidEvaluationCriteria criteria) {
        BidCriteriaVO vo = new BidCriteriaVO();
        BeanUtils.copyProperties(criteria, vo);
        vo.setCriteriaTypeName(getCriteriaTypeName(criteria.getCriteriaType()));
        return vo;
    }

    private BidEvaluationScoreVO convertToScoreVO(BidEvaluationScore score) {
        BidEvaluationScoreVO vo = new BidEvaluationScoreVO();
        BeanUtils.copyProperties(score, vo);
        return vo;
    }

    private BidEvaluationResultVO convertToResultVO(BidEvaluationResult result) {
        BidEvaluationResultVO vo = new BidEvaluationResultVO();
        BeanUtils.copyProperties(result, vo);
        return vo;
    }

    private BidAwardRecordVO convertToAwardRecordVO(BidAwardRecord record) {
        BidAwardRecordVO vo = new BidAwardRecordVO();
        BeanUtils.copyProperties(record, vo);
        vo.setAwardMethodName(getAwardMethodName(record.getAwardMethod()));
        return vo;
    }

    private BidAnnouncementVO convertToAnnouncementVO(BidAnnouncement announcement) {
        BidAnnouncementVO vo = new BidAnnouncementVO();
        BeanUtils.copyProperties(announcement, vo);
        vo.setAnnouncementTypeName(getAnnouncementTypeName(announcement.getAnnouncementType()));
        return vo;
    }

    private BidHistoryPriceVO convertToHistoryPriceVO(BidHistoryPrice price) {
        BidHistoryPriceVO vo = new BidHistoryPriceVO();
        BeanUtils.copyProperties(price, vo);
        return vo;
    }

    private BidTemplateVO convertToTemplateVO(BidTemplate template) {
        BidTemplateVO vo = new BidTemplateVO();
        BeanUtils.copyProperties(template, vo);
        return vo;
    }

    // ==================== 名称获取方法 ====================

    private String getBidTypeName(Integer bidType) {
        if (bidType == null) return "";
        switch (bidType) {
            case 1: return "公开招标";
            case 2: return "邀请招标";
            case 3: return "线上定价";
            default: return "";
        }
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "草稿";
            case 2: return "发布中";
            case 3: return "开标中";
            case 4: return "评标中";
            case 5: return "已定标";
            case 6: return "已流标";
            default: return "";
        }
    }

    private String getProcurementTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "物资采购";
            case 2: return "工程采购";
            case 3: return "服务采购";
            default: return "";
        }
    }

    private String getEvaluationMethodName(Integer method) {
        if (method == null) return "";
        switch (method) {
            case 1: return "综合评分法";
            case 2: return "最低价中标法";
            case 3: return "性价比法";
            default: return "";
        }
    }

    private String getFileTypeName(Integer fileType) {
        if (fileType == null) return "";
        switch (fileType) {
            case 1: return "招标文件";
            case 2: return "技术规范";
            case 3: return "图纸";
            case 4: return "其他附件";
            default: return "";
        }
    }

    private String getInviteStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待发送";
            case 1: return "已发送";
            case 2: return "已接受";
            case 3: return "已拒绝";
            default: return "";
        }
    }

    private String getBidStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "已提交";
            case 2: return "已开标";
            case 3: return "中标";
            case 4: return "未中标";
            default: return "";
        }
    }

    private String getRoleTypeName(Integer roleType) {
        if (roleType == null) return "";
        switch (roleType) {
            case 1: return "普通评委";
            case 2: return "组长";
            case 3: return "监督员";
            default: return "";
        }
    }

    private String getCriteriaTypeName(Integer criteriaType) {
        if (criteriaType == null) return "";
        switch (criteriaType) {
            case 1: return "技术评审";
            case 2: return "商务评审";
            case 3: return "价格评审";
            default: return "";
        }
    }

    private String getAwardMethodName(Integer method) {
        if (method == null) return "";
        switch (method) {
            case 1: return "综合评分法";
            case 2: return "最低价中标";
            case 3: return "手工定标";
            default: return "";
        }
    }

    private String getAnnouncementTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "招标公告";
            case 2: return "更正公告";
            case 3: return "中标公告";
            case 4: return "废标公告";
            default: return "";
        }
    }
}
