package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.SupplierRisk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应商风险预警Mapper
 */
@Mapper
public interface SupplierRiskMapper extends BaseMapper<SupplierRisk> {

    /**
     * 查询风险列表（带供应商信息）
     */
    List<SupplierRisk> selectRiskWithSupplier(@Param("supplierName") String supplierName,
                                               @Param("riskLevel") Integer riskLevel,
                                               @Param("riskType") Integer riskType);

    /**
     * 查询风险详情（带供应商信息）
     */
    SupplierRisk selectRiskDetailById(@Param("id") Long id);
}
