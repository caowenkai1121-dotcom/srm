package com.hjxh.srm.service;

import com.hjxh.srm.dto.log.OperLogQueryDTO;
import com.hjxh.srm.vo.log.OnlineUserStatisticsVO;
import com.hjxh.srm.vo.log.OnlineUserVO;

import java.util.List;

/**
 * 在线用户服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SysOnlineService {

    /**
     * 获取在线用户列表
     */
    List<OnlineUserVO> getOnlineUserList(OperLogQueryDTO dto);

    /**
     * 获取在线用户统计
     */
    OnlineUserStatisticsVO getStatistics();

    /**
     * 强制用户下线
     */
    void forceLogout(String tokenId);

    /**
     * 批量强制下线
     */
    void forceLogoutBatch(List<String> tokenIds);
}
