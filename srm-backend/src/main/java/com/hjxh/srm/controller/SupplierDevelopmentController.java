package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 供应商发展计划控制器
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/supplier/development")
public class SupplierDevelopmentController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> result = new HashMap<>();
        try {
            String totalSql = "SELECT COUNT(*) FROM supplier_development_plan WHERE deleted = 0";
            result.put("total", jdbcTemplate.queryForObject(totalSql, Integer.class));
            String activeSql = "SELECT COUNT(*) FROM supplier_development_plan WHERE deleted = 0 AND status = 1";
            result.put("active", jdbcTemplate.queryForObject(activeSql, Integer.class));
            String completedSql = "SELECT COUNT(*) FROM supplier_development_plan WHERE deleted = 0 AND status = 3";
            result.put("completed", jdbcTemplate.queryForObject(completedSql, Integer.class));
        } catch (Exception e) {
            result.put("total", 0);
            result.put("active", 0);
            result.put("completed", 0);
        }
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list() {
        String sql = "SELECT * FROM supplier_development_plan WHERE deleted = 0 ORDER BY create_time DESC";
        return Result.success(jdbcTemplate.queryForList(sql));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getInfo(@PathVariable Long id) {
        String sql = "SELECT * FROM supplier_development_plan WHERE id = ? AND deleted = 0";
        return Result.success(jdbcTemplate.queryForMap(sql, id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Map<String, Object> data) {
        String sql = "INSERT INTO supplier_development_plan (plan_code, supplier_id, plan_name, plan_type, target_description, start_date, end_date, status, responsible_person) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                data.get("planCode"), data.get("supplierId"), data.get("planName"),
                data.get("planType"), data.get("targetDescription"),
                data.get("startDate"), data.get("endDate"),
                data.getOrDefault("status", 1), data.get("responsiblePerson"));
        return Result.success();
    }

    @PutMapping
    public Result<Void> edit(@RequestBody Map<String, Object> data) {
        String sql = "UPDATE supplier_development_plan SET plan_name=?, plan_type=?, target_description=?, start_date=?, end_date=?, responsible_person=? WHERE id=? AND deleted=0";
        jdbcTemplate.update(sql,
                data.get("planName"), data.get("planType"), data.get("targetDescription"),
                data.get("startDate"), data.get("endDate"), data.get("responsiblePerson"),
                data.get("id"));
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        String sql = "UPDATE supplier_development_plan SET deleted=1 WHERE id=?";
        jdbcTemplate.update(sql, id);
        return Result.success();
    }
}
