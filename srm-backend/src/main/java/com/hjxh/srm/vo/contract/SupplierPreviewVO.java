package com.hjxh.srm.vo.contract;

import lombok.Data;

/**
 * 供应商预览VO（用于合同起草向导）
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class SupplierPreviewVO {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 供应商编码
     */
    private String supplierCode;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 地址
     */
    private String address;

    /**
     * 开户行
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;
}