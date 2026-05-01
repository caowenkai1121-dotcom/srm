package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 合同提醒DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractReminderDTO {

    /**
     * 合同ID
     */
    @NotNull(message = "合同ID不能为空")
    private Long contractId;

    /**
     * 提醒类型：1-续签提醒，2-到期预警，3-付款提醒
     */
    @NotNull(message = "提醒类型不能为空")
    private Integer reminderType;

    /**
     * 提醒日期
     */
    private java.time.LocalDate reminderDate;

    /**
     * 提醒方式：1-系统消息，2-邮件，3-短信
     */
    private Integer reminderMethod;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 提醒内容
     */
    private String reminderContent;
}