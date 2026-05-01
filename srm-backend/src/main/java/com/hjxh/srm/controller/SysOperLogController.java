package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.log.OperLogQueryDTO;
import com.hjxh.srm.entity.SysOperLog;
import com.hjxh.srm.service.SysOperLogService;
import com.hjxh.srm.vo.log.OperLogStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/monitor/log")
public class SysOperLogController {

    @Autowired
    private SysOperLogService operLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<?> list(OperLogQueryDTO dto) {
        Page<SysOperLog> page = operLogService.pageList(dto);
        return Result.success(page.getRecords(), page.getTotal());
    }

    /**
     * 获取操作日志统计
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<OperLogStatisticsVO> getStatistics() {
        OperLogStatisticsVO vo = operLogService.getStatistics();
        return Result.success(vo);
    }

    /**
     * 清空操作日志
     */
    @DeleteMapping("/clear")
    @PreAuthorize("hasAuthority('system:log:clear')")
    public Result<?> clearLogs() {
        operLogService.clearLogs();
        return Result.success("清空成功");
    }
}
