SET NAMES utf8mb4;

-- =====================================================
-- 供应商活动表
-- 用于供应商协作动态和时间线
-- =====================================================

CREATE TABLE IF NOT EXISTS `srm_supplier_activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `activity_type` VARCHAR(50) NOT NULL COMMENT '活动类型：order_placed-下单, order_confirmed-确认订单, delivery-发货, quality_inspection-质检, complaint-客诉, contract_signed-签约, evaluation-评价, contact-联络, document-文件',
    `activity_title` VARCHAR(200) COMMENT '活动标题',
    `activity_content` TEXT COMMENT '活动内容',
    `business_type` VARCHAR(50) COMMENT '业务类型：order, quality, contract, evaluation',
    `business_id` BIGINT COMMENT '关联业务ID',
    `operator` VARCHAR(100) COMMENT '操作人',
    `operator_role` VARCHAR(50) COMMENT '操作人角色：buyer-采购方, supplier-供应商',
    `occur_time` DATETIME COMMENT '发生时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建人',
    `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    INDEX `idx_supplier_id` (`supplier_id`),
    INDEX `idx_activity_type` (`activity_type`),
    INDEX `idx_occur_time` (`occur_time`),
    INDEX `idx_supplier_time` (`supplier_id`, `occur_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商活动表';
