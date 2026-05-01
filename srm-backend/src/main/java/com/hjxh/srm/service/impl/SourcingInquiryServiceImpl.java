package com.hjxh.srm.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.sourcing.SourcingInquiryQueryDTO;
import com.hjxh.srm.dto.sourcing.SourcingInquirySaveDTO;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.SourcingInquiryService;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.vo.sourcing.SourcingInquiryVO;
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
 * 询价单服务实现
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class SourcingInquiryServiceImpl extends ServiceImpl<SourcingInquiryMapper, SourcingInquiry> implements SourcingInquiryService {

    @Autowired
    private SourcingInquiryItemMapper itemMapper;

    @Autowired
    private SourcingInquirySupplierMapper supplierMapper;

    @Autowired
    private SourcingQuoteMapper quoteMapper;

    @Autowired
    private SourcingApprovalRecordMapper approvalRecordMapper;

    @Autowired
    private SourcingApprovalFlowMapper approvalFlowMapper;

    @Autowired
    private SourcingApprovalNodeMapper approvalNodeMapper;

    @Autowired
    private BidProjectMapper bidProjectMapper;

    @Autowired
    private BidProjectItemMapper bidProjectItemMapper;

    @Autowired
    private SupplierMapper supplierInfoMapper;

    @Override
    public PageResult<SourcingInquiryVO> queryPage(SourcingInquiryQueryDTO query) {
        LambdaQueryWrapper<SourcingInquiry> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getInquiryCode()), SourcingInquiry::getInquiryCode, query.getInquiryCode());
        wrapper.like(StringUtils.hasText(query.getInquiryName()), SourcingInquiry::getInquiryName, query.getInquiryName());
        wrapper.eq(query.getInquiryType() != null, SourcingInquiry::getInquiryType, query.getInquiryType());
        wrapper.eq(query.getStatus() != null, SourcingInquiry::getStatus, query.getStatus());
        wrapper.eq(query.getRequestId() != null, SourcingInquiry::getRequestId, query.getRequestId());
        wrapper.eq(StringUtils.hasText(query.getCreateBy()), SourcingInquiry::getCreateBy, query.getCreateBy());
        wrapper.ge(query.getMinBudgetAmount() != null, SourcingInquiry::getBudgetAmount, query.getMinBudgetAmount());
        wrapper.le(query.getMaxBudgetAmount() != null, SourcingInquiry::getBudgetAmount, query.getMaxBudgetAmount());
        wrapper.ge(query.getStartTimeBegin() != null, SourcingInquiry::getStartTime, query.getStartTimeBegin());
        wrapper.le(query.getStartTimeEnd() != null, SourcingInquiry::getStartTime, query.getStartTimeEnd());
        wrapper.eq(SourcingInquiry::getDeleted, 0);
        wrapper.orderByDesc(SourcingInquiry::getCreateTime);

        IPage<SourcingInquiry> page = new Page<>(query.getPage(), query.getPageSize());
        IPage<SourcingInquiry> result = this.page(page, wrapper);

        List<SourcingInquiryVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public SourcingInquiryVO getDetailById(Long id) {
        SourcingInquiry inquiry = this.getById(id);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        SourcingInquiryVO vo = convertToVO(inquiry);

        // 查询物料明细
        LambdaQueryWrapper<SourcingInquiryItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SourcingInquiryItem::getInquiryId, id);
        itemWrapper.orderByAsc(SourcingInquiryItem::getSort);
        List<SourcingInquiryItem> items = itemMapper.selectList(itemWrapper);

        List<SourcingInquiryVO.InquiryItemVO> itemVOs = items.stream().map(item -> {
            SourcingInquiryVO.InquiryItemVO itemVO = new SourcingInquiryVO.InquiryItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);

        // 查询邀请供应商
        LambdaQueryWrapper<SourcingInquirySupplier> supplierWrapper = new LambdaQueryWrapper<>();
        supplierWrapper.eq(SourcingInquirySupplier::getInquiryId, id);
        List<SourcingInquirySupplier> suppliers = supplierMapper.selectList(supplierWrapper);

        List<SourcingInquiryVO.InvitedSupplierVO> supplierVOs = suppliers.stream().map(s -> {
            SourcingInquiryVO.InvitedSupplierVO svo = new SourcingInquiryVO.InvitedSupplierVO();
            BeanUtils.copyProperties(s, svo);
            svo.setInviteStatusName(getInviteStatusName(s.getInviteStatus()));
            // 查询报价金额
            if (s.getQuoteId() != null) {
                SourcingQuote quote = quoteMapper.selectById(s.getQuoteId());
                if (quote != null) {
                    svo.setQuoteAmount(quote.getQuoteAmount());
                }
            }
            return svo;
        }).collect(Collectors.toList());
        vo.setSuppliers(supplierVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveInquiry(SourcingInquirySaveDTO dto) {
        SourcingInquiry inquiry = new SourcingInquiry();
        BeanUtils.copyProperties(dto, inquiry);
        inquiry.setInquiryCode(generateInquiryCode());
        inquiry.setStatus(0); // 草稿
        inquiry.setApprovalStatus(0);
        inquiry.setQuotedSupplierCount(0);
        inquiry.setInvitedSupplierCount(0);

        // 设置创建人
        try {
            inquiry.setCreateBy(SecurityUtils.getCurrentUsername());
        } catch (Exception e) {
            // 忽略
        }

        this.save(inquiry);

        // 保存物料明细
        saveItems(inquiry.getId(), dto.getItems());

        // 保存邀请供应商
        if (!CollectionUtils.isEmpty(dto.getSupplierIds())) {
            addSuppliers(inquiry.getId(), dto.getSupplierIds());
        }

        // 计算预算金额
        calculateBudgetAmount(inquiry.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInquiry(SourcingInquirySaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("询价单ID不能为空");
        }

        SourcingInquiry inquiry = this.getById(dto.getId());
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }

        if (inquiry.getStatus() != 0) {
            throw new BusinessException("只有草稿状态才能编辑");
        }

        BeanUtils.copyProperties(dto, inquiry, "inquiryCode", "status");
        this.updateById(inquiry);

        // 删除原有明细
        LambdaQueryWrapper<SourcingInquiryItem> deleteItemWrapper = new LambdaQueryWrapper<>();
        deleteItemWrapper.eq(SourcingInquiryItem::getInquiryId, dto.getId());
        itemMapper.delete(deleteItemWrapper);

        // 保存新明细
        saveItems(dto.getId(), dto.getItems());

        // 删除原有供应商
        LambdaQueryWrapper<SourcingInquirySupplier> deleteSupplierWrapper = new LambdaQueryWrapper<>();
        deleteSupplierWrapper.eq(SourcingInquirySupplier::getInquiryId, dto.getId());
        supplierMapper.delete(deleteSupplierWrapper);

        // 保存新供应商
        if (!CollectionUtils.isEmpty(dto.getSupplierIds())) {
            addSuppliers(dto.getId(), dto.getSupplierIds());
        }

        // 计算预算金额
        calculateBudgetAmount(dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInquiries(List<Long> ids) {
        for (Long id : ids) {
            SourcingInquiry inquiry = this.getById(id);
            if (inquiry != null && inquiry.getStatus() == 0) {
                inquiry.setDeleted(1);
                this.updateById(inquiry);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishInquiry(Long id) {
        SourcingInquiry inquiry = this.getById(id);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getStatus() != 0) {
            throw new BusinessException("只有草稿状态才能发布");
        }

        // 检查是否有邀请供应商
        LambdaQueryWrapper<SourcingInquirySupplier> supplierWrapper = new LambdaQueryWrapper<>();
        supplierWrapper.eq(SourcingInquirySupplier::getInquiryId, id);
        long supplierCount = supplierMapper.selectCount(supplierWrapper);
        if (supplierCount == 0) {
            throw new BusinessException("请至少邀请一家供应商");
        }

        inquiry.setStatus(1); // 已发布
        inquiry.setStartTime(LocalDateTime.now());
        this.updateById(inquiry);

        // 更新邀请状态
        supplierMapper.selectList(supplierWrapper).forEach(s -> {
            s.setInviteStatus(1);
            s.setInviteTime(LocalDateTime.now());
            supplierMapper.updateById(s);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeInquiry(Long id) {
        SourcingInquiry inquiry = this.getById(id);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getStatus() < 1 || inquiry.getStatus() > 2) {
            throw new BusinessException("只有已发布或报价中状态才能截止");
        }

        inquiry.setStatus(3); // 已截止
        this.updateById(inquiry);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInquiry(Long id) {
        SourcingInquiry inquiry = this.getById(id);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getStatus() >= 4) {
            throw new BusinessException("已定标的询价单不能取消");
        }

        inquiry.setStatus(5); // 已取消
        this.updateById(inquiry);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSuppliers(Long inquiryId, List<Long> supplierIds) {
        for (Long supplierId : supplierIds) {
            // 检查是否已存在
            LambdaQueryWrapper<SourcingInquirySupplier> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SourcingInquirySupplier::getInquiryId, inquiryId);
            wrapper.eq(SourcingInquirySupplier::getSupplierId, supplierId);
            if (supplierMapper.selectCount(wrapper) > 0) {
                continue;
            }

            Supplier supplier = supplierInfoMapper.selectById(supplierId);
            if (supplier == null) {
                continue;
            }

            SourcingInquirySupplier s = new SourcingInquirySupplier();
            s.setInquiryId(inquiryId);
            s.setSupplierId(supplierId);
            s.setSupplierName(supplier.getSupplierName());
            s.setInviteStatus(0);
            s.setIsQuoted(0);
            s.setNotifySent(0);
            supplierMapper.insert(s);
        }

        // 更新邀请数量
        updateInvitedCount(inquiryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeSupplier(Long inquiryId, Long supplierId) {
        LambdaQueryWrapper<SourcingInquirySupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingInquirySupplier::getInquiryId, inquiryId);
        wrapper.eq(SourcingInquirySupplier::getSupplierId, supplierId);
        supplierMapper.delete(wrapper);

        // 更新邀请数量
        updateInvitedCount(inquiryId);
    }

    @Override
    public void sendInviteNotification(Long inquiryId, Long supplierId) {
        // TODO: 发送通知消息
        LambdaQueryWrapper<SourcingInquirySupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingInquirySupplier::getInquiryId, inquiryId);
        wrapper.eq(SourcingInquirySupplier::getSupplierId, supplierId);
        SourcingInquirySupplier s = supplierMapper.selectOne(wrapper);
        if (s != null) {
            s.setNotifySent(1);
            supplierMapper.updateById(s);
        }
    }

    @Override
    public void sendInviteNotifications(Long inquiryId) {
        LambdaQueryWrapper<SourcingInquirySupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingInquirySupplier::getInquiryId, inquiryId);
        supplierMapper.selectList(wrapper).forEach(s -> {
            s.setNotifySent(1);
            supplierMapper.updateById(s);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void awardInquiry(Long inquiryId, Long supplierId, String reason) {
        SourcingInquiry inquiry = this.getById(inquiryId);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getStatus() != 3) {
            throw new BusinessException("只有已截止的询价单才能定标");
        }

        // 查询报价
        LambdaQueryWrapper<SourcingQuote> quoteWrapper = new LambdaQueryWrapper<>();
        quoteWrapper.eq(SourcingQuote::getInquiryId, inquiryId);
        quoteWrapper.eq(SourcingQuote::getSupplierId, supplierId);
        SourcingQuote winningQuote = quoteMapper.selectOne(quoteWrapper);
        if (winningQuote == null) {
            throw new BusinessException("该供应商未参与报价");
        }

        // 更新询价单
        inquiry.setStatus(4); // 已定标
        inquiry.setWinningSupplierId(supplierId);
        inquiry.setWinningSupplierName(winningQuote.getSupplierName());
        inquiry.setWinningAmount(winningQuote.getQuoteAmount());
        this.updateById(inquiry);

        // 更新报价状态
        winningQuote.setQuoteStatus(3); // 已选中
        quoteMapper.updateById(winningQuote);

        // 其他报价设为未中标
        LambdaQueryWrapper<SourcingQuote> otherWrapper = new LambdaQueryWrapper<>();
        otherWrapper.eq(SourcingQuote::getInquiryId, inquiryId);
        otherWrapper.ne(SourcingQuote::getSupplierId, supplierId);
        quoteMapper.selectList(otherWrapper).forEach(q -> {
            q.setQuoteStatus(4); // 未中标
            quoteMapper.updateById(q);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long convertToProject(Long inquiryId) {
        SourcingInquiry inquiry = this.getById(inquiryId);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getStatus() != 4) {
            throw new BusinessException("只有已定标的询价单才能转招标");
        }

        // 查询物料明细
        LambdaQueryWrapper<SourcingInquiryItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SourcingInquiryItem::getInquiryId, inquiryId);
        List<SourcingInquiryItem> items = itemMapper.selectList(itemWrapper);

        // 创建招标项目
        BidProject project = new BidProject();
        project.setProjectCode(generateProjectCode());
        project.setProjectName(inquiry.getInquiryName());
        project.setBudgetAmount(inquiry.getBudgetAmount());
        project.setSourcingRequestId(inquiry.getRequestId());
        project.setSourcingRequestCode(inquiry.getRequestCode());
        project.setDeliveryAddress(inquiry.getDeliveryAddress());
        project.setPaymentTerms(inquiry.getPaymentTerms());
        project.setProjectStatus(1); // 草稿
        project.setDescription(inquiry.getTechnicalRequirement());
        project.setWinningSupplierId(inquiry.getWinningSupplierId());
        project.setWinningAmount(inquiry.getWinningAmount());

        bidProjectMapper.insert(project);

        // 复制物料明细
        for (SourcingInquiryItem item : items) {
            BidProjectItem projectItem = new BidProjectItem();
            projectItem.setProjectId(project.getId());
            projectItem.setItemCode(item.getItemCode());
            projectItem.setItemName(item.getItemName());
            projectItem.setSpecification(item.getSpecification());
            projectItem.setUnit(item.getUnit());
            projectItem.setQuantity(item.getQuantity());
            projectItem.setEstimatedPrice(item.getBudgetPrice());
            projectItem.setEstimatedAmount(item.getBudgetAmount());
            projectItem.setDeliveryDate(item.getDeliveryDate());
            projectItem.setQualityRequirement(item.getQualityRequirement());
            projectItem.setTechnicalParams(item.getTechnicalParams());
            projectItem.setRemark(item.getRemark());
            projectItem.setSortOrder(item.getSort());
            bidProjectItemMapper.insert(projectItem);
        }

        return project.getId();
    }

    @Override
    public void submitApproval(Long id) {
        SourcingInquiry inquiry = this.getById(id);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getApprovalStatus() != 0) {
            throw new BusinessException("只有未提交审批的询价单才能提交");
        }

        // 查找匹配的审批流程
        SourcingApprovalFlow flow = findApprovalFlow("INQUIRY", inquiry.getBudgetAmount(), null);
        if (flow == null) {
            // 没有配置审批流程，直接通过
            inquiry.setApprovalStatus(2);
        } else {
            inquiry.setApprovalStatus(1);
            inquiry.setApprovalFlowId(flow.getId());
            inquiry.setCurrentApproveStep(1);
        }

        this.updateById(inquiry);
    }

    @Override
    public void approve(Long id, String opinion) {
        SourcingInquiry inquiry = this.getById(id);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getApprovalStatus() != 1) {
            throw new BusinessException("询价单不在审批中");
        }

        // 记录审批
        SourcingApprovalRecord record = new SourcingApprovalRecord();
        record.setBusinessType("INQUIRY");
        record.setBusinessId(id);
        record.setBusinessCode(inquiry.getInquiryCode());
        record.setFlowId(inquiry.getApprovalFlowId());
        record.setApproveStep(inquiry.getCurrentApproveStep());
        record.setApproveResult(1);
        record.setApproveOpinion(opinion);
        record.setApproveTime(LocalDateTime.now());
        try {
            record.setApproverId(SecurityUtils.getCurrentUserId());
            record.setApproverName(SecurityUtils.getCurrentUsername());
        } catch (Exception e) {
            // 忽略
        }
        approvalRecordMapper.insert(record);

        // 检查是否还有下一审批节点
        SourcingApprovalNode nextNode = getNextApprovalNode(inquiry.getApprovalFlowId(), inquiry.getCurrentApproveStep() + 1);
        if (nextNode != null) {
            inquiry.setCurrentApproveStep(inquiry.getCurrentApproveStep() + 1);
        } else {
            inquiry.setApprovalStatus(2); // 已通过
        }

        this.updateById(inquiry);
    }

    @Override
    public void reject(Long id, String opinion) {
        SourcingInquiry inquiry = this.getById(id);
        if (inquiry == null) {
            throw new BusinessException("询价单不存在");
        }
        if (inquiry.getApprovalStatus() != 1) {
            throw new BusinessException("询价单不在审批中");
        }

        // 记录审批
        SourcingApprovalRecord record = new SourcingApprovalRecord();
        record.setBusinessType("INQUIRY");
        record.setBusinessId(id);
        record.setBusinessCode(inquiry.getInquiryCode());
        record.setFlowId(inquiry.getApprovalFlowId());
        record.setApproveStep(inquiry.getCurrentApproveStep());
        record.setApproveResult(2);
        record.setApproveOpinion(opinion);
        record.setApproveTime(LocalDateTime.now());
        try {
            record.setApproverId(SecurityUtils.getCurrentUserId());
            record.setApproverName(SecurityUtils.getCurrentUsername());
        } catch (Exception e) {
            // 忽略
        }
        approvalRecordMapper.insert(record);

        inquiry.setApprovalStatus(3); // 已驳回
        this.updateById(inquiry);
    }

    @Override
    public List<SourcingInquiryVO> listForSupplier(Long supplierId) {
        LambdaQueryWrapper<SourcingInquirySupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingInquirySupplier::getSupplierId, supplierId);
        wrapper.eq(SourcingInquirySupplier::getInviteStatus, 1); // 已邀请
        List<SourcingInquirySupplier> invitations = supplierMapper.selectList(wrapper);

        List<SourcingInquiryVO> result = new ArrayList<>();
        for (SourcingInquirySupplier s : invitations) {
            SourcingInquiry inquiry = this.getById(s.getInquiryId());
            if (inquiry != null && (inquiry.getStatus() == 1 || inquiry.getStatus() == 2)) {
                SourcingInquiryVO vo = convertToVO(inquiry);
                // 设置isQuoted到供应商列表中的每个供应商
                if (vo.getSuppliers() != null) {
                    for (SourcingInquiryVO.InvitedSupplierVO supplier : vo.getSuppliers()) {
                        if (supplier.getSupplierId() != null && supplier.getSupplierId().equals(s.getSupplierId())) {
                            supplier.setIsQuoted(s.getIsQuoted());
                        }
                    }
                }
                result.add(vo);
            }
        }
        return result;
    }

    // ==================== 私有方法 ====================

    private SourcingInquiryVO convertToVO(SourcingInquiry inquiry) {
        SourcingInquiryVO vo = new SourcingInquiryVO();
        BeanUtils.copyProperties(inquiry, vo);

        // 设置类型名称
        vo.setInquiryTypeName(getInquiryTypeName(inquiry.getInquiryType()));
        vo.setInquiryMethodName(getInquiryMethodName(inquiry.getInquiryMethod()));
        vo.setStatusName(getStatusName(inquiry.getStatus()));
        vo.setApprovalStatusName(getApprovalStatusName(inquiry.getApprovalStatus()));

        // 格式化时间
        if (inquiry.getCreateTime() != null) {
            vo.setCreateTime(inquiry.getCreateTime());
        }
        if (inquiry.getUpdateTime() != null) {
            vo.setUpdateTime(inquiry.getUpdateTime());
        }

        return vo;
    }

    private void saveItems(Long inquiryId, List<SourcingInquirySaveDTO.InquiryItemDTO> items) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }

        int sort = 0;
        for (SourcingInquirySaveDTO.InquiryItemDTO dto : items) {
            SourcingInquiryItem item = new SourcingInquiryItem();
            BeanUtils.copyProperties(dto, item);
            item.setInquiryId(inquiryId);
            if (item.getSort() == null) {
                item.setSort(sort++);
            }
            // 计算金额
            if (item.getQuantity() != null && item.getBudgetPrice() != null) {
                item.setBudgetAmount(item.getQuantity().multiply(item.getBudgetPrice()));
            }
            itemMapper.insert(item);
        }
    }

    private void calculateBudgetAmount(Long inquiryId) {
        LambdaQueryWrapper<SourcingInquiryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingInquiryItem::getInquiryId, inquiryId);
        List<SourcingInquiryItem> items = itemMapper.selectList(wrapper);

        BigDecimal total = items.stream()
                .filter(item -> item.getBudgetAmount() != null)
                .map(SourcingInquiryItem::getBudgetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        SourcingInquiry inquiry = this.getById(inquiryId);
        if (inquiry != null) {
            inquiry.setBudgetAmount(total);
            this.updateById(inquiry);
        }
    }

    private void updateInvitedCount(Long inquiryId) {
        LambdaQueryWrapper<SourcingInquirySupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingInquirySupplier::getInquiryId, inquiryId);
        long count = supplierMapper.selectCount(wrapper);

        SourcingInquiry inquiry = this.getById(inquiryId);
        if (inquiry != null) {
            inquiry.setInvitedSupplierCount((int) count);
            this.updateById(inquiry);
        }
    }

    private SourcingApprovalFlow findApprovalFlow(String businessType, BigDecimal amount, Integer requestType) {
        LambdaQueryWrapper<SourcingApprovalFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingApprovalFlow::getBusinessType, businessType);
        wrapper.eq(SourcingApprovalFlow::getStatus, 1);
        wrapper.eq(SourcingApprovalFlow::getDeleted, 0);

        if (requestType != null) {
            wrapper.and(w -> w.eq(SourcingApprovalFlow::getRequestType, requestType)
                    .or().isNull(SourcingApprovalFlow::getRequestType));
        }

        wrapper.orderByAsc(SourcingApprovalFlow::getSort);
        List<SourcingApprovalFlow> flows = approvalFlowMapper.selectList(wrapper);

        for (SourcingApprovalFlow flow : flows) {
            boolean amountMatch = true;
            if (flow.getMinAmount() != null && amount != null) {
                amountMatch = amount.compareTo(flow.getMinAmount()) >= 0;
            }
            if (flow.getMaxAmount() != null && amount != null) {
                amountMatch = amountMatch && amount.compareTo(flow.getMaxAmount()) <= 0;
            }
            if (amountMatch) {
                return flow;
            }
        }
        return null;
    }

    private SourcingApprovalNode getNextApprovalNode(Long flowId, Integer step) {
        if (flowId == null) return null;
        LambdaQueryWrapper<SourcingApprovalNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SourcingApprovalNode::getFlowId, flowId);
        wrapper.eq(SourcingApprovalNode::getStep, step);
        return approvalNodeMapper.selectOne(wrapper);
    }

    private String generateInquiryCode() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long count = this.lambdaQuery().likeRight(SourcingInquiry::getInquiryCode, "INQ" + dateStr).count();
        return String.format("INQ%s%04d", dateStr, count + 1);
    }

    private String generateProjectCode() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long count = bidProjectMapper.selectCount(
            new LambdaQueryWrapper<BidProject>().likeRight(BidProject::getProjectCode, "BID" + dateStr)
        );
        return String.format("BID%s%04d", dateStr, count + 1);
    }

    private String getInquiryTypeName(Integer type) {
        if (type == null) return "";
        String[] names = {"", "普通询价", "紧急询价", "框架协议"};
        return type < names.length ? names[type] : "";
    }

    private String getInquiryMethodName(Integer method) {
        if (method == null) return "";
        String[] names = {"", "公开询价", "邀请询价"};
        return method < names.length ? names[method] : "";
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        String[] names = {"草稿", "已发布", "报价中", "已截止", "已定标", "已取消"};
        return status < names.length ? names[status] : "";
    }

    private String getApprovalStatusName(Integer status) {
        if (status == null) return "";
        String[] names = {"未提交", "审批中", "已通过", "已驳回"};
        return status < names.length ? names[status] : "";
    }

    private String getInviteStatusName(Integer status) {
        if (status == null) return "";
        String[] names = {"待发送", "已邀请", "已接受", "已拒绝"};
        return status < names.length ? names[status] : "";
    }
}
