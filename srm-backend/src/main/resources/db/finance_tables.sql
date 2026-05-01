SET NAMES utf8mb4;

-- 财务协同模块数据库表结构
-- 执行前请先备份数据库

-- 1. 对账单表（已存在，增加字段）
ALTER TABLE finance_reconciliation ADD COLUMN IF NOT EXISTS confirmed_amount DECIMAL(18,2) COMMENT '确认金额';

-- 2. 对账明细表
CREATE TABLE IF NOT EXISTS finance_reconciliation_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    reconciliation_id BIGINT NOT NULL COMMENT '对账单ID',
    order_id BIGINT COMMENT '采购订单ID',
    order_code VARCHAR(50) COMMENT '订单编号',
    order_amount DECIMAL(18,2) COMMENT '订单金额',
    paid_amount DECIMAL(18,2) COMMENT '已付款金额',
    reconcile_amount DECIMAL(18,2) COMMENT '本次对账金额',
    diff_amount DECIMAL(18,2) DEFAULT 0 COMMENT '差异金额',
    diff_type TINYINT DEFAULT 0 COMMENT '差异类型：0-无差异，1-金额差异，2-数量差异，3-其他',
    diff_remark VARCHAR(500) COMMENT '差异说明',
    handle_status TINYINT DEFAULT 0 COMMENT '处理状态：0-待处理，1-已处理',
    handle_result VARCHAR(500) COMMENT '处理结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_reconciliation_id (reconciliation_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账明细表';

-- 3. 发票表（已存在，增加字段）
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS invoice_number VARCHAR(50) COMMENT '发票号码';
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS invoice_code_num VARCHAR(50) COMMENT '发票代码';
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS check_code VARCHAR(100) COMMENT '校验码';
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS buyer_name VARCHAR(200) COMMENT '购买方名称';
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS buyer_tax_number VARCHAR(50) COMMENT '购买方税号';
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS seller_name VARCHAR(200) COMMENT '销售方名称';
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS seller_tax_number VARCHAR(50) COMMENT '销售方税号';
ALTER TABLE finance_invoice ADD COLUMN IF NOT EXISTS relation_status TINYINT DEFAULT 0 COMMENT '勾稽状态：0-未勾稽，1-部分勾稽，2-全部勾稽';

-- 4. 发票关联表
CREATE TABLE IF NOT EXISTS finance_invoice_relation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    invoice_id BIGINT NOT NULL COMMENT '发票ID',
    relation_type TINYINT NOT NULL COMMENT '关联类型：1-对账单，2-付款单，3-采购订单',
    relation_id BIGINT NOT NULL COMMENT '关联业务ID',
    relation_code VARCHAR(50) COMMENT '关联业务编号',
    relation_amount DECIMAL(18,2) NOT NULL COMMENT '关联金额',
    relation_status TINYINT DEFAULT 0 COMMENT '勾稽状态：0-待确认，1-已确认',
    confirm_time DATETIME COMMENT '确认时间',
    confirm_by VARCHAR(50) COMMENT '确认人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_invoice_id (invoice_id),
    INDEX idx_relation_id (relation_id, relation_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票关联表';

-- 5. 付款单表（已存在，增加字段）
ALTER TABLE finance_payment ADD COLUMN IF NOT EXISTS reconciliation_id BIGINT COMMENT '关联对账单ID';
ALTER TABLE finance_payment ADD COLUMN IF NOT EXISTS payment_purpose VARCHAR(500) COMMENT '付款用途';
ALTER TABLE finance_payment ADD COLUMN IF NOT EXISTS expected_pay_date DATE COMMENT '期望付款日期';

-- 6. 付款审批表
CREATE TABLE IF NOT EXISTS finance_payment_approval (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    payment_id BIGINT NOT NULL COMMENT '付款单ID',
    approval_node INT NOT NULL COMMENT '审批节点',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approval_status TINYINT DEFAULT 0 COMMENT '审批状态：0-待审批，1-已通过，2-已拒绝',
    approval_opinion VARCHAR(500) COMMENT '审批意见',
    approval_time DATETIME COMMENT '审批时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_payment_id (payment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款审批表';

-- 7. 差异处理表
CREATE TABLE IF NOT EXISTS finance_diff_handle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    reconciliation_id BIGINT NOT NULL COMMENT '对账单ID',
    detail_id BIGINT COMMENT '对账明细ID',
    diff_type TINYINT NOT NULL COMMENT '差异类型：1-金额差异，2-数量差异，3-其他',
    diff_amount DECIMAL(18,2) COMMENT '差异金额',
    handle_type TINYINT NOT NULL COMMENT '处理方式：1-调整对账金额，2-退货处理，3-补开票，4-其他',
    handle_remark VARCHAR(500) COMMENT '处理说明',
    handle_status TINYINT DEFAULT 0 COMMENT '处理状态：0-待处理，1-处理中，2-已完成',
    handle_by VARCHAR(50) COMMENT '处理人',
    handle_time DATETIME COMMENT '处理时间',
    audit_by VARCHAR(50) COMMENT '审核人',
    audit_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_reconciliation_id (reconciliation_id),
    INDEX idx_detail_id (detail_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='差异处理表';

-- 8. 添加权限数据
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, path, component, icon, status, create_time) VALUES
('对账管理', 'finance:reconciliation', 'menu', 0, 1, '/finance/reconciliation', 'finance/reconciliation/index', 'reconciliation', 1, NOW()),
('对账查询', 'finance:reconciliation', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:reconciliation') t), 1, NULL, NULL, NULL, 1, NOW()),
('对账新增', 'finance:reconciliation:add', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:reconciliation') t), 2, NULL, NULL, NULL, 1, NOW()),
('对账编辑', 'finance:reconciliation:edit', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:reconciliation') t), 3, NULL, NULL, NULL, 1, NOW()),
('对账删除', 'finance:reconciliation:delete', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:reconciliation') t), 4, NULL, NULL, NULL, 1, NOW()),
('差异处理', 'finance:reconciliation:handle', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:reconciliation') t), 5, NULL, NULL, NULL, 1, NOW()),
('差异审核', 'finance:reconciliation:audit', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:reconciliation') t), 6, NULL, NULL, NULL, 1, NOW()),

('发票管理', 'finance:invoice', 'menu', 0, 2, '/finance/invoice', 'finance/invoice/index', 'invoice', 1, NOW()),
('发票查询', 'finance:invoice', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:invoice') t), 1, NULL, NULL, NULL, 1, NOW()),
('发票新增', 'finance:invoice:add', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:invoice') t), 2, NULL, NULL, NULL, 1, NOW()),
('发票验真', 'finance:invoice:verify', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:invoice') t), 3, NULL, NULL, NULL, 1, NOW()),
('发票勾稽', 'finance:invoice:relate', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:invoice') t), 4, NULL, NULL, NULL, 1, NOW()),
('发票审核', 'finance:invoice:audit', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:invoice') t), 5, NULL, NULL, NULL, 1, NOW()),
('发票删除', 'finance:invoice:delete', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:invoice') t), 6, NULL, NULL, NULL, 1, NOW()),

('付款管理', 'finance:payment', 'menu', 0, 3, '/finance/payment', 'finance/payment/index', 'payment', 1, NOW()),
('付款查询', 'finance:payment', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:payment') t), 1, NULL, NULL, NULL, 1, NOW()),
('付款申请', 'finance:payment:add', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:payment') t), 2, NULL, NULL, NULL, 1, NOW()),
('付款审批', 'finance:payment:audit', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:payment') t), 3, NULL, NULL, NULL, 1, NOW()),
('付款确认', 'finance:payment:pay', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:payment') t), 4, NULL, NULL, NULL, 1, NOW()),
('付款删除', 'finance:payment:delete', 'button', (SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'finance:payment') t), 5, NULL, NULL, NULL, 1, NOW());