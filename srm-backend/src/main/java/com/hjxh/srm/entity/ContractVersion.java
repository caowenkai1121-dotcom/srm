package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 合同版本记录实体
 *
 * @author hjxh
 * @date 2024
 */
@Data
@TableName("contract_version")
public class ContractVersion extends BaseEntity {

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
     * 变更原因
     */
    private String changeReason;
}