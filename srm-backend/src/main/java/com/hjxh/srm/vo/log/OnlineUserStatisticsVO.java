package com.hjxh.srm.vo.log;

import lombok.Data;

import java.io.Serializable;

/**
 * 在线用户统计VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class OnlineUserStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 在线人数
     */
    private Long onlineCount;

    /**
     * PC端在线数
     */
    private Long pcCount;

    /**
     * 移动端在线数
     */
    private Long mobileCount;

    /**
     * 平均在线时长(分钟)
     */
    private Long avgOnlineTime;
}
