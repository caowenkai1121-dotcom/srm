package com.hjxh.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.entity.SysDept;
import com.hjxh.srm.entity.SysPermission;
import com.hjxh.srm.entity.SysRolePermission;
import com.hjxh.srm.entity.SysUser;
import com.hjxh.srm.mapper.SysDeptMapper;
import com.hjxh.srm.mapper.SysPermissionMapper;
import com.hjxh.srm.mapper.SysRolePermissionMapper;
import com.hjxh.srm.mapper.SysUserMapper;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据修复控制器
 * 用于修复初始化数据缺失的问题
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/system/fix")
public class DataFixController {

    @Autowired
    private SysPermissionMapper permissionMapper;

    @Autowired
    private SysRolePermissionMapper rolePermissionMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 重置admin用户密码为123456
     */
    @PostMapping("/resetAdminPassword")
    public Result<String> resetAdminPassword() {
        SysUser user = userMapper.selectByUsername("admin");
        if (user == null) {
            return Result.fail("admin用户不存在");
        }
        String encodedPassword = passwordEncoder.encode("123456");
        SysUser updateUser = new SysUser();
        updateUser.setId(user.getId());
        updateUser.setPassword(encodedPassword);
        userMapper.updateById(updateUser);
        return Result.success("admin密码已重置为123456");
    }

    /**
     * 修复部门数据（中文乱码问题）
     */
    @PostMapping("/fixDeptData")
    public Result<String> fixDeptData() {
        // 物理删除所有部门数据
        jdbcTemplate.execute("DELETE FROM sys_dept");

        // 重新插入正确的部门数据
        jdbcTemplate.execute("INSERT INTO sys_dept (id, parent_id, dept_name, dept_code, sort, status) VALUES " +
                "(1, 0, '皇家小虎集团', 'HJXH', 0, 1)," +
                "(2, 1, '采购部', 'CG', 1, 1)," +
                "(3, 1, '质量部', 'ZL', 2, 1)," +
                "(4, 1, '财务部', 'CW', 3, 1)," +
                "(5, 1, '技术部', 'JS', 4, 1)," +
                "(6, 1, '仓储部', 'CC', 5, 1)," +
                "(7, 1, '行政部', 'XZ', 6, 1)," +
                "(8, 0, '测试部门', 'TEST', 0, 1)");

        return Result.success("部门数据已修复");
    }

    /**
     * 初始化按钮权限
     * 修复操作按钮不显示的问题
     */
    @PostMapping("/initButtonPermissions")
    public Result<String> initButtonPermissions() {
        // 定义按钮权限数据
        List<PermissionData> buttonPermissions = new ArrayList<>();

        // 用户管理按钮权限
        buttonPermissions.add(new PermissionData("用户新增", "system:user:add", 7));
        buttonPermissions.add(new PermissionData("用户编辑", "system:user:edit", 7));
        buttonPermissions.add(new PermissionData("用户删除", "system:user:remove", 7));
        buttonPermissions.add(new PermissionData("用户重置密码", "system:user:resetPwd", 7));

        // 角色管理按钮权限
        buttonPermissions.add(new PermissionData("角色新增", "system:role:add", 8));
        buttonPermissions.add(new PermissionData("角色编辑", "system:role:edit", 8));
        buttonPermissions.add(new PermissionData("角色删除", "system:role:remove", 8));

        // 权限管理按钮权限
        buttonPermissions.add(new PermissionData("权限新增", "system:permission:add", 9));
        buttonPermissions.add(new PermissionData("权限编辑", "system:permission:edit", 9));
        buttonPermissions.add(new PermissionData("权限删除", "system:permission:remove", 9));

        // 品类管理按钮权限
        buttonPermissions.add(new PermissionData("品类新增", "supplier:category:add", 10));
        buttonPermissions.add(new PermissionData("品类编辑", "supplier:category:edit", 10));
        buttonPermissions.add(new PermissionData("品类删除", "supplier:category:remove", 10));

        // 供应商准入按钮权限
        buttonPermissions.add(new PermissionData("准入审核", "supplier:entry:audit", 11));
        buttonPermissions.add(new PermissionData("准入查看", "supplier:entry:view", 11));

        // 供应商档案按钮权限
        buttonPermissions.add(new PermissionData("供应商编辑", "supplier:archive:edit", 12));
        buttonPermissions.add(new PermissionData("供应商查看", "supplier:archive:view", 12));
        buttonPermissions.add(new PermissionData("供应商分级", "supplier:archive:level", 12));

        // 绩效评估按钮权限
        buttonPermissions.add(new PermissionData("绩效评分", "supplier:performance:score", 13));
        buttonPermissions.add(new PermissionData("绩效查看", "supplier:performance:view", 13));

        // 风险监控按钮权限
        buttonPermissions.add(new PermissionData("风险处理", "supplier:risk:handle", 14));
        buttonPermissions.add(new PermissionData("风险查看", "supplier:risk:view", 14));

        // 招标管理按钮权限
        buttonPermissions.add(new PermissionData("招标新增", "purchase:bidding:add", 15));
        buttonPermissions.add(new PermissionData("招标编辑", "purchase:bidding:edit", 15));
        buttonPermissions.add(new PermissionData("招标删除", "purchase:bidding:remove", 15));
        buttonPermissions.add(new PermissionData("招标发布", "purchase:bidding:publish", 15));
        buttonPermissions.add(new PermissionData("招标开标", "purchase:bidding:open", 15));
        buttonPermissions.add(new PermissionData("招标定标", "purchase:bidding:award", 15));

        // 合同管理按钮权限
        buttonPermissions.add(new PermissionData("合同新增", "purchase:contract:add", 16));
        buttonPermissions.add(new PermissionData("合同编辑", "purchase:contract:edit", 16));
        buttonPermissions.add(new PermissionData("合同删除", "purchase:contract:remove", 16));
        buttonPermissions.add(new PermissionData("合同审核", "purchase:contract:audit", 16));
        buttonPermissions.add(new PermissionData("合同签章", "purchase:contract:sign", 16));

        // 采购订单按钮权限
        buttonPermissions.add(new PermissionData("订单新增", "purchase:order:add", 17));
        buttonPermissions.add(new PermissionData("订单编辑", "purchase:order:edit", 17));
        buttonPermissions.add(new PermissionData("订单删除", "purchase:order:remove", 17));
        buttonPermissions.add(new PermissionData("订单审核", "purchase:order:audit", 17));
        buttonPermissions.add(new PermissionData("订单取消", "purchase:order:cancel", 17));

        // 交付物流按钮权限
        buttonPermissions.add(new PermissionData("发货确认", "purchase:delivery:ship", 18));
        buttonPermissions.add(new PermissionData("收货确认", "purchase:delivery:receive", 18));

        // 质检标准按钮权限
        buttonPermissions.add(new PermissionData("标准新增", "quality:standard:add", 19));
        buttonPermissions.add(new PermissionData("标准编辑", "quality:standard:edit", 19));
        buttonPermissions.add(new PermissionData("标准删除", "quality:standard:remove", 19));

        // 质检记录按钮权限
        buttonPermissions.add(new PermissionData("质检新增", "quality:inspection:add", 20));
        buttonPermissions.add(new PermissionData("质检编辑", "quality:inspection:edit", 20));
        buttonPermissions.add(new PermissionData("质检查看", "quality:inspection:view", 20));

        // 客诉管理按钮权限
        buttonPermissions.add(new PermissionData("客诉新增", "quality:complaint:add", 21));
        buttonPermissions.add(new PermissionData("客诉编辑", "quality:complaint:edit", 21));
        buttonPermissions.add(new PermissionData("客诉处理", "quality:complaint:handle", 21));
        buttonPermissions.add(new PermissionData("客诉关闭", "quality:complaint:close", 21));

        // 批次追溯按钮权限
        buttonPermissions.add(new PermissionData("追溯查询", "quality:trace:query", 22));
        buttonPermissions.add(new PermissionData("追溯导出", "quality:trace:export", 22));

        // 对账管理按钮权限
        buttonPermissions.add(new PermissionData("对账生成", "finance:reconciliation:generate", 23));
        buttonPermissions.add(new PermissionData("对账确认", "finance:reconciliation:confirm", 23));
        buttonPermissions.add(new PermissionData("对账查看", "finance:reconciliation:view", 23));

        // 发票管理按钮权限
        buttonPermissions.add(new PermissionData("发票上传", "finance:invoice:upload", 24));
        buttonPermissions.add(new PermissionData("发票审核", "finance:invoice:audit", 24));
        buttonPermissions.add(new PermissionData("发票查看", "finance:invoice:view", 24));

        // 付款管理按钮权限
        buttonPermissions.add(new PermissionData("付款申请", "finance:payment:apply", 25));
        buttonPermissions.add(new PermissionData("付款审核", "finance:payment:audit", 25));
        buttonPermissions.add(new PermissionData("付款确认", "finance:payment:confirm", 25));
        buttonPermissions.add(new PermissionData("付款查看", "finance:payment:view", 25));

        // 数据分析按钮权限
        buttonPermissions.add(new PermissionData("绩效导出", "analysis:supplier:export", 26));
        buttonPermissions.add(new PermissionData("采购导出", "analysis:purchase:export", 27));
        buttonPermissions.add(new PermissionData("质量导出", "analysis:quality:export", 28));

        int addedCount = 0;

        for (PermissionData pd : buttonPermissions) {
            // 检查权限是否已存在
            LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysPermission::getPermissionCode, pd.permissionCode);
            if (permissionMapper.selectCount(wrapper) == 0) {
                // 查询父级权限ID
                SysPermission parent = null;
                if (pd.parentId != null) {
                    // 根据位置查找对应的菜单权限
                    List<SysPermission> menuPermissions = permissionMapper.selectList(
                        new LambdaQueryWrapper<SysPermission>()
                            .eq(SysPermission::getPermissionType, 1)
                            .orderByAsc(SysPermission::getId)
                    );
                    if (pd.parentId - 1 < menuPermissions.size()) {
                        parent = menuPermissions.get(pd.parentId - 1);
                    }
                }

                SysPermission permission = new SysPermission();
                permission.setPermissionName(pd.permissionName);
                permission.setPermissionCode(pd.permissionCode);
                permission.setPermissionType(2); // 按钮类型
                permission.setParentId(parent != null ? parent.getId() : 0L);
                permission.setSort(1);
                permission.setStatus(1);
                permission.setVisible(1);
                permissionMapper.insert(permission);

                // 为管理员角色分配权限
                SysRolePermission rolePermission = new SysRolePermission();
                rolePermission.setRoleId(1L);
                rolePermission.setPermissionId(permission.getId());
                rolePermissionMapper.insert(rolePermission);

                addedCount++;
            }
        }

        return Result.success("成功添加 " + addedCount + " 个按钮权限");
    }

    /**
     * 权限数据内部类
     */
    private static class PermissionData {
        String permissionName;
        String permissionCode;
        Integer parentId;

        PermissionData(String permissionName, String permissionCode, Integer parentId) {
            this.permissionName = permissionName;
            this.permissionCode = permissionCode;
            this.parentId = parentId;
        }
    }
}
