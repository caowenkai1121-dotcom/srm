package com.hjxh.srm.vo.finance;



import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 差异处理VO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class FinanceDiffHandleVO {

    private Long id;

    private Long reconciliationId;

    private String reconciliationCode;

    private Long detailId;

    private String orderCode;

    private Integer diffType;

    private String diffTypeName;

    private BigDecimal diffAmount;

    private Integer handleType;

    private String handleTypeName;

    private String handleRemark;

    private Integer handleStatus;

    private String handleStatusName;

    private String handleBy;

    private LocalDateTime handleTime;

    private String auditBy;

    private LocalDateTime auditTime;
}