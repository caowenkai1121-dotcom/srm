package com.hjxh.srm.vo.log;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 在线用户VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class OnlineUserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 会话ID（token的hash）
     */
    private String id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 姓名
     */
    private String realName;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 岗位名称
     */
    private String positionName;

    /**
     * 头像
     */
    private String avatar;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 登录地点
     */
    private String location;

    /**
     * 浏览器
     */
    private String browser;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 设备类型：pc/mobile
     */
    private String deviceType;

    /**
     * 设备信息
     */
    private String deviceInfo;

    /**
     * 登录时间
     */
    private LocalDateTime loginTime;

    /**
     * Token过期时间
     */
    private LocalDateTime tokenExpireTime;

    /**
     * 在线时长(分钟)
     */
    private Long onlineDuration;
}
