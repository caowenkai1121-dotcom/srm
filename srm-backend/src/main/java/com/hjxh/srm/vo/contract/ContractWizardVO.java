package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 合同起草向导VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractWizardVO {

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 模板类型
     */
    private Integer templateType;

    /**
     * 标准条款列表
     */
    private List<ContractTermVO> standardTerms;

    /**
     * 可选条款列表
     */
    private List<ContractTermVO> optionalTerms;

    /**
     * 建议的付款方式
     */
    private String suggestedPaymentMethod;

    /**
     * 建议的交货条款
     */
    private String suggestedDeliveryTerms;

    /**
     * 供应商信息预览
     */
    private SupplierPreviewVO supplierPreview;

    /**
     * 项目信息预览
     */
    private ProjectPreviewVO projectPreview;
}