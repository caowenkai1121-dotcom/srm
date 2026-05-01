package com.hjxh.srm.dto.performance;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 绩效评估查询DTO
 */
@Data
public class PerformanceQueryDTO {
    private String supplierName;
    private String year;
    private Integer supplierLevel;
    private Integer page = 1;
    private Integer pageSize = 10;
}
