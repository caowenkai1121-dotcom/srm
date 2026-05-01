package com.hjxh.srm.dto.contract;

import lombok.Data;

/**
 * 合同起草向导DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractWizardDTO {

    /**
     * 模板类型：1-采购合同模板，2-框架协议模板，3-服务合同模板
     */
    private Integer templateType;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 招标项目ID
     */
    private Long projectId;

    /**
     * 寻源需求ID
     */
    private Long sourcingRequestId;

    /**
     * 合同类型
     */
    private Integer contractType;

    /**
     * 是否使用标准条款
     */
    private Boolean useStandardTerms;
}