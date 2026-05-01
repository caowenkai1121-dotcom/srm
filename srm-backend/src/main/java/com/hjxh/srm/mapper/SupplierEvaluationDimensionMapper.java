package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.SupplierEvaluationDimension;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应商评估维度Mapper
 *
 * @author hjxh
 * @date 2024
 */
@Mapper
public interface SupplierEvaluationDimensionMapper extends BaseMapper<SupplierEvaluationDimension> {

    /**
     * 根据配置ID查询维度列表
     */
    List<SupplierEvaluationDimension> selectByConfigId(@Param("configId") Long configId);
}
