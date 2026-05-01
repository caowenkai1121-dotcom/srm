package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.entity.SupplierRiskAlert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 供应商风险预警记录Mapper
 *
 * @author hjxh
 * @date 2024
 */
@Mapper
public interface SupplierRiskAlertMapper extends BaseMapper<SupplierRiskAlert> {

    /**
     * 查询预警列表（带供应商信息）
     */
    IPage<SupplierRiskAlert> selectAlertWithSupplier(Page<SupplierRiskAlert> page,
                                                       @Param("supplierName") String supplierName,
                                                       @Param("riskLevel") Integer riskLevel,
                                                       @Param("riskType") Integer riskType,
                                                       @Param("alertStatus") Integer alertStatus);

    /**
     * 查询预警详情（带供应商信息）
     */
    SupplierRiskAlert selectAlertDetailById(@Param("id") Long id);

    /**
     * 查询供应商风险画像
     */
    Map<String, Object> selectSupplierRiskProfile(@Param("supplierId") Long supplierId);

    /**
     * 查询供应商历史预警统计
     */
    List<Map<String, Object>> selectSupplierAlertStats(@Param("supplierId") Long supplierId);

    /**
     * 查询待发送通知的预警列表
     */
    List<SupplierRiskAlert> selectPendingNotifications();
}
