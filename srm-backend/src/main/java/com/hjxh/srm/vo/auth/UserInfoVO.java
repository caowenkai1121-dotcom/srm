package com.hjxh.srm.vo.auth;

import lombok.Data;

import java.util.List;

/**
 * 用户信息VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class UserInfoVO {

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
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像
     */
    private String avatar;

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
    private List<RoleInfo> roles;

    /**
     * 权限列表
     */
    private List<String> permissions;

    @Data
    public static class RoleInfo {
        private Long roleId;
        private String roleName;
        private String roleCode;
    }
}
