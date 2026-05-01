package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 招标模板Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidTemplateMapper extends BaseMapper<BidTemplate> {

    /**
     * 根据模板类型查询模板列表
     */
    List<BidTemplate> selectByTemplateType(@Param("templateType") Integer templateType);

    /**
     * 获取默认模板
     */
    BidTemplate selectDefaultTemplate(@Param("templateType") Integer templateType);
}
