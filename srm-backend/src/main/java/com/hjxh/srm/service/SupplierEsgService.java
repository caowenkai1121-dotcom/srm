package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierEsg;

import java.util.Map;

/**
 * 供应商ESG评分服务
 *
 * @author hjxh
 * @date 2026
 */
public interface SupplierEsgService extends IService<SupplierEsg> {

    Map<String, Object> submitScore(SupplierEsg esg);

    Map<String, Object> getEsgList(Long supplierId, Integer year, Integer pageNum, Integer pageSize);

    SupplierEsg getLatestEsg(Long supplierId);

    Map<String, Object> getSustainabilityReport(Long supplierId);
}
