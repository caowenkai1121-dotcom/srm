package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.sourcing.SourcingRequestQueryDTO;
import com.hjxh.srm.dto.sourcing.SourcingRequestSaveDTO;
import com.hjxh.srm.service.SourcingRequestService;
import com.hjxh.srm.vo.sourcing.SourcingRequestVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 寻源需求控制器
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/sourcing/request")
public class SourcingRequestController {

    @Autowired
    private SourcingRequestService sourcingRequestService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> result = new HashMap<>();
        String totalSql = "SELECT COUNT(*) FROM sourcing_request WHERE deleted = 0";
        result.put("total", jdbcTemplate.queryForObject(totalSql, Integer.class));
        String pendingSql = "SELECT COUNT(*) FROM sourcing_request WHERE deleted = 0 AND status = 1";
        result.put("pending", jdbcTemplate.queryForObject(pendingSql, Integer.class));
        return Result.success(result);
    }

    @PreAuthorize("hasAuthority('sourcing:request')")
    @GetMapping("/list")
    public Result<PageResult<SourcingRequestVO>> list(SourcingRequestQueryDTO query) {
        PageResult<SourcingRequestVO> result = sourcingRequestService.queryPage(query);
        return Result.success(result);
    }

    @PreAuthorize("hasAuthority('sourcing:request')")
    @GetMapping("/{id}")
    public Result<SourcingRequestVO> getInfo(@PathVariable Long id) {
        SourcingRequestVO vo = sourcingRequestService.getDetailById(id);
        return Result.success(vo);
    }

    @PreAuthorize("hasAuthority('sourcing:request:add')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody SourcingRequestSaveDTO dto) {
        sourcingRequestService.saveRequest(dto);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('sourcing:request:edit')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody SourcingRequestSaveDTO dto) {
        if (dto.getId() == null) {
            return Result.error("需求ID不能为空");
        }
        sourcingRequestService.updateRequest(dto);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('sourcing:request:remove')")
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        sourcingRequestService.deleteRequests(ids);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('sourcing:request:submit')")
    @PostMapping("/submit/{id}")
    public Result<Void> submit(@PathVariable Long id) {
        sourcingRequestService.submitApproval(id);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('sourcing:request:submit')")
    @PostMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id, @RequestParam(required = false) String approvalOpinion) {
        sourcingRequestService.approve(id, approvalOpinion);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('sourcing:request:submit')")
    @PostMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id, @RequestParam(required = false) String approvalOpinion) {
        sourcingRequestService.reject(id, approvalOpinion);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('sourcing:request:edit')")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        sourcingRequestService.cancelRequest(id);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('sourcing:request:convert')")
    @PostMapping("/convert/{id}")
    public Result<Long> convertToProject(@PathVariable Long id) {
        Long projectId = sourcingRequestService.convertToProject(id);
        return Result.success(projectId);
    }

    @GetMapping("/pending")
    public Result<List<SourcingRequestVO>> listPending() {
        List<SourcingRequestVO> list = sourcingRequestService.listPendingApproval();
        return Result.success(list);
    }

    @GetMapping("/my")
    public Result<List<SourcingRequestVO>> listMyRequests() {
        List<SourcingRequestVO> list = sourcingRequestService.listForCurrentUser();
        return Result.success(list);
    }
}
