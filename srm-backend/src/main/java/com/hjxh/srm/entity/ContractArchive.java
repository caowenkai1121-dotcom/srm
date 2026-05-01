package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 合同归档记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_archive")
public class ContractArchive extends BaseEntity {

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 归档编号
     */
    private String archiveCode;

    /**
     * 归档状态：1-待归档，2-已归档
     */
    private Integer archiveStatus;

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
}