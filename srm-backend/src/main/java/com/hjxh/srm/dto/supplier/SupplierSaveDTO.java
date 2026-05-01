package com.hjxh.srm.dto.supplier;



import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 供应商保存DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class SupplierSaveDTO {

    private Long id;

    @NotBlank(message = "供应商名称不能为空")
    private String supplierName;

    private String shortName;

    private List<Long> categoryIds;

    private Integer supplierLevel;

    private Integer supplierStatus;

    @NotBlank(message = "统一社会信用代码不能为空")
    private String creditCode;

    private String legalPerson;

    private BigDecimal registeredCapital;

    private LocalDate establishDate;

    private String companyType;

    private String companyNature;

    private String businessScope;

    private Integer employeeCount;

    private BigDecimal annualRevenue;

    private String website;

    private String industry;

    private Integer isVip;

    private String creditRating;

    private LocalDate cooperationStartDate;

    private String province;

    private String city;

    private String district;

    private String address;

    private String contactPerson;

    private String contactPhone;

    private String contactEmail;

    private String bankName;

    private String bankAccount;

    private String taxNumber;

    private String companyIntro;

    private Integer status;

    private String remark;
}
