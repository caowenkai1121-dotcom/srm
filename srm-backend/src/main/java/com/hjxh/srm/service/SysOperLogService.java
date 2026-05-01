package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.dto.log.OperLogQueryDTO;
import com.hjxh.srm.entity.SysOperLog;
import com.hjxh.srm.vo.log.OperLogStatisticsVO;

/**
 * 操作日志服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SysOperLogService {

    /**
     * 记录操作日志
     */
    void recordLog(SysOperLog log);

    /**
     * 异步记录操作日志
     */
    void recordLogAsync(SysOperLog log);

    /**
     * 分页查询操作日志
     */
    Page<SysOperLog> pageList(OperLogQueryDTO dto);

    /**
     * 获取操作日志统计
     */
    OperLogStatisticsVO getStatistics();

    /**
     * 清空操作日志
     */
    void clearLogs();
}
