package com.hjxh.srm.service;

import com.hjxh.srm.dto.dept.DeptSaveDTO;
import com.hjxh.srm.vo.dept.DeptVO;

import java.util.List;

/**
 * 部门服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SysDeptService {

    /**
     * 获取部门树
     */
    List<DeptVO> getDeptTree();

    /**
     * 获取部门列表（平铺）
     */
    List<DeptVO> getDeptList();

    /**
     * 根据ID获取部门
     */
    DeptVO getDeptById(Long id);

    /**
     * 新增部门
     */
    void addDept(DeptSaveDTO dto);

    /**
     * 更新部门
     */
    void updateDept(DeptSaveDTO dto);

    /**
     * 删除部门
     */
    void deleteDept(Long id);

    /**
     * 检查部门名称是否唯一
     */
    boolean checkDeptNameUnique(String deptName, Long parentId, Long deptId);
}
