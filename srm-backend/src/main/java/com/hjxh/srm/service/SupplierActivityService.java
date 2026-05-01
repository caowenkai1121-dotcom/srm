package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SupplierActivity;

import java.util.List;
import java.util.Map;

/**
 * 供应商活动服务
 *
 * @author hjxh
 * @date 2026
 */
public interface SupplierActivityService extends IService<SupplierActivity> {

    List<SupplierActivity> getActivityTimeline(Long supplierId, String activityType, Integer limit);

    List<Map<String, Object>> getTodoList(Long supplierId);

    void recordActivity(Long supplierId, String activityType, String title, String content,
                        String businessType, Long businessId, String operator, String operatorRole);
}
