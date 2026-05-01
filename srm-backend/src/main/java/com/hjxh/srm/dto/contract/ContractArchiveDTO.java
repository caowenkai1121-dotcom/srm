package com.hjxh.srm.dto.contract;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 合同归档DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class ContractArchiveDTO {

    /**
     * 合同ID
     */
    @NotNull(message = "合同ID不能为空")
    private Long contractId;

    /**
     * 归档位置
     */
    private String archiveLocation;

    /**
     * 归档日期
     */
    private LocalDate archiveDate;

    /**
     * 备注
     */
    private String archiveRemark;
}