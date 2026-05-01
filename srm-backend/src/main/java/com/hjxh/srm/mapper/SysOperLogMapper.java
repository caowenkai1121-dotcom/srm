package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.SysOperLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 操作日志Mapper
 *
 * @author hjxh
 * @date 2024
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {

    /**
     * 统计指定时间段内的活跃用户数（去重）
     */
    @Select("SELECT COUNT(DISTINCT operator_id) FROM sys_oper_log WHERE create_time >= #{startTime} AND create_time <= #{endTime}")
    Long countDistinctUsers(LocalDateTime startTime, LocalDateTime endTime);
}
