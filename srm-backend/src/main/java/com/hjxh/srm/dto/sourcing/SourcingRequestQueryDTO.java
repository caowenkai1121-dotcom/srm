package com.hjxh.srm.dto.sourcing;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 寻源需求查询DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class SourcingRequestQueryDTO {

    /**
     * 需求编号
     */
    private String requestCode;

    /**
     * 需求名称
     */
    private String requestName;

    /**
     * 需求类型
     */
    private Integer requestType;

    /**
     * 紧急程度
     */
    private Integer urgency;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 申请部门ID
     */
    private Long deptId;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
