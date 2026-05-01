package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.purchase.*;
import com.hjxh.srm.service.PurchaseOrderService;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.vo.purchase.OrderStatusTrackVO;
import com.hjxh.srm.vo.purchase.PurchaseOrderVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 采购订单管理控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/purchase/order")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> result = new HashMap<>();
        String totalSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0";
        result.put("totalOrders", jdbcTemplate.queryForObject(totalSql, Integer.class));
        String pendingSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0 AND order_status = 1";
        result.put("pendingOrders", jdbcTemplate.queryForObject(pendingSql, Integer.class));
        String completedSql = "SELECT COUNT(*) FROM purchase_order WHERE deleted = 0 AND order_status = 5";
        result.put("completedOrders", jdbcTemplate.queryForObject(completedSql, Integer.class));
        String totalAmountSql = "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order WHERE deleted = 0";
        result.put("totalAmount", jdbcTemplate.queryForObject(totalAmountSql, java.math.BigDecimal.class));
        return Result.success(result);
    }

    /**
     * 分页查询订单列表
     */
    @PreAuthorize("hasAuthority('purchase:order')")
    @GetMapping("/list")
    public Result<PageResult<PurchaseOrderVO>> list(PurchaseOrderQueryDTO query) {
        PageResult<PurchaseOrderVO> result = purchaseOrderService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 根据ID查询订单详情
     */
    @PreAuthorize("hasAuthority('purchase:order')")
    @GetMapping("/{id}")
    public Result<PurchaseOrderVO> getInfo(@PathVariable Long id) {
        PurchaseOrderVO vo = purchaseOrderService.getDetailById(id);
        return Result.success(vo);
    }

    /**
     * 新增订单
     */
    @PreAuthorize("hasAuthority('purchase:order:add')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody PurchaseOrderSaveDTO dto) {
        purchaseOrderService.saveOrder(dto);
        return Result.success();
    }

    /**
     * 修改订单
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody PurchaseOrderSaveDTO dto) {
        if (dto.getId() == null) {
            return Result.error("订单ID不能为空");
        }
        purchaseOrderService.updateOrder(dto);
        return Result.success();
    }

    /**
     * 删除订单
     */
    @PreAuthorize("hasAuthority('purchase:order:remove')")
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        purchaseOrderService.deleteOrders(ids);
        return Result.success();
    }

    /**
     * 确认订单（供应商端）
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/confirm/{id}")
    public Result<Void> confirm(@PathVariable Long id) {
        purchaseOrderService.confirmOrder(id);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PreAuthorize("hasAuthority('purchase:order:cancel')")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        purchaseOrderService.cancelOrder(id, reason);
        return Result.success();
    }

    /**
     * 完结订单
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Long id) {
        purchaseOrderService.completeOrder(id);
        return Result.success();
    }

    /**
     * 获取供应商订单列表（供应商端）
     */
    @GetMapping("/supplier")
    public Result<List<PurchaseOrderVO>> listBySupplier() {
        Long supplierId = SecurityUtils.getCurrentSupplierId();
        if (supplierId == null) {
            return Result.error("当前用户不是供应商用户");
        }
        List<PurchaseOrderVO> list = purchaseOrderService.listBySupplierId(supplierId);
        return Result.success(list);
    }

    /**
     * 从招标项目创建采购订单
     */
    @PreAuthorize("hasAuthority('purchase:order:add')")
    @PostMapping("/createFromProject/{projectId}")
    public Result<Long> createFromProject(@PathVariable Long projectId) {
        Long orderId = purchaseOrderService.createFromProject(projectId);
        return Result.success(orderId);
    }

    /**
     * 从合同生成订单
     */
    @PreAuthorize("hasAuthority('purchase:order:add')")
    @PostMapping("/createFromContract/{contractId}")
    public Result<Long> createFromContract(@PathVariable Long contractId) {
        Long orderId = purchaseOrderService.createFromContract(contractId);
        return Result.success(orderId);
    }

    /**
     * 从招标结果生成订单
     */
    @PreAuthorize("hasAuthority('purchase:order:add')")
    @PostMapping("/createFromBidAward/{awardRecordId}")
    public Result<Long> createFromBidAward(@PathVariable Long awardRecordId) {
        Long orderId = purchaseOrderService.createFromBidAward(awardRecordId);
        return Result.success(orderId);
    }

    /**
     * 批量导入订单
     */
    @PreAuthorize("hasAuthority('purchase:order:add')")
    @PostMapping("/batchImport")
    public Result<List<Long>> batchImport(@Validated @RequestBody List<OrderBatchImportDTO> dtoList) {
        List<Long> orderIds = purchaseOrderService.batchImport(dtoList);
        return Result.success("批量导入成功", orderIds);
    }

    /**
     * 订单拆分
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/split")
    public Result<List<Long>> splitOrder(@Validated @RequestBody OrderSplitDTO dto) {
        List<Long> newOrderIds = purchaseOrderService.splitOrder(dto);
        return Result.success("订单拆分成功", newOrderIds);
    }

    /**
     * 订单合并
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/merge")
    public Result<Long> mergeOrders(@Validated @RequestBody OrderMergeDTO dto) {
        Long newOrderId = purchaseOrderService.mergeOrders(dto);
        return Result.success("订单合并成功", newOrderId);
    }

    /**
     * 订单确认流程
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/confirmFlow")
    public Result<Void> confirmOrderFlow(@Validated @RequestBody OrderConfirmDTO dto) {
        purchaseOrderService.confirmOrderFlow(dto);
        return Result.success();
    }

    /**
     * 发货通知
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/shippingNotify")
    public Result<Void> shippingNotify(@Validated @RequestBody ShippingNotifyDTO dto) {
        purchaseOrderService.shippingNotify(dto);
        return Result.success();
    }

    /**
     * 收货确认
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/receiveConfirm")
    public Result<Void> receiveConfirm(@Validated @RequestBody OrderReceiveDTO dto) {
        purchaseOrderService.receiveConfirm(dto);
        return Result.success();
    }

    /**
     * 获取订单状态跟踪
     */
    @PreAuthorize("hasAuthority('purchase:order')")
    @GetMapping("/statusTrack/{orderId}")
    public Result<OrderStatusTrackVO> getOrderStatusTrack(@PathVariable Long orderId) {
        OrderStatusTrackVO vo = purchaseOrderService.getOrderStatusTrack(orderId);
        return Result.success(vo);
    }

    /**
     * 订单变更申请
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/change/apply")
    public Result<Long> applyOrderChange(@Validated @RequestBody OrderChangeDTO dto) {
        Long changeId = purchaseOrderService.applyOrderChange(dto);
        return Result.success("变更申请已提交", changeId);
    }

    /**
     * 订单变更确认
     */
    @PreAuthorize("hasAuthority('purchase:order:edit')")
    @PostMapping("/change/confirm/{changeId}")
    public Result<Void> confirmOrderChange(
            @PathVariable Long changeId,
            @RequestParam Integer confirmResult,
            @RequestParam(required = false) String rejectReason) {
        purchaseOrderService.confirmOrderChange(changeId, confirmResult, rejectReason);
        return Result.success();
    }
}