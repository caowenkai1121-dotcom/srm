package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 合同审批流程配置实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_approval_config")
public class ContractApprovalConfig extends BaseEntity {

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 合同类型：1-采购合同，2-框架协议，null-通用
     */
    private Integer contractType;

    /**
     * 金额下限（元）
     */
    private java.math.BigDecimal amountMin;

    /**
     * 金额上限（元）
     */
    private java.math.BigDecimal amountMax;

    /**
     * 审批节点数
     */
    private Integer nodeCount;

    /**
     * 是否启用：1-启用，0-禁用
     */
    private Integer enabled;

    /**
     * 配置描述
     */
    private String description;
}