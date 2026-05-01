package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 项目预览VO（用于合同起草向导）
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ProjectPreviewVO {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目编号
     */
    private String projectCode;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 中标供应商ID
     */
    private Long winningSupplierId;

    /**
     * 中标供应商名称
     */
    private String winningSupplierName;

    /**
     * 中标金额
     */
    private BigDecimal winningAmount;

    /**
     * 交付地址
     */
    private String deliveryAddress;

    /**
     * 付款条件
     */
    private String paymentTerms;

    /**
     * 交货日期
     */
    private LocalDate deliveryDate;
}