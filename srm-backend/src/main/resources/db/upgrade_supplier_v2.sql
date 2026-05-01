SET NAMES utf8mb4;

-- =====================================================
-- SRM供应商管理模块升级SQL脚本 (MySQL 8.0兼容版)
-- 版本: 1.1
-- 日期: 2026-04-05
-- 说明: 供应商模块功能增强
-- =====================================================

-- =====================================================
-- Part 1: 修改现有表 - supplier 增加新字段
-- =====================================================

-- 添加企业性质字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'company_nature');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN company_nature VARCHAR(50) COMMENT ''企业性质：国企/民企/外企/合资''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加经营范围字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'business_scope');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN business_scope VARCHAR(500) COMMENT ''经营范围''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加员工人数字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'employee_count');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN employee_count INT COMMENT ''员工人数''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加年营业额字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'annual_revenue');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN annual_revenue DECIMAL(18,2) COMMENT ''年营业额(万元)''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加公司网址字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'website');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN website VARCHAR(200) COMMENT ''公司网址''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加所属行业字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'industry');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN industry VARCHAR(100) COMMENT ''所属行业''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加是否VIP字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'is_vip');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN is_vip TINYINT DEFAULT 0 COMMENT ''是否VIP：0-否 1-是''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加信用评级字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'credit_rating');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN credit_rating VARCHAR(10) COMMENT ''信用评级：AAA/AA/A/BBB/BB/B/CCC''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加合作开始时间字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'cooperation_start_date');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN cooperation_start_date DATE COMMENT ''合作开始时间''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加最后合作时间字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'last_cooperation_date');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN last_cooperation_date DATE COMMENT ''最后合作时间''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加累计采购金额字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'total_purchase_amount');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN total_purchase_amount DECIMAL(18,2) DEFAULT 0 COMMENT ''累计采购金额''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加累计订单数量字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'total_order_count');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN total_order_count INT DEFAULT 0 COMMENT ''累计订单数量''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加审批状态字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'approve_status');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN approve_status INT DEFAULT 0 COMMENT ''审批状态：0-待提交 1-审批中 2-通过 3-拒绝''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加当前审批层级字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'current_approve_level');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN current_approve_level INT DEFAULT 0 COMMENT ''当前审批层级''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =====================================================
-- Part 2: 新增表 - supplier_contact 供应商联系人
-- =====================================================

DROP TABLE IF EXISTS supplier_contact;
CREATE TABLE supplier_contact (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    position VARCHAR(50) COMMENT '职位',
    department VARCHAR(50) COMMENT '部门',
    phone VARCHAR(20) COMMENT '联系电话',
    mobile VARCHAR(20) COMMENT '手机号码',
    email VARCHAR(100) COMMENT '电子邮箱',
    wechat VARCHAR(50) COMMENT '微信号',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认联系人：0-否 1-是',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商联系人';

-- =====================================================
-- Part 3: 新增表 - supplier_bank_account 供应商银行账户
-- =====================================================

DROP TABLE IF EXISTS supplier_bank_account;
CREATE TABLE supplier_bank_account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    bank_name VARCHAR(100) NOT NULL COMMENT '开户银行',
    bank_branch VARCHAR(200) COMMENT '开户支行',
    account_no VARCHAR(50) NOT NULL COMMENT '银行账号',
    account_name VARCHAR(100) NOT NULL COMMENT '账户名称',
    currency VARCHAR(20) DEFAULT 'CNY' COMMENT '币种',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认账户：0-否 1-是',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商银行账户';

-- =====================================================
-- Part 4: 新增表 - supplier_attachment 供应商附件
-- =====================================================

DROP TABLE IF EXISTS supplier_attachment;
CREATE TABLE supplier_attachment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名称',
    file_url VARCHAR(500) NOT NULL COMMENT '文件URL',
    file_type VARCHAR(50) COMMENT '文件类型',
    file_size BIGINT COMMENT '文件大小(字节)',
    category VARCHAR(50) COMMENT '附件分类：license-执照 cert-证书 contract-合同 other-其他',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商附件';

-- =====================================================
-- Part 5: 新增表 - supplier_blacklist 供应商黑名单
-- =====================================================

DROP TABLE IF EXISTS supplier_blacklist;
CREATE TABLE supplier_blacklist (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    reason VARCHAR(500) NOT NULL COMMENT '拉黑原因',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE COMMENT '结束日期（空表示永久）',
    status TINYINT DEFAULT 1 COMMENT '状态：1-生效中 0-已解除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商黑名单';

-- =====================================================
-- Part 6: 新增表 - supplier_evaluation_template 评估模板
-- =====================================================

DROP TABLE IF EXISTS supplier_evaluation_template;
CREATE TABLE supplier_evaluation_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_code VARCHAR(50) COMMENT '模板编码',
    description VARCHAR(500) COMMENT '模板说明',
    dimensions JSON COMMENT '评估维度配置JSON',
    period_type TINYINT DEFAULT 3 COMMENT '周期类型：1-月度 2-季度 3-年度',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认模板：0-否 1-是',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估模板';

-- =====================================================
-- Part 7: 新增表 - supplier_evaluation_task 评估任务
-- =====================================================

DROP TABLE IF EXISTS supplier_evaluation_task;
CREATE TABLE supplier_evaluation_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_no VARCHAR(50) COMMENT '任务编号',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    template_id BIGINT COMMENT '模板ID',
    period_value VARCHAR(20) COMMENT '评估周期值',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待分配 1-进行中 2-已完成 3-已归档',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估任务';

-- =====================================================
-- Part 8: 新增表 - supplier_evaluation_detail 评估明细
-- =====================================================

DROP TABLE IF EXISTS supplier_evaluation_detail;
CREATE TABLE supplier_evaluation_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    evaluator_id BIGINT COMMENT '评估人ID',
    evaluator_name VARCHAR(50) COMMENT '评估人姓名',
    dimension_code VARCHAR(50) COMMENT '维度编码',
    dimension_name VARCHAR(50) COMMENT '维度名称',
    weight DECIMAL(5,2) COMMENT '权重',
    score DECIMAL(5,2) COMMENT '得分',
    weight_score DECIMAL(5,2) COMMENT '加权得分',
    comment VARCHAR(500) COMMENT '评价说明',
    submit_time DATETIME COMMENT '提交时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_supplier (task_id, supplier_id),
    INDEX idx_evaluator (evaluator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估明细';

-- =====================================================
-- Part 9: 新增表 - supplier_evaluation_result 评估结果
-- =====================================================

DROP TABLE IF EXISTS supplier_evaluation_result;
CREATE TABLE supplier_evaluation_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    total_score DECIMAL(5,2) COMMENT '综合得分',
    grade VARCHAR(10) COMMENT '等级：A/B/C/D',
    ranking INT COMMENT '排名',
    old_level INT COMMENT '原供应商等级',
    new_level INT COMMENT '新供应商等级',
    is_level_changed TINYINT DEFAULT 0 COMMENT '是否等级变更：0-否 1-是',
    evaluator_count INT COMMENT '评估人数',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待确认 1-已确认',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    INDEX idx_task_supplier (task_id, supplier_id),
    INDEX idx_supplier (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估结果';

-- =====================================================
-- Part 10: 新增表 - supplier_material 供应物料
-- =====================================================

DROP TABLE IF EXISTS supplier_material;
CREATE TABLE supplier_material (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    material_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(200) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    price DECIMAL(18,4) COMMENT '单价',
    currency VARCHAR(20) DEFAULT 'CNY' COMMENT '币种',
    min_order_qty DECIMAL(18,2) COMMENT '最小起订量',
    lead_time INT COMMENT '交货周期(天)',
    category_id BIGINT COMMENT '品类ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    valid_from DATE COMMENT '有效期起',
    valid_to DATE COMMENT '有效期止',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_material_code (material_code),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应物料';

-- =====================================================
-- Part 11: 新增表 - supplier_approve_record 审批记录
-- =====================================================

DROP TABLE IF EXISTS supplier_approve_record;
CREATE TABLE supplier_approve_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    approve_type VARCHAR(50) COMMENT '审批类型：entry-准入 level-等级变更 blacklist-拉黑',
    approve_level INT COMMENT '审批层级',
    approve_status TINYINT COMMENT '审批状态：0-待审批 1-通过 2-拒绝',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approve_time DATETIME COMMENT '审批时间',
    opinion VARCHAR(500) COMMENT '审批意见',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_approve_type (approve_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商审批记录';

-- =====================================================
-- Part 12: 新增表 - supplier_risk_rule 风险规则
-- =====================================================

DROP TABLE IF EXISTS supplier_risk_rule;
CREATE TABLE supplier_risk_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_code VARCHAR(50) COMMENT '规则编码',
    risk_type INT COMMENT '风险类型：1-财务 2-交付 3-质量 4-合规',
    risk_level INT COMMENT '风险等级：1-高 2-中 3-低',
    rule_expression VARCHAR(500) COMMENT '规则表达式',
    threshold_value VARCHAR(100) COMMENT '阈值',
    description VARCHAR(500) COMMENT '规则说明',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    INDEX idx_risk_type (risk_type),
    INDEX idx_is_enabled (is_enabled),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商风险规则';

-- =====================================================
-- Part 13: 新增表 - supplier_performance 供应商绩效
-- =====================================================

DROP TABLE IF EXISTS supplier_performance;
CREATE TABLE supplier_performance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    period_type TINYINT DEFAULT 3 COMMENT '周期类型：1-月度 2-季度 3-年度',
    period_value VARCHAR(20) COMMENT '周期值（如：2024-01, 2024-Q1, 2024）',
    total_score DECIMAL(5,2) COMMENT '综合得分',
    quality_score DECIMAL(5,2) COMMENT '质量得分',
    delivery_score DECIMAL(5,2) COMMENT '交付得分',
    price_score DECIMAL(5,2) COMMENT '价格得分',
    service_score DECIMAL(5,2) COMMENT '服务得分',
    ranking INT COMMENT '排名',
    level INT COMMENT '等级：1-A 2-B 3-C 4-D',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_period (period_type, period_value),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商绩效';

-- =====================================================
-- Part 14: 新增表 - supplier_risk 供应商风险预警
-- =====================================================

DROP TABLE IF EXISTS supplier_risk;
CREATE TABLE supplier_risk (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    risk_type INT NOT NULL COMMENT '风险类型：1-财务 2-交付 3-质量 4-合规',
    risk_level INT NOT NULL COMMENT '风险等级：1-高 2-中 3-低',
    risk_source VARCHAR(50) COMMENT '风险来源：manual-手动 rule-规则',
    rule_id BIGINT COMMENT '触发规则ID',
    risk_content VARCHAR(500) NOT NULL COMMENT '风险内容',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理 1-已处理 2-已忽略',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    handle_result VARCHAR(500) COMMENT '处理结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_risk_type (risk_type),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商风险预警';

-- =====================================================
-- Part 15: 初始化默认数据
-- =====================================================

-- 插入默认评估模板
INSERT INTO supplier_evaluation_template (template_name, template_code, description, dimensions, period_type, is_default, status, create_by) VALUES
('供应商年度评估模板', 'TPL-ANNUAL-001', '用于供应商年度综合绩效评估',
 '[{"name":"质量","code":"quality","weight":30,"description":"产品质量评分"},{"name":"交付","code":"delivery","weight":25,"description":"交付及时性评分"},{"name":"价格","code":"price","weight":20,"description":"价格竞争力评分"},{"name":"服务","code":"service","weight":15,"description":"售后服务评分"},{"name":"技术","code":"technology","weight":10,"description":"技术能力评分"}]',
 3, 1, 1, 'system') ON DUPLICATE KEY UPDATE template_name = VALUES(template_name);

INSERT INTO supplier_evaluation_template (template_name, template_code, description, dimensions, period_type, is_default, status, create_by) VALUES
('供应商季度评估模板', 'TPL-QUARTER-001', '用于供应商季度绩效评估',
 '[{"name":"质量","code":"quality","weight":35,"description":"产品质量评分"},{"name":"交付","code":"delivery","weight":30,"description":"交付及时性评分"},{"name":"服务","code":"service","weight":20,"description":"售后服务评分"},{"name":"价格","code":"price","weight":15,"description":"价格竞争力评分"}]',
 2, 0, 1, 'system') ON DUPLICATE KEY UPDATE template_name = VALUES(template_name);

-- 插入默认风险规则
INSERT INTO supplier_risk_rule (rule_name, rule_code, risk_type, risk_level, rule_expression, threshold_value, description, is_enabled, create_by) VALUES
('资质即将到期', 'RISK-QUAL-001', 4, 2, 'qualification_expiring', '30', '资质证书30天内到期', 1, 'system'),
('绩效连续下滑', 'RISK-PERF-001', 3, 2, 'performance_decline', '2', '连续2次绩效评估分数下降', 1, 'system'),
('交付延迟率过高', 'RISK-DELIVERY-001', 2, 1, 'delivery_delay_rate', '10', '月度交付延迟率超过10%', 1, 'system'),
('质量投诉过多', 'RISK-QUALITY-001', 3, 1, 'quality_complaint_count', '5', '月度质量投诉超过5次', 1, 'system'),
('合作中断超期', 'RISK-COOP-001', 1, 2, 'no_cooperation_months', '6', '超过6个月无合作记录', 1, 'system'),
('供应商等级下降', 'RISK-LEVEL-001', 1, 3, 'level_down', '1', '供应商等级发生下降', 1, 'system')
ON DUPLICATE KEY UPDATE rule_name = VALUES(rule_name);

-- =====================================================
-- End of Script
-- =====================================================
