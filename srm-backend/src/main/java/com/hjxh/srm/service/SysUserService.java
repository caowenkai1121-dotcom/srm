package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.dto.user.UserQueryDTO;
import com.hjxh.srm.dto.user.UserSaveDTO;
import com.hjxh.srm.entity.SysUser;
import com.hjxh.srm.vo.auth.LoginVO;
import com.hjxh.srm.vo.auth.UserInfoVO;
import com.hjxh.srm.vo.user.UserVO;
import com.hjxh.srm.common.PageResult;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录信息
     */
    LoginVO login(String username, String password);

    /**
     * 用户登录（带客户端信息）
     *
     * @param username   用户名
     * @param password   密码
     * @param ipAddress  IP地址
     * @param browser    浏览器
     * @param os         操作系统
     * @param deviceType 设备类型
     * @return 登录信息
     */
    LoginVO login(String username, String password, String ipAddress, String browser, String os, String deviceType);

    /**
     * 移除在线用户
     *
     * @param token Token
     */
    void removeOnlineUser(String token);

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoVO getUserInfo(Long userId);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户
     */
    SysUser getByUsername(String username);

    /**
     * 分页查询用户列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<UserVO> queryPage(UserQueryDTO query);

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户详情
     */
    UserVO getDetailById(Long id);

    /**
     * 保存用户
     *
     * @param dto 用户信息
     */
    void saveUser(UserSaveDTO dto);

    /**
     * 更新用户
     *
     * @param dto 用户信息
     */
    void updateUser(UserSaveDTO dto);

    /**
     * 删除用户
     *
     * @param ids 用户ID列表
     */
    void deleteUsers(List<Long> ids);

    /**
     * 重置密码
     *
     * @param userId 用户ID
     * @param password 新密码
     */
    void resetPassword(Long userId, String password);

    /**
     * 修改密码
     *
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(String oldPassword, String newPassword);

    /**
     * 更新用户状态
     *
     * @param userId 用户ID
     * @param status 状态
     */
    void updateStatus(Long userId, Integer status);

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    UserVO getCurrentUser();

    /**
     * 根据供应商ID获取用户列表
     *
     * @param supplierId 供应商ID
     * @return 用户列表
     */
    List<UserVO> listBySupplierId(Long supplierId);

    /**
     * 用户统计
     */
    java.util.Map<String, Object> getStatistics();
}
