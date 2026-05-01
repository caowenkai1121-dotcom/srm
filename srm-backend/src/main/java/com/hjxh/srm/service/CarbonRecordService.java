package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.CarbonRecord;

import java.util.Map;

/**
 * 碳排放记录服务
 *
 * @author hjxh
 * @date 2026
 */
public interface CarbonRecordService extends IService<CarbonRecord> {

    Map<String, Object> submitRecord(CarbonRecord record);

    Map<String, Object> getRecordList(Long supplierId, String period, Integer pageNum, Integer pageSize);

    Map<String, Object> getCarbonTrend(Long supplierId, Integer months);

    Map<String, Object> getCarbonSummary(Long supplierId);
}
