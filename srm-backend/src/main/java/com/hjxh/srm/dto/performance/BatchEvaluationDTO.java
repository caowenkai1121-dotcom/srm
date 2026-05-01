package com.hjxh.srm.dto.performance;

import lombok.Data;

import java.util.List;

/**
 * 批量发起评估DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class BatchEvaluationDTO {

    /**
     * 供应商ID列表
     */
    private List<Long> supplierIds;

    /**
     * 周期类型：1-月度，2-季度，3-年度
     */
    private Integer periodType;

    /**
     * 周期值（如：2024-01, 2024-Q1, 2024）
     */
    private String periodValue;

    /**
     * 配置ID
     */
    private Long configId;
}