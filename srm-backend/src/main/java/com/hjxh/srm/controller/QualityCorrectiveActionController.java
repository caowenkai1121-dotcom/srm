package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.quality.CorrectiveActionDTO;
import com.hjxh.srm.entity.CorrectiveAction;
import com.hjxh.srm.service.CorrectiveActionService;
import com.hjxh.srm.vo.quality.CorrectiveActionVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 纠正预防措施控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/capa")
public class QualityCorrectiveActionController {

    @Autowired
    private CorrectiveActionService correctiveActionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> result = new HashMap<>();
        String totalSql = "SELECT COUNT(*) FROM quality_corrective_action WHERE deleted = 0";
        result.put("total", jdbcTemplate.queryForObject(totalSql, Integer.class));
        String openSql = "SELECT COUNT(*) FROM quality_corrective_action WHERE deleted = 0 AND status IN (1,2)";
        result.put("open", jdbcTemplate.queryForObject(openSql, Integer.class));
        String closedSql = "SELECT COUNT(*) FROM quality_corrective_action WHERE deleted = 0 AND status = 5";
        result.put("closed", jdbcTemplate.queryForObject(closedSql, Integer.class));
        String overdueSql = "SELECT COUNT(*) FROM quality_corrective_action WHERE deleted = 0 AND deadline < CURDATE() AND status != 5";
        result.put("overdue", jdbcTemplate.queryForObject(overdueSql, Integer.class));
        return Result.success(result);
    }

    /**
     * 查询纠正预防措施列表
     */
    @PreAuthorize("hasAuthority('quality:corrective-action')")
    @GetMapping("/list")
    public Result<List<CorrectiveActionVO>> list(CorrectiveAction query) {
        LambdaQueryWrapper<CorrectiveAction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getReportId() != null, CorrectiveAction::getReportId, query.getReportId());
        wrapper.eq(query.getActionType() != null, CorrectiveAction::getActionType, query.getActionType());
        wrapper.eq(query.getStatus() != null, CorrectiveAction::getStatus, query.getStatus());
        wrapper.eq(CorrectiveAction::getDeleted, 0);
        wrapper.orderByAsc(CorrectiveAction::getActionType);
        List<CorrectiveAction> list = correctiveActionService.list(wrapper);

        List<CorrectiveActionVO> voList = new java.util.ArrayList<>();
        for (CorrectiveAction action : list) {
            CorrectiveActionVO vo = correctiveActionService.getActionDetail(action.getId());
            voList.add(vo);
        }
        return Result.success(voList);
    }

    /**
     * 查询纠正预防措施详情
     */
    @PreAuthorize("hasAuthority('quality:corrective-action')")
    @GetMapping("/{id}")
    public Result<CorrectiveActionVO> getInfo(@PathVariable Long id) {
        CorrectiveActionVO vo = correctiveActionService.getActionDetail(id);
        return Result.success(vo);
    }

    /**
     * 创建纠正预防措施
     */
    @PreAuthorize("hasAuthority('quality:corrective-action:add')")
    @PostMapping
    public Result<Long> add(@RequestBody CorrectiveActionDTO dto) {
        Long id = correctiveActionService.createAction(dto);
        return Result.success(id);
    }

    /**
     * 更新纠正预防措施
     */
    @PreAuthorize("hasAuthority('quality:corrective-action:edit')")
    @PutMapping
    public Result<Void> edit(@RequestBody CorrectiveActionDTO dto) {
        correctiveActionService.updateAction(dto);
        return Result.success();
    }

    /**
     * 开始实施
     */
    @PreAuthorize("hasAuthority('quality:corrective-action:edit')")
    @PostMapping("/start/{id}")
    public Result<Void> start(@PathVariable Long id) {
        correctiveActionService.startImplementation(id);
        return Result.success();
    }

    /**
     * 完成实施
     */
    @PreAuthorize("hasAuthority('quality:corrective-action:edit')")
    @PostMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Long id) {
        correctiveActionService.completeImplementation(id);
        return Result.success();
    }

    /**
     * 验证措施效果
     */
    @PreAuthorize("hasAuthority('quality:corrective-action:verify')")
    @PostMapping("/verify/{id}")
    public Result<Void> verify(@PathVariable Long id, @RequestParam Integer result, @RequestParam(required = false) String note) {
        correctiveActionService.verifyAction(id, result, note);
        return Result.success();
    }

    /**
     * 关闭措施
     */
    @PreAuthorize("hasAuthority('quality:corrective-action:close')")
    @PostMapping("/close/{id}")
    public Result<Void> close(@PathVariable Long id) {
        correctiveActionService.closeAction(id);
        return Result.success();
    }

    /**
     * 根据8D报告ID查询措施列表
     */
    @GetMapping("/report/{reportId}")
    public Result<List<CorrectiveActionVO>> listByReport(@PathVariable Long reportId) {
        List<CorrectiveActionVO> list = correctiveActionService.listByReportId(reportId);
        return Result.success(list);
    }

    /**
     * 查询逾期的措施
     */
    @GetMapping("/overdue")
    public Result<List<CorrectiveActionVO>> listOverdue() {
        List<CorrectiveActionVO> list = correctiveActionService.listOverdueActions();
        return Result.success(list);
    }
}