SET NAMES utf8mb4;

-- 添加供应商生命周期记录表缺失字段
ALTER TABLE supplier_lifecycle ADD COLUMN operate_type VARCHAR(50) COMMENT '操作类型' AFTER to_stage;
ALTER TABLE supplier_lifecycle ADD COLUMN operate_content VARCHAR(500) COMMENT '操作内容描述' AFTER operate_type;

-- 为供应商添加测试生命周期记录
INSERT INTO supplier_lifecycle (supplier_id, stage, from_stage, to_stage, operate_type, operate_content, change_reason, operator_name, operate_time, create_time, update_time, deleted)
SELECT id, 'register', NULL, 'register', 'create', '供应商注册成功', '供应商首次注册', '系统', NOW(), NOW(), NOW(), 0
FROM supplier WHERE deleted = 0 AND NOT EXISTS (SELECT 1 FROM supplier_lifecycle WHERE supplier_lifecycle.supplier_id = supplier.id);
