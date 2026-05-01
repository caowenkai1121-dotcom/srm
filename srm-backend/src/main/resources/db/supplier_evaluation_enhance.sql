SET NAMES utf8mb4;

-- 供应商评估配置表
CREATE TABLE IF NOT EXISTS `supplier_evaluation_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `config_code` VARCHAR(50) NOT NULL COMMENT '配置编码',
    `period_type` TINYINT NOT NULL DEFAULT 3 COMMENT '周期类型：1-月度，2-季度，3-年度',
    `quality_weight` DECIMAL(5,2) DEFAULT 25.00 COMMENT '质量维度权重',
    `cost_weight` DECIMAL(5,2) DEFAULT 20.00 COMMENT '成本维度权重',
    `delivery_weight` DECIMAL(5,2) DEFAULT 25.00 COMMENT '交付维度权重',
    `service_weight` DECIMAL(5,2) DEFAULT 15.00 COMMENT '服务维度权重',
    `technology_weight` DECIMAL(5,2) DEFAULT 15.00 COMMENT '技术维度权重',
    `level_a_score` DECIMAL(5,2) DEFAULT 90.00 COMMENT 'A级最低分数',
    `level_b_score` DECIMAL(5,2) DEFAULT 80.00 COMMENT 'B级最低分数',
    `level_c_score` DECIMAL(5,2) DEFAULT 60.00 COMMENT 'C级最低分数',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认配置：0-否，1-是',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `description` VARCHAR(500) COMMENT '配置说明',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(50) COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_code` (`config_code`),
    KEY `idx_is_default` (`is_default`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估配置表';

-- 供应商评估维度表
CREATE TABLE IF NOT EXISTS `supplier_evaluation_dimension` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_id` BIGINT NOT NULL COMMENT '配置ID',
    `dimension_code` VARCHAR(50) NOT NULL COMMENT '维度编码',
    `dimension_name` VARCHAR(50) NOT NULL COMMENT '维度名称',
    `dimension_type` TINYINT NOT NULL COMMENT '维度类型：1-质量，2-成本，3-交付，4-服务，5-技术',
    `weight` DECIMAL(5,2) NOT NULL COMMENT '权重（百分比）',
    `scoring_rule` VARCHAR(500) COMMENT '评分规则说明',
    `max_score` DECIMAL(5,2) DEFAULT 100.00 COMMENT '最高分',
    `min_score` DECIMAL(5,2) DEFAULT 0.00 COMMENT '最低分',
    `sort` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(50) COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_config_id` (`config_id`),
    KEY `idx_dimension_type` (`dimension_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估维度表';

-- 为supplier_performance表添加新字段
ALTER TABLE `supplier_performance`
ADD COLUMN `cost_score` DECIMAL(5,2) COMMENT '成本得分' AFTER `service_score`,
ADD COLUMN `technology_score` DECIMAL(5,2) COMMENT '技术得分' AFTER `cost_score`,
ADD COLUMN `config_id` BIGINT COMMENT '配置ID' AFTER `technology_score`;

-- 添加索引
ALTER TABLE `supplier_performance` ADD INDEX `idx_config_id` (`config_id`);

-- 插入默认评估配置
INSERT INTO `supplier_evaluation_config`
(`config_name`, `config_code`, `period_type`, `quality_weight`, `cost_weight`, `delivery_weight`, `service_weight`, `technology_weight`, `level_a_score`, `level_b_score`, `level_c_score`, `is_default`, `status`, `description`, `create_by`)
VALUES
('默认评估配置', 'DEFAULT', 3, 25.00, 20.00, 25.00, 15.00, 15.00, 90.00, 80.00, 60.00, 1, 1, '系统默认评估配置，包含质量、成本、交付、服务、技术五个维度', 'system');

-- 插入默认评估维度
INSERT INTO `supplier_evaluation_dimension`
(`config_id`, `dimension_code`, `dimension_name`, `dimension_type`, `weight`, `scoring_rule`, `max_score`, `min_score`, `sort`, `status`, `create_by`)
VALUES
(1, 'QUALITY', '质量', 1, 25.00, '产品质量合格率、退货率等指标', 100.00, 0.00, 1, 1, 'system'),
(1, 'COST', '成本', 2, 20.00, '价格竞争力、成本控制能力', 100.00, 0.00, 2, 1, 'system'),
(1, 'DELIVERY', '交付', 3, 25.00, '交付及时率、订单完成率', 100.00, 0.00, 3, 1, 'system'),
(1, 'SERVICE', '服务', 4, 15.00, '响应速度、服务态度、售后支持', 100.00, 0.00, 4, 1, 'system'),
(1, 'TECHNOLOGY', '技术', 5, 15.00, '技术创新、技术支持能力', 100.00, 0.00, 5, 1, 'system');
