package com.hjxh.srm.dto;

import lombok.Data;

/**
 * 基础DTO
 *
 * @author hjxh
 * @date 2024
 */
@Data
public class BaseDTO {

    /**
     * 当前页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 10;
}
