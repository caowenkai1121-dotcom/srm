SET NAMES utf8mb4;

-- ============================================
-- SRM 系统数据库补丁 - 修复缺失字段
-- ============================================

-- 1. 修复 sys_oper_log 表缺少 module_text 列
ALTER TABLE sys_oper_log
ADD COLUMN IF NOT EXISTS module_text varchar(100) DEFAULT NULL COMMENT '模块标题' AFTER module;

-- 2. 添加其他可能缺失的字段
ALTER TABLE sys_oper_log
ADD COLUMN IF NOT EXISTS request_method varchar(10) DEFAULT NULL COMMENT '请求方法' AFTER oper_url;

-- 3. 添加索引优化
CREATE INDEX IF NOT EXISTS idx_oper_log_create_time ON sys_oper_log(create_time);
CREATE INDEX IF NOT EXISTS idx_oper_log_oper_name ON sys_oper_log(oper_name);

-- 完成
SELECT 'Database patch applied successfully' AS message;
