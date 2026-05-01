SET NAMES utf8mb4;

-- SRM系统数据库升级脚本
-- 版本: v2.0
-- 日期: 2026-04-29

-- ============================================
-- 1. 供应商绩效评估增强
-- ============================================

-- 评估维度配置表
CREATE TABLE IF NOT EXISTS `supplier_evaluation_dimension` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dimension_code` varchar(50) NOT NULL COMMENT '维度编码',
  `dimension_name` varchar(100) NOT NULL COMMENT '维度名称',
  `weight` decimal(5,2) NOT NULL DEFAULT '20.00' COMMENT '权重（百分比）',
  `max_score` int NOT NULL DEFAULT 100 COMMENT '最高分',
  `description` varchar(500) DEFAULT NULL COMMENT '维度描述',
  `scoring_rule` text COMMENT '评分规则说明',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dimension_code` (`dimension_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估维度配置表';

-- 初始化评估维度
INSERT INTO `supplier_evaluation_dimension` (`dimension_code`, `dimension_name`, `weight`, `description`, `sort_order`) VALUES
('QUALITY', '质量', 30.00, '产品质量、合格率、质量改进', 1),
('COST', '成本', 25.00, '价格竞争力、成本控制', 2),
('DELIVERY', '交付', 20.00, '交货及时性、订单履行率', 3),
('SERVICE', '服务', 15.00, '响应速度、售后服务', 4),
('TECHNOLOGY', '技术', 10.00, '技术能力、创新能力', 5);

-- 评估配置表
CREATE TABLE IF NOT EXISTS `supplier_evaluation_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_name` varchar(100) NOT NULL COMMENT '配置名称',
  `period_type` tinyint NOT NULL COMMENT '周期类型：1-月度，2-季度，3-年度',
  `dimensions` json COMMENT '维度配置JSON',
  `auto_score` tinyint DEFAULT 1 COMMENT '是否自动评分：0-否，1-是',
  `status` tinyint DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估配置表';

-- ============================================
-- 2. 供应商风险管理增强
-- ============================================

-- 风险预警记录表
CREATE TABLE IF NOT EXISTS `supplier_risk_alert` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `supplier_name` varchar(200) DEFAULT NULL COMMENT '供应商名称',
  `risk_type` varchar(50) NOT NULL COMMENT '风险类型',
  `risk_level` tinyint NOT NULL COMMENT '风险等级：1-低，2-中，3-高，4-严重',
  `risk_score` int DEFAULT 0 COMMENT '风险分值',
  `risk_desc` varchar(500) COMMENT '风险描述',
  `alert_time` datetime NOT NULL COMMENT '预警时间',
  `status` tinyint DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已处理，3-已关闭',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `handle_user` varchar(50) DEFAULT NULL COMMENT '处理人',
  `handle_result` varchar(500) DEFAULT NULL COMMENT '处理结果',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_alert_time` (`alert_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商风险预警记录表';

-- ============================================
-- 3. 合同管理增强
-- ============================================

-- 合同变更记录表
CREATE TABLE IF NOT EXISTS `contract_change` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_id` bigint NOT NULL COMMENT '合同ID',
  `change_type` tinyint NOT NULL COMMENT '变更类型：1-金额变更，2-期限变更，3-内容变更，4-其他',
  `change_reason` varchar(500) NOT NULL COMMENT '变更原因',
  `before_content` text COMMENT '变更前内容',
  `after_content` text COMMENT '变更后内容',
  `status` tinyint DEFAULT 0 COMMENT '状态：0-待审批，1-审批中，2-已通过，3-已拒绝',
  `apply_user` varchar(50) DEFAULT NULL COMMENT '申请人',
  `apply_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `approve_user` varchar(50) DEFAULT NULL COMMENT '审批人',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `approve_opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同变更记录表';

-- 合同履约记录表
CREATE TABLE IF NOT EXISTS `contract_fulfillment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_id` bigint NOT NULL COMMENT '合同ID',
  `fulfill_date` date NOT NULL COMMENT '履约日期',
  `fulfill_type` tinyint NOT NULL COMMENT '履约类型：1-发货，2-收货，3-付款',
  `amount` decimal(18,2) DEFAULT NULL COMMENT '金额',
  `quantity` decimal(18,4) DEFAULT NULL COMMENT '数量',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `related_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `related_type` varchar(50) DEFAULT NULL COMMENT '关联业务类型',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同履约记录表';

-- ============================================
-- 4. 采购订单增强
-- ============================================

-- 订单变更记录表
CREATE TABLE IF NOT EXISTS `purchase_order_change` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `change_type` tinyint NOT NULL COMMENT '变更类型',
  `change_reason` varchar(500) NOT NULL COMMENT '变更原因',
  `before_content` text COMMENT '变更前内容',
  `after_content` text COMMENT '变更后内容',
  `status` tinyint DEFAULT 0 COMMENT '状态',
  `apply_user` varchar(50) DEFAULT NULL,
  `apply_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `approve_user` varchar(50) DEFAULT NULL,
  `approve_time` datetime DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单变更记录表';

-- 收货记录表
CREATE TABLE IF NOT EXISTS `purchase_receive` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_item_id` bigint DEFAULT NULL COMMENT '订单明细ID',
  `receive_code` varchar(50) DEFAULT NULL COMMENT '收货单号',
  `receive_date` date NOT NULL COMMENT '收货日期',
  `quantity` decimal(18,4) NOT NULL COMMENT '收货数量',
  `qualified_quantity` decimal(18,4) DEFAULT NULL COMMENT '合格数量',
  `unqualified_quantity` decimal(18,4) DEFAULT NULL COMMENT '不合格数量',
  `batch_no` varchar(100) DEFAULT NULL COMMENT '批次号',
  `status` tinyint DEFAULT 0 COMMENT '状态：0-待检，1-合格，2-不合格',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_receive_code` (`receive_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货记录表';

-- ============================================
-- 5. 质量管理增强
-- ============================================

-- 检验项目配置表
CREATE TABLE IF NOT EXISTS `quality_inspection_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `standard_id` bigint DEFAULT NULL COMMENT '质检标准ID',
  `item_code` varchar(50) NOT NULL COMMENT '项目编码',
  `item_name` varchar(100) NOT NULL COMMENT '项目名称',
  `inspection_method` varchar(50) DEFAULT NULL COMMENT '检验方法',
  `inspection_tool` varchar(100) DEFAULT NULL COMMENT '检验工具',
  `specification` varchar(200) DEFAULT NULL COMMENT '规格要求',
  `upper_limit` decimal(18,4) DEFAULT NULL COMMENT '上限',
  `lower_limit` decimal(18,4) DEFAULT NULL COMMENT '下限',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `is_key_item` tinyint DEFAULT 0 COMMENT '是否关键项',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_standard_id` (`standard_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验项目配置表';

-- 不合格处理记录表
CREATE TABLE IF NOT EXISTS `quality_nc_process` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `inspection_id` bigint DEFAULT NULL COMMENT '检验记录ID',
  `nc_type` tinyint NOT NULL COMMENT '不合格类型：1-来料不合格，2-过程不合格，3-成品不合格',
  `nc_level` tinyint DEFAULT NULL COMMENT '不合格等级',
  `nc_quantity` decimal(18,4) DEFAULT NULL COMMENT '不合格数量',
  `nc_desc` varchar(500) DEFAULT NULL COMMENT '不合格描述',
  `disposal_method` tinyint DEFAULT NULL COMMENT '处置方式：1-退货，2-换货，3-特采，4-报废',
  `d8_report` text COMMENT '8D报告内容',
  `corrective_action` text COMMENT '纠正措施',
  `preventive_action` text COMMENT '预防措施',
  `status` tinyint DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已完成',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='不合格处理记录表';

-- ============================================
-- 6. 财务管理增强
-- ============================================

-- 对账单明细表
CREATE TABLE IF NOT EXISTS `finance_reconciliation_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reconciliation_id` bigint NOT NULL COMMENT '对账单ID',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `order_code` varchar(50) DEFAULT NULL COMMENT '订单编号',
  `order_date` date DEFAULT NULL COMMENT '订单日期',
  `order_amount` decimal(18,2) DEFAULT NULL COMMENT '订单金额',
  `received_quantity` decimal(18,4) DEFAULT NULL COMMENT '收货数量',
  `received_amount` decimal(18,2) DEFAULT NULL COMMENT '收货金额',
  `invoice_amount` decimal(18,2) DEFAULT NULL COMMENT '开票金额',
  `diff_amount` decimal(18,2) DEFAULT NULL COMMENT '差异金额',
  `diff_reason` varchar(200) DEFAULT NULL COMMENT '差异原因',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_reconciliation_id` (`reconciliation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账单明细表';

-- 发票勾稽记录表
CREATE TABLE IF NOT EXISTS `finance_invoice_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `invoice_id` bigint NOT NULL COMMENT '发票ID',
  `reconciliation_id` bigint DEFAULT NULL COMMENT '对账单ID',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `relation_amount` decimal(18,2) NOT NULL COMMENT '勾稽金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_by` varchar(50) DEFAULT NULL,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票勾稽记录表';

-- ============================================
-- 7. 索引优化
-- ============================================

-- 供应商表索引优化
ALTER TABLE `supplier` ADD INDEX `idx_supplier_status` (`supplier_status`);
ALTER TABLE `supplier` ADD INDEX `idx_supplier_level` (`supplier_level`);
ALTER TABLE `supplier` ADD INDEX `idx_credit_code` (`credit_code`);

-- 招标项目表索引优化
ALTER TABLE `bid_project` ADD INDEX `idx_project_status` (`project_status`);
ALTER TABLE `bid_project` ADD INDEX `idx_bid_type` (`bid_type`);
ALTER TABLE `bid_project` ADD INDEX `idx_create_time` (`create_time`);

-- 采购订单表索引优化
ALTER TABLE `purchase_order` ADD INDEX `idx_order_status` (`order_status`);
ALTER TABLE `purchase_order` ADD INDEX `idx_supplier_id` (`supplier_id`);
ALTER TABLE `purchase_order` ADD INDEX `idx_create_time` (`create_time`);

-- ============================================
-- 8. 数据初始化
-- ============================================

-- 初始化系统参数
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_name`, `remark`) VALUES
('supplier.evaluation.period', '3', '供应商评估周期', '年度评估'),
('supplier.risk.scan.interval', '0 0 1 * * ?', '风险扫描时间', '每天凌晨1点'),
('contract.expire.alert.days', '30', '合同到期预警天数', '提前30天预警'),
('quality.inspection.default_method', '1', '默认检验方式', '抽样检验')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`);

-- 完成
SELECT '数据库升级脚本执行完成' AS message;
