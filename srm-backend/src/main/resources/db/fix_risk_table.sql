SET NAMES utf8mb4;

-- 修复supplier_risk表结构，使其与实体类匹配
-- 添加缺失的字段

-- 添加handle_status字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'handle_status');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier_risk ADD COLUMN handle_status TINYINT DEFAULT 0 COMMENT ''处理状态：0-未处理 1-处理中 2-已处理 3-已忽略'' AFTER risk_content', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加process_type字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'process_type');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier_risk ADD COLUMN process_type VARCHAR(50) COMMENT ''处理方式：mitigate-风险缓解 transfer-风险转移 avoid-风险规避'' AFTER handle_status', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加risk_score字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'risk_score');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier_risk ADD COLUMN risk_score INT DEFAULT 50 COMMENT ''风险分值'' AFTER risk_level', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加handle_by字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'handle_by');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier_risk ADD COLUMN handle_by VARCHAR(50) COMMENT ''处理人'' AFTER handle_time', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 迁移数据：将status的值迁移到handle_status
UPDATE supplier_risk SET handle_status = status WHERE handle_status IS NULL OR handle_status = 0;

-- 添加remark字段
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'remark');
SET @sql := IF(@exist = 0, 'ALTER TABLE supplier_risk ADD COLUMN remark VARCHAR(500) COMMENT ''备注''', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
