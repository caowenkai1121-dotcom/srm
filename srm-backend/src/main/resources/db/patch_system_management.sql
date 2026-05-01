SET NAMES utf8mb4;

-- ====================================
-- 系统管理模块增强脚本
-- 添加部门管理、操作日志、在线用户功能
-- ====================================

-- ====================================
-- 1. 部门管理表
-- ====================================
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(50) NOT NULL COMMENT '部门名称',
    dept_code VARCHAR(50) COMMENT '部门编码',
    leader_id BIGINT COMMENT '负责人ID',
    leader_name VARCHAR(50) COMMENT '负责人姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    sort INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '部门状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 初始化部门数据
INSERT INTO sys_dept (id, parent_id, dept_name, dept_code, sort, status) VALUES
(1, 0, '皇家小虎集团', 'HJXH', 0, 1),
(2, 1, '采购部', 'CG', 1, 1),
(3, 1, '质量部', 'ZL', 2, 1),
(4, 1, '财务部', 'CW', 3, 1),
(5, 1, '技术部', 'JS', 4, 1),
(6, 1, '仓储部', 'CC', 5, 1),
(7, 1, '行政部', 'XZ', 6, 1);

-- ====================================
-- 2. 操作日志表
-- ====================================
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    module VARCHAR(50) COMMENT '操作模块',
    module_text VARCHAR(100) COMMENT '模块名称',
    operation_type VARCHAR(20) COMMENT '操作类型：add/update/delete/query/export/import/login/logout',
    operation_type_text VARCHAR(50) COMMENT '操作类型名称',
    title VARCHAR(200) COMMENT '操作标题',
    business_type VARCHAR(50) COMMENT '业务类型',
    method VARCHAR(200) COMMENT '方法名称',
    request_method VARCHAR(10) COMMENT '请求方式',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    operator_username VARCHAR(50) COMMENT '操作人账号',
    dept_id BIGINT COMMENT '部门ID',
    dept_name VARCHAR(100) COMMENT '部门名称',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(200) COMMENT '操作地点',
    browser VARCHAR(100) COMMENT '浏览器',
    os VARCHAR(100) COMMENT '操作系统',
    status TINYINT DEFAULT 1 COMMENT '操作状态：0-失败，1-成功',
    status_text VARCHAR(20) COMMENT '状态文本',
    error_msg TEXT COMMENT '错误信息',
    duration BIGINT COMMENT '耗时(毫秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    KEY idx_module (module),
    KEY idx_operator_id (operator_id),
    KEY idx_create_time (create_time),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ====================================
-- 3. 登录日志表
-- ====================================
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    real_name VARCHAR(50) COMMENT '姓名',
    dept_id BIGINT COMMENT '部门ID',
    dept_name VARCHAR(100) COMMENT '部门名称',
    login_type TINYINT COMMENT '登录类型：1-登录，2-登出',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(200) COMMENT '登录地点',
    browser VARCHAR(100) COMMENT '浏览器',
    os VARCHAR(100) COMMENT '操作系统',
    device_type VARCHAR(20) COMMENT '设备类型：pc/mobile',
    device_info VARCHAR(200) COMMENT '设备信息',
    status TINYINT COMMENT '登录状态：0-失败，1-成功',
    status_text VARCHAR(20) COMMENT '状态文本',
    msg VARCHAR(200) COMMENT '提示消息',
    login_time DATETIME COMMENT '登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_user_id (user_id),
    KEY idx_login_time (login_time),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- ====================================
-- 4. 在线用户表（使用Redis存储，这里仅作记录）
-- ====================================
-- 在线用户信息存储在Redis中，key格式：online:token:{token}
-- 包含字段：userId, username, realName, deptId, deptName, ipAddress, loginTime等

-- ====================================
-- 5. 更新用户表添加部门关联
-- ====================================
-- 用户表已有dept_id字段，无需修改

-- ====================================
-- 6. 添加系统管理菜单权限
-- ====================================
-- 插入部门管理菜单（parent_id=1 对应系统管理）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('部门管理', 'system:dept', 1, 1, '/system/dept', 'system/dept/index', 'tree', 4, 1),
('在线用户', 'system:online', 1, 1, '/system/online', 'system/online/index', 'monitor', 5, 1),
('操作日志', 'system:log', 1, 1, '/system/log', 'system/log/index', 'log', 6, 1);

-- 获取新插入的菜单ID
SET @dept_menu_id = LAST_INSERT_ID() - 2;
SET @online_menu_id = LAST_INSERT_ID() - 1;
SET @log_menu_id = LAST_INSERT_ID();

-- 部门管理按钮权限
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('部门新增', 'system:dept:add', 2, @dept_menu_id, 1, 1),
('部门编辑', 'system:dept:edit', 2, @dept_menu_id, 2, 1),
('部门删除', 'system:dept:remove', 2, @dept_menu_id, 3, 1);

-- 在线用户按钮权限
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('强制下线', 'system:online:forceLogout', 2, @online_menu_id, 1, 1);

-- 操作日志按钮权限
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('日志查询', 'system:log:query', 2, @log_menu_id, 1, 1),
('日志导出', 'system:log:export', 2, @log_menu_id, 2, 1),
('日志清空', 'system:log:clear', 2, @log_menu_id, 3, 1);

-- 为管理员分配新权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission WHERE permission_code LIKE 'system:dept:%'
   OR permission_code LIKE 'system:online:%'
   OR permission_code LIKE 'system:log:%'
   OR permission_code IN ('system:dept', 'system:online', 'system:log');

SELECT '系统管理模块增强脚本执行完成！' AS message;
