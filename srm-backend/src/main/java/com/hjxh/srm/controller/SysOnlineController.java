package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.log.OperLogQueryDTO;
import com.hjxh.srm.service.SysOnlineService;
import com.hjxh.srm.vo.log.OnlineUserStatisticsVO;
import com.hjxh.srm.vo.log.OnlineUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 在线用户控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/monitor/online")
public class SysOnlineController {

    @Autowired
    private SysOnlineService onlineService;

    /**
     * 获取在线用户列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:online')")
    public Result<?> list(OperLogQueryDTO dto) {
        List<OnlineUserVO> list = onlineService.getOnlineUserList(dto);
        return Result.success(list, (long) list.size());
    }

    /**
     * 获取在线用户统计
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('system:online')")
    public Result<OnlineUserStatisticsVO> getStatistics() {
        OnlineUserStatisticsVO vo = onlineService.getStatistics();
        return Result.success(vo);
    }

    /**
     * 强制用户下线
     */
    @PostMapping("/force-logout/{tokenId}")
    @PreAuthorize("hasAuthority('system:online:forceLogout')")
    public Result<?> forceLogout(@PathVariable String tokenId) {
        onlineService.forceLogout(tokenId);
        return Result.success("强制下线成功");
    }

    /**
     * 批量强制下线
     */
    @PostMapping("/force-logout-batch")
    @PreAuthorize("hasAuthority('system:online:forceLogout')")
    public Result<?> forceLogoutBatch(@RequestBody List<String> tokenIds) {
        onlineService.forceLogoutBatch(tokenIds);
        return Result.success("批量强制下线成功");
    }
}
