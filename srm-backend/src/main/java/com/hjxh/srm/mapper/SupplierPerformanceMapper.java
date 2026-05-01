package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.SupplierPerformance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应商绩效评估Mapper
 */
@Mapper
public interface SupplierPerformanceMapper extends BaseMapper<SupplierPerformance> {

    /**
     * 查询绩效列表（关联供应商信息）
     */
    List<SupplierPerformance> selectPerformanceList(@Param("supplierName") String supplierName,
                                                     @Param("year") String year,
                                                     @Param("supplierLevel") Integer supplierLevel);

    /**
     * 查询供应商历史绩效
     */
    List<SupplierPerformance> selectHistoryBySupplierId(@Param("supplierId") Long supplierId);

    /**
     * 查询绩效详情（关联供应商信息）
     */
    SupplierPerformance selectPerformanceDetailById(@Param("id") Long id);
}
