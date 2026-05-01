package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.purchase.*;
import com.hjxh.srm.entity.PurchaseOrder;
import com.hjxh.srm.vo.purchase.OrderStatusTrackVO;
import com.hjxh.srm.vo.purchase.PurchaseOrderVO;

import java.util.List;

/**
 * 采购订单服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface PurchaseOrderService extends IService<PurchaseOrder> {

    /**
     * 分页查询订单列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<PurchaseOrderVO> queryPage(PurchaseOrderQueryDTO query);

    /**
     * 根据ID查询订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    PurchaseOrderVO getDetailById(Long id);

    /**
     * 保存订单
     *
     * @param dto 订单信息
     */
    void saveOrder(PurchaseOrderSaveDTO dto);

    /**
     * 更新订单
     *
     * @param dto 订单信息
     */
    void updateOrder(PurchaseOrderSaveDTO dto);

    /**
     * 删除订单
     *
     * @param ids 订单ID列表
     */
    void deleteOrders(List<Long> ids);

    /**
     * 确认订单（供应商端）
     *
     * @param id 订单ID
     */
    void confirmOrder(Long id);

    /**
     * 取消订单
     *
     * @param id 订单ID
     * @param reason 取消原因
     */
    void cancelOrder(Long id, String reason);

    /**
     * 完结订单
     *
     * @param id 订单ID
     */
    void completeOrder(Long id);

    /**
     * 获取供应商订单列表
     *
     * @param supplierId 供应商ID
     * @return 订单列表
     */
    List<PurchaseOrderVO> listBySupplierId(Long supplierId);

    /**
     * 根据招标项目创建采购订单
     *
     * @param projectId 招标项目ID
     * @return 订单ID
     */
    Long createFromProject(Long projectId);

    /**
     * 从合同生成订单
     *
     * @param contractId 合同ID
     * @return 订单ID
     */
    Long createFromContract(Long contractId);

    /**
     * 从招标结果生成订单
     *
     * @param awardRecordId 定标记录ID
     * @return 订单ID
     */
    Long createFromBidAward(Long awardRecordId);

    /**
     * 批量导入订单
     *
     * @param dtoList 订单导入列表
     * @return 导入结果
     */
    List<Long> batchImport(List<OrderBatchImportDTO> dtoList);

    /**
     * 订单拆分
     *
     * @param dto 拆分参数
     * @return 新订单ID列表
     */
    List<Long> splitOrder(OrderSplitDTO dto);

    /**
     * 订单合并
     *
     * @param dto 合并参数
     * @return 新订单ID
     */
    Long mergeOrders(OrderMergeDTO dto);

    /**
     * 订单确认流程
     *
     * @param dto 确认参数
     */
    void confirmOrderFlow(OrderConfirmDTO dto);

    /**
     * 发货通知
     *
     * @param dto 发货参数
     */
    void shippingNotify(ShippingNotifyDTO dto);

    /**
     * 收货确认
     *
     * @param dto 收货参数
     */
    void receiveConfirm(OrderReceiveDTO dto);

    /**
     * 获取订单状态跟踪
     *
     * @param orderId 订单ID
     * @return 状态跟踪信息
     */
    OrderStatusTrackVO getOrderStatusTrack(Long orderId);

    /**
     * 订单变更申请
     *
     * @param dto 变更参数
     * @return 变更记录ID
     */
    Long applyOrderChange(OrderChangeDTO dto);

    /**
     * 订单变更确认
     *
     * @param changeId 变更记录ID
     * @param confirmResult 确认结果：1-同意，2-拒绝
     * @param rejectReason 拒绝原因
     */
    void confirmOrderChange(Long changeId, Integer confirmResult, String rejectReason);
}
