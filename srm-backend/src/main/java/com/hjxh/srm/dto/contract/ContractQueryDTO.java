package com.hjxh.srm.dto.contract;

import com.hjxh.srm.dto.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 合同查询DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ContractQueryDTO extends BaseDTO {

    /**
     * 合同编号
     */
    private String contractCode;

    /**
     * 合同名称
     */
    private String contractName;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 合同类型：1-采购合同，2-框架协议
     */
    private Integer contractType;

    /**
     * 合同状态：1-草稿，2-审批中，3-已签订，4-执行中，5-已完成，6-已终止
     */
    private Integer contractStatus;

    /**
     * 合同ID（用于变更查询）
     */
    private Long contractId;
}
