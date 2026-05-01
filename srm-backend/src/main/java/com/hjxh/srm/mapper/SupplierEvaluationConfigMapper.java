package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.SupplierEvaluationConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应商评估配置Mapper
 *
 * @author hjxh
 * @date 2024
 */
@Mapper
public interface SupplierEvaluationConfigMapper extends BaseMapper<SupplierEvaluationConfig> {

    /**
     * 查询默认配置
     */
    SupplierEvaluationConfig selectDefaultConfig();

    /**
     * 查询启用的配置列表
     */
    List<SupplierEvaluationConfig> selectActiveConfigs();
}
