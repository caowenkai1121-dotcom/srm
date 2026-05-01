SET NAMES utf8mb4;

-- ====================================
-- 招标管理模块升级SQL - 专业版 (安全版本)
-- 版本: v2.0
-- 日期: 2026-04-06
-- 说明: 使用IF NOT EXISTS避免重复创建错误
-- ====================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ====================================
-- 1. 招标项目表 - 增强字段
-- ====================================

-- 添加新字段（使用存储过程处理已存在的情况）
DROP PROCEDURE IF EXISTS add_column_if_exists;
DELIMITER $$
CREATE PROCEDURE add_column_if_exists()
BEGIN
    -- 招标项目表增强字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'procurement_type') THEN
        ALTER TABLE bid_project ADD COLUMN procurement_type TINYINT DEFAULT 1 COMMENT '采购类型：1-物资采购，2-工程采购，3-服务采购' AFTER bid_type;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'procurement_method') THEN
        ALTER TABLE bid_project ADD COLUMN procurement_method TINYINT DEFAULT 1 COMMENT '采购方式：1-公开招标，2-邀请招标，3-竞争性谈判，4-询价采购，5-单一来源' AFTER procurement_type;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'evaluation_method') THEN
        ALTER TABLE bid_project ADD COLUMN evaluation_method TINYINT DEFAULT 1 COMMENT '评标方法：1-综合评分法，2-最低价中标法，3-性价比法' AFTER procurement_method;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'bond_required') THEN
        ALTER TABLE bid_project ADD COLUMN bond_required TINYINT DEFAULT 0 COMMENT '是否需要保证金：0-否，1-是' AFTER evaluation_method;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'bond_amount') THEN
        ALTER TABLE bid_project ADD COLUMN bond_amount DECIMAL(15,2) COMMENT '保证金金额' AFTER bond_required;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'bond_deadline') THEN
        ALTER TABLE bid_project ADD COLUMN bond_deadline DATETIME COMMENT '保证金截止时间' AFTER bond_amount;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'max_rounds') THEN
        ALTER TABLE bid_project ADD COLUMN max_rounds INT DEFAULT 1 COMMENT '最大报价轮次' AFTER bond_deadline;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'current_round') THEN
        ALTER TABLE bid_project ADD COLUMN current_round INT DEFAULT 1 COMMENT '当前报价轮次' AFTER max_rounds;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'allow_partial_bid') THEN
        ALTER TABLE bid_project ADD COLUMN allow_partial_bid TINYINT DEFAULT 1 COMMENT '是否允许分项投标：0-否，1-是' AFTER current_round;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'delivery_address') THEN
        ALTER TABLE bid_project ADD COLUMN delivery_address VARCHAR(500) COMMENT '交货地址' AFTER allow_partial_bid;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'delivery_requirement') THEN
        ALTER TABLE bid_project ADD COLUMN delivery_requirement VARCHAR(1000) COMMENT '交货要求' AFTER delivery_address;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'payment_terms') THEN
        ALTER TABLE bid_project ADD COLUMN payment_terms VARCHAR(500) COMMENT '付款条件' AFTER delivery_requirement;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contact_person') THEN
        ALTER TABLE bid_project ADD COLUMN contact_person VARCHAR(50) COMMENT '联系人' AFTER payment_terms;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'contact_phone') THEN
        ALTER TABLE bid_project ADD COLUMN contact_phone VARCHAR(20) COMMENT '联系电话' AFTER contact_person;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'invited_supplier_count') THEN
        ALTER TABLE bid_project ADD COLUMN invited_supplier_count INT DEFAULT 0 COMMENT '邀请供应商数量' AFTER contact_phone;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'submitted_supplier_count') THEN
        ALTER TABLE bid_project ADD COLUMN submitted_supplier_count INT DEFAULT 0 COMMENT '已投标供应商数量' AFTER invited_supplier_count;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'lowest_bid_amount') THEN
        ALTER TABLE bid_project ADD COLUMN lowest_bid_amount DECIMAL(15,2) COMMENT '最低投标金额' AFTER submitted_supplier_count;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'highest_bid_amount') THEN
        ALTER TABLE bid_project ADD COLUMN highest_bid_amount DECIMAL(15,2) COMMENT '最高投标金额' AFTER lowest_bid_amount;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'winning_supplier_id') THEN
        ALTER TABLE bid_project ADD COLUMN winning_supplier_id BIGINT COMMENT '中标供应商ID' AFTER highest_bid_amount;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'winning_amount') THEN
        ALTER TABLE bid_project ADD COLUMN winning_amount DECIMAL(15,2) COMMENT '中标金额' AFTER winning_supplier_id;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'flow_status') THEN
        ALTER TABLE bid_project ADD COLUMN flow_status TINYINT DEFAULT 0 COMMENT '审批状态：0-未提交，1-审批中，2-审批通过，3-审批驳回' AFTER winning_amount;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'flow_instance_id') THEN
        ALTER TABLE bid_project ADD COLUMN flow_instance_id VARCHAR(50) COMMENT '审批流程实例ID' AFTER flow_status;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_project' AND column_name = 'org_id') THEN
        ALTER TABLE bid_project ADD COLUMN org_id BIGINT COMMENT '组织机构ID' AFTER flow_instance_id;
    END IF;
END$$
DELIMITER ;
CALL add_column_if_exists();
DROP PROCEDURE IF EXISTS add_column_if_exists;

-- ====================================
-- 2. 投标记录表 - 增强字段
-- ====================================

DROP PROCEDURE IF EXISTS add_tender_columns;
DELIMITER $$
CREATE PROCEDURE add_tender_columns()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'tender_code') THEN
        ALTER TABLE bid_tender ADD COLUMN tender_code VARCHAR(50) COMMENT '投标编号' AFTER project_id;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'tender_files') THEN
        ALTER TABLE bid_tender ADD COLUMN tender_files TEXT COMMENT '投标文件(JSON)' AFTER tender_amount;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'technical_files') THEN
        ALTER TABLE bid_tender ADD COLUMN technical_files TEXT COMMENT '技术文件(JSON)' AFTER tender_files;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'business_files') THEN
        ALTER TABLE bid_tender ADD COLUMN business_files TEXT COMMENT '商务文件(JSON)' AFTER technical_files;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'bid_round') THEN
        ALTER TABLE bid_tender ADD COLUMN bid_round INT DEFAULT 1 COMMENT '报价轮次' AFTER business_files;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'bond_status') THEN
        ALTER TABLE bid_tender ADD COLUMN bond_status TINYINT DEFAULT 0 COMMENT '保证金状态：0-未缴纳，1-已缴纳，2-已退还，3-已没收' AFTER bid_round;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'bond_amount') THEN
        ALTER TABLE bid_tender ADD COLUMN bond_amount DECIMAL(15,2) COMMENT '保证金金额' AFTER bond_status;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'bond_time') THEN
        ALTER TABLE bid_tender ADD COLUMN bond_time DATETIME COMMENT '保证金缴纳时间' AFTER bond_amount;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'bond_refund_time') THEN
        ALTER TABLE bid_tender ADD COLUMN bond_refund_time DATETIME COMMENT '保证金退还时间' AFTER bond_time;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'validity_period') THEN
        ALTER TABLE bid_tender ADD COLUMN validity_period INT DEFAULT 90 COMMENT '投标有效期(天)' AFTER bond_refund_time;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'expire_date') THEN
        ALTER TABLE bid_tender ADD COLUMN expire_date DATE COMMENT '投标截止日期' AFTER validity_period;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'is_valid') THEN
        ALTER TABLE bid_tender ADD COLUMN is_valid TINYINT DEFAULT 1 COMMENT '是否有效：0-废标，1-有效' AFTER expire_date;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'invalid_reason') THEN
        ALTER TABLE bid_tender ADD COLUMN invalid_reason VARCHAR(500) COMMENT '废标原因' AFTER is_valid;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'contact_person') THEN
        ALTER TABLE bid_tender ADD COLUMN contact_person VARCHAR(50) COMMENT '联系人' AFTER invalid_reason;
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'bid_tender' AND column_name = 'contact_phone') THEN
        ALTER TABLE bid_tender ADD COLUMN contact_phone VARCHAR(20) COMMENT '联系电话' AFTER contact_person;
    END IF;
END$$
DELIMITER ;
CALL add_tender_columns();
DROP PROCEDURE IF EXISTS add_tender_columns;

-- ====================================
-- 3. 招标物料明细表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_project_item;
CREATE TABLE bid_project_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(15,4) NOT NULL COMMENT '采购数量',
    estimated_price DECIMAL(15,2) COMMENT '预估单价',
    estimated_amount DECIMAL(15,2) COMMENT '预估金额',
    delivery_date DATE COMMENT '要求交货日期',
    quality_requirement VARCHAR(1000) COMMENT '质量要求',
    technical_params TEXT COMMENT '技术参数',
    remark VARCHAR(500) COMMENT '备注',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project_id (project_id),
    KEY idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标物料明细表';

-- ====================================
-- 4. 招标文件表
-- ====================================

DROP TABLE IF EXISTS bid_project_file;
CREATE TABLE bid_project_file (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    file_type TINYINT NOT NULL COMMENT '文件类型：1-招标文件，2-技术规范，3-图纸，4-其他附件',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名称',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_ext VARCHAR(20) COMMENT '文件扩展名',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    upload_user VARCHAR(50) COMMENT '上传人',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    is_public TINYINT DEFAULT 1 COMMENT '是否公开：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标文件表';

-- ====================================
-- 5. 招标邀请供应商表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_invite_supplier;
CREATE TABLE bid_invite_supplier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    invite_status TINYINT DEFAULT 0 COMMENT '邀请状态：0-待发送，1-已发送，2-已接受，3-已拒绝',
    invite_time DATETIME COMMENT '邀请时间',
    accept_time DATETIME COMMENT '接受时间',
    refuse_reason VARCHAR(500) COMMENT '拒绝原因',
    is_bid TINYINT DEFAULT 0 COMMENT '是否投标：0-否，1-是',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    UNIQUE KEY uk_project_supplier (project_id, supplier_id),
    KEY idx_project_id (project_id),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标邀请供应商表';

-- ====================================
-- 6. 投标物料明细表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_tender_item;
CREATE TABLE bid_tender_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    project_item_id BIGINT NOT NULL COMMENT '招标物料明细ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(15,4) COMMENT '投标数量',
    unit_price DECIMAL(15,2) COMMENT '投标单价',
    amount DECIMAL(15,2) COMMENT '投标金额',
    tax_rate DECIMAL(5,2) COMMENT '税率(%)',
    tax_amount DECIMAL(15,2) COMMENT '税额',
    total_amount DECIMAL(15,2) COMMENT '价税合计',
    delivery_date DATE COMMENT '承诺交货日期',
    delivery_days INT COMMENT '承诺交货天数',
    brand VARCHAR(100) COMMENT '品牌',
    origin VARCHAR(100) COMMENT '产地',
    quality_commitment VARCHAR(500) COMMENT '质量承诺',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_tender_id (tender_id),
    KEY idx_project_id (project_id),
    KEY idx_project_item_id (project_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投标物料明细表';

-- ====================================
-- 7. 评标委员会表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_committee;
CREATE TABLE bid_evaluation_committee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    user_id BIGINT NOT NULL COMMENT '评委用户ID',
    user_name VARCHAR(50) COMMENT '评委姓名',
    department VARCHAR(100) COMMENT '所属部门',
    role_type TINYINT DEFAULT 1 COMMENT '评委角色：1-普通评委，2-组长，3-监督员',
    expertise VARCHAR(200) COMMENT '专业领域',
    is_evaluated TINYINT DEFAULT 0 COMMENT '是否已评标：0-否，1-是',
    evaluate_time DATETIME COMMENT '评标时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    UNIQUE KEY uk_project_user (project_id, user_id),
    KEY idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标委员会表';

-- ====================================
-- 8. 评标标准表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_criteria;
CREATE TABLE bid_evaluation_criteria (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    criteria_type TINYINT NOT NULL COMMENT '评审类型：1-技术评审，2-商务评审，3-价格评审',
    criteria_name VARCHAR(100) NOT NULL COMMENT '评审项名称',
    criteria_desc VARCHAR(500) COMMENT '评审项说明',
    max_score DECIMAL(5,2) NOT NULL COMMENT '满分分值',
    weight DECIMAL(5,2) DEFAULT 1 COMMENT '权重(%)',
    scoring_rule VARCHAR(500) COMMENT '评分规则',
    scoring_method TINYINT DEFAULT 1 COMMENT '评分方式：1-手动打分，2-公式计算',
    formula VARCHAR(200) COMMENT '计算公式',
    sort INT DEFAULT 0 COMMENT '排序号',
    is_required TINYINT DEFAULT 1 COMMENT '是否必评：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project_id (project_id),
    KEY idx_criteria_type (criteria_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标标准表';

-- ====================================
-- 9. 评标打分表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_score;
CREATE TABLE bid_evaluation_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    criteria_id BIGINT NOT NULL COMMENT '评标标准ID',
    evaluator_id BIGINT NOT NULL COMMENT '评委ID',
    score DECIMAL(5,2) COMMENT '得分',
    score_reason VARCHAR(500) COMMENT '评分理由',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_tender_criteria_evaluator (tender_id, criteria_id, evaluator_id),
    KEY idx_project_id (project_id),
    KEY idx_tender_id (tender_id),
    KEY idx_evaluator_id (evaluator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标打分表';

-- ====================================
-- 10. 评标结果汇总表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_evaluation_result;
CREATE TABLE bid_evaluation_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    technical_score DECIMAL(5,2) COMMENT '技术得分',
    business_score DECIMAL(5,2) COMMENT '商务得分',
    price_score DECIMAL(5,2) COMMENT '价格得分',
    total_score DECIMAL(5,2) COMMENT '综合得分',
    ranking INT COMMENT '排名',
    is_recommend TINYINT DEFAULT 0 COMMENT '是否推荐中标：0-否，1-是',
    recommend_reason VARCHAR(500) COMMENT '推荐理由',
    evaluator_count INT COMMENT '评委人数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_project_tender (project_id, tender_id),
    KEY idx_project_id (project_id),
    KEY idx_ranking (project_id, ranking)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标结果汇总表';

-- ====================================
-- 11. 招标公告表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_announcement;
CREATE TABLE bid_announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    announcement_type TINYINT NOT NULL COMMENT '公告类型：1-招标公告，2-更正公告，3-中标公告，4-废标公告',
    announcement_title VARCHAR(200) NOT NULL COMMENT '公告标题',
    announcement_content TEXT COMMENT '公告内容',
    publish_time DATETIME COMMENT '发布时间',
    publish_status TINYINT DEFAULT 0 COMMENT '发布状态：0-草稿，1-已发布',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    files TEXT COMMENT '附件(JSON)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project_id (project_id),
    KEY idx_type (announcement_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标公告表';

-- ====================================
-- 12. 开标记录表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_opening_record;
CREATE TABLE bid_opening_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    tender_amount DECIMAL(15,2) COMMENT '投标金额',
    open_time DATETIME COMMENT '开标时间',
    open_user VARCHAR(50) COMMENT '开标人',
    is_valid TINYINT DEFAULT 1 COMMENT '是否有效：0-废标，1-有效',
    invalid_reason VARCHAR(500) COMMENT '废标原因',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_project_id (project_id),
    KEY idx_tender_id (tender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开标记录表';

-- ====================================
-- 13. 定标记录表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_award_record;
CREATE TABLE bid_award_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    supplier_id BIGINT NOT NULL COMMENT '中标供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    award_amount DECIMAL(15,2) COMMENT '中标金额',
    award_date DATE COMMENT '定标日期',
    award_method TINYINT DEFAULT 1 COMMENT '定标方式：1-综合评分法，2-最低价中标，3-手工定标',
    award_reason VARCHAR(500) COMMENT '定标理由',
    contract_id BIGINT COMMENT '关联合同ID',
    notice_sent TINYINT DEFAULT 0 COMMENT '中标通知书是否发送：0-否，1-是',
    notice_send_time DATETIME COMMENT '通知书发送时间',
    bond_refund_status TINYINT DEFAULT 0 COMMENT '保证金退还状态：0-未退还，1-已退还',
    bond_refund_time DATETIME COMMENT '保证金退还时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    UNIQUE KEY uk_project (project_id),
    KEY idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定标记录表';

-- ====================================
-- 14. 报价轮次表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_quotation_round;
CREATE TABLE bid_quotation_round (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    round_num INT NOT NULL COMMENT '轮次号',
    round_name VARCHAR(100) COMMENT '轮次名称',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '截止时间',
    round_status TINYINT DEFAULT 0 COMMENT '轮次状态：0-未开始，1-进行中，2-已结束',
    supplier_count INT COMMENT '参与供应商数',
    lowest_amount DECIMAL(15,2) COMMENT '本轮最低报价',
    highest_amount DECIMAL(15,2) COMMENT '本轮最高报价',
    average_amount DECIMAL(15,2) COMMENT '本轮平均报价',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_project_id (project_id),
    UNIQUE KEY uk_project_round (project_id, round_num)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报价轮次表';

-- ====================================
-- 15. 招标审批记录表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_approval_record;
CREATE TABLE bid_approval_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    approval_type TINYINT NOT NULL COMMENT '审批类型：1-立项审批，2-定标审批，3-废标审批',
    approval_node VARCHAR(100) COMMENT '审批节点',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approval_status TINYINT DEFAULT 0 COMMENT '审批状态：0-待审批，1-审批通过，2-审批驳回',
    approval_time DATETIME COMMENT '审批时间',
    approval_opinion VARCHAR(500) COMMENT '审批意见',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_project_id (project_id),
    KEY idx_approver_id (approver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标审批记录表';

-- ====================================
-- 16. 招标模板表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_template;
CREATE TABLE bid_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_type TINYINT COMMENT '模板类型：1-物资采购，2-工程采购，3-服务采购',
    bid_type TINYINT COMMENT '招标类型',
    evaluation_method TINYINT COMMENT '评标方法',
    description VARCHAR(500) COMMENT '模板描述',
    content TEXT COMMENT '模板内容(JSON)',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认模板：0-否，1-是',
    use_count INT DEFAULT 0 COMMENT '使用次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    KEY idx_template_type (template_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标模板表';

-- ====================================
-- 17. 招标历史价格表（新增）
-- ====================================

DROP TABLE IF EXISTS bid_history_price;
CREATE TABLE bid_history_price (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_code VARCHAR(50) COMMENT '物料编码',
    item_name VARCHAR(200) COMMENT '物料名称',
    specification VARCHAR(500) COMMENT '规格型号',
    project_id BIGINT COMMENT '招标项目ID',
    project_name VARCHAR(200) COMMENT '项目名称',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    winning_price DECIMAL(15,2) COMMENT '中标单价',
    winning_date DATE COMMENT '中标日期',
    quantity DECIMAL(15,4) COMMENT '采购数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_item_code (item_code),
    KEY idx_item_name (item_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标历史价格表';

-- ====================================
-- 初始化数据
-- ====================================

-- 初始化招标模板
INSERT INTO bid_template (template_name, template_type, bid_type, evaluation_method, description, is_default) VALUES
('物资采购招标模板', 1, 1, 1, '适用于物资类公开招标项目', 1),
('工程采购招标模板', 2, 1, 1, '适用于工程类公开招标项目', 0),
('服务采购招标模板', 3, 1, 1, '适用于服务类公开招标项目', 0),
('询价采购模板', 1, 4, 2, '适用于询价采购项目', 0);

-- ====================================
-- 权限配置
-- ====================================

-- 添加招标管理相关权限（如果不存在）
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '招标管理', 'bidding', 1, 0, 3, 'document', '/bidding', NULL, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding');

SET @bidding_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'bidding');

-- 添加子菜单
INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '招标项目', 'bidding:project', 1, @bidding_menu_id, 1, 'list', '/bidding/project', 'bidding/project/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '招标公告', 'bidding:announcement', 1, @bidding_menu_id, 2, 'notification', '/bidding/announcement', 'bidding/announcement/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:announcement');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '开标管理', 'bidding:opening', 1, @bidding_menu_id, 3, 'unlock', '/bidding/opening', 'bidding/opening/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:opening');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '评标管理', 'bidding:evaluation', 1, @bidding_menu_id, 4, 'star', '/bidding/evaluation', 'bidding/evaluation/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:evaluation');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '定标管理', 'bidding:award', 1, @bidding_menu_id, 5, 'check', '/bidding/award', 'bidding/award/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:award');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '招标模板', 'bidding:template', 1, @bidding_menu_id, 6, 'document-copy', '/bidding/template', 'bidding/template/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:template');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, icon, path, component, status)
SELECT '历史价格', 'bidding:history', 1, @bidding_menu_id, 7, 'time-range', '/bidding/history', 'bidding/history/index', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:history');

-- 添加按钮权限
SET @project_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'bidding:project');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '新增招标', 'bidding:project:add', 2, @project_menu_id, 1, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:add');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '编辑招标', 'bidding:project:edit', 2, @project_menu_id, 2, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:edit');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '删除招标', 'bidding:project:remove', 2, @project_menu_id, 3, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:remove');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '发布招标', 'bidding:project:publish', 2, @project_menu_id, 4, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:publish');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '撤销招标', 'bidding:project:revoke', 2, @project_menu_id, 5, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:revoke');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '邀请供应商', 'bidding:project:invite', 2, @project_menu_id, 6, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:invite');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '查看投标', 'bidding:project:view-bid', 2, @project_menu_id, 7, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:view-bid');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '开标', 'bidding:project:open', 2, @project_menu_id, 8, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:open');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '评标', 'bidding:project:evaluate', 2, @project_menu_id, 9, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:evaluate');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '定标', 'bidding:project:award', 2, @project_menu_id, 10, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:award');

INSERT INTO sys_permission (permission_name, permission_code, permission_type, parent_id, sort, status)
SELECT '废标', 'bidding:project:abort', 2, @project_menu_id, 11, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'bidding:project:abort');

-- 给采购经理角色分配权限（如果存在）
SET @role_purchasemanager = (SELECT id FROM sys_role WHERE role_code = 'PURCHASEMANAGER' OR role_code = 'purchasemanager');
-- 给招标员角色分配权限
SET @role_bidder = (SELECT id FROM sys_role WHERE role_code = 'BIDDER' OR role_code = 'bidder');

-- 为采购经理分配权限（如果角色存在）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @role_purchasemanager, id FROM sys_permission WHERE permission_code LIKE 'bidding%'
AND @role_purchasemanager IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @role_purchasemanager AND permission_id = sys_permission.id);

-- 为招标员分配权限（如果角色存在）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT @role_bidder, id FROM sys_permission WHERE permission_code LIKE 'bidding%'
AND @role_bidder IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = @role_bidder AND permission_id = sys_permission.id);

-- ====================================
-- 索引优化（忽略已存在的错误）
-- ====================================

-- 创建索引（如果不存在则创建）
CREATE INDEX idx_project_status ON bid_project(project_status, deleted);
CREATE INDEX idx_project_time ON bid_project(bid_start_time, bid_end_time);
CREATE INDEX idx_tender_supplier_status ON bid_tender(supplier_id, tender_status);
CREATE INDEX idx_evaluation_score_tender ON bid_evaluation_score(tender_id, criteria_id);

SET FOREIGN_KEY_CHECKS = 1;

-- 完成提示
SELECT '招标管理模块数据库升级完成！' AS message;
SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name LIKE 'bid_%';
