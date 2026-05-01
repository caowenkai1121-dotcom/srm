SET NAMES utf8mb4;

-- ====================================
-- 招投标管理模块升级SQL - 模块合并版
-- 版本: v3.0
-- 日期: 2026-04-07
-- 说明: 合并采购管理、招投标管理、投标管理模块
-- ====================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ====================================
-- 1. 寻源需求表（新增）
-- ====================================

DROP TABLE IF EXISTS sourcing_request;
CREATE TABLE sourcing_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    request_code VARCHAR(50) COMMENT '需求编号',
    request_name VARCHAR(200) NOT NULL COMMENT '需求名称',
    request_type TINYINT DEFAULT 1 COMMENT '需求类型：1-物资采购，2-工程采购，3-服务采购',
    urgency TINYINT DEFAULT 1 COMMENT '紧急程度：1-普通，2-紧急，3-特急',
    budget_amount DECIMAL(15,2) COMMENT '预算金额',
    currency VARCHAR(20) DEFAULT 'CNY' COMMENT '币种',
    dept_id BIGINT COMMENT '申请部门ID',
    dept_name VARCHAR(100) COMMENT '申请部门名称',
    applicant_id BIGINT COMMENT '申请人ID',
    applicant_name VARCHAR(50) COMMENT '申请人姓名',
    expect_date DATE COMMENT '期望完成日期',
    requirement_desc TEXT COMMENT '需求描述',
    technical_requirement TEXT COMMENT '技术要求',
    delivery_address VARCHAR(500) COMMENT '交货地址',
    payment_terms VARCHAR(500) COMMENT '付款条件',
    status TINYINT DEFAULT 0 COMMENT '状态：0-草稿，1-审批中，2-已审批，3-已转招标，4-已取消',
    project_id BIGINT COMMENT '关联招标项目ID',
    project_code VARCHAR(50) COMMENT '招标项目编号',
    approval_time DATETIME COMMENT '审批时间',
    approver_name VARCHAR(50) COMMENT '审批人',
    approval_opinion VARCHAR(500) COMMENT '审批意见',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_dept (dept_id),
    KEY idx_applicant (applicant_id),
    KEY idx_status (status),
    KEY idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寻源需求表';

-- ====================================
-- 2. 寻源需求明细表（新增）
-- ====================================

DROP TABLE IF EXISTS sourcing_request_item;
CREATE TABLE sourcing_request_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    request_id BIGINT NOT NULL COMMENT '需求ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(15,4) NOT NULL COMMENT '需求数量',
    estimated_price DECIMAL(15,2) COMMENT '预估单价',
    estimated_amount DECIMAL(15,2) COMMENT '预估金额',
    delivery_date DATE COMMENT '要求交货日期',
    quality_requirement VARCHAR(1000) COMMENT '质量要求',
    technical_params TEXT COMMENT '技术参数',
    remark VARCHAR(500) COMMENT '备注',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_request (request_id),
    KEY idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寻源需求明细表';

-- ====================================
-- 3. 招标项目表增强字段
-- ====================================

DROP PROCEDURE IF EXISTS add_project_columns;
DELIMITER $$
CREATE PROCEDURE add_project_columns()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'sourcing_request_id') THEN
        ALTER TABLE bid_project ADD COLUMN sourcing_request_id BIGINT COMMENT '关联寻源需求ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'sourcing_request_code') THEN
        ALTER TABLE bid_project ADD COLUMN sourcing_request_code VARCHAR(50) COMMENT '寻源需求编号';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contract_id') THEN
        ALTER TABLE bid_project ADD COLUMN contract_id BIGINT COMMENT '关联合同ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contract_code') THEN
        ALTER TABLE bid_project ADD COLUMN contract_code VARCHAR(50) COMMENT '合同编号';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'order_id') THEN
        ALTER TABLE bid_project ADD COLUMN order_id BIGINT COMMENT '关联采购订单ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'order_code') THEN
        ALTER TABLE bid_project ADD COLUMN order_code VARCHAR(50) COMMENT '采购订单编号';
    END IF;
END$$
DELIMITER ;
CALL add_project_columns();
DROP PROCEDURE IF EXISTS add_project_columns;

-- ====================================
-- 4. 采购订单表增强字段（关联招标项目）
-- ====================================

DROP PROCEDURE IF EXISTS add_order_columns;
DELIMITER $$
CREATE PROCEDURE add_order_columns()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'purchase_order' AND column_name = 'project_id') THEN
        ALTER TABLE purchase_order ADD COLUMN project_id BIGINT COMMENT '关联招标项目ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'purchase_order' AND column_name = 'project_code') THEN
        ALTER TABLE purchase_order ADD COLUMN project_code VARCHAR(50) COMMENT '招标项目编号';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'purchase_order' AND column_name = 'sourcing_request_id') THEN
        ALTER TABLE purchase_order ADD COLUMN sourcing_request_id BIGINT COMMENT '关联寻源需求ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'purchase_order' AND column_name = 'remark') THEN
        ALTER TABLE purchase_order ADD COLUMN remark VARCHAR(500) COMMENT '备注';
    END IF;
END$$
DELIMITER ;
CALL add_order_columns();
DROP PROCEDURE IF EXISTS add_order_columns;

-- ====================================
-- 5. 合同表增强字段（关联招标项目）
-- ====================================

DROP PROCEDURE IF EXISTS add_contract_columns;
DELIMITER $$
CREATE PROCEDURE add_contract_columns()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'contract' AND column_name = 'project_id') THEN
        ALTER TABLE contract ADD COLUMN project_id BIGINT COMMENT '关联招标项目ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'contract' AND column_name = 'project_code') THEN
        ALTER TABLE contract ADD COLUMN project_code VARCHAR(50) COMMENT '招标项目编号';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'contract' AND column_name = 'sourcing_request_id') THEN
        ALTER TABLE contract ADD COLUMN sourcing_request_id BIGINT COMMENT '关联寻源需求ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'contract' AND column_name = 'remark') THEN
        ALTER TABLE contract ADD COLUMN remark VARCHAR(500) COMMENT '备注';
    END IF;
END$$
DELIMITER ;
CALL add_contract_columns();
DROP PROCEDURE IF EXISTS add_contract_columns;

-- ====================================
-- 6. 权限配置
-- ====================================

-- 添加寻源管理菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '寻源管理', 'sourcing', 1, 0, 2, 'search', '/sourcing', NULL, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing');

SET @sourcing_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'sourcing');

-- 添加寻源需求子菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '寻源需求', 'sourcing:request', 1, @sourcing_menu_id, 1, 'list', '/sourcing/request', 'sourcing/request/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:request');

-- 添加按钮权限
SET @request_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'sourcing:request');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '新增需求', 'sourcing:request:add', 2, @request_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:request:add');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '编辑需求', 'sourcing:request:edit', 2, @request_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:request:edit');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '删除需求', 'sourcing:request:remove', 2, @request_menu_id, 3, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:request:remove');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '提交审批', 'sourcing:request:submit', 2, @request_menu_id, 4, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:request:submit');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '转招标', 'sourcing:request:convert', 2, @request_menu_id, 5, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:request:convert');

-- 给采购经理角色分配权限
SET @role_purchasemanager = (SELECT id FROM sys_role WHERE role_code = 'PURCHASEMANAGER' OR role_code = 'purchasemanager');
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @role_purchasemanager, id FROM sys_permission WHERE permission_code LIKE 'sourcing%'
AND @role_purchasemanager IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @role_purchasemanager AND permission_id = sys_permission.id);

-- 给采购员角色分配权限
SET @role_purchaser = (SELECT id FROM sys_role WHERE role_code = 'PURCHASER' OR role_code = 'purchaser');
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @role_purchaser, id FROM sys_permission WHERE permission_code LIKE 'sourcing%'
AND @role_purchaser IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @role_purchaser AND permission_id = sys_permission.id);

-- ====================================
-- 7. 初始化数据
-- ====================================

-- 完成提示
SET FOREIGN_KEY_CHECKS = 1;

SELECT '招投标管理模块升级完成（模块合并版v3.0）！' AS message;
SELECT COUNT(*) AS new_table_count FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name IN ('sourcing_request', 'sourcing_request_item');
