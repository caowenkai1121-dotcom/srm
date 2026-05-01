package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.purchase.*;
import com.hjxh.srm.entity.*;
import com.hjxh.srm.mapper.*;
import com.hjxh.srm.service.PurchaseOrderService;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.vo.purchase.OrderStatusTrackVO;
import com.hjxh.srm.vo.purchase.PurchaseOrderVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购订单服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private PurchaseOrderItemMapper purchaseOrderItemMapper;

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private BidProjectMapper bidProjectMapper;

    @Autowired
    private BidProjectItemMapper bidProjectItemMapper;

    @Autowired
    private BidTenderItemMapper bidTenderItemMapper;

    @Autowired
    private ContractMapper contractMapper;

    @Autowired
    private BidAwardRecordMapper bidAwardRecordMapper;

    @Autowired
    private PurchaseOrderShippingMapper purchaseOrderShippingMapper;

    @Autowired
    private PurchaseOrderShippingItemMapper purchaseOrderShippingItemMapper;

    @Autowired
    private PurchaseOrderReceiveMapper purchaseOrderReceiveMapper;

    @Autowired
    private PurchaseOrderReceiveItemMapper purchaseOrderReceiveItemMapper;

    @Autowired
    private PurchaseOrderChangeMapper purchaseOrderChangeMapper;

    @Autowired
    private PurchaseOrderChangeItemMapper purchaseOrderChangeItemMapper;

    @Autowired
    private PurchaseOrderStatusLogMapper purchaseOrderStatusLogMapper;

    @Override
    public PageResult<PurchaseOrderVO> queryPage(PurchaseOrderQueryDTO query) {
        Page<PurchaseOrder> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getOrderCode()), PurchaseOrder::getOrderCode, query.getOrderCode());
        wrapper.eq(query.getSupplierId() != null, PurchaseOrder::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getOrderType() != null, PurchaseOrder::getOrderType, query.getOrderType());
        wrapper.eq(query.getOrderStatus() != null, PurchaseOrder::getOrderStatus, query.getOrderStatus());
        wrapper.eq(PurchaseOrder::getDeleted, 0);
        wrapper.orderByDesc(PurchaseOrder::getCreateTime);

        Page<PurchaseOrder> result = page(page, wrapper);

        List<PurchaseOrderVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public PurchaseOrderVO getDetailById(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        PurchaseOrderVO vo = convertToVO(order);
        // 查询订单明细
        LambdaQueryWrapper<PurchaseOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderItem::getOrderId, id);
        wrapper.eq(PurchaseOrderItem::getDeleted, 0);
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectList(wrapper);
        List<PurchaseOrderVO.OrderItemVO> itemVOs = items.stream().map(item -> {
            PurchaseOrderVO.OrderItemVO itemVO = new PurchaseOrderVO.OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrder(PurchaseOrderSaveDTO dto) {
        PurchaseOrder order = new PurchaseOrder();
        BeanUtils.copyProperties(dto, order);
        order.setOrderCode(generateOrderCode());
        order.setOrderStatus(1); // 待确认
        order.setOrderType(dto.getOrderType() != null ? dto.getOrderType() : 1);
        order.setCurrency("CNY");

        // 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (dto.getItems() != null) {
            for (PurchaseOrderSaveDTO.OrderItemDTO item : dto.getItems()) {
                totalAmount = totalAmount.add(item.getQuantity().multiply(item.getUnitPrice()));
            }
        }
        order.setTotalAmount(totalAmount);

        purchaseOrderMapper.insert(order);

        // 保存订单明细
        saveOrderItems(order.getId(), dto.getItems());

        // 记录状态日志
        saveStatusLog(order.getId(), 1, "创建订单", getCurrentUser());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(PurchaseOrderSaveDTO dto) {
        PurchaseOrder order = getById(dto.getId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getOrderStatus() != 1) {
            throw new BusinessException("只能修改待确认状态的订单");
        }
        BeanUtils.copyProperties(dto, order, "orderCode", "orderStatus");

        // 重新计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (dto.getItems() != null) {
            for (PurchaseOrderSaveDTO.OrderItemDTO item : dto.getItems()) {
                totalAmount = totalAmount.add(item.getQuantity().multiply(item.getUnitPrice()));
            }
        }
        order.setTotalAmount(totalAmount);

        purchaseOrderMapper.updateById(order);

        // 删除原有明细
        LambdaQueryWrapper<PurchaseOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderItem::getOrderId, dto.getId());
        List<PurchaseOrderItem> oldItems = purchaseOrderItemMapper.selectList(wrapper);
        for (PurchaseOrderItem item : oldItems) {
            item.setDeleted(1);
            purchaseOrderItemMapper.updateById(item);
        }

        // 保存新的明细
        saveOrderItems(dto.getId(), dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrders(List<Long> ids) {
        for (Long id : ids) {
            PurchaseOrder order = new PurchaseOrder();
            order.setId(id);
            order.setDeleted(1);
            purchaseOrderMapper.updateById(order);
        }
    }

    @Override
    public void confirmOrder(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getOrderStatus() != 1) {
            throw new BusinessException("只能确认待确认状态的订单");
        }
        order.setOrderStatus(2); // 已确认
        purchaseOrderMapper.updateById(order);

        // 记录状态日志
        saveStatusLog(id, 2, "供应商确认订单", getCurrentUser());
    }

    @Override
    public void cancelOrder(Long id, String reason) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getOrderStatus() == 5 || order.getOrderStatus() == 6) {
            throw new BusinessException("订单已完结或已取消");
        }
        order.setOrderStatus(6); // 已取消
        order.setRemark(reason);
        purchaseOrderMapper.updateById(order);

        // 记录状态日志
        saveStatusLog(id, 6, "取消订单: " + reason, getCurrentUser());
    }

    @Override
    public void completeOrder(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        order.setOrderStatus(5); // 已完结
        purchaseOrderMapper.updateById(order);

        // 记录状态日志
        saveStatusLog(id, 5, "订单完结", getCurrentUser());
    }

    @Override
    public List<PurchaseOrderVO> listBySupplierId(Long supplierId) {
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrder::getSupplierId, supplierId);
        wrapper.eq(PurchaseOrder::getDeleted, 0);
        wrapper.orderByDesc(PurchaseOrder::getCreateTime);
        List<PurchaseOrder> orders = list(wrapper);
        return orders.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromProject(Long projectId) {
        // 查询招标项目
        BidProject project = bidProjectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }
        if (project.getProjectStatus() != 5) {
            throw new BusinessException("只有已定标的项目才能创建采购订单");
        }
        if (project.getWinningSupplierId() == null) {
            throw new BusinessException("招标项目未确定中标供应商");
        }

        // 检查是否已创建订单
        if (project.getOrderId() != null) {
            throw new BusinessException("该招标项目已创建采购订单");
        }

        // 查询中标供应商的投标物料明细
        LambdaQueryWrapper<BidTenderItem> tenderItemWrapper = new LambdaQueryWrapper<>();
        tenderItemWrapper.eq(BidTenderItem::getProjectId, projectId);
        List<BidTenderItem> tenderItems = bidTenderItemMapper.selectList(tenderItemWrapper);

        // 创建采购订单
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderCode(generateOrderCode());
        order.setSupplierId(project.getWinningSupplierId());
        order.setOrderType(1); // 普通订单
        order.setTotalAmount(project.getWinningAmount());
        order.setCurrency(project.getCurrency() != null ? project.getCurrency() : "CNY");
        order.setDeliveryDate(LocalDate.now().plusDays(30)); // 默认30天后交货
        order.setDeliveryAddress(project.getDeliveryAddress());
        order.setOrderStatus(1); // 待确认
        order.setProjectId(projectId);
        order.setProjectCode(project.getProjectCode());
        order.setSourcingRequestId(project.getSourcingRequestId());

        purchaseOrderMapper.insert(order);

        // 创建订单明细（从中标供应商的投标报价）
        for (BidTenderItem tenderItem : tenderItems) {
            PurchaseOrderItem orderItem = new PurchaseOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setMaterialCode(tenderItem.getItemCode());
            orderItem.setMaterialName(tenderItem.getItemName());
            orderItem.setSpecification(tenderItem.getSpecification());
            orderItem.setUnit(tenderItem.getUnit());
            orderItem.setQuantity(tenderItem.getQuantity());
            orderItem.setReceivedQuantity(BigDecimal.ZERO);
            orderItem.setUnitPrice(tenderItem.getUnitPrice());
            orderItem.setTotalPrice(tenderItem.getAmount());
            orderItem.setDeliveryDate(tenderItem.getDeliveryDate() != null ? tenderItem.getDeliveryDate() : LocalDate.now().plusDays(30));
            purchaseOrderItemMapper.insert(orderItem);
        }

        // 更新招标项目关联订单
        project.setOrderId(order.getId());
        project.setOrderCode(order.getOrderCode());
        bidProjectMapper.updateById(project);

        // 记录状态日志
        saveStatusLog(order.getId(), 1, "从招标项目创建订单", getCurrentUser());

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromContract(Long contractId) {
        // 查询合同
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        if (contract.getContractStatus() != 4) {
            throw new BusinessException("只有执行中的合同才能生成订单");
        }

        // 检查合同有效期
        if (contract.getEndDate() != null && contract.getEndDate().isBefore(LocalDate.now())) {
            throw new BusinessException("合同已过期，无法生成订单");
        }

        // 创建采购订单
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderCode(generateOrderCode());
        order.setSupplierId(contract.getSupplierId());
        order.setContractId(contractId);
        order.setOrderType(2); // 合同订单
        order.setTotalAmount(contract.getContractAmount());
        order.setCurrency(contract.getCurrency() != null ? contract.getCurrency() : "CNY");
        order.setDeliveryAddress(contract.getDeliveryAddress());
        order.setOrderStatus(1); // 待确认
        order.setProjectId(contract.getProjectId());
        order.setProjectCode(contract.getProjectCode());
        order.setSourcingRequestId(contract.getSourcingRequestId());

        purchaseOrderMapper.insert(order);

        // 记录状态日志
        saveStatusLog(order.getId(), 1, "从合同创建订单", getCurrentUser());

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromBidAward(Long awardRecordId) {
        // 查询定标记录
        BidAwardRecord awardRecord = bidAwardRecordMapper.selectById(awardRecordId);
        if (awardRecord == null) {
            throw new BusinessException("定标记录不存在");
        }

        // 查询招标项目
        BidProject project = bidProjectMapper.selectById(awardRecord.getProjectId());
        if (project == null) {
            throw new BusinessException("招标项目不存在");
        }

        // 查询中标供应商的投标物料明细
        LambdaQueryWrapper<BidTenderItem> tenderItemWrapper = new LambdaQueryWrapper<>();
        tenderItemWrapper.eq(BidTenderItem::getProjectId, awardRecord.getProjectId());
        List<BidTenderItem> tenderItems = bidTenderItemMapper.selectList(tenderItemWrapper);

        // 创建采购订单
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderCode(generateOrderCode());
        order.setSupplierId(awardRecord.getSupplierId());
        order.setOrderType(1); // 普通订单
        order.setTotalAmount(awardRecord.getAwardAmount());
        order.setCurrency(project.getCurrency() != null ? project.getCurrency() : "CNY");
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setDeliveryAddress(project.getDeliveryAddress());
        order.setOrderStatus(1); // 待确认
        order.setProjectId(awardRecord.getProjectId());
        order.setProjectCode(project.getProjectCode());

        purchaseOrderMapper.insert(order);

        // 创建订单明细
        for (BidTenderItem tenderItem : tenderItems) {
            PurchaseOrderItem orderItem = new PurchaseOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setMaterialCode(tenderItem.getItemCode());
            orderItem.setMaterialName(tenderItem.getItemName());
            orderItem.setSpecification(tenderItem.getSpecification());
            orderItem.setUnit(tenderItem.getUnit());
            orderItem.setQuantity(tenderItem.getQuantity());
            orderItem.setReceivedQuantity(BigDecimal.ZERO);
            orderItem.setUnitPrice(tenderItem.getUnitPrice());
            orderItem.setTotalPrice(tenderItem.getAmount());
            orderItem.setDeliveryDate(tenderItem.getDeliveryDate() != null ? tenderItem.getDeliveryDate() : LocalDate.now().plusDays(30));
            purchaseOrderItemMapper.insert(orderItem);
        }

        // 记录状态日志
        saveStatusLog(order.getId(), 1, "从招标结果创建订单", getCurrentUser());

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> batchImport(List<OrderBatchImportDTO> dtoList) {
        List<Long> orderIds = new ArrayList<>();
        for (OrderBatchImportDTO dto : dtoList) {
            PurchaseOrder order = new PurchaseOrder();
            order.setOrderCode(generateOrderCode());
            order.setSupplierId(dto.getSupplierId());
            order.setContractId(dto.getContractId());
            order.setOrderType(dto.getOrderType() != null ? dto.getOrderType() : 1);
            order.setDeliveryAddress(dto.getDeliveryAddress());
            order.setRemark(dto.getRemark());
            order.setOrderStatus(1); // 待确认
            order.setCurrency("CNY");

            // 计算订单金额
            BigDecimal totalAmount = BigDecimal.ZERO;
            if (dto.getItems() != null) {
                for (OrderBatchImportDTO.OrderImportItemDTO item : dto.getItems()) {
                    totalAmount = totalAmount.add(item.getQuantity().multiply(item.getUnitPrice()));
                }
            }
            order.setTotalAmount(totalAmount);

            purchaseOrderMapper.insert(order);
            orderIds.add(order.getId());

            // 保存订单明细
            if (dto.getItems() != null) {
                for (OrderBatchImportDTO.OrderImportItemDTO itemDTO : dto.getItems()) {
                    PurchaseOrderItem item = new PurchaseOrderItem();
                    item.setOrderId(order.getId());
                    item.setMaterialCode(itemDTO.getMaterialCode());
                    item.setMaterialName(itemDTO.getMaterialName());
                    item.setSpecification(itemDTO.getSpecification());
                    item.setUnit(itemDTO.getUnit());
                    item.setQuantity(itemDTO.getQuantity());
                    item.setReceivedQuantity(BigDecimal.ZERO);
                    item.setUnitPrice(itemDTO.getUnitPrice());
                    item.setTotalPrice(itemDTO.getQuantity().multiply(itemDTO.getUnitPrice()));
                    item.setDeliveryDate(itemDTO.getDeliveryDate());
                    purchaseOrderItemMapper.insert(item);
                }
            }

            // 记录状态日志
            saveStatusLog(order.getId(), 1, "批量导入订单", getCurrentUser());
        }
        return orderIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> splitOrder(OrderSplitDTO dto) {
        PurchaseOrder originalOrder = getById(dto.getOrderId());
        if (originalOrder == null) {
            throw new BusinessException("原订单不存在");
        }
        if (originalOrder.getOrderStatus() != 1 && originalOrder.getOrderStatus() != 2) {
            throw new BusinessException("只能拆分待确认或已确认状态的订单");
        }

        List<Long> newOrderIds = new ArrayList<>();
        String splitReason = dto.getSplitReason();

        for (OrderSplitDTO.SplitPlanDTO plan : dto.getSplitPlans()) {
            // 创建新订单
            PurchaseOrder newOrder = new PurchaseOrder();
            BeanUtils.copyProperties(originalOrder, newOrder, "id", "orderCode", "totalAmount", "orderStatus");
            newOrder.setOrderCode(generateOrderCode());
            newOrder.setOrderStatus(1); // 待确认
            if (StringUtils.isNotBlank(plan.getDeliveryAddress())) {
                newOrder.setDeliveryAddress(plan.getDeliveryAddress());
            }
            newOrder.setRemark("拆分自订单: " + originalOrder.getOrderCode() + ", 原因: " + splitReason);

            BigDecimal newTotalAmount = BigDecimal.ZERO;

            purchaseOrderMapper.insert(newOrder);
            newOrderIds.add(newOrder.getId());

            // 创建新订单明细
            if (plan.getItems() != null) {
                for (OrderSplitDTO.SplitItemDTO splitItem : plan.getItems()) {
                    PurchaseOrderItem originalItem = purchaseOrderItemMapper.selectById(splitItem.getOrderItemId());
                    if (originalItem != null) {
                        PurchaseOrderItem newItem = new PurchaseOrderItem();
                        BeanUtils.copyProperties(originalItem, newItem, "id", "quantity", "totalPrice", "receivedQuantity");
                        newItem.setOrderId(newOrder.getId());
                        newItem.setQuantity(splitItem.getSplitQuantity());
                        newItem.setTotalPrice(splitItem.getSplitQuantity().multiply(originalItem.getUnitPrice()));
                        newItem.setReceivedQuantity(BigDecimal.ZERO);
                        purchaseOrderItemMapper.insert(newItem);

                        newTotalAmount = newTotalAmount.add(newItem.getTotalPrice());

                        // 更新原订单明细数量
                        originalItem.setQuantity(originalItem.getQuantity().subtract(splitItem.getSplitQuantity()));
                        originalItem.setTotalPrice(originalItem.getQuantity().multiply(originalItem.getUnitPrice()));
                        purchaseOrderItemMapper.updateById(originalItem);
                    }
                }
            }

            newOrder.setTotalAmount(newTotalAmount);
            purchaseOrderMapper.updateById(newOrder);

            // 记录状态日志
            saveStatusLog(newOrder.getId(), 1, "拆分订单创建", getCurrentUser());
        }

        // 更新原订单金额
        LambdaQueryWrapper<PurchaseOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderItem::getOrderId, dto.getOrderId());
        wrapper.eq(PurchaseOrderItem::getDeleted, 0);
        List<PurchaseOrderItem> remainingItems = purchaseOrderItemMapper.selectList(wrapper);
        BigDecimal remainingAmount = remainingItems.stream()
                .map(PurchaseOrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        originalOrder.setTotalAmount(remainingAmount);
        originalOrder.setRemark(originalOrder.getRemark() != null ? originalOrder.getRemark() + " [已拆分]" : "[已拆分]");
        purchaseOrderMapper.updateById(originalOrder);

        // 记录状态日志
        saveStatusLog(dto.getOrderId(), originalOrder.getOrderStatus(), "订单拆分", getCurrentUser());

        return newOrderIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long mergeOrders(OrderMergeDTO dto) {
        if (dto.getOrderIds() == null || dto.getOrderIds().size() < 2) {
            throw new BusinessException("至少需要两个订单才能合并");
        }

        List<PurchaseOrder> orders = new ArrayList<>();
        Long supplierId = null;
        Long contractId = null;

        for (Long orderId : dto.getOrderIds()) {
            PurchaseOrder order = getById(orderId);
            if (order == null) {
                throw new BusinessException("订单不存在: " + orderId);
            }
            if (order.getOrderStatus() != 1 && order.getOrderStatus() != 2) {
                throw new BusinessException("只能合并待确认或已确认状态的订单");
            }
            if (supplierId == null) {
                supplierId = order.getSupplierId();
            } else if (!supplierId.equals(order.getSupplierId())) {
                throw new BusinessException("只能合并相同供应商的订单");
            }
            if (contractId == null) {
                contractId = order.getContractId();
            }
            orders.add(order);
        }

        // 创建合并后的新订单
        PurchaseOrder mergedOrder = new PurchaseOrder();
        mergedOrder.setOrderCode(generateOrderCode());
        mergedOrder.setSupplierId(supplierId);
        mergedOrder.setContractId(contractId);
        mergedOrder.setOrderType(1);
        mergedOrder.setOrderStatus(1); // 待确认
        mergedOrder.setCurrency("CNY");

        if (StringUtils.isNotBlank(dto.getDeliveryAddress())) {
            mergedOrder.setDeliveryAddress(dto.getDeliveryAddress());
        }
        mergedOrder.setRemark("合并自订单: " + orders.stream().map(PurchaseOrder::getOrderCode).collect(Collectors.joining(", ")) + ", 原因: " + dto.getMergeReason());

        purchaseOrderMapper.insert(mergedOrder);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 合并订单明细
        for (PurchaseOrder order : orders) {
            LambdaQueryWrapper<PurchaseOrderItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PurchaseOrderItem::getOrderId, order.getId());
            wrapper.eq(PurchaseOrderItem::getDeleted, 0);
            List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectList(wrapper);

            for (PurchaseOrderItem item : items) {
                PurchaseOrderItem newItem = new PurchaseOrderItem();
                BeanUtils.copyProperties(item, newItem, "id", "orderId", "receivedQuantity");
                newItem.setOrderId(mergedOrder.getId());
                newItem.setReceivedQuantity(BigDecimal.ZERO);
                purchaseOrderItemMapper.insert(newItem);

                totalAmount = totalAmount.add(newItem.getTotalPrice());
            }

            // 作废旧订单
            order.setOrderStatus(6);
            order.setRemark(order.getRemark() != null ? order.getRemark() + " [已合并到: " + mergedOrder.getOrderCode() + "]" : "[已合并到: " + mergedOrder.getOrderCode() + "]");
            purchaseOrderMapper.updateById(order);

            // 记录状态日志
            saveStatusLog(order.getId(), 6, "订单已合并", getCurrentUser());
        }

        mergedOrder.setTotalAmount(totalAmount);
        purchaseOrderMapper.updateById(mergedOrder);

        // 记录状态日志
        saveStatusLog(mergedOrder.getId(), 1, "合并订单创建", getCurrentUser());

        return mergedOrder.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrderFlow(OrderConfirmDTO dto) {
        PurchaseOrder order = getById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (dto.getConfirmType() == 1) {
            // 供应商确认
            if (order.getOrderStatus() != 1) {
                throw new BusinessException("只能确认待确认状态的订单");
            }
            if (dto.getConfirmResult() != null && dto.getConfirmResult() == 2) {
                // 拒绝
                order.setOrderStatus(6);
                order.setRemark(dto.getRejectReason());
                saveStatusLog(dto.getOrderId(), 6, "供应商拒绝订单: " + dto.getRejectReason(), getCurrentUser());
            } else {
                // 同意
                order.setOrderStatus(2);
                saveStatusLog(dto.getOrderId(), 2, "供应商确认订单", getCurrentUser());
            }
        } else if (dto.getConfirmType() == 2) {
            // 采购方确认
            if (order.getOrderStatus() != 2) {
                throw new BusinessException("只能确认已确认状态的订单");
            }
            if (dto.getConfirmResult() != null && dto.getConfirmResult() == 2) {
                // 拒绝
                order.setOrderStatus(6);
                order.setRemark(dto.getRejectReason());
                saveStatusLog(dto.getOrderId(), 6, "采购方拒绝订单: " + dto.getRejectReason(), getCurrentUser());
            } else {
                // 同意，进入发货准备阶段
                saveStatusLog(dto.getOrderId(), 2, "采购方确认订单", getCurrentUser());
            }
        }

        purchaseOrderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shippingNotify(ShippingNotifyDTO dto) {
        PurchaseOrder order = getById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getOrderStatus() != 2) {
            throw new BusinessException("只能对已确认状态的订单进行发货通知");
        }

        // 创建发货记录
        PurchaseOrderShipping shipping = new PurchaseOrderShipping();
        shipping.setOrderId(dto.getOrderId());
        shipping.setShippingNo(dto.getShippingNo() != null ? dto.getShippingNo() : "SH" + System.currentTimeMillis());
        shipping.setLogisticsCompany(dto.getLogisticsCompany());
        shipping.setLogisticsNo(dto.getLogisticsNo());
        shipping.setShippingDate(dto.getShippingDate() != null ? dto.getShippingDate() : LocalDateTime.now());
        shipping.setExpectedArrivalDate(dto.getExpectedArrivalDate());
        shipping.setShippingBy(dto.getShippingBy() != null ? dto.getShippingBy() : getCurrentUser());
        shipping.setShippingStatus(1); // 已发货
        shipping.setShippingRemark(dto.getShippingRemark());

        purchaseOrderShippingMapper.insert(shipping);

        // 保存发货明细
        if (dto.getItems() != null) {
            for (ShippingNotifyDTO.ShippingItemDTO itemDTO : dto.getItems()) {
                PurchaseOrderShippingItem shippingItem = new PurchaseOrderShippingItem();
                shippingItem.setShippingId(shipping.getId());
                shippingItem.setOrderItemId(itemDTO.getOrderItemId());
                shippingItem.setShippingQuantity(itemDTO.getShippingQuantity());
                shippingItem.setBatchNo(itemDTO.getBatchNo());
                shippingItem.setPackageCount(itemDTO.getPackageCount());
                purchaseOrderShippingItemMapper.insert(shippingItem);
            }
        }

        // 更新订单状态
        order.setOrderStatus(3); // 发货中
        purchaseOrderMapper.updateById(order);

        // 记录状态日志
        saveStatusLog(dto.getOrderId(), 3, "发货通知: " + shipping.getShippingNo(), getCurrentUser());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveConfirm(OrderReceiveDTO dto) {
        PurchaseOrder order = getById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getOrderStatus() != 3) {
            throw new BusinessException("只能对发货中状态的订单进行收货确认");
        }

        // 创建收货记录
        PurchaseOrderReceive receive = new PurchaseOrderReceive();
        receive.setOrderId(dto.getOrderId());
        receive.setReceiveNo("RC" + System.currentTimeMillis());
        receive.setReceiveBy(dto.getReceiveBy() != null ? dto.getReceiveBy() : getCurrentUser());
        receive.setReceiveTime(dto.getReceiveTime() != null ? dto.getReceiveTime().toString() : LocalDateTime.now().toString());
        receive.setWarehouse(dto.getWarehouse());
        receive.setReceiveStatus(1); // 部分收货
        receive.setRemark(dto.getRemark());

        purchaseOrderReceiveMapper.insert(receive);

        BigDecimal totalReceived = BigDecimal.ZERO;
        BigDecimal totalOrdered = BigDecimal.ZERO;

        // 保存收货明细并更新订单明细的已收数量
        if (dto.getItems() != null) {
            for (OrderReceiveDTO.ReceiveItemDTO itemDTO : dto.getItems()) {
                PurchaseOrderReceiveItem receiveItem = new PurchaseOrderReceiveItem();
                receiveItem.setReceiveId(receive.getId());
                receiveItem.setOrderItemId(itemDTO.getOrderItemId());
                receiveItem.setReceiveQuantity(itemDTO.getReceiveQuantity());
                receiveItem.setQualifiedQuantity(itemDTO.getQualifiedQuantity() != null ? itemDTO.getQualifiedQuantity() : itemDTO.getReceiveQuantity());
                receiveItem.setUnqualifiedQuantity(itemDTO.getUnqualifiedQuantity());
                receiveItem.setUnqualifiedReason(itemDTO.getUnqualifiedReason());
                receiveItem.setBatchNo(itemDTO.getBatchNo());
                purchaseOrderReceiveItemMapper.insert(receiveItem);

                // 更新订单明细的已收数量
                PurchaseOrderItem orderItem = purchaseOrderItemMapper.selectById(itemDTO.getOrderItemId());
                if (orderItem != null) {
                    BigDecimal newReceivedQty = orderItem.getReceivedQuantity().add(itemDTO.getReceiveQuantity());
                    orderItem.setReceivedQuantity(newReceivedQty);
                    purchaseOrderItemMapper.updateById(orderItem);

                    totalReceived = totalReceived.add(newReceivedQty);
                    totalOrdered = totalOrdered.add(orderItem.getQuantity());
                }
            }
        }

        // 判断是否全部收货
        LambdaQueryWrapper<PurchaseOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderItem::getOrderId, dto.getOrderId());
        wrapper.eq(PurchaseOrderItem::getDeleted, 0);
        List<PurchaseOrderItem> allItems = purchaseOrderItemMapper.selectList(wrapper);

        boolean allReceived = allItems.stream().allMatch(item ->
                item.getReceivedQuantity() != null && item.getReceivedQuantity().compareTo(item.getQuantity()) >= 0);

        if (allReceived) {
            order.setOrderStatus(4); // 已收货
            receive.setReceiveStatus(2); // 全部收货
            purchaseOrderReceiveMapper.updateById(receive);

            // 记录状态日志
            saveStatusLog(dto.getOrderId(), 4, "收货确认完成", getCurrentUser());
        } else {
            // 记录状态日志
            saveStatusLog(dto.getOrderId(), 3, "部分收货确认", getCurrentUser());
        }

        purchaseOrderMapper.updateById(order);
    }

    @Override
    public OrderStatusTrackVO getOrderStatusTrack(Long orderId) {
        PurchaseOrder order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderStatusTrackVO vo = new OrderStatusTrackVO();
        vo.setOrderId(orderId);
        vo.setOrderCode(order.getOrderCode());
        vo.setCurrentStatus(order.getOrderStatus());
        vo.setCurrentStatusName(getStatusName(order.getOrderStatus()));

        // 获取供应商名称
        Supplier supplier = supplierMapper.selectById(order.getSupplierId());
        if (supplier != null) {
            vo.setSupplierName(supplier.getSupplierName());
        }

        // 查询状态日志
        LambdaQueryWrapper<PurchaseOrderStatusLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrderStatusLog::getOrderId, orderId);
        wrapper.eq(PurchaseOrderStatusLog::getDeleted, 0);
        wrapper.orderByAsc(PurchaseOrderStatusLog::getCreateTime);
        List<PurchaseOrderStatusLog> logs = purchaseOrderStatusLogMapper.selectList(wrapper);

        List<OrderStatusTrackVO.StatusRecordVO> records = logs.stream().map(log -> {
            OrderStatusTrackVO.StatusRecordVO record = new OrderStatusTrackVO.StatusRecordVO();
            record.setId(log.getId());
            record.setStatus(log.getStatus());
            record.setStatusName(getStatusName(log.getStatus()));
            record.setOperationType(log.getOperationType());
            record.setOperator(log.getOperator());
            record.setOperationTime(log.getCreateTime() != null ? log.getCreateTime() : null);
            record.setRemark(log.getRemark());
            return record;
        }).collect(Collectors.toList());

        vo.setStatusRecords(records);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyOrderChange(OrderChangeDTO dto) {
        PurchaseOrder order = getById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getOrderStatus() != 2 && order.getOrderStatus() != 3) {
            throw new BusinessException("只能对已确认或发货中的订单申请变更");
        }

        // 创建变更记录
        PurchaseOrderChange change = new PurchaseOrderChange();
        change.setOrderId(dto.getOrderId());
        change.setChangeNo("CH" + System.currentTimeMillis());
        change.setChangeType(dto.getChangeType());
        change.setChangeReason(dto.getChangeReason());
        change.setChangeStatus(1); // 待确认
        change.setOldAmount(order.getTotalAmount());
        change.setOldDeliveryDate(order.getDeliveryDate() != null ? order.getDeliveryDate().toString() : null);
        change.setApplyBy(getCurrentUser());

        purchaseOrderChangeMapper.insert(change);

        // 保存变更明细
        if (dto.getChangeItems() != null) {
            for (OrderChangeDTO.ChangeItemDTO itemDTO : dto.getChangeItems()) {
                PurchaseOrderChangeItem changeItem = new PurchaseOrderChangeItem();
                changeItem.setChangeId(change.getId());
                changeItem.setOrderItemId(itemDTO.getOrderItemId());
                changeItem.setOldQuantity(itemDTO.getOldQuantity());
                changeItem.setNewQuantity(itemDTO.getNewQuantity());
                changeItem.setOldUnitPrice(itemDTO.getOldUnitPrice());
                changeItem.setNewUnitPrice(itemDTO.getNewUnitPrice());
                changeItem.setOldDeliveryDate(itemDTO.getOldDeliveryDate() != null ? itemDTO.getOldDeliveryDate().toString() : null);
                changeItem.setNewDeliveryDate(itemDTO.getNewDeliveryDate() != null ? itemDTO.getNewDeliveryDate().toString() : null);
                changeItem.setRemark(itemDTO.getRemark());
                purchaseOrderChangeItemMapper.insert(changeItem);
            }
        }

        // 记录状态日志
        saveStatusLog(dto.getOrderId(), order.getOrderStatus(), "申请订单变更: " + change.getChangeNo(), getCurrentUser());

        return change.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrderChange(Long changeId, Integer confirmResult, String rejectReason) {
        PurchaseOrderChange change = purchaseOrderChangeMapper.selectById(changeId);
        if (change == null) {
            throw new BusinessException("变更记录不存在");
        }
        if (change.getChangeStatus() != 1) {
            throw new BusinessException("只能确认待确认状态的变更");
        }

        change.setConfirmBy(getCurrentUser());
        change.setConfirmTime(LocalDateTime.now().toString());

        if (confirmResult == 1) {
            // 同意变更
            change.setChangeStatus(2);

            // 查询变更明细并更新订单
            LambdaQueryWrapper<PurchaseOrderChangeItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PurchaseOrderChangeItem::getChangeId, changeId);
            wrapper.eq(PurchaseOrderChangeItem::getDeleted, 0);
            List<PurchaseOrderChangeItem> changeItems = purchaseOrderChangeItemMapper.selectList(wrapper);

            BigDecimal newTotalAmount = BigDecimal.ZERO;

            for (PurchaseOrderChangeItem changeItem : changeItems) {
                PurchaseOrderItem orderItem = purchaseOrderItemMapper.selectById(changeItem.getOrderItemId());
                if (orderItem != null) {
                    if (changeItem.getNewQuantity() != null) {
                        orderItem.setQuantity(changeItem.getNewQuantity());
                    }
                    if (changeItem.getNewUnitPrice() != null) {
                        orderItem.setUnitPrice(changeItem.getNewUnitPrice());
                    }
                    if (changeItem.getNewDeliveryDate() != null) {
                        orderItem.setDeliveryDate(LocalDate.parse(changeItem.getNewDeliveryDate()));
                    }
                    orderItem.setTotalPrice(orderItem.getQuantity().multiply(orderItem.getUnitPrice()));
                    purchaseOrderItemMapper.updateById(orderItem);

                    newTotalAmount = newTotalAmount.add(orderItem.getTotalPrice());
                }
            }

            // 更新订单金额
            PurchaseOrder order = getById(change.getOrderId());
            order.setTotalAmount(newTotalAmount);
            if (change.getChangeType() == 3 && change.getNewDeliveryDate() != null) {
                order.setDeliveryDate(LocalDate.parse(change.getNewDeliveryDate()));
            }
            purchaseOrderMapper.updateById(order);

            change.setNewAmount(newTotalAmount);

            // 记录状态日志
            saveStatusLog(change.getOrderId(), order.getOrderStatus(), "变更确认通过: " + change.getChangeNo(), getCurrentUser());
        } else {
            // 拒绝变更
            change.setChangeStatus(3);
            change.setRejectReason(rejectReason);

            // 记录状态日志
            saveStatusLog(change.getOrderId(), null, "变更被拒绝: " + change.getChangeNo() + ", 原因: " + rejectReason, getCurrentUser());
        }

        purchaseOrderChangeMapper.updateById(change);
    }

    /**
     * 生成订单编码
     */
    private String generateOrderCode() {
        return "PO" + System.currentTimeMillis();
    }

    /**
     * 保存订单明细
     */
    private void saveOrderItems(Long orderId, List<PurchaseOrderSaveDTO.OrderItemDTO> items) {
        if (items != null && !items.isEmpty()) {
            for (PurchaseOrderSaveDTO.OrderItemDTO itemDTO : items) {
                PurchaseOrderItem item = new PurchaseOrderItem();
                item.setOrderId(orderId);
                item.setMaterialCode(itemDTO.getMaterialCode());
                item.setMaterialName(itemDTO.getMaterialName());
                item.setSpecification(itemDTO.getSpecification());
                item.setUnit(itemDTO.getUnit());
                item.setQuantity(itemDTO.getQuantity());
                item.setReceivedQuantity(BigDecimal.ZERO);
                item.setUnitPrice(itemDTO.getUnitPrice());
                item.setTotalPrice(itemDTO.getQuantity().multiply(itemDTO.getUnitPrice()));
                item.setDeliveryDate(itemDTO.getDeliveryDate());
                purchaseOrderItemMapper.insert(item);
            }
        }
    }

    /**
     * 保存状态日志
     */
    private void saveStatusLog(Long orderId, Integer status, String operationType, String operator) {
        PurchaseOrderStatusLog log = new PurchaseOrderStatusLog();
        log.setOrderId(orderId);
        log.setStatus(status);
        log.setOperationType(operationType);
        log.setOperator(operator);
        log.setOperationTime(LocalDateTime.now().toString());
        purchaseOrderStatusLogMapper.insert(log);
    }

    /**
     * 获取当前用户
     */
    private String getCurrentUser() {
        try {
            return SecurityUtils.getCurrentUsername();
        } catch (Exception e) {
            return "system";
        }
    }

    /**
     * 转换为VO
     */
    private PurchaseOrderVO convertToVO(PurchaseOrder order) {
        PurchaseOrderVO vo = new PurchaseOrderVO();
        BeanUtils.copyProperties(order, vo);

        // 获取供应商名称
        Supplier supplier = supplierMapper.selectById(order.getSupplierId());
        if (supplier != null) {
            vo.setSupplierName(supplier.getSupplierName());
        }

        // 获取合同名称
        if (order.getContractId() != null) {
            Contract contract = contractMapper.selectById(order.getContractId());
            if (contract != null) {
                vo.setContractName(contract.getContractName());
            }
        }

        // 设置状态名称
        vo.setOrderStatusName(getStatusName(order.getOrderStatus()));

        return vo;
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "待确认";
            case 2: return "已确认";
            case 3: return "发货中";
            case 4: return "已收货";
            case 5: return "已完结";
            case 6: return "已取消";
            default: return "";
        }
    }
}