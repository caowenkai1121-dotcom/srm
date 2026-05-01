package com.hjxh.srm.vo.supplier;



import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class SupplierVO {

    private Long id;

    private String supplierCode;

    private String supplierName;

    private String shortName;

    private String categoryIds;

    private List<String> categoryNames;

    private Integer supplierLevel;

    private String supplierLevelName;

    private Integer supplierStatus;

    private String supplierStatusName;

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

    private LocalDate lastCooperationDate;

    private BigDecimal totalPurchaseAmount;

    private Integer totalOrderCount;

    private Integer approveStatus;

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

    private LocalDateTime createTime;

    private String remark;
}
