package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 合同VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractVO {

    /**
     * 合同ID
     */
    private Long id;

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
     * 供应商名称
     */
    private String supplierName;

    /**
     * 供应商编码
     */
    private String supplierCode;

    /**
     * 合同类型：1-采购合同，2-框架协议
     */
    private Integer contractType;

    /**
     * 合同类型名称
     */
    private String contractTypeName;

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
     * 合同状态：1-草稿，2-审批中，3-已签订，4-执行中，5-已完成，6-已终止
     */
    private Integer contractStatus;

    /**
     * 合同状态名称
     */
    private String contractStatusName;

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
     * 盖章文件
     */
    private String sealFile;

    /**
     * 关联招标项目ID
     */
    private Long projectId;

    /**
     * 招标项目编号
     */
    private String projectCode;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 当前版本号
     */
    private Integer currentVersion;

    /**
     * 履约进度百分比
     */
    private BigDecimal progressPercent;

    /**
     * 已付款金额
     */
    private BigDecimal paidAmount;

    /**
     * 剩余天数
     */
    private Long remainingDays;

    /**
     * 是否即将到期（30天内）
     */
    private Boolean expiringSoon;

    /**
     * 审批记录列表
     */
    private List<ContractApprovalVO> approvalList;

    /**
     * 版本历史列表
     */
    private List<ContractVersionVO> versionList;

    /**
     * 履约进度列表
     */
    private List<ContractProgressVO> progressList;

    /**
     * 变更记录列表
     */
    private List<ContractChangeVO> changeList;

    /**
     * 归档信息
     */
    private ContractArchiveVO archiveInfo;
}