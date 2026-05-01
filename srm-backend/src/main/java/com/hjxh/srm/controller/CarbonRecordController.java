package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.CarbonRecord;
import com.hjxh.srm.service.CarbonRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 碳排放记录控制器
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/api/carbon")
public class CarbonRecordController {

    @Autowired
    private CarbonRecordService carbonRecordService;

    /**
     * 提交碳排放记录
     */
    @PreAuthorize("hasAuthority('esg:carbon')")
    @PostMapping("/record")
    public Result<Map<String, Object>> submitRecord(@RequestBody CarbonRecord record) {
        Map<String, Object> result = carbonRecordService.submitRecord(record);
        return Result.success(result);
    }

    /**
     * 查询碳排放记录
     */
    @PreAuthorize("hasAuthority('esg:carbon')")
    @GetMapping("/record/{supplierId}")
    public Result<Map<String, Object>> getRecords(@PathVariable Long supplierId,
                                                   @RequestParam(required = false) String period,
                                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = carbonRecordService.getRecordList(supplierId, period, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 碳排放趋势
     */
    @PreAuthorize("hasAuthority('esg:carbon')")
    @GetMapping("/record/{supplierId}/trend")
    public Result<Map<String, Object>> getTrend(@PathVariable Long supplierId,
                                                 @RequestParam(defaultValue = "12") Integer months) {
        Map<String, Object> result = carbonRecordService.getCarbonTrend(supplierId, months);
        return Result.success(result);
    }

    /**
     * 删除记录
     */
    @PreAuthorize("hasAuthority('esg:carbon')")
    @DeleteMapping("/record/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        carbonRecordService.removeById(id);
        return Result.success();
    }
}
