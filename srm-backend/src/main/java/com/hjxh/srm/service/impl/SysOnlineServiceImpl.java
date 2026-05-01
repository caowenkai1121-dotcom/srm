package com.hjxh.srm.service.impl;

import com.hjxh.srm.dto.log.OperLogQueryDTO;
import com.hjxh.srm.service.SysOnlineService;
import com.hjxh.srm.vo.log.OnlineUserStatisticsVO;
import com.hjxh.srm.vo.log.OnlineUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 在线用户服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SysOnlineServiceImpl implements SysOnlineService {

    private static final String ONLINE_TOKEN_PREFIX = "online:token:";
    private static final String ONLINE_USER_PREFIX = "online:user:";
    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<OnlineUserVO> getOnlineUserList(OperLogQueryDTO dto) {
        // 从Redis获取所有在线用户
        Set<String> keys = redisTemplate.keys(ONLINE_TOKEN_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return new ArrayList<>();
        }

        // 使用Map按userId去重，保留最新的登录记录
        Map<Long, OnlineUserVO> userMap = new HashMap<>();

        for (String key : keys) {
            Object value = redisTemplate.opsForValue().get(key);
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) value;
                OnlineUserVO vo = mapToVO(map);

                // 按userId去重，保留最新登录的记录
                OnlineUserVO existing = userMap.get(vo.getUserId());
                if (existing == null || vo.getLoginTime().isAfter(existing.getLoginTime())) {
                    userMap.put(vo.getUserId(), vo);
                }
            }
        }

        // 转换为列表并过滤
        List<OnlineUserVO> result = new ArrayList<>();
        for (OnlineUserVO vo : userMap.values()) {
            // 过滤条件
            if (dto != null) {
                if (StringUtils.hasText(dto.getOperator()) &&
                        !vo.getUsername().contains(dto.getOperator()) &&
                        !vo.getRealName().contains(dto.getOperator())) {
                    continue;
                }
                if (dto.getDeptId() != null && !dto.getDeptId().equals(vo.getDeptId())) {
                    continue;
                }
            }
            result.add(vo);
        }

        // 按登录时间排序
        result.sort((a, b) -> b.getLoginTime().compareTo(a.getLoginTime()));

        return result;
    }

    @Override
    public OnlineUserStatisticsVO getStatistics() {
        OnlineUserStatisticsVO vo = new OnlineUserStatisticsVO();

        Set<String> keys = redisTemplate.keys(ONLINE_TOKEN_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            vo.setOnlineCount(0L);
            vo.setPcCount(0L);
            vo.setMobileCount(0L);
            vo.setAvgOnlineTime(0L);
            return vo;
        }

        // 使用Map按userId去重，保留最新的登录记录
        Map<Long, Map<String, Object>> userMap = new HashMap<>();

        for (String key : keys) {
            Object value = redisTemplate.opsForValue().get(key);
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) value;
                Object userIdObj = map.get("userId");
                Long userId = null;
                if (userIdObj instanceof Number) {
                    userId = ((Number) userIdObj).longValue();
                } else if (userIdObj instanceof Integer) {
                    userId = ((Integer) userIdObj).longValue();
                }

                if (userId == null) {
                    continue; // 跳过无效数据
                }

                // 解析登录时间
                LocalDateTime loginTime = null;
                Object loginTimeObj = map.get("loginTime");
                if (loginTimeObj != null) {
                    if (loginTimeObj instanceof String) {
                        loginTime = LocalDateTime.parse((String) loginTimeObj);
                    } else {
                        loginTime = (LocalDateTime) loginTimeObj;
                    }
                }

                // 保留最新的登录记录
                Map<String, Object> existing = userMap.get(userId);
                if (existing == null) {
                    userMap.put(userId, map);
                } else {
                    // 比较登录时间，保留最新的
                    Object existingLoginTimeObj = existing.get("loginTime");
                    if (existingLoginTimeObj != null && loginTime != null) {
                        LocalDateTime existingLoginTime;
                        if (existingLoginTimeObj instanceof String) {
                            existingLoginTime = LocalDateTime.parse((String) existingLoginTimeObj);
                        } else {
                            existingLoginTime = (LocalDateTime) existingLoginTimeObj;
                        }
                        if (loginTime.isAfter(existingLoginTime)) {
                            userMap.put(userId, map);
                        }
                    }
                }
            }
        }

        long pcCount = 0;
        long mobileCount = 0;
        long totalDuration = 0;

        for (Map<String, Object> map : userMap.values()) {
            String deviceType = (String) map.get("deviceType");
            if ("mobile".equals(deviceType)) {
                mobileCount++;
            } else {
                pcCount++;
            }

            // 计算在线时长
            Object loginTimeObj = map.get("loginTime");
            if (loginTimeObj != null) {
                LocalDateTime loginTime;
                if (loginTimeObj instanceof String) {
                    loginTime = LocalDateTime.parse((String) loginTimeObj);
                } else {
                    loginTime = (LocalDateTime) loginTimeObj;
                }
                totalDuration += Duration.between(loginTime, LocalDateTime.now()).toMinutes();
            }
        }

        int count = userMap.size();
        vo.setOnlineCount((long) count);
        vo.setPcCount(pcCount);
        vo.setMobileCount(mobileCount);
        vo.setAvgOnlineTime(count > 0 ? totalDuration / count : 0L);

        return vo;
    }

    @Override
    public void forceLogout(String tokenId) {
        String tokenKey = ONLINE_TOKEN_PREFIX + tokenId;
        Object value = redisTemplate.opsForValue().get(tokenKey);

        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) value;
            Long userId = (Long) userMap.get("userId");

            // 删除token关联
            redisTemplate.delete(tokenKey);

            // 删除用户在线状态
            String userKey = ONLINE_USER_PREFIX + userId;
            redisTemplate.delete(userKey);

            // 将token加入黑名单，有效期24小时
            String blacklistKey = TOKEN_BLACKLIST_PREFIX + tokenId;
            redisTemplate.opsForValue().set(blacklistKey, "forced_logout", 24, TimeUnit.HOURS);
        }
    }

    @Override
    public void forceLogoutBatch(List<String> tokenIds) {
        for (String tokenId : tokenIds) {
            forceLogout(tokenId);
        }
    }

    /**
     * Map转VO
     */
    private OnlineUserVO mapToVO(Map<String, Object> map) {
        OnlineUserVO vo = new OnlineUserVO();
        vo.setId((String) map.get("tokenId"));

        // 安全处理userId
        Object userIdObj = map.get("userId");
        if (userIdObj instanceof Number) {
            vo.setUserId(((Number) userIdObj).longValue());
        }

        vo.setUsername((String) map.get("username"));
        vo.setRealName((String) map.get("realName"));
        Object deptIdObj = map.get("deptId");
        if (deptIdObj != null) {
            vo.setDeptId(((Number) deptIdObj).longValue());
        }
        vo.setDeptName((String) map.get("deptName"));
        vo.setPositionName((String) map.get("positionName"));
        vo.setAvatar((String) map.get("avatar"));
        vo.setIpAddress((String) map.get("ipAddress"));
        vo.setLocation((String) map.get("location"));
        vo.setBrowser((String) map.get("browser"));
        vo.setOs((String) map.get("os"));
        vo.setDeviceType((String) map.get("deviceType"));
        vo.setDeviceInfo((String) map.get("deviceInfo"));

        // 解析时间字符串
        String loginTimeStr = (String) map.get("loginTime");
        if (loginTimeStr != null) {
            vo.setLoginTime(LocalDateTime.parse(loginTimeStr));
        }
        String tokenExpireTimeStr = (String) map.get("tokenExpireTime");
        if (tokenExpireTimeStr != null) {
            vo.setTokenExpireTime(LocalDateTime.parse(tokenExpireTimeStr));
        }

        // 计算在线时长
        if (vo.getLoginTime() != null) {
            vo.setOnlineDuration(Duration.between(vo.getLoginTime(), LocalDateTime.now()).toMinutes());
        }

        return vo;
    }
}
