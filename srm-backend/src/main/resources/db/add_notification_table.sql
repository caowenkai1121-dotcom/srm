SET NAMES utf8mb4;

-- =====================================================
-- 消息通知表
-- 用于WebSocket实时通知系统
-- =====================================================

CREATE TABLE IF NOT EXISTS `srm_notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT COMMENT '接收用户ID',
    `supplier_id` BIGINT COMMENT '供应商ID（供应商端消息）',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `type` TINYINT DEFAULT 1 COMMENT '通知类型：1-系统通知, 2-业务提醒, 3-预警通知, 4-评价通知, 5-审批通知',
    `level` TINYINT DEFAULT 1 COMMENT '紧急程度：1-普通, 2-重要, 3-紧急',
    `business_type` VARCHAR(50) COMMENT '业务类型：order-订单, contract-合同, quality-质量, supplier-供应商, evaluation-评价, risk-风险',
    `business_id` BIGINT COMMENT '业务ID',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读, 1-已读',
    `read_time` DATETIME COMMENT '读取时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建人',
    `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除, 1-已删除',
    `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_supplier_id` (`supplier_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_is_read` (`is_read`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';
