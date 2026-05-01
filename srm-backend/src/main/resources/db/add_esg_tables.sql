SET NAMES utf8mb4;

-- =====================================================
-- ESG可持续性追踪模块表
-- 包含ESG评分表和碳排放记录表
-- =====================================================

-- ESG评分表
CREATE TABLE IF NOT EXISTS `srm_supplier_esg` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `environmental_score` DECIMAL(5,2) DEFAULT 0 COMMENT '环境评分(E)',
    `social_score` DECIMAL(5,2) DEFAULT 0 COMMENT '社会责任评分(S)',
    `governance_score` DECIMAL(5,2) DEFAULT 0 COMMENT '治理评分(G)',
    `total_score` DECIMAL(5,2) DEFAULT 0 COMMENT 'ESG总分',
    `carbon_emission` DECIMAL(12,4) COMMENT '碳排放量(吨)',
    `carbon_reduction_rate` DECIMAL(5,2) COMMENT '碳减排比例(%)',
    `energy_efficiency` DECIMAL(5,2) COMMENT '能源效率评级',
    `waste_recycling_rate` DECIMAL(5,2) COMMENT '废弃物回收率(%)',
    `labor_rights_score` DECIMAL(5,2) COMMENT '劳工权益评分',
    `community_engagement` DECIMAL(5,2) COMMENT '社区参与度评分',
    `board_independence` DECIMAL(5,2) COMMENT '董事会独立性评分',
    `transparency_score` DECIMAL(5,2) COMMENT '透明度评分',
    `certifications` TEXT COMMENT '认证资质(JSON数组)',
    `risk_level` TINYINT DEFAULT 2 COMMENT 'ESG风险等级：1-低风险, 2-中等风险, 3-高风险, 4-严重风险',
    `report_year` INT COMMENT '报告年度',
    `report_period` VARCHAR(10) COMMENT '报告周期：Q1/Q2/Q3/Q4/全年',
    `auditor` VARCHAR(100) COMMENT '评估人',
    `audit_date` DATE COMMENT '评估日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建人',
    `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    INDEX `idx_supplier_id` (`supplier_id`),
    INDEX `idx_report_year` (`report_year`),
    INDEX `idx_risk_level` (`risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商ESG评分表';

-- 碳排放记录表
CREATE TABLE IF NOT EXISTS `srm_carbon_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `record_period` VARCHAR(10) COMMENT '记录周期：年-月',
    `direct_emission` DECIMAL(12,4) DEFAULT 0 COMMENT '直接排放(Scope1, 吨)',
    `indirect_emission` DECIMAL(12,4) DEFAULT 0 COMMENT '间接排放(Scope2, 吨)',
    `supply_chain_emission` DECIMAL(12,4) DEFAULT 0 COMMENT '供应链排放(Scope3, 吨)',
    `total_emission` DECIMAL(12,4) DEFAULT 0 COMMENT '总排放量(吨)',
    `emission_intensity` DECIMAL(12,6) COMMENT '排放强度(吨/万元营收)',
    `baseline_emission` DECIMAL(12,4) COMMENT '基准年排放量',
    `reduction_target` DECIMAL(12,4) COMMENT '减碳目标量',
    `reduction_achieved` DECIMAL(12,4) COMMENT '已实现减碳量',
    `energy_consumption` DECIMAL(12,4) COMMENT '能源消耗(吨标准煤)',
    `renewable_ratio` DECIMAL(5,2) COMMENT '可再生能源占比(%)',
    `water_consumption` DECIMAL(12,4) COMMENT '水资源消耗(吨)',
    `certification_status` VARCHAR(50) COMMENT '碳认证状态：none/applied/certified/expired',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建人',
    `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    INDEX `idx_supplier_id` (`supplier_id`),
    INDEX `idx_record_period` (`record_period`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='碳排放记录表';
