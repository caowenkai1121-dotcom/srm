package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 合同归档VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractArchiveVO {

    /**
     * 归档ID
     */
    private Long id;

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 合同编号
     */
    private String contractCode;

    /**
     * 合同名称
     */
    private String contractName;

    /**
     * 归档编号
     */
    private String archiveCode;

    /**
     * 归档状态：1-待归档，2-已归档
     */
    private Integer archiveStatus;

    /**
     * 归档状态名称
     */
    private String archiveStatusName;

    /**
     * 归档位置
     */
    private String archiveLocation;

    /**
     * 归档日期
     */
    private LocalDate archiveDate;

    /**
     * 归档人ID
     */
    private Long archiverId;

    /**
     * 归档人姓名
     */
    private String archiverName;

    /**
     * 备注
     */
    private String archiveRemark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}