package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.user.UserQueryDTO;
import com.hjxh.srm.dto.user.UserSaveDTO;
import com.hjxh.srm.entity.SysDept;
import com.hjxh.srm.entity.SysUser;
import com.hjxh.srm.entity.SysUserRole;
import com.hjxh.srm.mapper.SysDeptMapper;
import com.hjxh.srm.mapper.SysUserMapper;
import com.hjxh.srm.mapper.SysUserRoleMapper;
import com.hjxh.srm.service.SysUserService;
import com.hjxh.srm.utils.JwtUtils;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.vo.auth.LoginVO;
import com.hjxh.srm.vo.auth.UserInfoVO;
import com.hjxh.srm.vo.user.UserVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private static final String ONLINE_TOKEN_PREFIX = "online:token:";
    private static final String ONLINE_USER_PREFIX = "online:user:";

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private SysDeptMapper sysDeptMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.expiration}")
    private Long tokenExpiration;

    @Override
    public LoginVO login(String username, String password) {
        return login(username, password, "未知", "未知", "未知", "pc");
    }

    @Override
    public LoginVO login(String username, String password, String ipAddress, String browser, String os, String deviceType) {
        // 查询用户
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证状态
        if (user.getStatus() == 0) {
            throw new BusinessException("用户已被禁用");
        }

        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        // 查询角色和权限
        List<String> roles = sysUserMapper.selectRoleCodesByUserId(user.getId());
        List<String> permissions = sysUserMapper.selectPermissionCodesByUserId(user.getId());

        // 获取部门名称
        String deptName = null;
        if (user.getDeptId() != null) {
            SysDept dept = sysDeptMapper.selectById(user.getDeptId());
            if (dept != null) {
                deptName = dept.getDeptName();
            }
        }

        // 存储在线用户信息到Redis
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime = now.plusSeconds(tokenExpiration / 1000);

        Map<String, Object> onlineUser = new HashMap<>();
        onlineUser.put("tokenId", token);
        onlineUser.put("userId", user.getId());
        onlineUser.put("username", user.getUsername());
        onlineUser.put("realName", user.getRealName());
        onlineUser.put("deptId", user.getDeptId());
        onlineUser.put("deptName", deptName);
        onlineUser.put("positionName", null);
        onlineUser.put("avatar", user.getAvatar());
        onlineUser.put("ipAddress", ipAddress);
        onlineUser.put("location", "未知");
        onlineUser.put("browser", browser);
        onlineUser.put("os", os);
        onlineUser.put("deviceType", deviceType);
        onlineUser.put("deviceInfo", null);
        onlineUser.put("loginTime", now.toString());
        onlineUser.put("tokenExpireTime", expireTime.toString());

        // 存储到Redis，key为token
        String tokenKey = ONLINE_TOKEN_PREFIX + token;
        redisTemplate.opsForValue().set(tokenKey, onlineUser, tokenExpiration, TimeUnit.MILLISECONDS);

        // 同时存储用户在线状态
        String userKey = ONLINE_USER_PREFIX + user.getId();
        redisTemplate.opsForValue().set(userKey, token, tokenExpiration, TimeUnit.MILLISECONDS);

        // 返回登录信息
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setUserType(user.getUserType());
        loginVO.setSupplierId(user.getSupplierId());
        loginVO.setRoles(roles);
        loginVO.setPermissions(permissions);

        return loginVO;
    }

    @Override
    public void removeOnlineUser(String token) {
        String tokenKey = ONLINE_TOKEN_PREFIX + token;
        Object value = redisTemplate.opsForValue().get(tokenKey);

        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) value;
            Long userId = (Long) userMap.get("userId");

            // 删除token关联
            redisTemplate.delete(tokenKey);

            // 删除用户在线状态
            if (userId != null) {
                String userKey = ONLINE_USER_PREFIX + userId;
                redisTemplate.delete(userKey);
            }
        }
    }

    @Override
    public UserInfoVO getUserInfo(Long userId) {
        // 查询用户
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 查询角色
        List<String> roleCodes = sysUserMapper.selectRoleCodesByUserId(userId);
        List<String> permissions = sysUserMapper.selectPermissionCodesByUserId(userId);

        // 构建返回对象
        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setUserType(user.getUserType());
        vo.setSupplierId(user.getSupplierId());
        vo.setPermissions(permissions);

        return vo;
    }

    @Override
    public SysUser getByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }

    @Override
    public PageResult<UserVO> queryPage(UserQueryDTO query) {
        Page<SysUser> page = new Page<>(query.getPage(), query.getPageSize());

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername());
        wrapper.like(StringUtils.isNotBlank(query.getRealName()), SysUser::getRealName, query.getRealName());
        wrapper.like(StringUtils.isNotBlank(query.getPhone()), SysUser::getPhone, query.getPhone());
        wrapper.eq(query.getUserType() != null, SysUser::getUserType, query.getUserType());
        wrapper.eq(query.getSupplierId() != null, SysUser::getSupplierId, query.getSupplierId());
        wrapper.eq(query.getStatus() != null, SysUser::getStatus, query.getStatus());
        wrapper.eq(SysUser::getDeleted, 0);
        wrapper.orderByDesc(SysUser::getCreateTime);

        IPage<SysUser> result = sysUserMapper.selectPage(page, wrapper);

        List<UserVO> voList = result.getRecords().stream().map(user -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(user, vo);
            // 查询角色
            List<UserVO.RoleVO> roles = getRolesByUserId(user.getId());
            vo.setRoles(roles);
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public UserVO getDetailById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        // 查询角色
        List<UserVO.RoleVO> roles = getRolesByUserId(id);
        vo.setRoles(roles);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUser(UserSaveDTO dto) {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        sysUserMapper.insert(user);

        // 保存用户角色关联
        saveUserRoles(user.getId(), dto.getRoleIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserSaveDTO dto) {
        SysUser user = sysUserMapper.selectById(dto.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        BeanUtils.copyProperties(dto, user, "password");
        sysUserMapper.updateById(user);

        // 删除原有角色关联
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, dto.getId());
        sysUserRoleMapper.delete(wrapper);

        // 保存新的角色关联
        saveUserRoles(dto.getId(), dto.getRoleIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUsers(List<Long> ids) {
        for (Long id : ids) {
            SysUser user = new SysUser();
            user.setId(id);
            user.setDeleted(1);
            sysUserMapper.updateById(user);
        }
    }

    @Override
    public void resetPassword(Long userId, String password) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(password));
        sysUserMapper.updateById(user);
    }

    @Override
    public void updatePassword(String oldPassword, String newPassword) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(user);
    }

    @Override
    public void updateStatus(Long userId, Integer status) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setStatus(status);
        sysUserMapper.updateById(user);
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        return getDetailById(userId);
    }

    @Override
    public List<UserVO> listBySupplierId(Long supplierId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getSupplierId, supplierId);
        wrapper.eq(SysUser::getStatus, 1);
        wrapper.eq(SysUser::getDeleted, 0);
        List<SysUser> users = sysUserMapper.selectList(wrapper);
        return users.stream().map(user -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(user, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public java.util.Map<String, Object> getStatistics() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);

        long totalUsers = sysUserMapper.selectCount(wrapper);
        long activeUsers = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 0).eq(SysUser::getStatus, 1));
        long internalUsers = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 0).eq(SysUser::getUserType, 1));
        long supplierUsers = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 0).eq(SysUser::getUserType, 2));

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalUsers", (int) totalUsers);
        stats.put("activeUsers", (int) activeUsers);
        stats.put("internalUsers", (int) internalUsers);
        stats.put("supplierUsers", (int) supplierUsers);
        return stats;
    }

    /**
     * 保存用户角色关联
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }
    }

    /**
     * 根据用户ID查询角色
     */
    private List<UserVO.RoleVO> getRolesByUserId(Long userId) {
        return sysUserMapper.selectRolesByUserId(userId).stream().map(role -> {
            UserVO.RoleVO vo = new UserVO.RoleVO();
            vo.setId(role.getId());
            vo.setRoleName(role.getRoleName());
            vo.setRoleCode(role.getRoleCode());
            return vo;
        }).collect(Collectors.toList());
    }
}
