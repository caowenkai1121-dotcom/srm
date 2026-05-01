package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.BatchTraceability;
import com.hjxh.srm.vo.quality.BatchTraceabilityVO;

import java.util.List;

/**
 * 批次追溯服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface BatchTraceabilityService extends IService<BatchTraceability> {

    /**
     * 创建批次追溯记录
     *
     * @param batchNo 批次号
     * @param supplierId 供应商ID
     * @param materialId 物料ID
     * @param orderId 订单ID
     * @param inspectionId 检验ID
     * @return 追溯记录ID
     */
    Long createTraceability(String batchNo, Long supplierId, Long materialId, Long orderId, Long inspectionId);

    /**
     * 更新入库信息
     *
     * @param batchNo 批次号
     * @param inboundId 入库单ID
     * @param quantity 入库数量
     */
    void updateInboundInfo(String batchNo, Long inboundId, java.math.BigDecimal quantity);

    /**
     * 更新出库信息
     *
     * @param batchNo 批次号
     * @param quantity 出库数量
     */
    void updateOutboundInfo(String batchNo, java.math.BigDecimal quantity);

    /**
     * 根据批次号查询追溯信息
     *
     * @param batchNo 批次号
     * @return 追溯信息
     */
    BatchTraceabilityVO getByBatchNo(String batchNo);

    /**
     * 根据供应商ID查询批次列表
     *
     * @param supplierId 供应商ID
     * @return 批次列表
     */
    List<BatchTraceabilityVO> listBySupplierId(Long supplierId);

    /**
     * 根据物料ID查询批次列表
     *
     * @param materialId 物料ID
     * @return 批次列表
     */
    List<BatchTraceabilityVO> listByMaterialId(Long materialId);

    /**
     * 查询即将过期的批次
     *
     * @param days 天数
     * @return 批次列表
     */
    List<BatchTraceabilityVO> listExpiringBatches(Integer days);
}