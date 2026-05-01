package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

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
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 用户类型：1-平台用户，2-供应商用户
     */
    private Integer userType;

    /**
     * 供应商ID（供应商用户关联的供应商）
     */
    private Long supplierId;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 职位
     */
    private String position;
}
