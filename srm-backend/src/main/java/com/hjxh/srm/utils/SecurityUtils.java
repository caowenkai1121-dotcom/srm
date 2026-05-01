package com.hjxh.srm.utils;

import com.hjxh.srm.entity.SysUser;
import com.hjxh.srm.mapper.SysUserMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * 安全工具类
 *
 * @author hjxh
 * @date 2024
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取当前登录用户名
     */
    public static String getUsername() {
        Authentication authentication = getAuthentication();
        if (authentication != null) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails) {
                return ((UserDetails) principal).getUsername();
            }
            return principal.toString();
        }
        return null;
    }

    /**
     * 获取当前登录用户名（别名方法）
     */
    public static String getCurrentUsername() {
        return getUsername();
    }

    /**
     * 判断当前用户是否已登录
     */
    public static boolean isAuthenticated() {
        Authentication authentication = getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }

    /**
     * 获取当前用户ID（从JWT Claims中提取）
     */
    public static Long getCurrentUserId() {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof Long) {
            return (Long) authentication.getCredentials();
        }
        return 1L;
    }

    /**
     * 获取当前供应商ID
     */
    public static Long getCurrentSupplierId() {
        Long userId = getCurrentUserId();
        if (userId == 1L) {
            return null;
        }
        SysUserMapper sysUserMapper = SpringContextHolder.getBean(SysUserMapper.class);
        if (sysUserMapper != null) {
            SysUser user = sysUserMapper.selectById(userId);
            if (user != null) {
                return user.getSupplierId();
            }
        }
        return null;
    }
}
