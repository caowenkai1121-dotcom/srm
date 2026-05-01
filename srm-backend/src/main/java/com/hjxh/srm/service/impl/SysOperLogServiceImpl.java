package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjxh.srm.dto.log.OperLogQueryDTO;
import com.hjxh.srm.entity.SysOperLog;
import com.hjxh.srm.mapper.SysOperLogMapper;
import com.hjxh.srm.service.SysOperLogService;
import com.hjxh.srm.vo.log.OperLogStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 操作日志服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SysOperLogServiceImpl implements SysOperLogService {

    @Autowired
    private SysOperLogMapper operLogMapper;

    @Override
    public void recordLog(SysOperLog log) {
        if (log.getCreateTime() == null) {
            log.setCreateTime(LocalDateTime.now());
        }
        operLogMapper.insert(log);
    }

    @Override
    @Async
    public void recordLogAsync(SysOperLog log) {
        recordLog(log);
    }

    @Override
    public Page<SysOperLog> pageList(OperLogQueryDTO dto) {
        Page<SysOperLog> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<SysOperLog>()
                .eq(StringUtils.hasText(dto.getModule()), SysOperLog::getModule, dto.getModule())
                .eq(StringUtils.hasText(dto.getOperationType()), SysOperLog::getOperationType, dto.getOperationType())
                .eq(dto.getStatus() != null, SysOperLog::getStatus, dto.getStatus())
                .like(StringUtils.hasText(dto.getOperator()), SysOperLog::getOperatorName, dto.getOperator())
                .ge(dto.getStartTime() != null, SysOperLog::getCreateTime, dto.getStartTime())
                .le(dto.getEndTime() != null, SysOperLog::getCreateTime, dto.getEndTime())
                .orderByDesc(SysOperLog::getCreateTime);

        return operLogMapper.selectPage(page, wrapper);
    }

    @Override
    public OperLogStatisticsVO getStatistics() {
        OperLogStatisticsVO vo = new OperLogStatisticsVO();

        // 今日开始时间
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        try {
            // 今日操作数
            Long todayCount = operLogMapper.selectCount(
                    new LambdaQueryWrapper<SysOperLog>()
                            .ge(SysOperLog::getCreateTime, todayStart)
                            .le(SysOperLog::getCreateTime, todayEnd)
            );
            vo.setTodayCount(todayCount != null ? todayCount : 0L);

            // 今日成功次数
            Long successCount = operLogMapper.selectCount(
                    new LambdaQueryWrapper<SysOperLog>()
                            .ge(SysOperLog::getCreateTime, todayStart)
                            .le(SysOperLog::getCreateTime, todayEnd)
                            .eq(SysOperLog::getStatus, 1)
            );
            vo.setSuccessCount(successCount != null ? successCount : 0L);

            // 今日失败次数
            vo.setFailCount(vo.getTodayCount() - vo.getSuccessCount());

            // 活跃用户数（今日有操作的用户数，去重）
            Long activeUsers = operLogMapper.countDistinctUsers(todayStart, todayEnd);
            vo.setActiveUsers(activeUsers != null ? activeUsers : 0L);
        } catch (Exception e) {
            // 如果出错，返回默认值
            vo.setTodayCount(0L);
            vo.setSuccessCount(0L);
            vo.setFailCount(0L);
            vo.setActiveUsers(0L);
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearLogs() {
        // 这里可以添加保留天数限制，例如只清理30天前的日志
        operLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
