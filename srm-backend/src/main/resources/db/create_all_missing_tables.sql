SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- SRM System: Create All Missing Tables
-- Generated from entity @TableName annotations
-- ============================================

-- ============================================
-- Part 1: Finance Module (4 tables)
-- ============================================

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

-- ============================================
-- Part 2: Sourcing Module (11 tables)
-- ============================================

CREATE TABLE IF NOT EXISTS sourcing_inquiry (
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

CREATE TABLE IF NOT EXISTS sourcing_inquiry_item (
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

CREATE TABLE IF NOT EXISTS sourcing_inquiry_supplier (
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

CREATE TABLE IF NOT EXISTS sourcing_quote (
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

CREATE TABLE IF NOT EXISTS sourcing_quote_item (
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

CREATE TABLE IF NOT EXISTS sourcing_comparison (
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

CREATE TABLE IF NOT EXISTS sourcing_approval_record (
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

CREATE TABLE IF NOT EXISTS sourcing_approval_flow (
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

CREATE TABLE IF NOT EXISTS sourcing_approval_node (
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

CREATE TABLE IF NOT EXISTS sourcing_template (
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

CREATE TABLE IF NOT EXISTS sourcing_history_price (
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

-- ============================================
-- Part 3: Bid Module (11 tables)
-- ============================================

CREATE TABLE IF NOT EXISTS bid_announcement (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    announcement_type TINYINT NOT NULL COMMENT '公告类型：1-招标公告，2-中标公告，3-变更公告，4-结果公告',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    publish_time DATETIME DEFAULT NULL COMMENT '发布时间',
    status TINYINT DEFAULT '0' COMMENT '状态：0-草稿，1-已发布',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_project (project_id),
    KEY idx_type (announcement_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标公告表';

CREATE TABLE IF NOT EXISTS bid_award_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    supplier_id BIGINT NOT NULL COMMENT '中标供应商ID',
    supplier_name VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    award_amount DECIMAL(15,2) DEFAULT NULL COMMENT '中标金额',
    award_time DATETIME DEFAULT NULL COMMENT '定标时间',
    awarder VARCHAR(50) DEFAULT NULL COMMENT '定标人',
    notice_sent TINYINT DEFAULT '0' COMMENT '是否已发送中标通知书',
    notice_time DATETIME DEFAULT NULL COMMENT '发送通知书时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    PRIMARY KEY (id),
    KEY idx_project (project_id),
    KEY idx_supplier (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定标记录表';

CREATE TABLE IF NOT EXISTS bid_evaluation_committee (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    user_id BIGINT NOT NULL COMMENT '评委用户ID',
    user_name VARCHAR(50) DEFAULT NULL COMMENT '评委姓名',
    role_type TINYINT DEFAULT '1' COMMENT '角色类型：1-评委，2-组长',
    is_submitted TINYINT DEFAULT '0' COMMENT '是否已提交评分：0-否，1-是',
    submit_time DATETIME DEFAULT NULL COMMENT '提交时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_project_user (project_id, user_id),
    KEY idx_project (project_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标委员会表';

CREATE TABLE IF NOT EXISTS bid_evaluation_criteria (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    criteria_name VARCHAR(100) NOT NULL COMMENT '评审项名称',
    criteria_type TINYINT NOT NULL COMMENT '评审项类型：1-技术评审，2-商务评审',
    weight DECIMAL(5,2) NOT NULL COMMENT '权重(%)',
    max_score INT DEFAULT '100' COMMENT '满分',
    description VARCHAR(500) DEFAULT NULL COMMENT '评审说明',
    sort INT DEFAULT '0' COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标标准表';

CREATE TABLE IF NOT EXISTS bid_evaluation_result (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    technical_score DECIMAL(5,2) DEFAULT NULL COMMENT '技术得分',
    business_score DECIMAL(5,2) DEFAULT NULL COMMENT '商务得分',
    total_score DECIMAL(5,2) DEFAULT NULL COMMENT '综合得分',
    ranking INT DEFAULT NULL COMMENT '排名',
    is_winner TINYINT DEFAULT '0' COMMENT '是否中标：0-否，1-是',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    PRIMARY KEY (id),
    KEY idx_project (project_id),
    KEY idx_tender (tender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标结果表';

CREATE TABLE IF NOT EXISTS bid_evaluation_score (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    criteria_id BIGINT NOT NULL COMMENT '评标标准ID',
    evaluator_id BIGINT NOT NULL COMMENT '评委ID',
    score DECIMAL(5,2) NOT NULL COMMENT '得分',
    comment VARCHAR(500) DEFAULT NULL COMMENT '评语',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_project (project_id),
    KEY idx_tender (tender_id),
    KEY idx_evaluator (evaluator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评标评分表';

CREATE TABLE IF NOT EXISTS bid_history_price (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    item_code VARCHAR(50) DEFAULT NULL COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) DEFAULT NULL COMMENT '规格型号',
    supplier_id BIGINT DEFAULT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    project_id BIGINT DEFAULT NULL COMMENT '招标项目ID',
    project_code VARCHAR(50) DEFAULT NULL COMMENT '项目编号',
    unit_price DECIMAL(15,2) DEFAULT NULL COMMENT '单价',
    quantity DECIMAL(15,4) DEFAULT NULL COMMENT '数量',
    total_price DECIMAL(15,2) DEFAULT NULL COMMENT '总价',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    transaction_date DATE DEFAULT NULL COMMENT '成交日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_item_code (item_code),
    KEY idx_item_name (item_name),
    KEY idx_supplier (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='历史价格表(招标)';

CREATE TABLE IF NOT EXISTS bid_invite_supplier (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    invite_status TINYINT DEFAULT '0' COMMENT '邀请状态：0-待确认，1-已接受，2-已拒绝',
    invite_time DATETIME DEFAULT NULL COMMENT '邀请时间',
    response_time DATETIME DEFAULT NULL COMMENT '响应时间',
    is_submitted TINYINT DEFAULT '0' COMMENT '是否已投标：0-否，1-是',
    notify_sent TINYINT DEFAULT '0' COMMENT '是否已发送通知：0-否，1-是',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_project_supplier (project_id, supplier_id),
    KEY idx_project (project_id),
    KEY idx_supplier (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邀请供应商表(招标)';

CREATE TABLE IF NOT EXISTS bid_opening_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    tender_amount DECIMAL(15,2) DEFAULT NULL COMMENT '投标金额',
    opening_time DATETIME DEFAULT NULL COMMENT '开标时间',
    opener VARCHAR(50) DEFAULT NULL COMMENT '开标人',
    is_valid TINYINT DEFAULT '1' COMMENT '是否有效',
    invalid_reason VARCHAR(500) DEFAULT NULL COMMENT '废标原因',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    PRIMARY KEY (id),
    KEY idx_project (project_id),
    KEY idx_tender (tender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开标记录表';

CREATE TABLE IF NOT EXISTS bid_quotation_round (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '招标项目ID',
    round_number INT NOT NULL COMMENT '轮次号',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '截止时间',
    round_status TINYINT DEFAULT '1' COMMENT '轮次状态：1-进行中，2-已结束',
    min_amount DECIMAL(15,2) DEFAULT NULL COMMENT '本轮最低报价',
    max_amount DECIMAL(15,2) DEFAULT NULL COMMENT '本轮最高报价',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    PRIMARY KEY (id),
    KEY idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报价轮次表';

CREATE TABLE IF NOT EXISTS bid_tender_item (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    tender_id BIGINT NOT NULL COMMENT '投标记录ID',
    project_item_id BIGINT DEFAULT NULL COMMENT '招标物料明细ID',
    item_code VARCHAR(50) DEFAULT NULL COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    specification VARCHAR(500) DEFAULT NULL COMMENT '规格型号',
    unit VARCHAR(20) DEFAULT NULL COMMENT '计量单位',
    quantity DECIMAL(15,4) DEFAULT NULL COMMENT '投标数量',
    unit_price DECIMAL(15,2) DEFAULT NULL COMMENT '投标单价',
    total_price DECIMAL(15,2) DEFAULT NULL COMMENT '投标总价',
    delivery_date DATE DEFAULT NULL COMMENT '交货日期',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    deleted TINYINT DEFAULT '0' COMMENT '删除标记',
    PRIMARY KEY (id),
    KEY idx_tender (tender_id),
    KEY idx_project_item (project_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投标明细表';

-- ============================================
-- Part 4: Quality Module (7 tables) - generated from entity classes
-- ============================================

CREATE TABLE IF NOT EXISTS quality_incoming_inspection (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    inspection_code VARCHAR(50) COMMENT '检验单编号',
    order_id BIGINT COMMENT '采购订单ID',
    order_item_id BIGINT COMMENT '采购订单明细ID',
    supplier_id BIGINT COMMENT '供应商ID',
    material_id BIGINT COMMENT '物料ID',
    batch_no VARCHAR(100) COMMENT '批次号',
    quantity DECIMAL(18,4) COMMENT '来料数量',
    sample_quantity DECIMAL(18,4) COMMENT '抽样数量',
    inspection_type INT COMMENT '检验类型：1-正常检验，2-加严检验，3-放宽检验',
    sampling_plan_id BIGINT COMMENT '抽样方案ID',
    inspection_result INT COMMENT '检验结果：1-合格，2-不合格，3-让步接收，4-待检',
    inspector VARCHAR(50) COMMENT '检验员',
    inspection_time DATETIME COMMENT '检验时间',
    reviewer VARCHAR(50) COMMENT '审核人',
    review_time DATETIME COMMENT '审核时间',
    status INT DEFAULT 0 COMMENT '状态：0-待检，1-检验中，2-待审核，3-已完成',
    defect_quantity DECIMAL(18,4) COMMENT '不良数量',
    defect_rate DECIMAL(5,2) COMMENT '不良率',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_order (order_id),
    INDEX idx_supplier (supplier_id),
    INDEX idx_inspection_code (inspection_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='来料检验表';

CREATE TABLE IF NOT EXISTS quality_incoming_inspection_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    inspection_id BIGINT COMMENT '来料检验ID',
    item_config_id BIGINT COMMENT '检验项目配置ID',
    item_name VARCHAR(200) COMMENT '检验项目名称',
    standard_value VARCHAR(100) COMMENT '标准值',
    upper_limit VARCHAR(100) COMMENT '上限值',
    lower_limit VARCHAR(100) COMMENT '下限值',
    actual_value1 VARCHAR(100) COMMENT '实测值1',
    actual_value2 VARCHAR(100) COMMENT '实测值2',
    actual_value3 VARCHAR(100) COMMENT '实测值3',
    actual_value4 VARCHAR(100) COMMENT '实测值4',
    actual_value5 VARCHAR(100) COMMENT '实测值5',
    defect_count INT DEFAULT 0 COMMENT '不良数量',
    result INT COMMENT '检验结果：1-合格，2-不合格',
    defect_level INT COMMENT '不合格等级：1-轻微，2-一般，3-严重，4-致命',
    defect_description VARCHAR(500) COMMENT '异常描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_inspection (inspection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='来料检验明细表';

CREATE TABLE IF NOT EXISTS quality_inspection_item_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    item_code VARCHAR(50) COMMENT '项目编码',
    item_name VARCHAR(200) COMMENT '项目名称',
    category_id BIGINT COMMENT '品类ID',
    item_type INT COMMENT '检验类型：1-外观检验，2-尺寸检验，3-功能检验，4-性能检验，5-化学检验，6-其他',
    inspection_method VARCHAR(500) COMMENT '检验方法',
    inspection_equipment VARCHAR(500) COMMENT '检测设备',
    standard_value VARCHAR(100) COMMENT '标准值',
    upper_limit VARCHAR(100) COMMENT '上限值',
    lower_limit VARCHAR(100) COMMENT '下限值',
    unit VARCHAR(20) COMMENT '计量单位',
    frequency INT COMMENT '检验频次：1-全检，2-抽检',
    is_key INT DEFAULT 0 COMMENT '是否关键检验项：0-否，1-是',
    aql DECIMAL(5,2) COMMENT 'AQL值',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_category (category_id),
    INDEX idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验项目配置表';

CREATE TABLE IF NOT EXISTS quality_judgment_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    rule_code VARCHAR(50) COMMENT '规则编码',
    rule_name VARCHAR(200) COMMENT '规则名称',
    category_id BIGINT COMMENT '品类ID',
    item_config_id BIGINT COMMENT '检验项目配置ID',
    judgment_type INT COMMENT '判定类型：1-数值判定，2-文本判定，3-外观判定',
    `condition` INT COMMENT '判定条件：1-等于，2-不等于，3-大于，4-大于等于，5-小于，6-小于等于，7-范围内，8-范围外',
    standard_value VARCHAR(100) COMMENT '标准值',
    tolerance_upper VARCHAR(100) COMMENT '允差上限',
    tolerance_lower VARCHAR(100) COMMENT '允差下限',
    defect_level INT COMMENT '不合格等级：1-轻微，2-一般，3-严重，4-致命',
    handling_method INT COMMENT '处理方式：1-退货，2-换货，3-返工，4-特采，5-报废',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_category (category_id),
    INDEX idx_item_config (item_config_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='判定规则表';

CREATE TABLE IF NOT EXISTS quality_non_conformance_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    report_code VARCHAR(50) COMMENT '报告编号',
    inspection_id BIGINT COMMENT '来料检验ID',
    supplier_id BIGINT COMMENT '供应商ID',
    batch_no VARCHAR(100) COMMENT '批次号',
    defect_description VARCHAR(500) COMMENT '不良描述',
    defect_quantity DECIMAL(18,4) COMMENT '不良数量',
    defect_rate DECIMAL(5,2) COMMENT '不良率',
    defect_level INT COMMENT '不合格等级：1-轻微，2-一般，3-严重，4-致命',
    d1_problem TEXT COMMENT 'D1-问题描述',
    d2_team TEXT COMMENT 'D2-问题描述团队成员',
    d3_containment TEXT COMMENT 'D3-临时措施',
    d4_root_cause TEXT COMMENT 'D4-根本原因',
    d5_permanent_action TEXT COMMENT 'D5-永久对策',
    d6_implementation TEXT COMMENT 'D6-措施实施',
    d7_prevention TEXT COMMENT 'D7-预防措施',
    d8_congratulation TEXT COMMENT 'D8-表彰总结',
    handling_method INT COMMENT '处理方式：1-退货，2-换货，3-返工，4-特采，5-报废',
    handling_quantity DECIMAL(18,4) COMMENT '处理数量',
    status INT DEFAULT 0 COMMENT '状态：0-待分配，1-分析中，2-待审核，3-实施中，4-验证中，5-已完成，6-已关闭',
    responsible_person VARCHAR(50) COMMENT '负责人',
    due_date DATE COMMENT '要求完成日期',
    complete_date DATE COMMENT '实际完成日期',
    reviewer VARCHAR(50) COMMENT '审核人',
    review_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_inspection (inspection_id),
    INDEX idx_supplier (supplier_id),
    INDEX idx_report_code (report_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='不合格品处理报告表(8D报告)';

CREATE TABLE IF NOT EXISTS quality_sampling_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    plan_code VARCHAR(50) COMMENT '方案编码',
    plan_name VARCHAR(200) COMMENT '方案名称',
    standard_type INT COMMENT '抽样标准：1-MIL-STD-105E，2-GB/T2828，3-自定义',
    inspection_level INT COMMENT '检验水平：1-一般水平I，2-一般水平II，3-一般水平III，4-特殊水平S-1~S-4',
    aql DECIMAL(5,2) COMMENT 'AQL值',
    batch_size_min INT COMMENT '批量范围下限',
    batch_size_max INT COMMENT '批量范围上限',
    sample_size INT COMMENT '样本量',
    accept_number INT COMMENT '允收数Ac',
    reject_number INT COMMENT '拒收数Re',
    category_ids VARCHAR(500) COMMENT '适用品类ID（多个用逗号分隔）',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_plan_code (plan_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抽样标准表';

CREATE TABLE IF NOT EXISTS quality_batch_traceability (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    batch_no VARCHAR(100) COMMENT '批次号',
    supplier_id BIGINT COMMENT '供应商ID',
    material_id BIGINT COMMENT '物料ID',
    order_id BIGINT COMMENT '采购订单ID',
    inspection_id BIGINT COMMENT '来料检验ID',
    inbound_id BIGINT COMMENT '入库单ID',
    inbound_quantity DECIMAL(18,4) COMMENT '入库数量',
    inbound_time DATETIME COMMENT '入库时间',
    stock_quantity DECIMAL(18,4) COMMENT '库存数量',
    outbound_quantity DECIMAL(18,4) COMMENT '出库数量',
    production_batch_no VARCHAR(100) COMMENT '生产批次号',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '有效期至',
    quality_status INT COMMENT '质检状态：1-待检，2-合格，3-不合格，4-让步接收',
    storage_location VARCHAR(200) COMMENT '存储位置',
    status INT DEFAULT 0 COMMENT '状态：0-在库，1-已出库，2-已报废',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_batch_no (batch_no),
    INDEX idx_supplier (supplier_id),
    INDEX idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批次追溯表';

-- ============================================
-- Part 5: Supplier Module (3 tables)
-- ============================================

CREATE TABLE IF NOT EXISTS supplier_evaluation_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    config_name VARCHAR(100) NOT NULL COMMENT '配置名称',
    config_code VARCHAR(50) NOT NULL COMMENT '配置编码',
    period_type TINYINT NOT NULL DEFAULT 3 COMMENT '周期类型：1-月度，2-季度，3-年度',
    quality_weight DECIMAL(5,2) DEFAULT 25.00 COMMENT '质量维度权重',
    cost_weight DECIMAL(5,2) DEFAULT 20.00 COMMENT '成本维度权重',
    delivery_weight DECIMAL(5,2) DEFAULT 25.00 COMMENT '交付维度权重',
    service_weight DECIMAL(5,2) DEFAULT 15.00 COMMENT '服务维度权重',
    technology_weight DECIMAL(5,2) DEFAULT 15.00 COMMENT '技术维度权重',
    level_a_score DECIMAL(5,2) DEFAULT 90.00 COMMENT 'A级最低分数',
    level_b_score DECIMAL(5,2) DEFAULT 80.00 COMMENT 'B级最低分数',
    level_c_score DECIMAL(5,2) DEFAULT 60.00 COMMENT 'C级最低分数',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认配置：0-否，1-是',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    description VARCHAR(500) COMMENT '配置说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_code (config_code),
    KEY idx_is_default (is_default),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估配置表';

CREATE TABLE IF NOT EXISTS supplier_evaluation_dimension (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    config_id BIGINT NOT NULL COMMENT '配置ID',
    dimension_code VARCHAR(50) NOT NULL COMMENT '维度编码',
    dimension_name VARCHAR(50) NOT NULL COMMENT '维度名称',
    dimension_type TINYINT NOT NULL COMMENT '维度类型：1-质量，2-成本，3-交付，4-服务，5-技术',
    weight DECIMAL(5,2) NOT NULL COMMENT '权重（百分比）',
    scoring_rule VARCHAR(500) COMMENT '评分规则说明',
    max_score DECIMAL(5,2) DEFAULT 100.00 COMMENT '最高分',
    min_score DECIMAL(5,2) DEFAULT 0.00 COMMENT '最低分',
    sort INT DEFAULT 0 COMMENT '排序号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    remark VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_config_id (config_id),
    KEY idx_dimension_type (dimension_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估维度表';

CREATE TABLE IF NOT EXISTS supplier_risk_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    supplier_id BIGINT COMMENT '供应商ID',
    risk_type INT COMMENT '风险类型：1-资质到期风险，2-交付风险，3-质量风险，4-财务风险，5-合规风险',
    risk_level INT COMMENT '风险等级：1-高风险，2-中风险，3-低风险',
    risk_score INT COMMENT '风险分值（0-100）',
    alert_title VARCHAR(200) COMMENT '预警标题',
    alert_content TEXT COMMENT '预警内容',
    rule_id BIGINT COMMENT '触发规则ID',
    alert_source VARCHAR(20) DEFAULT 'auto' COMMENT '预警来源：auto-自动扫描，manual-手动添加',
    alert_status INT DEFAULT 0 COMMENT '预警状态：0-待处理，1-处理中，2-已处理，3-已忽略',
    process_type VARCHAR(20) COMMENT '处理方式：mitigate-风险缓解，transfer-风险转移，avoid-风险规避，accept-风险接受',
    handle_result TEXT COMMENT '处理结果/措施',
    handle_time DATETIME COMMENT '处理时间',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    alert_time DATETIME COMMENT '预警触发时间',
    notification_sent INT DEFAULT 0 COMMENT '是否已发送通知：0-未发送，1-已发送',
    notification_time DATETIME COMMENT '通知发送时间',
    expire_time DATETIME COMMENT '预警过期时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier (supplier_id),
    INDEX idx_risk_type (risk_type),
    INDEX idx_alert_status (alert_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商风险预警记录表';

SET FOREIGN_KEY_CHECKS = 1;

-- Verify created tables
SELECT table_name AS '新建表', table_comment AS '说明'
FROM information_schema.tables
WHERE table_schema = DATABASE()
AND table_name IN (
    'finance_reconciliation_detail', 'finance_invoice_relation', 'finance_payment_approval', 'finance_diff_handle',
    'sourcing_inquiry', 'sourcing_inquiry_item', 'sourcing_inquiry_supplier', 'sourcing_quote', 'sourcing_quote_item',
    'sourcing_comparison', 'sourcing_approval_record', 'sourcing_approval_flow', 'sourcing_approval_node',
    'sourcing_template', 'sourcing_history_price',
    'bid_announcement', 'bid_award_record', 'bid_evaluation_committee', 'bid_evaluation_criteria',
    'bid_evaluation_result', 'bid_evaluation_score', 'bid_history_price', 'bid_invite_supplier',
    'bid_opening_record', 'bid_quotation_round', 'bid_tender_item',
    'quality_incoming_inspection', 'quality_incoming_inspection_item', 'quality_inspection_item_config',
    'quality_judgment_rule', 'quality_non_conformance_report', 'quality_sampling_plan', 'quality_batch_traceability',
    'supplier_evaluation_config', 'supplier_evaluation_dimension', 'supplier_risk_alert'
)
ORDER BY table_name;

SELECT CONCAT('Total tables created: ', COUNT(*)) AS 'Result'
FROM information_schema.tables
WHERE table_schema = DATABASE()
AND table_name IN (
    'finance_reconciliation_detail', 'finance_invoice_relation', 'finance_payment_approval', 'finance_diff_handle',
    'sourcing_inquiry', 'sourcing_inquiry_item', 'sourcing_inquiry_supplier', 'sourcing_quote', 'sourcing_quote_item',
    'sourcing_comparison', 'sourcing_approval_record', 'sourcing_approval_flow', 'sourcing_approval_node',
    'sourcing_template', 'sourcing_history_price',
    'bid_announcement', 'bid_award_record', 'bid_evaluation_committee', 'bid_evaluation_criteria',
    'bid_evaluation_result', 'bid_evaluation_score', 'bid_history_price', 'bid_invite_supplier',
    'bid_opening_record', 'bid_quotation_round', 'bid_tender_item',
    'quality_incoming_inspection', 'quality_incoming_inspection_item', 'quality_inspection_item_config',
    'quality_judgment_rule', 'quality_non_conformance_report', 'quality_sampling_plan', 'quality_batch_traceability',
    'supplier_evaluation_config', 'supplier_evaluation_dimension', 'supplier_risk_alert'
);
