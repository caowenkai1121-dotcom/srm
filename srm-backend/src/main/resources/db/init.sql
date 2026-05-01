SET NAMES utf8mb4;

-- ====================================
-- 皇家小虎SRM系统数据库初始化脚本
-- 数据库: srm_huangjiaxiaohu
-- 作者: hjxh
-- 日期: 2024
-- ====================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS srm_huangjiaxiaohu DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE srm_huangjiaxiaohu;

-- ====================================
-- 1. 用户权限管理表
-- ====================================

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    avatar VARCHAR(255) COMMENT '头像',
    user_type TINYINT NOT NULL COMMENT '用户类型：1-平台用户，2-供应商用户',
    supplier_id BIGINT COMMENT '供应商ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    dept_id BIGINT COMMENT '部门ID',
    position VARCHAR(50) COMMENT '职位',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_username (username),
    KEY idx_supplier_id (supplier_id),
    KEY idx_user_type (user_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    role_type TINYINT NOT NULL COMMENT '角色类型：1-平台端，2-供应商端',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    description VARCHAR(200) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    permission_type TINYINT NOT NULL COMMENT '权限类型：1-菜单，2-按钮，3-接口',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    path VARCHAR(200) COMMENT '菜单路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    visible TINYINT DEFAULT 1 COMMENT '是否可见：0-隐藏，1-显示',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    KEY idx_role_id (role_id),
    KEY idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ====================================
-- 2. 供应商管理表
-- ====================================

-- 品类表
DROP TABLE IF EXISTS supplier_category;
CREATE TABLE supplier_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    category_name VARCHAR(50) NOT NULL COMMENT '品类名称',
    category_code VARCHAR(50) NOT NULL COMMENT '品类编码',
    category_type TINYINT NOT NULL COMMENT '品类类型：1-原辅材料，2-MRO，3-工程项目，4-服务类',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_category_code (category_code),
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商品类表';

-- 供应商表
DROP TABLE IF EXISTS supplier;
CREATE TABLE supplier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    short_name VARCHAR(50) COMMENT '简称',
    category_ids VARCHAR(500) COMMENT '供应品类IDs（逗号分隔）',
    supplier_level TINYINT DEFAULT 4 COMMENT '供应商等级：1-战略，2-核心，3-一般，4-受限',
    supplier_status TINYINT DEFAULT 1 COMMENT '供应商状态：1-注册，2-准入，3-潜在，4-合格，5-淘汰，6-黑名单',
    credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    legal_person VARCHAR(50) COMMENT '法人代表',
    registered_capital DECIMAL(15,2) COMMENT '注册资本（万元）',
    establish_date DATE COMMENT '成立日期',
    company_type VARCHAR(50) COMMENT '企业类型',
    province VARCHAR(50) COMMENT '省',
    city VARCHAR(50) COMMENT '市',
    district VARCHAR(50) COMMENT '区',
    address VARCHAR(200) COMMENT '详细地址',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    bank_name VARCHAR(100) COMMENT '开户银行',
    bank_account VARCHAR(50) COMMENT '银行账号',
    tax_number VARCHAR(50) COMMENT '税号',
    company_intro TEXT COMMENT '公司简介',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_supplier_code (supplier_code),
    KEY idx_supplier_name (supplier_name),
    KEY idx_supplier_status (supplier_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 供应商资质表
DROP TABLE IF EXISTS supplier_qualification;
CREATE TABLE supplier_qualification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    qualification_name VARCHAR(100) NOT NULL COMMENT '资质名称',
    qualification_type VARCHAR(50) COMMENT '资质类型',
    certificate_no VARCHAR(100) COMMENT '证书编号',
    issue_date DATE COMMENT '发证日期',
    expiry_date DATE COMMENT '到期日期',
    issue_authority VARCHAR(100) COMMENT '发证机关',
    file_url VARCHAR(255) COMMENT '文件URL',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_supplier_id (supplier_id),
    KEY idx_expiry_date (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商资质表';

-- ====================================
-- 插入初始数据
-- ====================================

-- 插入角色数据（11个角色）
INSERT INTO sys_role (role_name, role_code, role_type, sort, description) VALUES
('系统管理员', 'ADMIN', 1, 1, '平台端系统管理员，拥有所有权限'),
('总经理', 'GM', 1, 2, '平台端总经理'),
('采购经理', 'PURCHASE_MANAGER', 1, 3, '平台端采购经理'),
('采购员', 'PURCHASER', 1, 4, '平台端采购员'),
('招标员', 'BIDDER', 1, 5, '平台端招标员'),
('计划员', 'PLANNER', 1, 6, '平台端计划员'),
('仓库收货员', 'WAREHOUSE', 1, 7, '平台端仓库收货员'),
('财务专员', 'FINANCE', 1, 8, '平台端财务专员'),
('供应商管理员', 'SUPPLIER_ADMIN', 2, 1, '供应商端管理员'),
('销售内勤', 'SALES_CLERK', 2, 2, '供应商端销售内勤'),
('供应商财务', 'SUPPLIER_FINANCE', 2, 3, '供应商端财务');

-- 插入默认管理员用户（密码：123456，使用BCrypt加密）
INSERT INTO sys_user (username, password, real_name, user_type, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTx5.BUJW9fX.q.1y5M9P9fXO.S', '系统管理员', 1, 1);

-- 关联管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 插入权限菜单数据
-- 一级菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('系统管理', 'system', 1, 0, '/system', 'Layout', 'setting', 1, 1),
('供应商管理', 'supplier', 1, 0, '/supplier', 'Layout', 'peoples', 2, 1),
('采购管理', 'purchase', 1, 0, '/purchase', 'Layout', 'shopping', 3, 1),
('质量管理', 'quality', 1, 0, '/quality', 'Layout', 'quality', 4, 1),
('财务管理', 'finance', 1, 0, '/finance', 'Layout', 'money', 5, 1),
('数据分析', 'analysis', 1, 0, '/analysis', 'Layout', 'chart', 6, 1);

-- 二级菜单 - 系统管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('用户管理', 'system:user', 1, 1, '/system/user', 'system/user/index', 'user', 1, 1),
('角色管理', 'system:role', 1, 1, '/system/role', 'system/role/index', 'role', 2, 1),
('权限管理', 'system:permission', 1, 1, '/system/permission', 'system/permission/index', 'permission', 3, 1);

-- 二级菜单 - 供应商管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('品类管理', 'supplier:category', 1, 2, '/supplier/category', 'supplier/category/index', 'tree', 1, 1),
('供应商准入', 'supplier:entry', 1, 2, '/supplier/entry', 'supplier/entry/index', 'audit', 2, 1),
('供应商档案', 'supplier:archive', 1, 2, '/supplier/archive', 'supplier/archive/index', 'list', 3, 1),
('绩效评估', 'supplier:performance', 1, 2, '/supplier/performance', 'supplier/performance/index', 'score', 4, 1),
('风险监控', 'supplier:risk', 1, 2, '/supplier/risk', 'supplier/risk/index', 'warning', 5, 1);

-- 二级菜单 - 采购管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('招标管理', 'purchase:bidding', 1, 3, '/purchase/bidding', 'purchase/bidding/index', 'bid', 1, 1),
('合同管理', 'purchase:contract', 1, 3, '/purchase/contract', 'purchase/contract/index', 'document', 2, 1),
('采购订单', 'purchase:order', 1, 3, '/purchase/order', 'purchase/order/index', 'order', 3, 1),
('交付物流', 'purchase:delivery', 1, 3, '/purchase/delivery', 'purchase/delivery/index', 'truck', 4, 1);

-- 二级菜单 - 质量管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('质检标准', 'quality:standard', 1, 4, '/quality/standard', 'quality/standard/index', 'standard', 1, 1),
('质检记录', 'quality:inspection', 1, 4, '/quality/inspection', 'quality/inspection/index', 'inspection', 2, 1),
('客诉管理', 'quality:complaint', 1, 4, '/quality/complaint', 'quality/complaint/index', 'complaint', 3, 1),
('批次追溯', 'quality:trace', 1, 4, '/quality/trace', 'quality/trace/index', 'trace', 4, 1);

-- 二级菜单 - 财务管理
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('对账管理', 'finance:reconciliation', 1, 5, '/finance/reconciliation', 'finance/reconciliation/index', 'reconcile', 1, 1),
('发票管理', 'finance:invoice', 1, 5, '/finance/invoice', 'finance/invoice/index', 'invoice', 2, 1),
('付款管理', 'finance:payment', 1, 5, '/finance/payment', 'finance/payment/index', 'payment', 3, 1);

-- 二级菜单 - 数据分析
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, icon, sort, visible) VALUES
('供应商绩效', 'analysis:supplier', 1, 6, '/analysis/supplier', 'analysis/supplier/index', 'chart', 1, 1),
('采购分析', 'analysis:purchase', 1, 6, '/analysis/purchase', 'analysis/purchase/index', 'chart', 2, 1),
('质量分析', 'analysis:quality', 1, 6, '/analysis/quality', 'analysis/quality/index', 'chart', 3, 1);

-- 按钮权限 - 用户管理（parent_id=7 对应 system:user）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('用户新增', 'system:user:add', 2, 7, 1, 1),
('用户编辑', 'system:user:edit', 2, 7, 2, 1),
('用户删除', 'system:user:remove', 2, 7, 3, 1),
('用户重置密码', 'system:user:resetPwd', 2, 7, 4, 1);

-- 按钮权限 - 角色管理（parent_id=8 对应 system:role）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('角色新增', 'system:role:add', 2, 8, 1, 1),
('角色编辑', 'system:role:edit', 2, 8, 2, 1),
('角色删除', 'system:role:remove', 2, 8, 3, 1);

-- 按钮权限 - 权限管理（parent_id=9 对应 system:permission）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('权限新增', 'system:permission:add', 2, 9, 1, 1),
('权限编辑', 'system:permission:edit', 2, 9, 2, 1),
('权限删除', 'system:permission:remove', 2, 9, 3, 1);

-- 按钮权限 - 品类管理（parent_id=10 对应 supplier:category）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('品类新增', 'supplier:category:add', 2, 10, 1, 1),
('品类编辑', 'supplier:category:edit', 2, 10, 2, 1),
('品类删除', 'supplier:category:remove', 2, 10, 3, 1);

-- 按钮权限 - 供应商准入（parent_id=11 对应 supplier:entry）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('准入审核', 'supplier:entry:audit', 2, 11, 1, 1),
('准入查看', 'supplier:entry:view', 2, 11, 2, 1);

-- 按钮权限 - 供应商档案（parent_id=12 对应 supplier:archive）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('供应商编辑', 'supplier:archive:edit', 2, 12, 1, 1),
('供应商查看', 'supplier:archive:view', 2, 12, 2, 1),
('供应商分级', 'supplier:archive:level', 2, 12, 3, 1);

-- 按钮权限 - 绩效评估（parent_id=13 对应 supplier:performance）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('绩效评分', 'supplier:performance:score', 2, 13, 1, 1),
('绩效查看', 'supplier:performance:view', 2, 13, 2, 1);

-- 按钮权限 - 风险监控（parent_id=14 对应 supplier:risk）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('风险处理', 'supplier:risk:handle', 2, 14, 1, 1),
('风险查看', 'supplier:risk:view', 2, 14, 2, 1);

-- 按钮权限 - 招标管理（parent_id=15 对应 purchase:bidding）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('招标新增', 'purchase:bidding:add', 2, 15, 1, 1),
('招标编辑', 'purchase:bidding:edit', 2, 15, 2, 1),
('招标删除', 'purchase:bidding:remove', 2, 15, 3, 1),
('招标发布', 'purchase:bidding:publish', 2, 15, 4, 1),
('招标开标', 'purchase:bidding:open', 2, 15, 5, 1),
('招标定标', 'purchase:bidding:award', 2, 15, 6, 1);

-- 按钮权限 - 合同管理（parent_id=16 对应 purchase:contract）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('合同新增', 'purchase:contract:add', 2, 16, 1, 1),
('合同编辑', 'purchase:contract:edit', 2, 16, 2, 1),
('合同删除', 'purchase:contract:remove', 2, 16, 3, 1),
('合同审核', 'purchase:contract:audit', 2, 16, 4, 1),
('合同签章', 'purchase:contract:sign', 2, 16, 5, 1);

-- 按钮权限 - 采购订单（parent_id=17 对应 purchase:order）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('订单新增', 'purchase:order:add', 2, 17, 1, 1),
('订单编辑', 'purchase:order:edit', 2, 17, 2, 1),
('订单删除', 'purchase:order:remove', 2, 17, 3, 1),
('订单审核', 'purchase:order:audit', 2, 17, 4, 1),
('订单取消', 'purchase:order:cancel', 2, 17, 5, 1);

-- 按钮权限 - 交付物流（parent_id=18 对应 purchase:delivery）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('发货确认', 'purchase:delivery:ship', 2, 18, 1, 1),
('收货确认', 'purchase:delivery:receive', 2, 18, 2, 1);

-- 按钮权限 - 质检标准（parent_id=19 对应 quality:standard）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('标准新增', 'quality:standard:add', 2, 19, 1, 1),
('标准编辑', 'quality:standard:edit', 2, 19, 2, 1),
('标准删除', 'quality:standard:remove', 2, 19, 3, 1);

-- 按钮权限 - 质检记录（parent_id=20 对应 quality:inspection）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('质检新增', 'quality:inspection:add', 2, 20, 1, 1),
('质检编辑', 'quality:inspection:edit', 2, 20, 2, 1),
('质检查看', 'quality:inspection:view', 2, 20, 3, 1);

-- 按钮权限 - 客诉管理（parent_id=21 对应 quality:complaint）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('客诉新增', 'quality:complaint:add', 2, 21, 1, 1),
('客诉编辑', 'quality:complaint:edit', 2, 21, 2, 1),
('客诉处理', 'quality:complaint:handle', 2, 21, 3, 1),
('客诉关闭', 'quality:complaint:close', 2, 21, 4, 1);

-- 按钮权限 - 批次追溯（parent_id=22 对应 quality:trace）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('追溯查询', 'quality:trace:query', 2, 22, 1, 1),
('追溯导出', 'quality:trace:export', 2, 22, 2, 1);

-- 按钮权限 - 对账管理（parent_id=23 对应 finance:reconciliation）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('对账生成', 'finance:reconciliation:generate', 2, 23, 1, 1),
('对账确认', 'finance:reconciliation:confirm', 2, 23, 2, 1),
('对账查看', 'finance:reconciliation:view', 2, 23, 3, 1);

-- 按钮权限 - 发票管理（parent_id=24 对应 finance:invoice）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('发票上传', 'finance:invoice:upload', 2, 24, 1, 1),
('发票审核', 'finance:invoice:audit', 2, 24, 2, 1),
('发票查看', 'finance:invoice:view', 2, 24, 3, 1);

-- 按钮权限 - 付款管理（parent_id=25 对应 finance:payment）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('付款申请', 'finance:payment:apply', 2, 25, 1, 1),
('付款审核', 'finance:payment:audit', 2, 25, 2, 1),
('付款确认', 'finance:payment:confirm', 2, 25, 3, 1),
('付款查看', 'finance:payment:view', 2, 25, 4, 1);

-- 按钮权限 - 供应商绩效分析（parent_id=26 对应 analysis:supplier）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('绩效导出', 'analysis:supplier:export', 2, 26, 1, 1);

-- 按钮权限 - 采购分析（parent_id=27 对应 analysis:purchase）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('采购导出', 'analysis:purchase:export', 2, 27, 1, 1);

-- 按钮权限 - 质量分析（parent_id=28 对应 analysis:quality）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, visible) VALUES
('质量导出', 'analysis:quality:export', 2, 28, 1, 1);

-- 为管理员分配所有权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 插入品类数据
INSERT INTO supplier_category (category_name, category_code, category_type, parent_id, sort) VALUES
('原辅材料', 'YFCL', 1, 0, 1),
('MRO', 'MRO', 2, 0, 2),
('工程项目', 'GCXM', 3, 0, 3),
('服务类', 'FWL', 4, 0, 4);

-- 原辅材料子类
INSERT INTO supplier_category (category_name, category_code, category_type, parent_id, sort) VALUES
('肉类原料', 'YFCL_MRYL', 1, 1, 1),
('蔬菜原料', 'YFCL_SCYL', 1, 1, 2),
('调味料', 'YFCL_TWL', 1, 1, 3),
('包装材料', 'YFCL_BZCL', 1, 1, 4);

-- 完成提示
SELECT '数据库初始化完成！' AS message;

-- ====================================
-- 3. 审批流程表
-- ====================================

-- 审批流程定义表
DROP TABLE IF EXISTS workflow_definition;
CREATE TABLE workflow_definition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    workflow_name VARCHAR(100) NOT NULL COMMENT '流程名称',
    workflow_code VARCHAR(50) NOT NULL COMMENT '流程编码',
    workflow_type TINYINT NOT NULL COMMENT '流程类型：1-供应商准入，2-合同审批，3-订单审批，4-付款审批',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_workflow_code (workflow_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程定义表';

-- 审批节点表
DROP TABLE IF EXISTS workflow_node;
CREATE TABLE workflow_node (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    workflow_id BIGINT NOT NULL COMMENT '流程ID',
    node_name VARCHAR(100) NOT NULL COMMENT '节点名称',
    node_type TINYINT NOT NULL COMMENT '节点类型：1-开始，2-审批，3-结束',
    approver_type TINYINT COMMENT '审批人类型：1-角色，2-指定用户',
    approver_id BIGINT COMMENT '审批人ID（角色ID或用户ID）',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_workflow_id (workflow_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点表';

-- 审批实例表
DROP TABLE IF EXISTS workflow_instance;
CREATE TABLE workflow_instance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    workflow_id BIGINT NOT NULL COMMENT '流程ID',
    business_type TINYINT NOT NULL COMMENT '业务类型：1-供应商准入，2-合同审批，3-订单审批，4-付款审批',
    business_id BIGINT NOT NULL COMMENT '业务ID',
    current_node_id BIGINT COMMENT '当前节点ID',
    instance_status TINYINT DEFAULT 1 COMMENT '实例状态：1-审批中，2-已通过，3-已拒绝，4-已撤销',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_workflow_id (workflow_id),
    KEY idx_business_id (business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批实例表';

-- 审批记录表
DROP TABLE IF EXISTS workflow_record;
CREATE TABLE workflow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    instance_id BIGINT NOT NULL COMMENT '实例ID',
    node_id BIGINT NOT NULL COMMENT '节点ID',
    approver_id BIGINT NOT NULL COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approve_result TINYINT COMMENT '审批结果：1-通过，2-拒绝，3-退回',
    approve_opinion VARCHAR(500) COMMENT '审批意见',
    approve_time DATETIME COMMENT '审批时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_instance_id (instance_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- ====================================
-- 4. 供应商绩效表
-- ====================================

-- 绩效指标配置表
DROP TABLE IF EXISTS supplier_kpi_config;
CREATE TABLE supplier_kpi_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    kpi_name VARCHAR(100) NOT NULL COMMENT '指标名称',
    kpi_code VARCHAR(50) NOT NULL COMMENT '指标编码',
    kpi_type TINYINT NOT NULL COMMENT '指标类型：1-质量，2-交付，3-价格，4-服务',
    weight DECIMAL(5,2) DEFAULT 0 COMMENT '权重（百分比）',
    max_score INT DEFAULT 100 COMMENT '满分',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_kpi_code (kpi_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='绩效指标配置表';

-- 供应商绩效评分表
DROP TABLE IF EXISTS supplier_performance;
CREATE TABLE supplier_performance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    period_type TINYINT NOT NULL COMMENT '周期类型：1-月度，2-季度，3-年度',
    period_value VARCHAR(20) NOT NULL COMMENT '周期值（如：2024-01, 2024-Q1, 2024）',
    total_score DECIMAL(5,2) COMMENT '总分',
    quality_score DECIMAL(5,2) COMMENT '质量得分',
    delivery_score DECIMAL(5,2) COMMENT '交付得分',
    price_score DECIMAL(5,2) COMMENT '价格得分',
    service_score DECIMAL(5,2) COMMENT '服务得分',
    ranking INT COMMENT '排名',
    level TINYINT COMMENT '等级：A/B/C/D',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_supplier_id (supplier_id),
    KEY idx_period_value (period_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商绩效评分表';

-- 供应商风险预警表
DROP TABLE IF EXISTS supplier_risk;
CREATE TABLE supplier_risk (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    risk_type TINYINT NOT NULL COMMENT '风险类型：1-财务风险，2-交付风险，3-质量风险，4-合规风险',
    risk_level TINYINT NOT NULL COMMENT '风险等级：1-高风险，2-中风险，3-低风险',
    risk_score INT DEFAULT 50 COMMENT '风险分值（0-100）',
    risk_content VARCHAR(500) COMMENT '风险内容',
    handle_status TINYINT DEFAULT 0 COMMENT '处理状态：0-未处理，1-处理中，2-已处理，3-已忽略',
    process_type VARCHAR(50) COMMENT '处理方式：mitigate-风险缓解，transfer-风险转移，avoid-风险规避',
    handle_result VARCHAR(500) COMMENT '处理结果',
    handle_time DATETIME COMMENT '处理时间',
    handle_by VARCHAR(50) COMMENT '处理人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_supplier_id (supplier_id),
    KEY idx_risk_level (risk_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商风险预警表';

-- ====================================
-- 5. 招标管理表
-- ====================================

-- 招标项目表
DROP TABLE IF EXISTS bid_project;
CREATE TABLE bid_project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_code VARCHAR(50) NOT NULL COMMENT '项目编号',
    project_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    category_id BIGINT COMMENT '品类ID',
    bid_type TINYINT NOT NULL COMMENT '招标类型：1-公开招标，2-邀请招标，3-线上定价',
    budget_amount DECIMAL(15,2) COMMENT '预算金额',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    bid_start_time DATETIME COMMENT '开始时间',
    bid_end_time DATETIME COMMENT '截止时间',
    open_bid_time DATETIME COMMENT '开标时间',
    project_status TINYINT DEFAULT 1 COMMENT '项目状态：1-草稿，2-发布中，3-开标中，4-评标中，5-已定标，6-已流标',
    description TEXT COMMENT '项目描述',
    requirements TEXT COMMENT '技术要求',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_project_code (project_code),
    KEY idx_project_status (project_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标项目表';

-- 招标文件表
DROP TABLE IF EXISTS bid_document;
CREATE TABLE bid_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    document_name VARCHAR(200) NOT NULL COMMENT '文件名称',
    document_type VARCHAR(50) COMMENT '文件类型',
    file_url VARCHAR(500) COMMENT '文件URL',
    file_size BIGINT COMMENT '文件大小',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标文件表';

-- 投标记录表
DROP TABLE IF EXISTS bid_tender;
CREATE TABLE bid_tender (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    tender_amount DECIMAL(15,2) COMMENT '投标金额',
    tender_status TINYINT DEFAULT 1 COMMENT '投标状态：1-已提交，2-已开标，3-中标，4-未中标',
    technical_score DECIMAL(5,2) COMMENT '技术得分',
    business_score DECIMAL(5,2) COMMENT '商务得分',
    total_score DECIMAL(5,2) COMMENT '综合得分',
    ranking INT COMMENT '排名',
    submit_time DATETIME COMMENT '提交时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_project_id (project_id),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投标记录表';

-- 邀请供应商表
DROP TABLE IF EXISTS bid_invite;
CREATE TABLE bid_invite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    invite_status TINYINT DEFAULT 0 COMMENT '邀请状态：0-待确认，1-已接受，2-已拒绝',
    invite_time DATETIME COMMENT '邀请时间',
    response_time DATETIME COMMENT '响应时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_project_id (project_id),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邀请供应商表';

-- ====================================
-- 6. 合同管理表
-- ====================================

-- 合同模板表
DROP TABLE IF EXISTS contract_template;
CREATE TABLE contract_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    template_name VARCHAR(200) NOT NULL COMMENT '模板名称',
    template_code VARCHAR(50) COMMENT '模板编码',
    template_type TINYINT COMMENT '模板类型：1-采购合同，2-框架协议',
    template_content TEXT COMMENT '模板内容',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同模板表';

-- 合同表
DROP TABLE IF EXISTS contract;
CREATE TABLE contract (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_code VARCHAR(50) NOT NULL COMMENT '合同编号',
    contract_name VARCHAR(200) NOT NULL COMMENT '合同名称',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    contract_type TINYINT NOT NULL COMMENT '合同类型：1-采购合同，2-框架协议',
    contract_amount DECIMAL(15,2) COMMENT '合同金额',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    sign_date DATE COMMENT '签订日期',
    contract_status TINYINT DEFAULT 1 COMMENT '合同状态：1-草稿，2-审批中，3-已签订，4-执行中，5-已完成，6-已终止',
    payment_method VARCHAR(50) COMMENT '付款方式',
    delivery_address VARCHAR(200) COMMENT '交货地址',
    contract_file VARCHAR(500) COMMENT '合同文件',
    seal_file VARCHAR(500) COMMENT '盖章文件',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_contract_code (contract_code),
    KEY idx_supplier_id (supplier_id),
    KEY idx_contract_status (contract_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同表';

-- 合同明细表
DROP TABLE IF EXISTS contract_item;
CREATE TABLE contract_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_id BIGINT NOT NULL COMMENT '合同ID',
    material_code VARCHAR(50) COMMENT '物料编码',
    material_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(200) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    quantity DECIMAL(15,4) COMMENT '数量',
    unit_price DECIMAL(15,4) COMMENT '单价',
    total_price DECIMAL(15,2) COMMENT '总价',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_contract_id (contract_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同明细表';

-- ====================================
-- 7. 采购订单表
-- ====================================

-- 采购订单表
DROP TABLE IF EXISTS purchase_order;
CREATE TABLE purchase_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_code VARCHAR(50) NOT NULL COMMENT '订单编号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    contract_id BIGINT COMMENT '合同ID',
    order_type TINYINT DEFAULT 1 COMMENT '订单类型：1-普通订单，2-合同订单',
    total_amount DECIMAL(15,2) COMMENT '订单金额',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    delivery_date DATE COMMENT '交货日期',
    delivery_address VARCHAR(200) COMMENT '交货地址',
    order_status TINYINT DEFAULT 1 COMMENT '订单状态：1-待确认，2-已确认，3-发货中，4-已收货，5-已完结，6-已取消',
    erp_order_code VARCHAR(50) COMMENT 'ERP订单编号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_order_code (order_code),
    KEY idx_supplier_id (supplier_id),
    KEY idx_order_status (order_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

-- 采购订单明细表
DROP TABLE IF EXISTS purchase_order_item;
CREATE TABLE purchase_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    material_code VARCHAR(50) COMMENT '物料编码',
    material_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(200) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    quantity DECIMAL(15,4) COMMENT '订购数量',
    received_quantity DECIMAL(15,4) DEFAULT 0 COMMENT '已收数量',
    unit_price DECIMAL(15,4) COMMENT '单价',
    total_price DECIMAL(15,2) COMMENT '总价',
    delivery_date DATE COMMENT '交货日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- 发货单表
DROP TABLE IF EXISTS delivery_order;
CREATE TABLE delivery_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    delivery_code VARCHAR(50) NOT NULL COMMENT '发货单编号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    delivery_time DATETIME COMMENT '发货时间',
    estimated_arrival_time DATETIME COMMENT '预计到货时间',
    actual_arrival_time DATETIME COMMENT '实际到货时间',
    logistics_company VARCHAR(100) COMMENT '物流公司',
    logistics_no VARCHAR(100) COMMENT '物流单号',
    driver_name VARCHAR(50) COMMENT '司机姓名',
    driver_phone VARCHAR(20) COMMENT '司机电话',
    delivery_status TINYINT DEFAULT 1 COMMENT '发货状态：1-已发货，2-运输中，3-已到货，4-已签收',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_delivery_code (delivery_code),
    KEY idx_order_id (order_id),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发货单表';

-- 发货单明细表
DROP TABLE IF EXISTS delivery_order_item;
CREATE TABLE delivery_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    delivery_id BIGINT NOT NULL COMMENT '发货单ID',
    order_item_id BIGINT NOT NULL COMMENT '订单明细ID',
    material_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(200) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    delivery_quantity DECIMAL(15,4) COMMENT '发货数量',
    received_quantity DECIMAL(15,4) DEFAULT 0 COMMENT '收货数量',
    batch_no VARCHAR(50) COMMENT '批次号',
    production_date DATE COMMENT '生产日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_delivery_id (delivery_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发货单明细表';

-- ====================================
-- 8. 质量管理表
-- ====================================

-- 质检标准表
DROP TABLE IF EXISTS quality_standard;
CREATE TABLE quality_standard (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    standard_name VARCHAR(200) NOT NULL COMMENT '标准名称',
    category_id BIGINT COMMENT '品类ID',
    inspection_item VARCHAR(100) NOT NULL COMMENT '检验项目',
    inspection_method VARCHAR(200) COMMENT '检验方法',
    standard_value VARCHAR(100) COMMENT '标准值',
    tolerance VARCHAR(100) COMMENT '允差范围',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检标准表';

-- 质检单表
DROP TABLE IF EXISTS quality_inspection;
CREATE TABLE quality_inspection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inspection_code VARCHAR(50) NOT NULL COMMENT '质检单编号',
    delivery_id BIGINT NOT NULL COMMENT '发货单ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    inspection_type TINYINT DEFAULT 1 COMMENT '质检类型：1-到货检验，2-过程检验',
    inspection_result TINYINT COMMENT '检验结果：1-合格，2-不合格，3-让步接收',
    inspector VARCHAR(50) COMMENT '检验员',
    inspection_time DATETIME COMMENT '检验时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_inspection_code (inspection_code),
    KEY idx_delivery_id (delivery_id),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检单表';

-- 质检明细表
DROP TABLE IF EXISTS quality_inspection_item;
CREATE TABLE quality_inspection_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inspection_id BIGINT NOT NULL COMMENT '质检单ID',
    standard_id BIGINT COMMENT '质检标准ID',
    inspection_item VARCHAR(100) NOT NULL COMMENT '检验项目',
    standard_value VARCHAR(100) COMMENT '标准值',
    actual_value VARCHAR(100) COMMENT '实际值',
    inspection_result TINYINT COMMENT '检验结果：1-合格，2-不合格',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_inspection_id (inspection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检明细表';

-- 客诉单表
DROP TABLE IF EXISTS quality_complaint;
CREATE TABLE quality_complaint (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    complaint_code VARCHAR(50) NOT NULL COMMENT '客诉单编号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    order_id BIGINT COMMENT '订单ID',
    batch_no VARCHAR(50) COMMENT '批次号',
    complaint_type TINYINT NOT NULL COMMENT '投诉类型：1-质量问题，2-包装问题，3-数量问题，4-其他',
    complaint_content TEXT COMMENT '投诉内容',
    cause_analysis TEXT COMMENT '原因分析',
    corrective_action TEXT COMMENT '整改措施',
    complaint_status TINYINT DEFAULT 1 COMMENT '状态：1-待处理，2-处理中，3-已整改，4-已关闭',
    handler VARCHAR(50) COMMENT '处理人',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_complaint_code (complaint_code),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客诉单表';

-- 批次追溯表
DROP TABLE IF EXISTS batch_trace;
CREATE TABLE batch_trace (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    batch_no VARCHAR(50) NOT NULL COMMENT '批次号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    material_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '过期日期',
    quantity DECIMAL(15,4) COMMENT '数量',
    unit VARCHAR(20) COMMENT '单位',
    delivery_id BIGINT COMMENT '发货单ID',
    order_id BIGINT COMMENT '订单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_batch_no (batch_no),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批次追溯表';

-- ====================================
-- 9. 财务管理表
-- ====================================

-- 对账单表
DROP TABLE IF EXISTS finance_reconciliation;
CREATE TABLE finance_reconciliation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    reconciliation_code VARCHAR(50) NOT NULL COMMENT '对账单编号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    period_start DATE COMMENT '账期开始',
    period_end DATE COMMENT '账期结束',
    total_amount DECIMAL(15,2) COMMENT '对账金额',
    confirmed_amount DECIMAL(15,2) COMMENT '确认金额',
    reconciliation_status TINYINT DEFAULT 1 COMMENT '状态：1-待确认，2-已确认，3-有异议',
    confirm_time DATETIME COMMENT '确认时间',
    confirm_by VARCHAR(50) COMMENT '确认人',
    seal_file VARCHAR(500) COMMENT '盖章文件',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_reconciliation_code (reconciliation_code),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账单表';

-- 对账单明细表
DROP TABLE IF EXISTS finance_reconciliation_item;
CREATE TABLE finance_reconciliation_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    reconciliation_id BIGINT NOT NULL COMMENT '对账单ID',
    order_id BIGINT COMMENT '订单ID',
    order_code VARCHAR(50) COMMENT '订单编号',
    material_name VARCHAR(200) COMMENT '物料名称',
    quantity DECIMAL(15,4) COMMENT '数量',
    unit_price DECIMAL(15,4) COMMENT '单价',
    amount DECIMAL(15,2) COMMENT '金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    KEY idx_reconciliation_id (reconciliation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账单明细表';

-- 发票表
DROP TABLE IF EXISTS finance_invoice;
CREATE TABLE finance_invoice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    invoice_code VARCHAR(50) NOT NULL COMMENT '发票编号',
    invoice_type TINYINT NOT NULL COMMENT '发票类型：1-增值税专用发票，2-增值税普通发票',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    reconciliation_id BIGINT COMMENT '对账单ID',
    invoice_amount DECIMAL(15,2) COMMENT '发票金额',
    tax_amount DECIMAL(15,2) COMMENT '税额',
    invoice_date DATE COMMENT '开票日期',
    invoice_file VARCHAR(500) COMMENT '发票文件',
    verify_status TINYINT DEFAULT 0 COMMENT '校验状态：0-待校验，1-校验通过，2-校验失败',
    verify_result VARCHAR(500) COMMENT '校验结果',
    verify_time DATETIME COMMENT '校验时间',
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
    audit_time DATETIME COMMENT '审核时间',
    audit_by VARCHAR(50) COMMENT '审核人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_invoice_code (invoice_code),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票表';

-- 付款单表
DROP TABLE IF EXISTS finance_payment;
CREATE TABLE finance_payment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    payment_code VARCHAR(50) NOT NULL COMMENT '付款单编号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    invoice_id BIGINT COMMENT '发票ID',
    payment_amount DECIMAL(15,2) COMMENT '付款金额',
    payment_method TINYINT COMMENT '付款方式：1-银行转账，2-承兑汇票，3-现金',
    bank_name VARCHAR(100) COMMENT '开户银行',
    bank_account VARCHAR(50) COMMENT '银行账号',
    payment_status TINYINT DEFAULT 1 COMMENT '付款状态：1-待付款，2-付款中，3-已付款，4-已拒绝',
    apply_time DATETIME COMMENT '申请时间',
    apply_by VARCHAR(50) COMMENT '申请人',
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
    audit_time DATETIME COMMENT '审核时间',
    audit_by VARCHAR(50) COMMENT '审核人',
    payment_time DATETIME COMMENT '付款时间',
    payment_voucher VARCHAR(500) COMMENT '付款凭证',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    UNIQUE KEY uk_payment_code (payment_code),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款单表';

-- ====================================
-- 10. 数据统计表
-- ====================================

-- 操作日志表
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    module VARCHAR(50) COMMENT '模块名称',
    operation VARCHAR(100) COMMENT '操作名称',
    method VARCHAR(200) COMMENT '方法名称',
    request_url VARCHAR(200) COMMENT '请求URL',
    request_method VARCHAR(10) COMMENT '请求方式',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    status TINYINT COMMENT '状态：0-失败，1-成功',
    error_msg TEXT COMMENT '错误信息',
    oper_time DATETIME COMMENT '操作时间',
    oper_ip VARCHAR(50) COMMENT '操作IP',
    oper_name VARCHAR(50) COMMENT '操作人',
    cost_time BIGINT COMMENT '耗时（毫秒）',
    KEY idx_oper_time (oper_time),
    KEY idx_oper_name (oper_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ====================================
-- 插入审批流程初始数据
-- ====================================

-- 插入供应商准入审批流程
INSERT INTO workflow_definition (workflow_name, workflow_code, workflow_type, description) VALUES
('供应商准入审批', 'SUPPLIER_ENTRY', 1, '供应商准入多级审批流程');

-- 插入审批节点
INSERT INTO workflow_node (workflow_id, node_name, node_type, approver_type, approver_id, sort) VALUES
(1, '开始', 1, NULL, NULL, 1),
(1, '采购审批', 2, 1, 3, 2),
(1, '品控审批', 2, 1, 1, 3),
(1, '财务法务审批', 2, 1, 8, 4),
(1, '生产总审批', 2, 1, 1, 5),
(1, 'CFO审批', 2, 1, 1, 6),
(1, '结束', 3, NULL, NULL, 7);

-- 插入绩效指标配置
INSERT INTO supplier_kpi_config (kpi_name, kpi_code, kpi_type, weight, description) VALUES
('到货合格率', 'ARRIVAL_QUALIFIED_RATE', 1, 30.00, '到货质检合格率'),
('准时交付率', 'ON_TIME_RATE', 2, 25.00, '按期交付率'),
('价格竞争力', 'PRICE_COMPETITIVENESS', 3, 25.00, '价格水平评估'),
('服务响应', 'SERVICE_RESPONSE', 4, 20.00, '服务响应及时性');

-- 插入合同模板
INSERT INTO contract_template (template_name, template_code, template_type, status) VALUES
('标准采购合同模板', 'STANDARD_PURCHASE', 1, 1),
('框架协议模板', 'FRAMEWORK_AGREEMENT', 2, 1);
