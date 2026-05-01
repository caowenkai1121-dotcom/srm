package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.dto.dept.DeptSaveDTO;
import com.hjxh.srm.entity.SysDept;
import com.hjxh.srm.entity.SysUser;
import com.hjxh.srm.mapper.SysDeptMapper;
import com.hjxh.srm.mapper.SysUserMapper;
import com.hjxh.srm.service.SysDeptService;
import com.hjxh.srm.vo.dept.DeptVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SysDeptServiceImpl implements SysDeptService {

    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public List<DeptVO> getDeptTree() {
        List<SysDept> deptList = deptMapper.selectList(
                new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getDeleted, 0)
                        .orderByAsc(SysDept::getSort)
        );

        List<DeptVO> voList = deptList.stream().map(dept -> {
            DeptVO vo = new DeptVO();
            BeanUtils.copyProperties(dept, vo);
            return vo;
        }).collect(Collectors.toList());

        return buildTree(voList, 0L);
    }

    @Override
    public List<DeptVO> getDeptList() {
        List<SysDept> deptList = deptMapper.selectList(
                new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getDeleted, 0)
                        .orderByAsc(SysDept::getSort)
        );

        return deptList.stream().map(dept -> {
            DeptVO vo = new DeptVO();
            BeanUtils.copyProperties(dept, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public DeptVO getDeptById(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null || dept.getDeleted() == 1) {
            throw new BusinessException("部门不存在");
        }
        DeptVO vo = new DeptVO();
        BeanUtils.copyProperties(dept, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDept(DeptSaveDTO dto) {
        // 校验部门名称唯一性
        if (!checkDeptNameUnique(dto.getDeptName(), dto.getParentId(), null)) {
            throw new BusinessException("部门名称已存在");
        }

        SysDept dept = new SysDept();
        BeanUtils.copyProperties(dto, dept);
        if (dept.getParentId() == null) {
            dept.setParentId(0L);
        }
        if (dept.getStatus() == null) {
            dept.setStatus(1);
        }
        if (dept.getSort() == null) {
            dept.setSort(0);
        }
        deptMapper.insert(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDept(DeptSaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("部门ID不能为空");
        }

        SysDept existing = deptMapper.selectById(dto.getId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new BusinessException("部门不存在");
        }

        // 校验部门名称唯一性
        if (!checkDeptNameUnique(dto.getDeptName(), dto.getParentId(), dto.getId())) {
            throw new BusinessException("部门名称已存在");
        }

        // 不能将自己设为父部门
        if (dto.getId().equals(dto.getParentId())) {
            throw new BusinessException("不能将父部门设为自身");
        }

        SysDept dept = new SysDept();
        BeanUtils.copyProperties(dto, dept);
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDept(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null || dept.getDeleted() == 1) {
            throw new BusinessException("部门不存在");
        }

        // 检查是否有子部门
        Long childCount = deptMapper.selectCount(
                new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getParentId, id)
                        .eq(SysDept::getDeleted, 0)
        );
        if (childCount > 0) {
            throw new BusinessException("存在子部门，不能删除");
        }

        // 检查是否有关联用户
        Long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getDeptId, id)
                        .eq(SysUser::getDeleted, 0)
        );
        if (userCount > 0) {
            throw new BusinessException("部门下存在用户，不能删除");
        }

        // 逻辑删除
        SysDept update = new SysDept();
        update.setId(id);
        update.setDeleted(1);
        deptMapper.updateById(update);
    }

    @Override
    public boolean checkDeptNameUnique(String deptName, Long parentId, Long deptId) {
        if (!StringUtils.hasText(deptName)) {
            return true;
        }
        if (parentId == null) {
            parentId = 0L;
        }

        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getDeptName, deptName)
                .eq(SysDept::getParentId, parentId)
                .eq(SysDept::getDeleted, 0);

        if (deptId != null) {
            wrapper.ne(SysDept::getId, deptId);
        }

        Long count = deptMapper.selectCount(wrapper);
        return count == 0;
    }

    /**
     * 构建树形结构
     */
    private List<DeptVO> buildTree(List<DeptVO> deptList, Long parentId) {
        List<DeptVO> result = new ArrayList<>();
        for (DeptVO dept : deptList) {
            if (parentId.equals(dept.getParentId())) {
                dept.setChildren(buildTree(deptList, dept.getId()));
                result.add(dept);
            }
        }
        return result;
    }
}
