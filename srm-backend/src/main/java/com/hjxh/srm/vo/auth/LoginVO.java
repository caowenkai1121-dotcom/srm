package com.hjxh.srm.vo.auth;

import lombok.Data;

import java.util.List;

/**
 * 登录响应VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class LoginVO {

    /**
     * 访问令牌
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 用户类型：1-平台用户，2-供应商用户
     */
    private Integer userType;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 角色列表
     */
    private List<String> roles;

    /**
     * 权限列表
     */
    private List<String> permissions;
}
