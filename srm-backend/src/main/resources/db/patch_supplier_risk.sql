SET NAMES utf8mb4;

-- Patch for supplier_risk table to add missing columns
-- Execute this script manually if the table already exists

-- Add risk_score column
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'risk_score');
SET @sql := IF(@exist = 0,
    'ALTER TABLE supplier_risk ADD COLUMN risk_score INT DEFAULT 50 COMMENT ''风险分值（0-100）'' AFTER risk_level',
    'SELECT ''risk_score column already exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add process_type column
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'process_type');
SET @sql := IF(@exist = 0,
    'ALTER TABLE supplier_risk ADD COLUMN process_type VARCHAR(50) COMMENT ''处理方式'' AFTER handle_status',
    'SELECT ''process_type column already exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add remark column if not exists
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_risk' AND COLUMN_NAME = 'remark');
SET @sql := IF(@exist = 0,
    'ALTER TABLE supplier_risk ADD COLUMN remark VARCHAR(500) COMMENT ''备注'' AFTER deleted',
    'SELECT ''remark column already exists''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
