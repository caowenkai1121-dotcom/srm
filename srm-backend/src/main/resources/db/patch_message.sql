SET NAMES utf8mb4;

-- 消息表
CREATE TABLE IF NOT EXISTS sys_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    type VARCHAR(20) NOT NULL DEFAULT 'system' COMMENT '消息类型：system-系统 approval-审批 order-订单 quality-质量',
    title VARCHAR(200) NOT NULL COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    link_url VARCHAR(500) COMMENT '关联链接',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息表';

-- 插入测试消息
INSERT INTO sys_message (user_id, type, title, content, link_url, is_read) VALUES
(1, 'system', '系统升级通知', 'SRM系统已升级到新版本，新增消息中心功能。', NULL, 0),
(1, 'approval', '供应商准入审批', '供应商"北京食品有限公司"准入申请待审批。', '/supplier/entry', 0),
(1, 'order', '采购订单提醒', '采购订单 PO202404001 已到交付日期。', '/procurement/order', 1);
