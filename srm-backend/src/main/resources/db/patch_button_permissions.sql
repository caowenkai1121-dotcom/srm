SET NAMES utf8mb4;

-- 按钮权限补丁 - 修复操作按钮不显示的问题
-- 执行前请确保已执行init.sql

USE srm_huangjiaxiaohu;

-- 按钮权限 - 用户管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '用户新增', 'system:user:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'system:user' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '用户编辑', 'system:user:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'system:user' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '用户删除', 'system:user:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'system:user' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '用户重置密码', 'system:user:resetPwd', 2, id, 4, 1, 1 FROM sys_permission WHERE permission_code = 'system:user' LIMIT 1;

-- 按钮权限 - 角色管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '角色新增', 'system:role:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'system:role' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '角色编辑', 'system:role:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'system:role' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '角色删除', 'system:role:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'system:role' LIMIT 1;

-- 按钮权限 - 权限管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '权限新增', 'system:permission:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'system:permission' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '权限编辑', 'system:permission:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'system:permission' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '权限删除', 'system:permission:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'system:permission' LIMIT 1;

-- 按钮权限 - 品类管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '品类新增', 'supplier:category:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:category' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '品类编辑', 'supplier:category:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:category' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '品类删除', 'supplier:category:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:category' LIMIT 1;

-- 按钮权限 - 供应商准入
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '准入审核', 'supplier:entry:audit', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:entry' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '准入查看', 'supplier:entry:view', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:entry' LIMIT 1;

-- 按钮权限 - 供应商档案
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '供应商编辑', 'supplier:archive:edit', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:archive' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '供应商查看', 'supplier:archive:view', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:archive' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '供应商分级', 'supplier:archive:level', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:archive' LIMIT 1;

-- 按钮权限 - 绩效评估
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '绩效评分', 'supplier:performance:score', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:performance' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '绩效查看', 'supplier:performance:view', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:performance' LIMIT 1;

-- 按钮权限 - 风险监控
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '风险处理', 'supplier:risk:handle', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:risk' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '风险查看', 'supplier:risk:view', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'supplier:risk' LIMIT 1;

-- 按钮权限 - 招标管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '招标新增', 'purchase:bidding:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:bidding' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '招标编辑', 'purchase:bidding:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:bidding' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '招标删除', 'purchase:bidding:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:bidding' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '招标发布', 'purchase:bidding:publish', 2, id, 4, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:bidding' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '招标开标', 'purchase:bidding:open', 2, id, 5, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:bidding' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '招标定标', 'purchase:bidding:award', 2, id, 6, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:bidding' LIMIT 1;

-- 按钮权限 - 合同管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '合同新增', 'purchase:contract:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:contract' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '合同编辑', 'purchase:contract:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:contract' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '合同删除', 'purchase:contract:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:contract' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '合同审核', 'purchase:contract:audit', 2, id, 4, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:contract' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '合同签章', 'purchase:contract:sign', 2, id, 5, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:contract' LIMIT 1;

-- 按钮权限 - 采购订单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '订单新增', 'purchase:order:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:order' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '订单编辑', 'purchase:order:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:order' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '订单删除', 'purchase:order:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:order' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '订单审核', 'purchase:order:audit', 2, id, 4, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:order' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '订单取消', 'purchase:order:cancel', 2, id, 5, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:order' LIMIT 1;

-- 按钮权限 - 交付物流
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '发货确认', 'purchase:delivery:ship', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:delivery' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '收货确认', 'purchase:delivery:receive', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'purchase:delivery' LIMIT 1;

-- 按钮权限 - 质检标准
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '标准新增', 'quality:standard:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'quality:standard' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '标准编辑', 'quality:standard:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'quality:standard' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '标准删除', 'quality:standard:remove', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'quality:standard' LIMIT 1;

-- 按钮权限 - 质检记录
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '质检新增', 'quality:inspection:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'quality:inspection' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '质检编辑', 'quality:inspection:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'quality:inspection' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '质检查看', 'quality:inspection:view', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'quality:inspection' LIMIT 1;

-- 按钮权限 - 客诉管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '客诉新增', 'quality:complaint:add', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'quality:complaint' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '客诉编辑', 'quality:complaint:edit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'quality:complaint' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '客诉处理', 'quality:complaint:handle', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'quality:complaint' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '客诉关闭', 'quality:complaint:close', 2, id, 4, 1, 1 FROM sys_permission WHERE permission_code = 'quality:complaint' LIMIT 1;

-- 按钮权限 - 批次追溯
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '追溯查询', 'quality:trace:query', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'quality:trace' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '追溯导出', 'quality:trace:export', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'quality:trace' LIMIT 1;

-- 按钮权限 - 对账管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '对账生成', 'finance:reconciliation:generate', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'finance:reconciliation' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '对账确认', 'finance:reconciliation:confirm', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'finance:reconciliation' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '对账查看', 'finance:reconciliation:view', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'finance:reconciliation' LIMIT 1;

-- 按钮权限 - 发票管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '发票上传', 'finance:invoice:upload', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'finance:invoice' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '发票审核', 'finance:invoice:audit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'finance:invoice' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '发票查看', 'finance:invoice:view', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'finance:invoice' LIMIT 1;

-- 按钮权限 - 付款管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '付款申请', 'finance:payment:apply', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'finance:payment' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '付款审核', 'finance:payment:audit', 2, id, 2, 1, 1 FROM sys_permission WHERE permission_code = 'finance:payment' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '付款确认', 'finance:payment:confirm', 2, id, 3, 1, 1 FROM sys_permission WHERE permission_code = 'finance:payment' LIMIT 1;

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '付款查看', 'finance:payment:view', 2, id, 4, 1, 1 FROM sys_permission WHERE permission_code = 'finance:payment' LIMIT 1;

-- 按钮权限 - 供应商绩效分析
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '绩效导出', 'analysis:supplier:export', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'analysis:supplier' LIMIT 1;

-- 按钮权限 - 采购分析
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '采购导出', 'analysis:purchase:export', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'analysis:purchase' LIMIT 1;

-- 按钮权限 - 质量分析
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible, status)
SELECT '质量导出', 'analysis:quality:export', 2, id, 1, 1, 1 FROM sys_permission WHERE permission_code = 'analysis:quality' LIMIT 1;

-- 为管理员分配所有新权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission WHERE permission_type = 2 AND id NOT IN (SELECT permission_id FROM sys_role_permission WHERE role_id = 1);

SELECT '按钮权限补丁执行完成！' AS message;
