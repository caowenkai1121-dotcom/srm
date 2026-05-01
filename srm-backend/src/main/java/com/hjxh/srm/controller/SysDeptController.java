package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.dept.DeptSaveDTO;
import com.hjxh.srm.service.SysDeptService;
import com.hjxh.srm.vo.dept.DeptVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 部门控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/system/dept")
public class SysDeptController {

    @Autowired
    private SysDeptService deptService;

    /**
     * 获取部门树
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:dept')")
    public Result<List<DeptVO>> getDeptTree() {
        List<DeptVO> tree = deptService.getDeptTree();
        return Result.success(tree);
    }

    /**
     * 获取部门列表（平铺）
     */
    @GetMapping("/list")
    public Result<List<DeptVO>> getDeptList() {
        List<DeptVO> list = deptService.getDeptList();
        return Result.success(list);
    }

    /**
     * 根据ID获取部门
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept')")
    public Result<DeptVO> getDeptById(@PathVariable Long id) {
        DeptVO vo = deptService.getDeptById(id);
        return Result.success(vo);
    }

    /**
     * 新增部门
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:dept:add')")
    public Result<?> addDept(@Valid @RequestBody DeptSaveDTO dto) {
        deptService.addDept(dto);
        return Result.success("新增成功");
    }

    /**
     * 更新部门
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:dept:edit')")
    public Result<?> updateDept(@Valid @RequestBody DeptSaveDTO dto) {
        deptService.updateDept(dto);
        return Result.success("更新成功");
    }

    /**
     * 删除部门
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:remove')")
    public Result<?> deleteDept(@PathVariable Long id) {
        deptService.deleteDept(id);
        return Result.success("删除成功");
    }
}
