package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.sourcing.SourcingRequestQueryDTO;
import com.hjxh.srm.dto.sourcing.SourcingRequestSaveDTO;
import com.hjxh.srm.entity.BidProject;
import com.hjxh.srm.entity.BidProjectItem;
import com.hjxh.srm.entity.SourcingRequest;
import com.hjxh.srm.entity.SourcingRequestItem;
import com.hjxh.srm.mapper.BidProjectItemMapper;
import com.hjxh.srm.mapper.BidProjectMapper;
import com.hjxh.srm.mapper.SourcingRequestItemMapper;
import com.hjxh.srm.mapper.SourcingRequestMapper;
import com.hjxh.srm.service.SourcingRequestService;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.vo.sourcing.SourcingRequestVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 寻源需求服务实现
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class SourcingRequestServiceImpl extends ServiceImpl<SourcingRequestMapper, SourcingRequest> implements SourcingRequestService {

    @Autowired
    private SourcingRequestItemMapper itemMapper;

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private BidProjectItemMapper projectItemMapper;

    @Override
    public PageResult<SourcingRequestVO> queryPage(SourcingRequestQueryDTO query) {
        LambdaQueryWrapper<SourcingRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getRequestCode()), SourcingRequest::getRequestCode, query.getRequestCode());
        wrapper.like(StringUtils.hasText(query.getRequestName()), SourcingRequest::getRequestName, query.getRequestName());
        wrapper.eq(query.getRequestType() != null, SourcingRequest::getRequestType, query.getRequestType());
        wrapper.eq(query.getUrgency() != null, SourcingRequest::getUrgency, query.getUrgency());
        wrapper.eq(query.getStatus() != null, SourcingRequest::getStatus, query.getStatus());
        wrapper.eq(query.getDeptId() != null, SourcingRequest::getDeptId, query.getDeptId());
        wrapper.eq(query.getApplicantId() != null, SourcingRequest::getApplicantId, query.getApplicantId());
        wrapper.orderByDesc(SourcingRequest::getCreateTime);

        // 先查询总数
        Long total = this.count(wrapper);

        // 再分页查询数据
        IPage<SourcingRequest> page = new Page<>(query.getPage(), query.getPageSize(), false);
        IPage<SourcingRequest> result = this.page(page, wrapper);

        List<SourcingRequestVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getCurrent(), result.getSize(), total);
    }

    @Override
    public SourcingRequestVO getDetailById(Long id) {
        SourcingRequest request = this.getById(id);
        if (request == null) {
            throw new BusinessException("需求不存在");
        }
        SourcingRequestVO vo = convertToVO(request);

        // 查询物料明细
        LambdaQueryWrapper<SourcingRequestItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SourcingRequestItem::getRequestId, id);
        itemWrapper.orderByAsc(SourcingRequestItem::getSort);
        List<SourcingRequestItem> items = itemMapper.selectList(itemWrapper);

        List<SourcingRequestVO.ItemVO> itemVOs = items.stream().map(item -> {
            SourcingRequestVO.ItemVO itemVO = new SourcingRequestVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRequest(SourcingRequestSaveDTO dto) {
        SourcingRequest request = new SourcingRequest();
        BeanUtils.copyProperties(dto, request);
        request.setRequestCode(generateRequestCode());
        request.setStatus(0); // 草稿状态

        // 设置申请人信息
        try {
            request.setApplicantId(SecurityUtils.getCurrentUserId());
            request.setApplicantName(SecurityUtils.getCurrentUsername());
        } catch (Exception e) {
            // 忽略
        }

        this.save(request);

        // 保存物料明细
        saveItems(request.getId(), dto.getItems());

        // 计算预算金额
        calculateBudgetAmount(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRequest(SourcingRequestSaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("需求ID不能为空");
        }

        SourcingRequest request = this.getById(dto.getId());
        if (request == null) {
            throw new BusinessException("需求不存在");
        }

        if (request.getStatus() != 0) {
            throw new BusinessException("只有草稿状态才能编辑");
        }

        BeanUtils.copyProperties(dto, request);
        this.updateById(request);

        // 删除原有明细
        LambdaQueryWrapper<SourcingRequestItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SourcingRequestItem::getRequestId, dto.getId());
        itemMapper.delete(deleteWrapper);

        // 保存新明细
        saveItems(dto.getId(), dto.getItems());

        // 计算预算金额
        calculateBudgetAmount(dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRequests(List<Long> ids) {
        for (Long id : ids) {
            SourcingRequest request = this.getById(id);
            if (request != null && request.getStatus() == 0) {
                this.removeById(id);
                // 删除明细
                LambdaQueryWrapper<SourcingRequestItem> deleteWrapper = new LambdaQueryWrapper<>();
                deleteWrapper.eq(SourcingRequestItem::getRequestId, id);
                itemMapper.delete(deleteWrapper);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitApproval(Long id) {
        SourcingRequest request = this.getById(id);
        if (request == null) {
            throw new BusinessException("需求不存在");
        }
        if (request.getStatus() != 0) {
            throw new BusinessException("只有草稿状态才能提交审批");
        }
        request.setStatus(1); // 审批中
        this.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String approvalOpinion) {
        SourcingRequest request = this.getById(id);
        if (request == null) {
            throw new BusinessException("需求不存在");
        }
        if (request.getStatus() != 1) {
            throw new BusinessException("只有审批中状态才能审批");
        }
        request.setStatus(2); // 已审批
        request.setApprovalOpinion(approvalOpinion);
        request.setApprovalTime(LocalDateTime.now());
        try {
            request.setApproverName(SecurityUtils.getCurrentUsername());
        } catch (Exception e) {
            // 忽略
        }
        this.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String approvalOpinion) {
        SourcingRequest request = this.getById(id);
        if (request == null) {
            throw new BusinessException("需求不存在");
        }
        if (request.getStatus() != 1) {
            throw new BusinessException("只有审批中状态才能审批");
        }
        request.setStatus(0); // 驳回回草稿
        request.setApprovalOpinion(approvalOpinion);
        request.setApprovalTime(LocalDateTime.now());
        try {
            request.setApproverName(SecurityUtils.getCurrentUsername());
        } catch (Exception e) {
            // 忽略
        }
        this.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRequest(Long id) {
        SourcingRequest request = this.getById(id);
        if (request == null) {
            throw new BusinessException("需求不存在");
        }
        if (request.getStatus() >= 3) {
            throw new BusinessException("已转招标的需求不能取消");
        }
        request.setStatus(4); // 已取消
        this.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long convertToProject(Long id) {
        SourcingRequest request = this.getById(id);
        if (request == null) {
            throw new BusinessException("需求不存在");
        }
        if (request.getStatus() != 2) {
            throw new BusinessException("只有已审批的需求才能转招标");
        }

        // 查询物料明细
        LambdaQueryWrapper<SourcingRequestItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SourcingRequestItem::getRequestId, id);
        List<SourcingRequestItem> items = itemMapper.selectList(itemWrapper);

        // 创建招标项目
        BidProject project = new BidProject();
        project.setProjectCode(generateProjectCode());
        project.setProjectName(request.getRequestName());
        project.setProcurementType(request.getRequestType());
        project.setBudgetAmount(request.getBudgetAmount());
        project.setSourcingRequestId(id);
        project.setSourcingRequestCode(request.getRequestCode());
        project.setDeliveryAddress(request.getDeliveryAddress());
        project.setPaymentTerms(request.getPaymentTerms());
        project.setProjectStatus(1); // 草稿
        project.setDescription(request.getRequirementDesc());
        project.setRequirements(request.getTechnicalRequirement());

        projectMapper.insert(project);

        // 复制物料明细
        for (SourcingRequestItem item : items) {
            BidProjectItem projectItem = new BidProjectItem();
            projectItem.setProjectId(project.getId());
            projectItem.setItemCode(item.getItemCode());
            projectItem.setItemName(item.getItemName());
            projectItem.setSpecification(item.getSpecification());
            projectItem.setUnit(item.getUnit());
            projectItem.setQuantity(item.getQuantity());
            projectItem.setEstimatedPrice(item.getEstimatedPrice());
            projectItem.setEstimatedAmount(item.getEstimatedAmount());
            projectItem.setDeliveryDate(item.getDeliveryDate());
            projectItem.setQualityRequirement(item.getQualityRequirement());
            projectItem.setTechnicalParams(item.getTechnicalParams());
            projectItem.setRemark(item.getRemark());
            projectItem.setSortOrder(item.getSort());
            projectItemMapper.insert(projectItem);
        }

        // 更新需求状态
        request.setStatus(3); // 已转招标
        request.setProjectId(project.getId());
        request.setProjectCode(project.getProjectCode());
        this.updateById(request);

        return project.getId();
    }

    @Override
    public List<SourcingRequestVO> listPendingApproval() {
        LambdaQueryWrapper<SourcingRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingRequest::getStatus, 1); // 审批中
        wrapper.orderByAsc(SourcingRequest::getUrgency);
        wrapper.orderByAsc(SourcingRequest::getCreateTime);

        return this.list(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SourcingRequestVO> listForCurrentUser() {
        Long userId;
        try {
            userId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<SourcingRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingRequest::getApplicantId, userId);
        wrapper.orderByDesc(SourcingRequest::getCreateTime);

        return this.list(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    // ==================== 私有方法 ====================

    private SourcingRequestVO convertToVO(SourcingRequest request) {
        SourcingRequestVO vo = new SourcingRequestVO();
        BeanUtils.copyProperties(request, vo);

        // 设置类型名称
        if (request.getRequestType() != null) {
            String[] typeNames = {"", "物资采购", "工程采购", "服务采购"};
            vo.setRequestTypeName(typeNames[request.getRequestType()]);
        }

        // 设置紧急程度名称
        if (request.getUrgency() != null) {
            String[] urgencyNames = {"", "普通", "紧急", "特急"};
            vo.setUrgencyName(urgencyNames[request.getUrgency()]);
        }

        // 设置状态名称
        if (request.getStatus() != null) {
            String[] statusNames = {"草稿", "审批中", "已审批", "已转招标", "已取消"};
            vo.setStatusName(statusNames[request.getStatus()]);
        }

        // 格式化时间
        if (request.getCreateTime() != null) {
            vo.setCreateTime(request.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (request.getUpdateTime() != null) {
            vo.setUpdateTime(request.getUpdateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        // 查询物料数量
        LambdaQueryWrapper<SourcingRequestItem> itemCountWrapper = new LambdaQueryWrapper<>();
        itemCountWrapper.eq(SourcingRequestItem::getRequestId, request.getId());
        vo.setItemCount(itemMapper.selectCount(itemCountWrapper).intValue());

        return vo;
    }

    private void saveItems(Long requestId, List<SourcingRequestSaveDTO.ItemDTO> items) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }

        int sort = 0;
        for (SourcingRequestSaveDTO.ItemDTO itemDTO : items) {
            SourcingRequestItem item = new SourcingRequestItem();
            BeanUtils.copyProperties(itemDTO, item);
            item.setRequestId(requestId);
            if (item.getSort() == null) {
                item.setSort(sort++);
            }
            // 计算金额
            if (item.getQuantity() != null && item.getEstimatedPrice() != null) {
                item.setEstimatedAmount(item.getQuantity().multiply(item.getEstimatedPrice()));
            }
            itemMapper.insert(item);
        }
    }

    private void calculateBudgetAmount(Long requestId) {
        LambdaQueryWrapper<SourcingRequestItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingRequestItem::getRequestId, requestId);
        List<SourcingRequestItem> items = itemMapper.selectList(wrapper);

        BigDecimal total = items.stream()
                .filter(item -> item.getEstimatedAmount() != null)
                .map(SourcingRequestItem::getEstimatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        SourcingRequest request = this.getById(requestId);
        if (request != null) {
            request.setBudgetAmount(total);
            this.updateById(request);
        }
    }

    private String generateRequestCode() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long count = this.lambdaQuery().likeRight(SourcingRequest::getRequestCode, "XQ" + dateStr).count();
        return String.format("XQ%s%04d", dateStr, count + 1);
    }

    private String generateProjectCode() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long count = projectMapper.selectCount(
            new LambdaQueryWrapper<BidProject>().likeRight(BidProject::getProjectCode, "BID" + dateStr)
        );
        return String.format("BID%s%04d", dateStr, count + 1);
    }
}
