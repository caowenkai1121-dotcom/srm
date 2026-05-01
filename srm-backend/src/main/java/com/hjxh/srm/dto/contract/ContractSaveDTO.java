package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 合同保存DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractSaveDTO {

    /**
     * 合同ID（修改时传入）
     */
    private Long id;

    /**
     * 合同名称
     */
    @NotBlank(message = "合同名称不能为空")
    private String contractName;

    /**
     * 供应商ID
     */
    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    /**
     * 合同类型：1-采购合同，2-框架协议
     */
    @NotNull(message = "合同类型不能为空")
    private Integer contractType;

    /**
     * 合同金额
     */
    private BigDecimal contractAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 签订日期
     */
    private LocalDate signDate;

    /**
     * 付款方式
     */
    private String paymentMethod;

    /**
     * 交货地址
     */
    private String deliveryAddress;

    /**
     * 合同文件
     */
    private String contractFile;

    /**
     * 备注
     */
    private String remark;
}
