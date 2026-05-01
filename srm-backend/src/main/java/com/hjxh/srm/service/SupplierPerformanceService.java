package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.performance.*;
import com.hjxh.srm.entity.SupplierEvaluationConfig;
import com.hjxh.srm.entity.SupplierEvaluationDimension;
import com.hjxh.srm.entity.SupplierPerformance;

import java.util.List;

/**
 * 供应商绩效评估服务接口
 */
public interface SupplierPerformanceService extends IService<SupplierPerformance> {

    /**
     * 分页查询绩效列表
     */
    PageResult<SupplierPerformance> getPerformanceList(String supplierName, String year, Integer supplierLevel,
                                                        Integer page, Integer pageSize);

    /**
     * 提交绩效评估
     */
    void submitPerformance(SupplierPerformance performance);

    /**
     * 获取绩效详情
     */
    SupplierPerformance getPerformanceDetail(Long id);

    /**
     * 获取供应商历史绩效
     */
    List<SupplierPerformance> getHistoryBySupplierId(Long supplierId);

    /**
     * 获取评估配置
     */
    SupplierEvaluationConfig getEvaluationConfig(Long configId);

    /**
     * 获取默认评估配置
     */
    SupplierEvaluationConfig getDefaultEvaluationConfig();

    /**
     * 保存评估配置
     */
    void saveEvaluationConfig(EvaluationConfigSaveDTO dto);

    /**
     * 获取配置的维度列表
     */
    List<SupplierEvaluationDimension> getConfigDimensions(Long configId);

    /**
     * 多维度评估提交
     */
    void submitMultiDimensionEvaluation(MultiDimensionEvaluationDTO dto);

    /**
     * 批量发起评估
     */
    void batchStartEvaluation(BatchEvaluationDTO dto);

    /**
     * 获取评估对比数据
     */
    List<EvaluationCompareDTO> getEvaluationCompare(Long supplierId, Integer periodType);

    /**
     * 获取周期历史列表
     */
    List<String> getPeriodHistoryList(Integer periodType);
}
