SET NAMES utf8mb4;

-- ====================================
-- SRM系统模块合并升级SQL - V4.0
-- 合并: 采购管理、寻源需求、招投标管理、投标管理
-- 日期: 2026-04-08
-- ====================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ====================================
-- 1. 寻源需求表（如果不存在则创建）
-- ====================================

DROP TABLE IF EXISTS sourcing_request;
CREATE TABLE IF NOT EXISTS sourcing_request (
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
-- 2. 寻源需求明细表
-- ====================================

DROP TABLE IF EXISTS sourcing_request_item;
CREATE TABLE IF NOT EXISTS sourcing_request_item (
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

DROP PROCEDURE IF EXISTS upgrade_bid_project;
DELIMITER $$
CREATE PROCEDURE upgrade_bid_project()
BEGIN
    -- 关联寻源需求
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'sourcing_request_id') THEN
        ALTER TABLE bid_project ADD COLUMN sourcing_request_id BIGINT COMMENT '关联寻源需求ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'sourcing_request_code') THEN
        ALTER TABLE bid_project ADD COLUMN sourcing_request_code VARCHAR(50) COMMENT '寻源需求编号';
    END IF;

    -- 关联合同
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contract_id') THEN
        ALTER TABLE bid_project ADD COLUMN contract_id BIGINT COMMENT '关联合同ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contract_code') THEN
        ALTER TABLE bid_project ADD COLUMN contract_code VARCHAR(50) COMMENT '合同编号';
    END IF;

    -- 关联采购订单
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'order_id') THEN
        ALTER TABLE bid_project ADD COLUMN order_id BIGINT COMMENT '关联采购订单ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'order_code') THEN
        ALTER TABLE bid_project ADD COLUMN order_code VARCHAR(50) COMMENT '采购订单编号';
    END IF;

    -- 采购类型
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'procurement_type') THEN
        ALTER TABLE bid_project ADD COLUMN procurement_type TINYINT COMMENT '采购类型：1-物资采购，2-工程采购，3-服务采购';
    END IF;

    -- 采购方式
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'procurement_method') THEN
        ALTER TABLE bid_project ADD COLUMN procurement_method TINYINT COMMENT '采购方式：1-公开招标，2-邀请招标，3-竞争性谈判，4-询价采购，5-单一来源';
    END IF;

    -- 评标方法
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'evaluation_method') THEN
        ALTER TABLE bid_project ADD COLUMN evaluation_method TINYINT COMMENT '评标方法：1-综合评分法，2-最低价中标法，3-性价比法';
    END IF;

    -- 保证金相关
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'bond_required') THEN
        ALTER TABLE bid_project ADD COLUMN bond_required TINYINT DEFAULT 0 COMMENT '是否需要保证金：0-否，1-是';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'bond_amount') THEN
        ALTER TABLE bid_project ADD COLUMN bond_amount DECIMAL(15,2) COMMENT '保证金金额';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'bond_deadline') THEN
        ALTER TABLE bid_project ADD COLUMN bond_deadline DATETIME COMMENT '保证金截止时间';
    END IF;

    -- 报价轮次
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'max_rounds') THEN
        ALTER TABLE bid_project ADD COLUMN max_rounds INT DEFAULT 3 COMMENT '最大报价轮次';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'current_round') THEN
        ALTER TABLE bid_project ADD COLUMN current_round INT DEFAULT 1 COMMENT '当前报价轮次';
    END IF;

    -- 分项投标
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'allow_partial_bid') THEN
        ALTER TABLE bid_project ADD COLUMN allow_partial_bid TINYINT DEFAULT 0 COMMENT '是否允许分项投标：0-否，1-是';
    END IF;

    -- 统计字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'invited_supplier_count') THEN
        ALTER TABLE bid_project ADD COLUMN invited_supplier_count INT DEFAULT 0 COMMENT '邀请供应商数量';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'submitted_supplier_count') THEN
        ALTER TABLE bid_project ADD COLUMN submitted_supplier_count INT DEFAULT 0 COMMENT '已投标供应商数量';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'lowest_bid_amount') THEN
        ALTER TABLE bid_project ADD COLUMN lowest_bid_amount DECIMAL(15,2) COMMENT '最低投标金额';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'highest_bid_amount') THEN
        ALTER TABLE bid_project ADD COLUMN highest_bid_amount DECIMAL(15,2) COMMENT '最高投标金额';
    END IF;

    -- 中标信息
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'winning_supplier_id') THEN
        ALTER TABLE bid_project ADD COLUMN winning_supplier_id BIGINT COMMENT '中标供应商ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'winning_amount') THEN
        ALTER TABLE bid_project ADD COLUMN winning_amount DECIMAL(15,2) COMMENT '中标金额';
    END IF;

    -- 交货相关
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'delivery_address') THEN
        ALTER TABLE bid_project ADD COLUMN delivery_address VARCHAR(500) COMMENT '交货地址';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'delivery_requirement') THEN
        ALTER TABLE bid_project ADD COLUMN delivery_requirement VARCHAR(1000) COMMENT '交货要求';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'payment_terms') THEN
        ALTER TABLE bid_project ADD COLUMN payment_terms VARCHAR(500) COMMENT '付款条件';
    END IF;

    -- 联系人
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contact_person') THEN
        ALTER TABLE bid_project ADD COLUMN contact_person VARCHAR(50) COMMENT '联系人';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contact_phone') THEN
        ALTER TABLE bid_project ADD COLUMN contact_phone VARCHAR(20) COMMENT '联系电话';
    END IF;

    -- 审批流程
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'flow_status') THEN
        ALTER TABLE bid_project ADD COLUMN flow_status TINYINT DEFAULT 0 COMMENT '审批状态：0-未提交，1-审批中，2-审批通过，3-审批驳回';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'flow_instance_id') THEN
        ALTER TABLE bid_project ADD COLUMN flow_instance_id VARCHAR(50) COMMENT '审批流程实例ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'org_id') THEN
        ALTER TABLE bid_project ADD COLUMN org_id BIGINT COMMENT '组织机构ID';
    END IF;
END$$
DELIMITER ;
CALL upgrade_bid_project();
DROP PROCEDURE IF EXISTS upgrade_bid_project;

-- ====================================
-- 4. 招标物料明细表
-- ====================================

DROP TABLE IF EXISTS bid_project_item;
CREATE TABLE IF NOT EXISTS bid_project_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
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
    KEY idx_project (project_id),
    KEY idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标物料明细表';

-- ====================================
-- 5. 招标文件表（增强版）
-- ====================================

DROP TABLE IF EXISTS bid_project_file;
CREATE TABLE IF NOT EXISTS bid_project_file (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名称',
    file_type VARCHAR(50) COMMENT '文件类型：1-招标文件，2-技术规格书，3-图纸，4-其他',
    file_url VARCHAR(500) NOT NULL COMMENT '文件URL',
    file_size BIGINT COMMENT '文件大小(字节)',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标文件表';

-- ====================================
-- 6. 邀请供应商表（增强版）
-- ====================================

DROP TABLE IF EXISTS bid_invite_supplier;
CREATE TABLE IF NOT EXISTS bid_invite_supplier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    invite_status TINYINT DEFAULT 0 COMMENT '邀请状态：0-待确认，1-已接受，2-已拒绝',
    invite_time DATETIME COMMENT '邀请时间',
    response_time DATETIME COMMENT '响应时间',
    is_submitted TINYINT DEFAULT 0 COMMENT '是否已投标：0-否，1-是',
    notify_sent TINYINT DEFAULT 0 COMMENT '是否已发送通知：0-否，1-是',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project (project_id),
    KEY idx_supplier (supplier_id),
    UNIQUE KEY uk_project_supplier (project_id, supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邀请供应商表';

-- ====================================
-- 7. 投标记录表（增强版）
-- ====================================

DROP TABLE IF EXISTS bid_tender;
CREATE TABLE IF NOT EXISTS bid_tender (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_code VARCHAR(50) COMMENT '投标编号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    tender_amount DECIMAL(15,2) COMMENT '投标金额',
    tender_files TEXT COMMENT '投标文件(JSON)',
    technical_files TEXT COMMENT '技术文件(JSON)',
    business_files TEXT COMMENT '商务文件(JSON)',
    bid_round INT DEFAULT 1 COMMENT '报价轮次',
    bond_status TINYINT DEFAULT 0 COMMENT '保证金状态：0-未缴纳，1-已缴纳，2-已退还，3-已没收',
    bond_amount DECIMAL(15,2) COMMENT '保证金金额',
    bond_time DATETIME COMMENT '保证金缴纳时间',
    bond_refund_time DATETIME COMMENT '保证金退还时间',
    validity_period INT COMMENT '投标有效期(天)',
    expire_date DATETIME COMMENT '投标截止日期',
    is_valid TINYINT DEFAULT 1 COMMENT '是否有效：0-废标，1-有效',
    invalid_reason VARCHAR(500) COMMENT '废标原因',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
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
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    KEY idx_project (project_id),
    KEY idx_supplier (supplier_id),
    KEY idx_status (tender_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投标记录表';

-- ====================================
-- 8. 投标明细表（分项报价）
-- ====================================

DROP TABLE IF EXISTS bid_tender_item;
CREATE TABLE IF NOT EXISTS bid_tender_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    project_item_id BIGINT COMMENT '招标物料明细ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(15,4) COMMENT '投标数量',
    unit_price DECIMAL(15,2) COMMENT '投标单价',
    total_price DECIMAL(15,2) COMMENT '投标总价',
    delivery_date DATE COMMENT '交货日期',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_tender (tender_id),
    KEY idx_project_item (project_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投标明细表';

-- ====================================
-- 9. 评标委员会表
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_committee;
CREATE TABLE IF NOT EXISTS bid_evaluation_committee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    user_id BIGINT NOT NULL COMMENT '评委用户ID',
    user_name VARCHAR(50) COMMENT '评委姓名',
    role_type TINYINT DEFAULT 1 COMMENT '角色类型：1-评委，2-组长',
    is_submitted TINYINT DEFAULT 0 COMMENT '是否已提交评分：0-否，1-是',
    submit_time DATETIME COMMENT '提交时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project (project_id),
    KEY idx_user (user_id),
    UNIQUE KEY uk_project_user (project_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标委员会表';

-- ====================================
-- 10. 评标标准表
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_criteria;
CREATE TABLE IF NOT EXISTS bid_evaluation_criteria (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    criteria_name VARCHAR(100) NOT NULL COMMENT '评审项名称',
    criteria_type TINYINT NOT NULL COMMENT '评审项类型：1-技术评审，2-商务评审',
    weight DECIMAL(5,2) NOT NULL COMMENT '权重(%)',
    max_score INT DEFAULT 100 COMMENT '满分',
    description VARCHAR(500) COMMENT '评审说明',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标标准表';

-- ====================================
-- 11. 评标评分表
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_score;
CREATE TABLE IF NOT EXISTS bid_evaluation_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    criteria_id BIGINT NOT NULL COMMENT '评标标准ID',
    evaluator_id BIGINT NOT NULL COMMENT '评委ID',
    score DECIMAL(5,2) NOT NULL COMMENT '得分',
    comment VARCHAR(500) COMMENT '评语',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    KEY idx_project (project_id),
    KEY idx_tender (tender_id),
    KEY idx_evaluator (evaluator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标评分表';

-- ====================================
-- 12. 评标结果表
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_result;
CREATE TABLE IF NOT EXISTS bid_evaluation_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    technical_score DECIMAL(5,2) COMMENT '技术得分',
    business_score DECIMAL(5,2) COMMENT '商务得分',
    total_score DECIMAL(5,2) COMMENT '综合得分',
    ranking INT COMMENT '排名',
    is_winner TINYINT DEFAULT 0 COMMENT '是否中标：0-否，1-是',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_project (project_id),
    KEY idx_tender (tender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标结果表';

-- ====================================
-- 13. 开标记录表
-- ====================================

DROP TABLE IF EXISTS bid_opening_record;
CREATE TABLE IF NOT EXISTS bid_opening_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    tender_amount DECIMAL(15,2) COMMENT '投标金额',
    opening_time DATETIME COMMENT '开标时间',
    opener VARCHAR(50) COMMENT '开标人',
    is_valid TINYINT DEFAULT 1 COMMENT '是否有效',
    invalid_reason VARCHAR(500) COMMENT '废标原因',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_project (project_id),
    KEY idx_tender (tender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开标记录表';

-- ====================================
-- 14. 定标记录表
-- ====================================

DROP TABLE IF EXISTS bid_award_record;
CREATE TABLE IF NOT EXISTS bid_award_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    supplier_id BIGINT NOT NULL COMMENT '中标供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    award_amount DECIMAL(15,2) COMMENT '中标金额',
    award_time DATETIME COMMENT '定标时间',
    awarder VARCHAR(50) COMMENT '定标人',
    notice_sent TINYINT DEFAULT 0 COMMENT '是否已发送中标通知书',
    notice_time DATETIME COMMENT '发送通知书时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_project (project_id),
    KEY idx_supplier (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定标记录表';

-- ====================================
-- 15. 报价轮次表
-- ====================================

DROP TABLE IF EXISTS bid_quotation_round;
CREATE TABLE IF NOT EXISTS bid_quotation_round (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    round_number INT NOT NULL COMMENT '轮次号',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '截止时间',
    round_status TINYINT DEFAULT 1 COMMENT '轮次状态：1-进行中，2-已结束',
    min_amount DECIMAL(15,2) COMMENT '本轮最低报价',
    max_amount DECIMAL(15,2) COMMENT '本轮最高报价',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报价轮次表';

-- ====================================
-- 16. 招标公告表
-- ====================================

DROP TABLE IF EXISTS bid_announcement;
CREATE TABLE IF NOT EXISTS bid_announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    announcement_type TINYINT NOT NULL COMMENT '公告类型：1-招标公告，2-中标公告，3-变更公告，4-结果公告',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    publish_time DATETIME COMMENT '发布时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-草稿，1-已发布',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project (project_id),
    KEY idx_type (announcement_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标公告表';

-- ====================================
-- 17. 历史价格表
-- ====================================

DROP TABLE IF EXISTS bid_history_price;
CREATE TABLE IF NOT EXISTS bid_history_price (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    project_id BIGINT COMMENT '招标项目ID',
    project_code VARCHAR(50) COMMENT '项目编号',
    unit_price DECIMAL(15,2) COMMENT '单价',
    quantity DECIMAL(15,4) COMMENT '数量',
    total_price DECIMAL(15,2) COMMENT '总价',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    transaction_date DATE COMMENT '成交日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_item_code (item_code),
    KEY idx_item_name (item_name),
    KEY idx_supplier (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='历史价格表';

-- ====================================
-- 18. 招标模板表
-- ====================================

DROP TABLE IF EXISTS bid_template;
CREATE TABLE IF NOT EXISTS bid_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_type TINYINT COMMENT '模板类型：1-招标文件模板，2-评标标准模板',
    content TEXT COMMENT '模板内容(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标模板表';

-- ====================================
-- 19. 采购订单表增强字段
-- ====================================

DROP PROCEDURE IF EXISTS upgrade_purchase_order;
DELIMITER $$
CREATE PROCEDURE upgrade_purchase_order()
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
CALL upgrade_purchase_order();
DROP PROCEDURE IF EXISTS upgrade_purchase_order;

-- ====================================
-- 20. 合同表增强字段
-- ====================================

DROP PROCEDURE IF EXISTS upgrade_contract;
DELIMITER $$
CREATE PROCEDURE upgrade_contract()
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
CALL upgrade_contract();
DROP PROCEDURE IF EXISTS upgrade_contract;

-- ====================================
-- 21. 权限菜单配置
-- ====================================

-- 添加采购寻源管理一级菜单（合并后的模块）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '采购寻源', 'procurement', 1, 0, 2, 'ShoppingCart', '/procurement', NULL, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement');

SET @procurement_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'procurement');

-- 添加寻源需求子菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '寻源需求', 'procurement:sourcing', 1, @procurement_menu_id, 1, 'Search', '/procurement/sourcing', 'procurement/sourcing/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:sourcing');

-- 添加招标管理子菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '招标管理', 'procurement:bidding', 1, @procurement_menu_id, 2, 'TrendCharts', '/procurement/bidding', 'procurement/bidding/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding');

-- 添加投标管理子菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '投标管理', 'procurement:tender', 1, @procurement_menu_id, 3, 'Edit', '/procurement/tender', 'procurement/tender/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:tender');

-- 添加合同管理子菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '合同管理', 'procurement:contract', 1, @procurement_menu_id, 4, 'Document', '/procurement/contract', 'procurement/contract/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:contract');

-- 添加采购订单子菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '采购订单', 'procurement:order', 1, @procurement_menu_id, 5, 'List', '/procurement/order', 'procurement/order/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:order');

-- 添加按钮权限
-- 寻源需求
SET @sourcing_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'procurement:sourcing');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '新增需求', 'procurement:sourcing:add', 2, @sourcing_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:sourcing:add');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '编辑需求', 'procurement:sourcing:edit', 2, @sourcing_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:sourcing:edit');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '删除需求', 'procurement:sourcing:remove', 2, @sourcing_menu_id, 3, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:sourcing:remove');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '提交审批', 'procurement:sourcing:submit', 2, @sourcing_menu_id, 4, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:sourcing:submit');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '转招标', 'procurement:sourcing:convert', 2, @sourcing_menu_id, 5, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:sourcing:convert');

-- 招标管理
SET @bidding_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'procurement:bidding');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '新增招标', 'procurement:bidding:add', 2, @bidding_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:add');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '编辑招标', 'procurement:bidding:edit', 2, @bidding_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:edit');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '删除招标', 'procurement:bidding:remove', 2, @bidding_menu_id, 3, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:remove');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '发布招标', 'procurement:bidding:publish', 2, @bidding_menu_id, 4, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:publish');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '开标', 'procurement:bidding:open', 2, @bidding_menu_id, 5, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:open');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '评标', 'procurement:bidding:evaluate', 2, @bidding_menu_id, 6, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:evaluate');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '定标', 'procurement:bidding:award', 2, @bidding_menu_id, 7, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:award');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '邀请供应商', 'procurement:bidding:invite', 2, @bidding_menu_id, 8, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:bidding:invite');

-- 投标管理
SET @tender_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'procurement:tender');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '投标', 'procurement:tender:submit', 2, @tender_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:tender:submit');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '撤回投标', 'procurement:tender:withdraw', 2, @tender_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:tender:withdraw');

-- 合同管理
SET @contract_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'procurement:contract');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '新增合同', 'procurement:contract:add', 2, @contract_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:contract:add');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '编辑合同', 'procurement:contract:edit', 2, @contract_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:contract:edit');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '删除合同', 'procurement:contract:remove', 2, @contract_menu_id, 3, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:contract:remove');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '审核合同', 'procurement:contract:audit', 2, @contract_menu_id, 4, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:contract:audit');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '签订合同', 'procurement:contract:sign', 2, @contract_menu_id, 5, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:contract:sign');

-- 采购订单
SET @order_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'procurement:order');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '新增订单', 'procurement:order:add', 2, @order_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:order:add');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '编辑订单', 'procurement:order:edit', 2, @order_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:order:edit');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '删除订单', 'procurement:order:remove', 2, @order_menu_id, 3, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:order:remove');
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '取消订单', 'procurement:order:cancel', 2, @order_menu_id, 4, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'procurement:order:cancel');

-- 给管理员角色分配新权限
SET @admin_role_id = (SELECT id FROM sys_role WHERE role_code = 'ADMIN');
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @admin_role_id, id FROM sys_permission WHERE permission_code LIKE 'procurement%'
AND @admin_role_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @admin_role_id AND permission_id = sys_permission.id);

-- 给采购经理角色分配权限
SET @pm_role_id = (SELECT id FROM sys_role WHERE role_code IN ('PURCHASE_MANAGER', 'PURCHASEMANAGER'));
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @pm_role_id, id FROM sys_permission WHERE permission_code LIKE 'procurement%'
AND @pm_role_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @pm_role_id AND permission_id = sys_permission.id);

-- 给采购员角色分配权限
SET @p_role_id = (SELECT id FROM sys_role WHERE role_code IN ('PURCHASER'));
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @p_role_id, id FROM sys_permission WHERE permission_code LIKE 'procurement%'
AND @p_role_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @p_role_id AND permission_id = sys_permission.id);

-- 给招标员角色分配权限
SET @bid_role_id = (SELECT id FROM sys_role WHERE role_code IN ('BIDDER'));
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @bid_role_id, id FROM sys_permission WHERE permission_code LIKE 'procurement:bidding%' OR permission_code LIKE 'procurement:sourcing%'
AND @bid_role_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @bid_role_id AND permission_id = sys_permission.id);

-- 给供应商管理员分配投标权限
SET @sa_role_id = (SELECT id FROM sys_role WHERE role_code IN ('SUPPLIER_ADMIN', 'SUPPLIERADMIN'));
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @sa_role_id, id FROM sys_permission WHERE permission_code LIKE 'procurement:tender%'
AND @sa_role_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @sa_role_id AND permission_id = sys_permission.id);

-- ====================================
-- 22. 部门表
-- ====================================

DROP TABLE IF EXISTS sys_dept;
CREATE TABLE IF NOT EXISTS sys_dept (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    dept_code VARCHAR(50) COMMENT '部门编码',
    leader VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 初始化部门数据
INSERT INTO sys_dept (id, parent_id, dept_name, dept_code, leader, sort) VALUES
(1, 0, '皇家小虎', 'HJXH', '总经理', 1),
(2, 1, '采购部', 'CGB', '采购经理', 1),
(3, 1, '财务部', 'CWB', '财务经理', 2),
(4, 1, '质量部', 'ZLB', '质量经理', 3),
(5, 1, '仓储部', 'CCB', '仓储经理', 4)
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name);

-- ====================================
-- 完成提示
-- ====================================

SET FOREIGN_KEY_CHECKS = 1;

SELECT '采购寻源模块合并升级完成（V4.0）！' AS message;
SELECT COUNT(*) AS new_table_count FROM information_schema.tables
WHERE table_schema = DATABASE()
AND table_name IN (
    'sourcing_request', 'sourcing_request_item',
    'bid_project_item', 'bid_project_file', 'bid_invite_supplier',
    'bid_tender', 'bid_tender_item', 'bid_evaluation_committee',
    'bid_evaluation_criteria', 'bid_evaluation_score', 'bid_evaluation_result',
    'bid_opening_record', 'bid_award_record', 'bid_quotation_round',
    'bid_announcement', 'bid_history_price', 'bid_template', 'sys_dept'
);
