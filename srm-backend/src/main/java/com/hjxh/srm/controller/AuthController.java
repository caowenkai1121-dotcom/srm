package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.auth.LoginDTO;
import com.hjxh.srm.entity.SysUser;
import com.hjxh.srm.service.SysUserService;
import com.hjxh.srm.utils.IpUtils;
import com.hjxh.srm.utils.JwtUtils;
import com.hjxh.srm.utils.SecurityUtils;
import com.hjxh.srm.utils.UserAgentUtils;
import com.hjxh.srm.vo.auth.LoginVO;
import com.hjxh.srm.vo.auth.UserInfoVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO dto, HttpServletRequest request) {
        // 获取客户端信息
        String ipAddress = IpUtils.getIpAddr(request);
        String userAgent = UserAgentUtils.getUserAgent(request);
        String browser = UserAgentUtils.getBrowser(userAgent);
        String os = UserAgentUtils.getOs(userAgent);
        String deviceType = UserAgentUtils.getDeviceType(userAgent);

        LoginVO vo = sysUserService.login(dto.getUsername(), dto.getPassword(), ipAddress, browser, os, deviceType);
        return Result.success("登录成功", vo);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoVO> info() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        SysUser user = sysUserService.getByUsername(username);
        UserInfoVO vo = sysUserService.getUserInfo(user.getId());
        return Result.success(vo);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        // 获取当前token并移除在线用户记录
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            sysUserService.removeOnlineUser(token);
        }
        return Result.success();
    }
}
