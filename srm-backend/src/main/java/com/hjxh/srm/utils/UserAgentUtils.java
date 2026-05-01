package com.hjxh.srm.utils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * User-Agent解析工具类
 *
 * @author hjxh
 * @date 2024
 */
public class UserAgentUtils {

    /**
     * 获取浏览器类型
     */
    public static String getBrowser(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "未知";
        }

        userAgent = userAgent.toLowerCase();

        if (userAgent.contains("edge")) {
            return "Edge";
        } else if (userAgent.contains("chrome")) {
            return "Chrome";
        } else if (userAgent.contains("firefox")) {
            return "Firefox";
        } else if (userAgent.contains("safari") && !userAgent.contains("chrome")) {
            return "Safari";
        } else if (userAgent.contains("opera") || userAgent.contains("opr")) {
            return "Opera";
        } else if (userAgent.contains("msie") || userAgent.contains("trident")) {
            return "IE";
        } else if (userAgent.contains("micromessenger")) {
            return "微信";
        } else if (userAgent.contains("qq/")) {
            return "QQ";
        } else if (userAgent.contains("weibo")) {
            return "微博";
        }

        return "未知";
    }

    /**
     * 获取操作系统
     */
    public static String getOs(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "未知";
        }

        userAgent = userAgent.toLowerCase();

        if (userAgent.contains("windows nt 10")) {
            return "Windows 10";
        } else if (userAgent.contains("windows nt 6.3")) {
            return "Windows 8.1";
        } else if (userAgent.contains("windows nt 6.2")) {
            return "Windows 8";
        } else if (userAgent.contains("windows nt 6.1")) {
            return "Windows 7";
        } else if (userAgent.contains("windows nt 6.0")) {
            return "Windows Vista";
        } else if (userAgent.contains("windows nt 5.1") || userAgent.contains("windows xp")) {
            return "Windows XP";
        } else if (userAgent.contains("mac os x")) {
            if (userAgent.contains("iphone") || userAgent.contains("ipad")) {
                return "iOS";
            }
            return "Mac OS X";
        } else if (userAgent.contains("android")) {
            return "Android";
        } else if (userAgent.contains("linux")) {
            return "Linux";
        } else if (userAgent.contains("ubuntu")) {
            return "Ubuntu";
        }

        return "未知";
    }

    /**
     * 判断是否为移动端
     */
    public static boolean isMobile(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return false;
        }

        userAgent = userAgent.toLowerCase();

        return userAgent.contains("mobile") ||
               userAgent.contains("android") ||
               userAgent.contains("iphone") ||
               userAgent.contains("ipad") ||
               userAgent.contains("ipod") ||
               userAgent.contains("windows phone") ||
               userAgent.contains("blackberry");
    }

    /**
     * 获取设备类型：pc/mobile
     */
    public static String getDeviceType(String userAgent) {
        return isMobile(userAgent) ? "mobile" : "pc";
    }

    /**
     * 从请求中获取User-Agent
     */
    public static String getUserAgent(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String userAgent = request.getHeader("User-Agent");
        return userAgent != null ? userAgent : "";
    }
}
