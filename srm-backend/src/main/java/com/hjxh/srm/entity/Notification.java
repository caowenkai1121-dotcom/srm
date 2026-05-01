package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息通知实体
 *
 * @author hjxh
 * @date 2026
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_notification")
public class Notification extends BaseEntity {

    /** 接收用户ID */
    private Long userId;

    /** 供应商ID（供应商端消息） */
    private Long supplierId;

    /** 通知标题 */
    private String title;

    /** 通知内容 */
    private String content;

    /** 通知类型：1-系统通知, 2-业务提醒, 3-预警通知, 4-评价通知, 5-审批通知 */
    private Integer type;

    /** 紧急程度：1-普通, 2-重要, 3-紧急 */
    private Integer level;

    /** 业务类型 */
    private String businessType;

    /** 业务ID */
    private Long businessId;

    /** 是否已读：0-未读, 1-已读 */
    private Integer isRead;

    /** 读取时间 */
    private LocalDateTime readTime;
}
