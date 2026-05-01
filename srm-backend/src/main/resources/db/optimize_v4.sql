SET NAMES utf8mb4;

-- ==========================================
-- SRM 数据库优化脚本 (Stage 4)
-- 外键约束 + 索引优化 + 视图 + 数据完整性
-- ==========================================

USE srm_huangjiaxiaohu;

-- ==========================================
-- Part 1: 外键约束 (数据完整性)
-- ==========================================

-- 用户角色关联
ALTER TABLE sys_user_role
    ADD CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    ADD CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role(id);

-- 角色权限关联
ALTER TABLE sys_role_permission
    ADD CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
    ADD CONSTRAINT fk_rp_permission FOREIGN KEY (permission_id) REFERENCES sys_permission(id);

-- 供应商资质 → 供应商
ALTER TABLE supplier_qualification
    ADD CONSTRAINT fk_sq_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 审批节点 → 审批流程
ALTER TABLE workflow_node
    ADD CONSTRAINT fk_wn_workflow FOREIGN KEY (workflow_id) REFERENCES workflow_definition(id);

-- 审批实例 → 审批流程
ALTER TABLE workflow_instance
    ADD CONSTRAINT fk_wi_workflow FOREIGN KEY (workflow_id) REFERENCES workflow_definition(id);

-- 审批记录 → 审批实例
ALTER TABLE workflow_record
    ADD CONSTRAINT fk_wr_instance FOREIGN KEY (instance_id) REFERENCES workflow_instance(id);

-- 供应商绩效 → 供应商
ALTER TABLE supplier_performance
    ADD CONSTRAINT fk_sp_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 供应商风险 → 供应商
ALTER TABLE supplier_risk
    ADD CONSTRAINT fk_sr_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 招标文件 → 招标项目
ALTER TABLE bid_document
    ADD CONSTRAINT fk_bd_project FOREIGN KEY (project_id) REFERENCES bid_project(id);

-- 投标记录 → 招标项目
ALTER TABLE bid_tender
    ADD CONSTRAINT fk_bt_project FOREIGN KEY (project_id) REFERENCES bid_project(id),
    ADD CONSTRAINT fk_bt_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 邀请供应商 → 招标项目
ALTER TABLE bid_invite
    ADD CONSTRAINT fk_bi_project FOREIGN KEY (project_id) REFERENCES bid_project(id),
    ADD CONSTRAINT fk_bi_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 合同 → 供应商
ALTER TABLE contract
    ADD CONSTRAINT fk_c_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 合同明细 → 合同
ALTER TABLE contract_item
    ADD CONSTRAINT fk_ci_contract FOREIGN KEY (contract_id) REFERENCES contract(id);

-- 采购订单 → 供应商
ALTER TABLE purchase_order
    ADD CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 采购订单明细 → 订单
ALTER TABLE purchase_order_item
    ADD CONSTRAINT fk_poi_order FOREIGN KEY (order_id) REFERENCES purchase_order(id);

-- 发货单 → 订单
ALTER TABLE delivery_order
    ADD CONSTRAINT fk_do_order FOREIGN KEY (order_id) REFERENCES purchase_order(id),
    ADD CONSTRAINT fk_do_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 发货单明细 → 发货单
ALTER TABLE delivery_order_item
    ADD CONSTRAINT fk_doi_delivery FOREIGN KEY (delivery_id) REFERENCES delivery_order(id);

-- 质检单 → 发货单
ALTER TABLE quality_inspection
    ADD CONSTRAINT fk_qi_delivery FOREIGN KEY (delivery_id) REFERENCES delivery_order(id),
    ADD CONSTRAINT fk_qi_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 质检明细 → 质检单
ALTER TABLE quality_inspection_item
    ADD CONSTRAINT fk_qii_inspection FOREIGN KEY (inspection_id) REFERENCES quality_inspection(id);

-- 客诉 → 供应商
ALTER TABLE quality_complaint
    ADD CONSTRAINT fk_qc_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 对账单 → 供应商
ALTER TABLE finance_reconciliation
    ADD CONSTRAINT fk_fr_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 对账单明细 → 对账单
ALTER TABLE finance_reconciliation_item
    ADD CONSTRAINT fk_fri_reconciliation FOREIGN KEY (reconciliation_id) REFERENCES finance_reconciliation(id);

-- 发票 → 供应商
ALTER TABLE finance_invoice
    ADD CONSTRAINT fk_fi_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);

-- 付款单 → 供应商
ALTER TABLE finance_payment
    ADD CONSTRAINT fk_fp_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);


-- ==========================================
-- Part 2: 索引优化
-- ==========================================

-- 用户表：复合查询优化
CREATE INDEX idx_user_status_type ON sys_user(status, user_type);
CREATE INDEX idx_user_dept ON sys_user(dept_id);

-- 用户角色关联：防重复 + 查询优化
CREATE UNIQUE INDEX uk_user_role ON sys_user_role(user_id, role_id);

-- 角色权限关联：防重复 + 查询优化
CREATE UNIQUE INDEX uk_role_permission ON sys_role_permission(role_id, permission_id);

-- 供应商表：常用查询优化
CREATE INDEX idx_supplier_level ON supplier(supplier_level);
CREATE INDEX idx_supplier_status_level ON supplier(supplier_status, supplier_level);
CREATE INDEX idx_supplier_category ON supplier(category_ids);
CREATE INDEX idx_supplier_create_time ON supplier(create_time);

-- 供应商资质：资质到期预警
CREATE INDEX idx_qualification_status_expiry ON supplier_qualification(status, expiry_date);

-- 审批实例：业务关联查询
CREATE INDEX idx_wi_business ON workflow_instance(business_type, business_id);
CREATE INDEX idx_wi_status ON workflow_instance(instance_status, create_time);

-- 审批记录：审批人查询
CREATE INDEX idx_wr_approver ON workflow_record(approver_id, approve_time);

-- 供应商绩效：常用周期查询
CREATE INDEX idx_performance_supplier_period ON supplier_performance(supplier_id, period_type, period_value);

-- 招标项目：多维度查询
CREATE INDEX idx_bid_project_category ON bid_project(category_id);
CREATE INDEX idx_bid_project_time ON bid_project(bid_start_time, bid_end_time);

-- 投标：联合索引
CREATE INDEX idx_bid_tender_project_supplier ON bid_tender(project_id, supplier_id);

-- 合同：日期范围查询
CREATE INDEX idx_contract_date ON contract(start_date, end_date);
CREATE INDEX idx_contract_supplier_status ON contract(supplier_id, contract_status);

-- 采购订单：供应商+状态
CREATE INDEX idx_order_supplier_status ON purchase_order(supplier_id, order_status);
CREATE INDEX idx_order_create_time ON purchase_order(create_time);

-- 发货单：物流追溯
CREATE INDEX idx_delivery_logistics ON delivery_order(logistics_no);

-- 质检单：供应商质检历史
CREATE INDEX idx_inspection_supplier_result ON quality_inspection(supplier_id, inspection_result);

-- 客诉单：处理状态
CREATE INDEX idx_complaint_status ON quality_complaint(complaint_status, create_time);

-- 对账单：账期查询
CREATE INDEX idx_reconciliation_period ON finance_reconciliation(period_start, period_end);

-- 发票：审核状态
CREATE INDEX idx_invoice_audit ON finance_invoice(audit_status, supplier_id);

-- 付款单：付款状态
CREATE INDEX idx_payment_status ON finance_payment(payment_status, apply_time);

-- 操作日志：模块 + 时间
CREATE INDEX idx_oper_log_module_time ON sys_oper_log(module, oper_time);


-- ==========================================
-- Part 3: 视图
-- ==========================================

-- 供应商全景视图
CREATE OR REPLACE VIEW v_supplier_panorama AS
SELECT
    s.id, s.supplier_code, s.supplier_name, s.supplier_level, s.supplier_status,
    s.contact_person, s.contact_phone, s.province, s.city,
    COUNT(DISTINCT sq.id) AS qualification_count,
    COUNT(DISTINCT sp.id) AS performance_count,
    AVG(sp.total_score) AS avg_performance_score,
    COUNT(DISTINCT sr.id) AS active_risk_count,
    COUNT(DISTINCT c.id) AS contract_count,
    COUNT(DISTINCT po.id) AS order_count,
    s.create_time
FROM supplier s
LEFT JOIN supplier_qualification sq ON sq.supplier_id = s.id AND sq.deleted = 0
LEFT JOIN supplier_performance sp ON sp.supplier_id = s.id AND sp.deleted = 0
LEFT JOIN supplier_risk sr ON sr.supplier_id = s.id AND sr.handle_status IN (0, 1) AND sr.deleted = 0
LEFT JOIN contract c ON c.supplier_id = s.id AND c.deleted = 0
LEFT JOIN purchase_order po ON po.supplier_id = s.id AND po.deleted = 0
WHERE s.deleted = 0
GROUP BY s.id;

-- 采购订单汇总视图
CREATE OR REPLACE VIEW v_order_summary AS
SELECT
    po.id, po.order_code, po.supplier_id,
    s.supplier_name, s.contact_person,
    po.order_status, po.total_amount, po.create_time,
    po.delivery_date,
    COUNT(poi.id) AS item_count,
    SUM(poi.quantity) AS total_quantity,
    EXISTS(SELECT 1 FROM delivery_order d WHERE d.order_id = po.id AND d.deleted = 0) AS has_delivery
FROM purchase_order po
LEFT JOIN supplier s ON s.id = po.supplier_id
LEFT JOIN purchase_order_item poi ON poi.order_id = po.id AND poi.deleted = 0
WHERE po.deleted = 0
GROUP BY po.id;

-- 供应商绩效排行视图
CREATE OR REPLACE VIEW v_supplier_ranking AS
SELECT
    supplier_id,
    s.supplier_name,
    s.supplier_level,
    ROUND(AVG(total_score), 2) AS avg_score,
    ROUND(AVG(quality_score), 2) AS avg_quality,
    ROUND(AVG(delivery_score), 2) AS avg_delivery,
    ROUND(AVG(price_score), 2) AS avg_price,
    ROUND(AVG(service_score), 2) AS avg_service,
    COUNT(*) AS evaluation_count,
    MAX(period_value) AS latest_period
FROM supplier_performance sp
JOIN supplier s ON s.id = sp.supplier_id AND s.deleted = 0
WHERE sp.deleted = 0
GROUP BY supplier_id, s.supplier_name, s.supplier_level
ORDER BY avg_score DESC;

-- 财务对账汇总视图
CREATE OR REPLACE VIEW v_finance_summary AS
SELECT
    fr.supplier_id,
    s.supplier_name,
    COUNT(DISTINCT fr.id) AS reconciliation_count,
    SUM(fr.total_amount) AS total_reconciliation,
    SUM(fr.confirmed_amount) AS total_confirmed,
    COUNT(DISTINCT fi.id) AS invoice_count,
    SUM(fi.invoice_amount) AS total_invoiced,
    COUNT(DISTINCT fp.id) AS payment_count,
    SUM(fp.payment_amount) AS total_paid
FROM finance_reconciliation fr
LEFT JOIN supplier s ON s.id = fr.supplier_id AND s.deleted = 0
LEFT JOIN finance_invoice fi ON fi.supplier_id = fr.supplier_id AND fi.deleted = 0
LEFT JOIN finance_payment fp ON fp.supplier_id = fr.supplier_id AND fp.payment_status = 3 AND fp.deleted = 0
WHERE fr.deleted = 0
GROUP BY fr.supplier_id, s.supplier_name;


-- ==========================================
-- Part 4: 数据完整性检查 (报告查询)
-- ==========================================

-- 孤立用户角色检查
SELECT 'orphan_user_role' AS check_type, COUNT(*) AS issue_count
FROM sys_user_role ur
LEFT JOIN sys_user u ON u.id = ur.user_id AND u.deleted = 0
LEFT JOIN sys_role r ON r.id = ur.role_id AND r.deleted = 0
WHERE u.id IS NULL OR r.id IS NULL;

-- 过期资质统计
SELECT 'expiring_qualifications' AS check_type, COUNT(*) AS issue_count
FROM supplier_qualification
WHERE deleted = 0 AND expiry_date IS NOT NULL
  AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY);

-- 未处理风险统计
SELECT 'unhandled_risks' AS check_type, COUNT(*) AS issue_count
FROM supplier_risk
WHERE deleted = 0 AND handle_status IN (0, 1);

-- 无品类供应商
SELECT 'supplier_no_category' AS check_type, COUNT(*) AS issue_count
FROM supplier
WHERE deleted = 0 AND (category_ids IS NULL OR category_ids = '');

SELECT '数据库优化脚本执行完成' AS message;
