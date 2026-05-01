package com.hjxh.srm.vo.log;

import lombok.Data;

import java.io.Serializable;

/**
 * 操作日志统计VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class OperLogStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 今日操作数
     */
    private Long todayCount;

    /**
     * 成功次数
     */
    private Long successCount;

    /**
     * 失败次数
     */
    private Long failCount;

    /**
     * 活跃用户数
     */
    private Long activeUsers;
}
