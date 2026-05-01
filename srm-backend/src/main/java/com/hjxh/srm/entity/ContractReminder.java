package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 合同提醒记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_reminder")
public class ContractReminder extends BaseEntity {

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 提醒类型：1-续签提醒，2-到期预警，3-付款提醒
     */
    private Integer reminderType;

    /**
     * 提醒日期
     */
    private LocalDate reminderDate;

    /**
     * 提醒状态：1-待提醒，2-已提醒，3-已处理
     */
    private Integer reminderStatus;

    /**
     * 提醒方式：1-系统消息，2-邮件，3-短信
     */
    private Integer reminderMethod;

    /**
     * 提醒内容
     */
    private String reminderContent;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 实际提醒时间
     */
    private LocalDateTime actualReminderTime;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
}