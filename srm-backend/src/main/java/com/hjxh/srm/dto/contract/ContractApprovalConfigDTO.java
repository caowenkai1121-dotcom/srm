package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 合同审批流程配置DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractApprovalConfigDTO {

    /**
     * 配置ID（修改时传入）
     */
    private Long id;

    /**
     * 配置名称
     */
    @NotBlank(message = "配置名称不能为空")
    private String configName;

    /**
     * 合同类型：1-采购合同，2-框架协议，null-通用
     */
    private Integer contractType;

    /**
     * 金额下限（元）
     */
    private BigDecimal amountMin;

    /**
     * 金额上限（元）
     */
    private BigDecimal amountMax;

    /**
     * 是否启用：1-启用，0-禁用
     */
    private Integer enabled;

    /**
     * 配置描述
     */
    private String description;

    /**
     * 审批节点列表
     */
    private java.util.List<ContractApprovalNodeDTO> nodes;
}