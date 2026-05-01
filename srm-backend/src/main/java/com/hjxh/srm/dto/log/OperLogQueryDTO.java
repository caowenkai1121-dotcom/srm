package com.hjxh.srm.dto.log;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志查询DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class OperLogQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 20;

    /**
     * 操作模块
     */
    private String module;

    /**
     * 操作类型
     */
    private String operationType;

    /**
     * 操作状态
     */
    private Integer status;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}
