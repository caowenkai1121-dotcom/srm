package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 合同审批流程配置VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractApprovalConfigVO {

    /**
     * 配置ID
     */
    private Long id;

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 合同类型：1-采购合同，2-框架协议，null-通用
     */
    private Integer contractType;

    /**
     * 合同类型名称
     */
    private String contractTypeName;

    /**
     * 金额下限（元）
     */
    private BigDecimal amountMin;

    /**
     * 金额上限（元）
     */
    private BigDecimal amountMax;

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

    /**
     * 审批节点列表
     */
    private List<ContractApprovalNodeVO> nodes;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 创建人
     */
    private String createBy;
}