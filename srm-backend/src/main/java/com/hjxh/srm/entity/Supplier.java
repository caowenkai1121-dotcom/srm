package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 供应商实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier")
public class Supplier extends BaseEntity {

    /**
     * 供应商编码
     */
    private String supplierCode;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 简称
     */
    private String shortName;

    /**
     * 供应品类IDs（逗号分隔）
     */
    private String categoryIds;

    /**
     * 供应商等级：1-战略，2-核心，3-一般，4-受限
     */
    private Integer supplierLevel;

    /**
     * 供应商状态：1-注册，2-准入，3-潜在，4-合格，5-淘汰，6-黑名单
     */
    private Integer supplierStatus;

    /**
     * 统一社会信用代码
     */
    private String creditCode;

    /**
     * 法人代表
     */
    private String legalPerson;

    /**
     * 注册资本（万元）
     */
    private BigDecimal registeredCapital;

    /**
     * 成立日期
     */
    private LocalDate establishDate;

    /**
     * 企业类型
     */
    private String companyType;

    /**
     * 企业性质：国企/民企/外企/合资
     */
    private String companyNature;

    /**
     * 经营范围
     */
    private String businessScope;

    /**
     * 员工人数
     */
    private Integer employeeCount;

    /**
     * 年营业额（万元）
     */
    private BigDecimal annualRevenue;

    /**
     * 公司网址
     */
    private String website;

    /**
     * 所属行业
     */
    private String industry;

    /**
     * 是否VIP：0-否，1-是
     */
    private Integer isVip;

    /**
     * 信用评级：AAA/AA/A/BBB/BB/B/CCC
     */
    private String creditRating;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 区
     */
    private String district;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系邮箱
     */
    private String contactEmail;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 税号
     */
    private String taxNumber;

    /**
     * 公司简介
     */
    private String companyIntro;

    /**
     * 合作开始时间
     */
    private LocalDate cooperationStartDate;

    /**
     * 最后合作时间
     */
    private LocalDate lastCooperationDate;

    /**
     * 累计采购金额
     */
    private BigDecimal totalPurchaseAmount;

    /**
     * 累计订单数量
     */
    private Integer totalOrderCount;

    /**
     * 审批状态：0-待提交，1-审批中，2-通过，3-拒绝
     */
    private Integer approveStatus;

    /**
     * 当前审批层级
     */
    private Integer currentApproveLevel;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 协同门户开通状态：0-未开通 1-已开通
     */
    private Integer portalEnabled;

    /**
     * 协同门户开通时间
     */
    private LocalDateTime portalOpenTime;

    /**
     * 综合评分
     */
    private BigDecimal compositeScore;

    /**
     * 风险分值（0-100）
     */
    private Integer riskScore;

    /**
     * 活跃度：1-不活跃 2-低活跃 3-一般 4-较活跃 5-非常活跃
     */
    private Integer activityLevel;

    /**
     * 合作状态：normal-正常 warning-预警 frozen-冻结 stopped-停止
     */
    private String cooperationStatus;

    /**
     * 生命周期阶段
     */
    private String lifecycleStage;
}
