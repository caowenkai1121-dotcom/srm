package com.hjxh.srm.service;

import com.hjxh.srm.dto.quality.QualityStatisticsQueryDTO;
import com.hjxh.srm.vo.quality.QualityStatisticsVO;

import java.util.List;

/**
 * 质量统计分析服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface QualityStatisticsService {

    /**
     * 质量综合统计
     *
     * @param queryDTO 查询条件
     * @return 统计结果
     */
    QualityStatisticsVO getOverallStatistics(QualityStatisticsQueryDTO queryDTO);

    /**
     * 按供应商统计质量数据
     *
     * @param queryDTO 查询条件
     * @return 统计结果列表
     */
    List<QualityStatisticsVO> getStatisticsBySupplier(QualityStatisticsQueryDTO queryDTO);

    /**
     * 按品类统计质量数据
     *
     * @param queryDTO 查询条件
     * @return 统计结果列表
     */
    List<QualityStatisticsVO> getStatisticsByCategory(QualityStatisticsQueryDTO queryDTO);

    /**
     * 按物料统计质量数据
     *
     * @param queryDTO 查询条件
     * @return 统计结果列表
     */
    List<QualityStatisticsVO> getStatisticsByMaterial(QualityStatisticsQueryDTO queryDTO);

    /**
     * 按时间周期统计趋势数据
     *
     * @param queryDTO 查询条件
     * @return 统计结果列表
     */
    List<QualityStatisticsVO> getStatisticsByPeriod(QualityStatisticsQueryDTO queryDTO);

    /**
     * 不良项分析
     *
     * @param queryDTO 查询条件
     * @return 统计结果
     */
    QualityStatisticsVO getDefectAnalysis(QualityStatisticsQueryDTO queryDTO);

    /**
     * 8D报告统计
     *
     * @param queryDTO 查询条件
     * @return 统计结果
     */
    QualityStatisticsVO get8DReportStatistics(QualityStatisticsQueryDTO queryDTO);

    /**
     * 客诉统计
     *
     * @param queryDTO 查询条件
     * @return 统计结果
     */
    QualityStatisticsVO getComplaintStatistics(QualityStatisticsQueryDTO queryDTO);
}