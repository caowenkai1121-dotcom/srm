package com.hjxh.srm.vo.contract;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 合同版本VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractVersionVO {

    /**
     * 版本ID
     */
    private Long id;

    /**
     * 合同ID
     */
    private Long contractId;

    /**
     * 版本号
     */
    private Integer versionNumber;

    /**
     * 版本说明
     */
    private String versionDescription;

    /**
     * 版本文件路径
     */
    private String versionFile;

    /**
     * 版本状态：1-历史版本，2-当前版本
     */
    private Integer versionStatus;

    /**
     * 版本状态名称
     */
    private String versionStatusName;

    /**
     * 变更原因
     */
    private String changeReason;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    private String createBy;
}