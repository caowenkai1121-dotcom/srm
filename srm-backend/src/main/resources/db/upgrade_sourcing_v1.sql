SET NAMES utf8mb4;

-- ====================================
-- SRM系统采购寻源模块升级SQL - V1.0
-- 新增: 询价管理、报价管理、比价分析、多级审批
-- 日期: 2026-04-08
-- ====================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ====================================
-- 1. 寻源需求表增强字段
-- ====================================

DROP PROCEDURE IF EXISTS upgrade_sourcing_request;
DELIMITER $$
CREATE PROCEDURE upgrade_sourcing_request()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'priority') THEN
        ALTER TABLE sourcing_request ADD COLUMN priority INT DEFAULT 1 COMMENT '优先级：1-低，2-中，3-高，4-紧急';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'sourcing_method') THEN
        ALTER TABLE sourcing_request ADD COLUMN sourcing_method INT DEFAULT 1 COMMENT '寻源方式：1-招标，2-询价，3-直接采购';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'project_id') THEN
        ALTER TABLE sourcing_request ADD COLUMN project_id BIGINT COMMENT '关联项目ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'project_name') THEN
        ALTER TABLE sourcing_request ADD COLUMN project_name VARCHAR(200) COMMENT '项目名称';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'budget_id') THEN
        ALTER TABLE sourcing_request ADD COLUMN budget_id BIGINT COMMENT '关联预算ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'plan_id') THEN
        ALTER TABLE sourcing_request ADD COLUMN plan_id BIGINT COMMENT '关联采购计划ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'source_type') THEN
        ALTER TABLE sourcing_request ADD COLUMN source_type INT DEFAULT 1 COMMENT '来源类型：1-手动创建，2-MRP，3-需求合并';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'merged_from') THEN
        ALTER TABLE sourcing_request ADD COLUMN merged_from TEXT COMMENT '合并来源需求ID列表(JSON)';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'approval_flow_id') THEN
        ALTER TABLE sourcing_request ADD COLUMN approval_flow_id BIGINT COMMENT '审批流程ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'sourcing_request' AND column_name = 'current_approve_step') THEN
        ALTER TABLE sourcing_request ADD COLUMN current_approve_step INT COMMENT '当前审批步骤';
    END IF;
END$$
DELIMITER ;
CALL upgrade_sourcing_request();
DROP PROCEDURE IF EXISTS upgrade_sourcing_request;

-- ====================================
-- 2. 询价单表
-- ====================================

DROP TABLE IF EXISTS sourcing_inquiry;
CREATE TABLE sourcing_inquiry (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inquiry_code VARCHAR(50) COMMENT '询价单编号',
    inquiry_name VARCHAR(200) NOT NULL COMMENT '询价单名称',
    request_id BIGINT COMMENT '关联寻源需求ID',
    request_code VARCHAR(50) COMMENT '寻源需求编号',
    inquiry_type INT DEFAULT 1 COMMENT '询价类型：1-普通询价，2-紧急询价，3-框架协议',
    inquiry_method INT DEFAULT 1 COMMENT '询价方式：1-公开询价，2-邀请询价',
    budget_amount DECIMAL(15,2) COMMENT '预算金额',
    currency VARCHAR(20) DEFAULT 'CNY' COMMENT '币种',
    start_time DATETIME COMMENT '询价开始时间',
    end_time DATETIME COMMENT '询价截止时间',
    delivery_address VARCHAR(500) COMMENT '交货地址',
    delivery_requirement VARCHAR(1000) COMMENT '交货要求',
    payment_terms VARCHAR(500) COMMENT '付款条件',
    technical_requirement TEXT COMMENT '技术要求',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    status INT DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-报价中，3-已截止，4-已定标，5-已取消',
    quoted_supplier_count INT DEFAULT 0 COMMENT '已报价供应商数',
    invited_supplier_count INT DEFAULT 0 COMMENT '邀请供应商数',
    lowest_quote_amount DECIMAL(15,2) COMMENT '最低报价',
    highest_quote_amount DECIMAL(15,2) COMMENT '最高报价',
    winning_supplier_id BIGINT COMMENT '中标供应商ID',
    winning_supplier_name VARCHAR(100) COMMENT '中标供应商名称',
    winning_amount DECIMAL(15,2) COMMENT '中标金额',
    approval_status INT DEFAULT 0 COMMENT '审批状态：0-未提交，1-审批中，2-已通过，3-已驳回',
    approval_flow_id BIGINT COMMENT '审批流程ID',
    current_approve_step INT COMMENT '当前审批步骤',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_request (request_id),
    KEY idx_status (status),
    KEY idx_inquiry_code (inquiry_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='询价单表';

-- ====================================
-- 3. 询价单明细表
-- ====================================

DROP TABLE IF EXISTS sourcing_inquiry_item;
CREATE TABLE sourcing_inquiry_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inquiry_id BIGINT NOT NULL COMMENT '询价单ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(15,4) NOT NULL COMMENT '采购数量',
    budget_price DECIMAL(15,2) COMMENT '预算单价',
    budget_amount DECIMAL(15,2) COMMENT '预算金额',
    delivery_date DATE COMMENT '交货日期',
    quality_requirement VARCHAR(1000) COMMENT '质量要求',
    technical_params TEXT COMMENT '技术参数',
    remark VARCHAR(500) COMMENT '备注',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_inquiry (inquiry_id),
    KEY idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='询价单明细表';

-- ====================================
-- 4. 询价邀请供应商表
-- ====================================

DROP TABLE IF EXISTS sourcing_inquiry_supplier;
CREATE TABLE sourcing_inquiry_supplier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inquiry_id BIGINT NOT NULL COMMENT '询价单ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    invite_status INT DEFAULT 0 COMMENT '邀请状态：0-待发送，1-已邀请，2-已接受，3-已拒绝',
    invite_time DATETIME COMMENT '邀请时间',
    response_time DATETIME COMMENT '响应时间',
    is_quoted TINYINT DEFAULT 0 COMMENT '是否已报价：0-否，1-是',
    quote_id BIGINT COMMENT '报价单ID',
    notify_sent TINYINT DEFAULT 0 COMMENT '是否已发送通知：0-否，1-是',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_inquiry (inquiry_id),
    KEY idx_supplier (supplier_id),
    UNIQUE KEY uk_inquiry_supplier (inquiry_id, supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='询价邀请供应商表';

-- ====================================
-- 5. 供应商报价表
-- ====================================

DROP TABLE IF EXISTS sourcing_quote;
CREATE TABLE sourcing_quote (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    quote_code VARCHAR(50) COMMENT '报价单编号',
    inquiry_id BIGINT NOT NULL COMMENT '询价单ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    quote_amount DECIMAL(15,2) COMMENT '报价总金额(含税)',
    quote_amount_no_tax DECIMAL(15,2) COMMENT '报价总金额(不含税)',
    currency VARCHAR(20) DEFAULT 'CNY' COMMENT '币种',
    valid_days INT DEFAULT 30 COMMENT '报价有效期(天)',
    expire_date DATE COMMENT '报价截止日期',
    delivery_days INT COMMENT '交货周期(天)',
    delivery_date DATE COMMENT '承诺交货日期',
    payment_method VARCHAR(200) COMMENT '付款方式',
    tax_rate DECIMAL(5,2) COMMENT '税率(%)',
    tax_amount DECIMAL(15,2) COMMENT '税额',
    quote_status INT DEFAULT 1 COMMENT '报价状态：1-已提交，2-已审核，3-已选中，4-未中标',
    remark VARCHAR(500) COMMENT '报价说明',
    attachment_urls TEXT COMMENT '附件URLs(JSON)',
    submit_time DATETIME COMMENT '提交时间',
    audit_time DATETIME COMMENT '审核时间',
    audit_user VARCHAR(50) COMMENT '审核人',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_inquiry (inquiry_id),
    KEY idx_supplier (supplier_id),
    KEY idx_status (quote_status),
    KEY idx_quote_code (quote_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商报价表';

-- ====================================
-- 6. 报价明细表
-- ====================================

DROP TABLE IF EXISTS sourcing_quote_item;
CREATE TABLE sourcing_quote_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    quote_id BIGINT NOT NULL COMMENT '报价单ID',
    inquiry_item_id BIGINT COMMENT '询价明细ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(15,4) COMMENT '报价数量',
    unit_price DECIMAL(15,2) COMMENT '单价(含税)',
    unit_price_no_tax DECIMAL(15,2) COMMENT '单价(不含税)',
    amount DECIMAL(15,2) COMMENT '金额(含税)',
    amount_no_tax DECIMAL(15,2) COMMENT '金额(不含税)',
    tax_rate DECIMAL(5,2) COMMENT '税率',
    tax_amount DECIMAL(15,2) COMMENT '税额',
    delivery_date DATE COMMENT '交货日期',
    remark VARCHAR(500) COMMENT '备注',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_quote (quote_id),
    KEY idx_inquiry_item (inquiry_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报价明细表';

-- ====================================
-- 7. 比价分析表
-- ====================================

DROP TABLE IF EXISTS sourcing_comparison;
CREATE TABLE sourcing_comparison (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inquiry_id BIGINT NOT NULL COMMENT '询价单ID',
    comparison_name VARCHAR(200) COMMENT '比价报告名称',
    comparison_method INT DEFAULT 1 COMMENT '比价方式：1-综合评分，2-最低价，3-性价比',
    total_suppliers INT COMMENT '参与供应商数',
    valid_quotes INT COMMENT '有效报价数',
    recommend_supplier_id BIGINT COMMENT '推荐供应商ID',
    recommend_supplier_name VARCHAR(100) COMMENT '推荐供应商名称',
    recommend_amount DECIMAL(15,2) COMMENT '推荐金额',
    recommendation_reason VARCHAR(1000) COMMENT '推荐理由',
    comparison_result TEXT COMMENT '比价结果(JSON)',
    status INT DEFAULT 0 COMMENT '状态：0-分析中，1-已完成，2-已确认',
    confirm_time DATETIME COMMENT '确认时间',
    confirm_user VARCHAR(50) COMMENT '确认人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_inquiry (inquiry_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比价分析表';

-- ====================================
-- 8. 审批记录表
-- ====================================

DROP TABLE IF EXISTS sourcing_approval_record;
CREATE TABLE sourcing_approval_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    business_type VARCHAR(50) NOT NULL COMMENT '业务类型：REQUEST/INQUIRY',
    business_id BIGINT NOT NULL COMMENT '业务ID',
    business_code VARCHAR(50) COMMENT '业务编号',
    flow_id BIGINT COMMENT '审批流程ID',
    approve_step INT COMMENT '审批步骤',
    step_name VARCHAR(100) COMMENT '步骤名称',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approve_result INT COMMENT '审批结果：1-通过，2-驳回，3-转交，4-撤回',
    approve_opinion VARCHAR(500) COMMENT '审批意见',
    approve_time DATETIME COMMENT '审批时间',
    receive_time DATETIME COMMENT '接收时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_business (business_type, business_id),
    KEY idx_approver (approver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- ====================================
-- 9. 审批流程配置表
-- ====================================

DROP TABLE IF EXISTS sourcing_approval_flow;
CREATE TABLE sourcing_approval_flow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    flow_name VARCHAR(100) NOT NULL COMMENT '流程名称',
    business_type VARCHAR(50) NOT NULL COMMENT '业务类型：REQUEST/INQUIRY',
    min_amount DECIMAL(15,2) COMMENT '最小金额',
    max_amount DECIMAL(15,2) COMMENT '最大金额',
    request_type INT COMMENT '需求类型：1-物资，2-工程，3-服务（空表示不限）',
    description VARCHAR(500) COMMENT '流程描述',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_business_type (business_type),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程配置表';

-- ====================================
-- 10. 审批节点配置表
-- ====================================

DROP TABLE IF EXISTS sourcing_approval_node;
CREATE TABLE sourcing_approval_node (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    flow_id BIGINT NOT NULL COMMENT '流程ID',
    step INT NOT NULL COMMENT '步骤序号',
    node_name VARCHAR(100) NOT NULL COMMENT '节点名称',
    approver_type INT DEFAULT 1 COMMENT '审批人类型：1-指定人员，2-部门负责人，3-角色',
    approver_ids TEXT COMMENT '审批人ID列表(JSON)',
    role_id BIGINT COMMENT '角色ID（当approver_type=3时）',
    is_counter_sign TINYINT DEFAULT 0 COMMENT '是否会签：0-或签，1-会签',
    timeout_hours INT COMMENT '超时时间(小时)',
    timeout_action INT COMMENT '超时动作：1-自动通过，2-自动驳回，3-转交上级',
    description VARCHAR(500) COMMENT '节点说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_flow (flow_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点配置表';

-- ====================================
-- 11. 寻源模板表
-- ====================================

DROP TABLE IF EXISTS sourcing_template;
CREATE TABLE sourcing_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    template_name VARCHAR(200) NOT NULL COMMENT '模板名称',
    template_type INT DEFAULT 1 COMMENT '模板类型：1-物资采购，2-工程采购，3-服务采购',
    template_content TEXT COMMENT '模板内容(JSON)',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认模板：0-否，1-是',
    use_count INT DEFAULT 0 COMMENT '使用次数',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寻源模板表';

-- ====================================
-- 12. 历史价格表
-- ====================================

DROP TABLE IF EXISTS sourcing_history_price;
CREATE TABLE sourcing_history_price (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    unit_price DECIMAL(15,2) COMMENT '单价',
    currency VARCHAR(20) DEFAULT 'CNY' COMMENT '币种',
    quantity DECIMAL(15,4) COMMENT '采购数量',
    amount DECIMAL(15,2) COMMENT '采购金额',
    order_time DATE COMMENT '采购时间',
    order_type VARCHAR(50) COMMENT '订单类型：BID/INQUIRY/PURCHASE',
    order_id BIGINT COMMENT '订单ID',
    order_code VARCHAR(50) COMMENT '订单编号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_item (item_code, item_name),
    KEY idx_supplier (supplier_id),
    KEY idx_order_time (order_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='历史价格表';

-- ====================================
-- 13. 初始化审批流程配置
-- ====================================

-- 寻源需求审批流程
INSERT INTO sourcing_approval_flow (flow_name, business_type, min_amount, max_amount, request_type, description, status, sort) VALUES
('小额需求审批', 'REQUEST', 0, 10000, NULL, '10万元以下需求，部门经理审批', 1, 1),
('中等金额需求审批', 'REQUEST', 10000, 100000, NULL, '10-100万元需求，部门经理+采购经理审批', 1, 2),
('大额需求审批', 'REQUEST', 100000, 1000000, NULL, '100-1000万元需求，三级审批', 1, 3),
('超大额需求审批', 'REQUEST', 1000000, NULL, NULL, '1000万元以上需求，四级审批', 1, 4);

-- 询价单审批流程
INSERT INTO sourcing_approval_flow (flow_name, business_type, min_amount, max_amount, request_type, description, status, sort) VALUES
('询价单审批', 'INQUIRY', 0, NULL, NULL, '询价单统一审批流程', 1, 1);

-- ====================================
-- 14. 初始化审批节点配置
-- ====================================

-- 小额需求审批节点
SET @flow1_id = (SELECT id FROM sourcing_approval_flow WHERE flow_name = '小额需求审批');
INSERT INTO sourcing_approval_node (flow_id, step, node_name, approver_type, description) VALUES
(@flow1_id, 1, '部门经理审批', 3, '部门经理审批通过即可');

-- 中等金额需求审批节点
SET @flow2_id = (SELECT id FROM sourcing_approval_flow WHERE flow_name = '中等金额需求审批');
INSERT INTO sourcing_approval_node (flow_id, step, node_name, approver_type, description) VALUES
(@flow2_id, 1, '部门经理审批', 3, '部门经理初审'),
(@flow2_id, 2, '采购经理审批', 3, '采购经理终审');

-- 大额需求审批节点
SET @flow3_id = (SELECT id FROM sourcing_approval_flow WHERE flow_name = '大额需求审批');
INSERT INTO sourcing_approval_node (flow_id, step, node_name, approver_type, description) VALUES
(@flow3_id, 1, '部门经理审批', 3, '部门经理初审'),
(@flow3_id, 2, '采购经理审批', 3, '采购经理复审'),
(@flow3_id, 3, '财务总监审批', 3, '财务总监终审');

-- 超大额需求审批节点
SET @flow4_id = (SELECT id FROM sourcing_approval_flow WHERE flow_name = '超大额需求审批');
INSERT INTO sourcing_approval_node (flow_id, step, node_name, approver_type, description) VALUES
(@flow4_id, 1, '部门经理审批', 3, '部门经理初审'),
(@flow4_id, 2, '采购经理审批', 3, '采购经理复审'),
(@flow4_id, 3, '财务总监审批', 3, '财务总监审核'),
(@flow4_id, 4, '总经理审批', 3, '总经理终审');

-- 询价单审批节点
SET @flow5_id = (SELECT id FROM sourcing_approval_flow WHERE business_type = 'INQUIRY');
INSERT INTO sourcing_approval_node (flow_id, step, node_name, approver_type, description) VALUES
(@flow5_id, 1, '采购经理审批', 3, '采购经理审批询价单');

-- ====================================
-- 15. 初始化默认寻源模板
-- ====================================

INSERT INTO sourcing_template (template_name, template_type, template_content, is_default, status, remark) VALUES
('通用物资采购模板', 1, '{"requestType":1,"urgency":1,"currency":"CNY","paymentTerms":"货到验收合格后30天内付款","items":[]}', 1, 1, '适用于一般物资采购需求'),
('工程项目采购模板', 2, '{"requestType":2,"urgency":1,"currency":"CNY","paymentTerms":"按工程进度分期付款","items":[]}', 0, 1, '适用于工程项目采购需求'),
('服务类采购模板', 3, '{"requestType":3,"urgency":1,"currency":"CNY","paymentTerms":"服务完成后30天内付款","items":[]}', 0, 1, '适用于服务类采购需求');

-- ====================================
-- 16. 添加菜单权限
-- ====================================

-- 获取寻源管理菜单ID
SET @sourcing_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'sourcing:request' LIMIT 1);
SET @procurement_sourcing_id = (SELECT id FROM sys_permission WHERE permission_code = 'procurement:sourcing' LIMIT 1);

-- 如果不存在寻源管理菜单，则创建
SET @sourcing_parent_id = COALESCE(@sourcing_menu_id, @procurement_sourcing_id);

-- 插询问价管理菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, sort, status)
SELECT '询价管理', 'sourcing:inquiry', 1, @sourcing_parent_id, '/sourcing/inquiry', 'sourcing/inquiry/index', 2, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:inquiry');

SET @inquiry_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'sourcing:inquiry');

-- 插入询价管理按钮权限
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '新增询价', 'sourcing:inquiry:add', 2, @inquiry_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:inquiry:add');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '编辑询价', 'sourcing:inquiry:edit', 2, @inquiry_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:inquiry:edit');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '删除询价', 'sourcing:inquiry:remove', 2, @inquiry_menu_id, 3, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:inquiry:remove');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '发布询价', 'sourcing:inquiry:publish', 2, @inquiry_menu_id, 4, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:inquiry:publish');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '查看报价', 'sourcing:quote:view', 2, @inquiry_menu_id, 5, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:quote:view');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '比价分析', 'sourcing:comparison', 2, @inquiry_menu_id, 6, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:comparison');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '定标', 'sourcing:inquiry:award', 2, @inquiry_menu_id, 7, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:inquiry:award');

-- 插入模板管理菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, sort, status)
SELECT '寻源模板', 'sourcing:template', 1, @sourcing_parent_id, '/sourcing/template', 'sourcing/template/index', 3, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:template');

-- 插入历史价格菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, path, component, sort, status)
SELECT '历史价格', 'sourcing:history', 1, @sourcing_parent_id, '/sourcing/history', 'sourcing/history/index', 4, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'sourcing:history');

-- ====================================
-- 17. 给角色分配权限
-- ====================================

-- 获取角色ID
SET @role_purchasemanager = (SELECT id FROM sys_role WHERE role_code = 'purchasemanager' LIMIT 1);
SET @role_purchaser = (SELECT id FROM sys_role WHERE role_code = 'purchaser' LIMIT 1);

-- 给采购经理分配询价相关权限
INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT @role_purchasemanager, id FROM sys_permission WHERE permission_code LIKE 'sourcing:inquiry%' OR permission_code LIKE 'sourcing:quote%' OR permission_code LIKE 'sourcing:comparison%' OR permission_code = 'sourcing:template' OR permission_code = 'sourcing:history';

-- 给采购员分配询价相关权限
INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT @role_purchaser, id FROM sys_permission WHERE permission_code LIKE 'sourcing:inquiry%' OR permission_code LIKE 'sourcing:quote%' OR permission_code = 'sourcing:template' OR permission_code = 'sourcing:history';

-- ====================================
-- 18. 验证脚本执行结果
-- ====================================

SELECT '========== 新建表验证 ==========' AS '验证结果';
SELECT
    table_name AS '表名',
    table_comment AS '表注释'
FROM information_schema.tables
WHERE table_schema = DATABASE()
AND table_name IN (
    'sourcing_inquiry',
    'sourcing_inquiry_item',
    'sourcing_inquiry_supplier',
    'sourcing_quote',
    'sourcing_quote_item',
    'sourcing_comparison',
    'sourcing_approval_record',
    'sourcing_approval_flow',
    'sourcing_approval_node',
    'sourcing_template',
    'sourcing_history_price'
)
ORDER BY table_name;

SELECT '========== 字段增强验证 ==========' AS '验证结果';
SELECT COUNT(*) AS '增强字段数量' FROM information_schema.columns
WHERE table_schema = DATABASE()
AND table_name = 'sourcing_request'
AND column_name IN ('priority', 'sourcing_method', 'project_id', 'project_name', 'budget_id', 'plan_id', 'source_type', 'merged_from', 'approval_flow_id', 'current_approve_step');

SELECT '========== 权限配置验证 ==========' AS '验证结果';
SELECT permission_name, permission_code, permission_type FROM sys_permission WHERE permission_code LIKE 'sourcing:%' ORDER BY id;

SELECT '========== 审批流程配置验证 ==========' AS '验证结果';
SELECT f.flow_name, f.business_type, f.min_amount, f.max_amount, COUNT(n.id) AS node_count
FROM sourcing_approval_flow f
LEFT JOIN sourcing_approval_node n ON f.id = n.flow_id
GROUP BY f.id
ORDER BY f.sort;

SET FOREIGN_KEY_CHECKS = 1;

SELECT '========================================' AS '';
SELECT '寻源模块升级脚本执行完成！' AS '执行结果';
SELECT '========================================' AS '';
