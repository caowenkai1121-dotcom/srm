SET NAMES utf8mb4;

-- =====================================================
-- SRM供应商管理模块专业升级SQL脚本 V3.0
-- 版本: 3.0
-- 日期: 2026-04-05
-- 说明: 专业版供应商管理模块功能增强
-- =====================================================

-- =====================================================
-- Part 1: 供应商协同用户表
-- =====================================================
DROP TABLE IF EXISTS supplier_portal_user;
CREATE TABLE supplier_portal_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    mobile VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role_type TINYINT DEFAULT 1 COMMENT '角色类型：1-普通用户 2-管理员',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_username (username),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商门户用户';

-- =====================================================
-- Part 2: 供应商协同消息表
-- =====================================================
DROP TABLE IF EXISTS supplier_portal_message;
CREATE TABLE supplier_portal_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    message_type VARCHAR(50) NOT NULL COMMENT '消息类型：order-订单 notice-公告 qualification-资质',
    title VARCHAR(200) NOT NULL COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    read_time DATETIME COMMENT '阅读时间',
    related_id BIGINT COMMENT '关联业务ID',
    related_type VARCHAR(50) COMMENT '关联业务类型',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_is_read (is_read),
    INDEX idx_message_type (message_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商门户消息';

-- =====================================================
-- Part 3: 供应商画像标签表
-- =====================================================
DROP TABLE IF EXISTS supplier_profile_tag;
CREATE TABLE supplier_profile_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    tag_type VARCHAR(50) NOT NULL COMMENT '标签类型：ability-能力 risk-风险 quality-质量 delivery-交付',
    tag_code VARCHAR(50) NOT NULL COMMENT '标签编码',
    tag_name VARCHAR(100) NOT NULL COMMENT '标签名称',
    tag_value VARCHAR(200) COMMENT '标签值',
    score DECIMAL(5,2) COMMENT '评分',
    source VARCHAR(50) COMMENT '来源：manual-手动 system-系统计算',
    valid_from DATE COMMENT '有效期起',
    valid_to DATE COMMENT '有效期止',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_tag_type (tag_type),
    INDEX idx_tag_code (tag_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商画像标签';

-- =====================================================
-- Part 4: 供应商生命周期记录表
-- =====================================================
DROP TABLE IF EXISTS supplier_lifecycle;
CREATE TABLE supplier_lifecycle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    stage VARCHAR(50) NOT NULL COMMENT '阶段：register-注册 potential-潜在 approved-准入 qualified-合格 core-核心 strategic-战略 eliminated-淘汰',
    from_stage VARCHAR(50) COMMENT '原阶段',
    to_stage VARCHAR(50) COMMENT '目标阶段',
    change_reason VARCHAR(500) COMMENT '变更原因',
    change_type VARCHAR(50) COMMENT '变更类型：upgrade-升级 downgrade-降级 maintain-保持',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    operate_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_stage (stage),
    INDEX idx_operate_time (operate_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商生命周期记录';

-- =====================================================
-- Part 5: 供应商等级变更记录表
-- =====================================================
DROP TABLE IF EXISTS supplier_level_history;
CREATE TABLE supplier_level_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    old_level INT COMMENT '原等级：1-战略 2-核心 3-一般 4-受限',
    new_level INT COMMENT '新等级',
    change_reason VARCHAR(500) COMMENT '变更原因',
    evaluation_id BIGINT COMMENT '关联评估ID',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    change_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_change_time (change_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商等级变更历史';

-- =====================================================
-- Part 6: 供应商协同文件表
-- =====================================================
DROP TABLE IF EXISTS supplier_portal_file;
CREATE TABLE supplier_portal_file (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    file_category VARCHAR(50) NOT NULL COMMENT '文件分类：qualification-资质 contract-合同 invoice-发票 delivery-发货单 other-其他',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名称',
    file_url VARCHAR(500) NOT NULL COMMENT '文件URL',
    file_type VARCHAR(50) COMMENT '文件类型',
    file_size BIGINT COMMENT '文件大小(字节)',
    upload_user_id BIGINT COMMENT '上传用户ID',
    upload_user_name VARCHAR(50) COMMENT '上传用户姓名',
    status TINYINT DEFAULT 1 COMMENT '状态：0-待审核 1-已审核 2-已拒绝',
    audit_user_id BIGINT COMMENT '审核人ID',
    audit_user_name VARCHAR(50) COMMENT '审核人姓名',
    audit_time DATETIME COMMENT '审核时间',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_file_category (file_category),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商协同文件';

-- =====================================================
-- Part 7: 供应商评分明细表（增强）
-- =====================================================
DROP TABLE IF EXISTS supplier_score_detail;
CREATE TABLE supplier_score_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    score_type VARCHAR(50) NOT NULL COMMENT '评分类型：quality-质量 delivery-交付 price-价格 service-服务 technology-技术',
    score_name VARCHAR(100) COMMENT '评分项名称',
    score_value DECIMAL(5,2) COMMENT '得分',
    max_score DECIMAL(5,2) COMMENT '满分',
    weight DECIMAL(5,2) COMMENT '权重',
    weighted_score DECIMAL(5,2) COMMENT '加权得分',
    data_source VARCHAR(50) COMMENT '数据来源：manual-手动 system-系统 automatic-自动',
    period_type TINYINT COMMENT '周期类型：1-月度 2-季度 3-年度',
    period_value VARCHAR(20) COMMENT '周期值',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_score_type (score_type),
    INDEX idx_period (period_type, period_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评分明细';

-- =====================================================
-- Part 8: 供应商推荐规则表
-- =====================================================
DROP TABLE IF EXISTS supplier_recommend_rule;
CREATE TABLE supplier_recommend_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_code VARCHAR(50) COMMENT '规则编码',
    rule_type VARCHAR(50) COMMENT '规则类型：category-品类 location-区域 price-价格 quality-质量',
    rule_config JSON COMMENT '规则配置JSON',
    priority INT DEFAULT 0 COMMENT '优先级',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_rule_type (rule_type),
    INDEX idx_is_enabled (is_enabled),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商推荐规则';

-- =====================================================
-- Part 9: 供应商推荐记录表
-- =====================================================
DROP TABLE IF EXISTS supplier_recommend_record;
CREATE TABLE supplier_recommend_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    recommend_type VARCHAR(50) NOT NULL COMMENT '推荐类型：material-物料 project-项目 bid-招标',
    recommend_scene VARCHAR(100) COMMENT '推荐场景',
    target_id BIGINT COMMENT '目标ID（物料/项目/招标ID）',
    target_name VARCHAR(200) COMMENT '目标名称',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    match_score DECIMAL(5,2) COMMENT '匹配分数',
    match_factors JSON COMMENT '匹配因素JSON',
    rank_no INT COMMENT '排名',
    is_selected TINYINT DEFAULT 0 COMMENT '是否被选中：0-否 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_recommend_type (recommend_type),
    INDEX idx_target_id (target_id),
    INDEX idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商推荐记录';

-- =====================================================
-- Part 10: 供应商预警规则配置表（增强）
-- =====================================================
DROP TABLE IF EXISTS supplier_alert_config;
CREATE TABLE supplier_alert_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    alert_type VARCHAR(50) NOT NULL COMMENT '预警类型',
    alert_name VARCHAR(100) NOT NULL COMMENT '预警名称',
    alert_level INT DEFAULT 2 COMMENT '预警等级：1-高 2-中 3-低',
    alert_condition JSON NOT NULL COMMENT '预警条件配置JSON',
    notify_type VARCHAR(100) DEFAULT 'system' COMMENT '通知方式：system-系统 email-邮件 sms-短信',
    notify_users VARCHAR(500) COMMENT '通知人员ID列表',
    notify_roles VARCHAR(200) COMMENT '通知角色列表',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_alert_type (alert_type),
    INDEX idx_is_enabled (is_enabled),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商预警配置';

-- =====================================================
-- Part 11: 供应商预警记录表
-- =====================================================
DROP TABLE IF EXISTS supplier_alert_record;
CREATE TABLE supplier_alert_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_id BIGINT COMMENT '配置ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    alert_type VARCHAR(50) NOT NULL COMMENT '预警类型',
    alert_level INT COMMENT '预警等级',
    alert_title VARCHAR(200) NOT NULL COMMENT '预警标题',
    alert_content VARCHAR(1000) COMMENT '预警内容',
    trigger_value VARCHAR(200) COMMENT '触发值',
    threshold_value VARCHAR(200) COMMENT '阈值',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理 1-已处理 2-已忽略',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    handle_result VARCHAR(500) COMMENT '处理结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_alert_type (alert_type),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商预警记录';

-- =====================================================
-- Part 12: 供应商资质到期提醒表
-- =====================================================
DROP TABLE IF EXISTS supplier_qualification_alert;
CREATE TABLE supplier_qualification_alert (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    qualification_id BIGINT NOT NULL COMMENT '资质ID',
    qualification_name VARCHAR(100) COMMENT '资质名称',
    qualification_type VARCHAR(50) COMMENT '资质类型',
    expire_date DATE COMMENT '到期日期',
    days_before INT COMMENT '提前天数',
    alert_level INT COMMENT '预警等级',
    alert_status TINYINT DEFAULT 0 COMMENT '预警状态：0-待发送 1-已发送 2-已处理',
    send_time DATETIME COMMENT '发送时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_qualification_id (qualification_id),
    INDEX idx_alert_status (alert_status),
    INDEX idx_expire_date (expire_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商资质到期提醒';

-- =====================================================
-- Part 13: 供应商协同订单确认表
-- =====================================================
DROP TABLE IF EXISTS supplier_order_confirm;
CREATE TABLE supplier_order_confirm (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '采购订单ID',
    order_no VARCHAR(50) COMMENT '订单编号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    confirm_status TINYINT DEFAULT 0 COMMENT '确认状态：0-待确认 1-已确认 2-已拒绝',
    confirm_user_id BIGINT COMMENT '确认人ID',
    confirm_user_name VARCHAR(50) COMMENT '确认人姓名',
    confirm_time DATETIME COMMENT '确认时间',
    confirm_remark VARCHAR(500) COMMENT '确认备注',
    reject_reason VARCHAR(500) COMMENT '拒绝原因',
    estimated_delivery_date DATE COMMENT '预计交货日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_confirm_status (confirm_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商订单确认';

-- =====================================================
-- Part 14: 供应商评价反馈表
-- =====================================================
DROP TABLE IF EXISTS supplier_feedback;
CREATE TABLE supplier_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    feedback_type VARCHAR(50) NOT NULL COMMENT '反馈类型：complaint-投诉 suggestion-建议 consultation-咨询',
    feedback_title VARCHAR(200) NOT NULL COMMENT '反馈标题',
    feedback_content TEXT NOT NULL COMMENT '反馈内容',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已处理 3-已关闭',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    handle_result TEXT COMMENT '处理结果',
    satisfaction_level INT COMMENT '满意度：1-5星',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_feedback_type (feedback_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评价反馈';

-- =====================================================
-- Part 15: 供应商评分权重配置表
-- =====================================================
DROP TABLE IF EXISTS supplier_score_weight;
CREATE TABLE supplier_score_weight (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    category_id BIGINT COMMENT '品类ID（为空表示全局）',
    dimension VARCHAR(50) NOT NULL COMMENT '评分维度',
    dimension_name VARCHAR(100) NOT NULL COMMENT '维度名称',
    weight DECIMAL(5,2) NOT NULL COMMENT '权重（百分比）',
    max_score DECIMAL(5,2) DEFAULT 100 COMMENT '满分',
    description VARCHAR(500) COMMENT '说明',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_category_id (category_id),
    INDEX idx_dimension (dimension),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评分权重配置';

-- =====================================================
-- Part 16: 初始化默认数据
-- =====================================================

-- 初始化预警配置
INSERT INTO supplier_alert_config (alert_type, alert_name, alert_level, alert_condition, notify_type, is_enabled, create_by) VALUES
('qualification_expire', '资质到期预警', 2, '{"days_before": [90, 60, 30, 7]}', 'system,email', 1, 'system'),
('performance_decline', '绩效下滑预警', 2, '{"decline_count": 2, "decline_rate": 10}', 'system', 1, 'system'),
('delivery_delay', '交付延迟预警', 1, '{"delay_rate": 10, "period": "month"}', 'system,email', 1, 'system'),
('quality_issue', '质量问题预警', 1, '{"complaint_count": 5, "period": "month"}', 'system,email', 1, 'system'),
('no_cooperation', '合作中断预警', 2, '{"months": 6}', 'system', 1, 'system'),
('level_down', '等级下降预警', 3, '{"level_change": "down"}', 'system', 1, 'system'),
('risk_high', '高风险预警', 1, '{"risk_level": 1}', 'system,email,sms', 1, 'system'),
('blacklist_check', '黑名单预警', 1, '{"check_field": "credit_code"}', 'system', 1, 'system')
ON DUPLICATE KEY UPDATE alert_name = VALUES(alert_name);

-- 初始化评分权重配置
INSERT INTO supplier_score_weight (category_id, dimension, dimension_name, weight, max_score, is_enabled, create_by) VALUES
(NULL, 'quality', '质量维度', 30.00, 100, 1, 'system'),
(NULL, 'delivery', '交付维度', 25.00, 100, 1, 'system'),
(NULL, 'price', '价格维度', 20.00, 100, 1, 'system'),
(NULL, 'service', '服务维度', 15.00, 100, 1, 'system'),
(NULL, 'technology', '技术维度', 10.00, 100, 1, 'system')
ON DUPLICATE KEY UPDATE weight = VALUES(weight);

-- 初始化推荐规则
INSERT INTO supplier_recommend_rule (rule_name, rule_code, rule_type, rule_config, priority, is_enabled, create_by) VALUES
('品类匹配推荐', 'RULE-CATEGORY-001', 'category', '{"match_fields": ["category_ids"], "weight": 40}', 1, 1, 'system'),
('区域就近推荐', 'RULE-LOCATION-001', 'location', '{"match_fields": ["province", "city"], "weight": 20}', 2, 1, 'system'),
('价格优势推荐', 'RULE-PRICE-001', 'price', '{"order_by": "price", "direction": "asc", "weight": 20}', 3, 1, 'system'),
('质量评分推荐', 'RULE-QUALITY-001', 'quality', '{"order_by": "quality_score", "direction": "desc", "weight": 20}', 4, 1, 'system')
ON DUPLICATE KEY UPDATE rule_name = VALUES(rule_name);

-- =====================================================
-- Part 17: 更新供应商表增加新字段
-- =====================================================

-- 添加协同门户开通状态
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'portal_enabled');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN portal_enabled TINYINT DEFAULT 0 COMMENT ''协同门户开通状态：0-未开通 1-已开通''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加协同门户开通时间
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'portal_open_time');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN portal_open_time DATETIME COMMENT ''协同门户开通时间''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加综合评分
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'composite_score');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN composite_score DECIMAL(5,2) DEFAULT 0 COMMENT ''综合评分''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加风险分值
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'risk_score');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN risk_score INT DEFAULT 50 COMMENT ''风险分值（0-100）''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加活跃度
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'activity_level');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN activity_level INT DEFAULT 3 COMMENT ''活跃度：1-不活跃 2-低活跃 3-一般 4-较活跃 5-非常活跃''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加合作状态
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'cooperation_status');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN cooperation_status VARCHAR(50) DEFAULT ''normal'' COMMENT ''合作状态：normal-正常 warning-预警 frozen-冻结 stopped-停止''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加供应商阶段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier' AND COLUMN_NAME = 'lifecycle_stage');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier ADD COLUMN lifecycle_stage VARCHAR(50) DEFAULT ''register'' COMMENT ''生命周期阶段''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =====================================================
-- End of Script
-- =====================================================
