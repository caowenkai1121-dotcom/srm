package com.hjxh.srm.vo.contract;

import lombok.Data;

/**
 * 合同条款VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractTermVO {

    /**
     * 条款ID
     */
    private Long termId;

    /**
     * 条款编号
     */
    private String termCode;

    /**
     * 条款名称
     */
    private String termName;

    /**
     * 条款内容
     */
    private String termContent;

    /**
     * 条款类型：1-标准条款，2-可选条款
     */
    private Integer termType;

    /**
     * 是否必选
     */
    private Boolean required;

    /**
     * 排序序号
     */
    private Integer sortOrder;
}