package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.NonConformanceReport;
import org.apache.ibatis.annotations.Mapper;

/**
 * 不合格品处理报告Mapper
 *
 * @author hjxh
 * @date 2024
 */
@Mapper
public interface NonConformanceReportMapper extends BaseMapper<NonConformanceReport> {
}