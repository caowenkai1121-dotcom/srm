package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.dto.sourcing.SourcingComparisonDTO;
import com.hjxh.srm.entity.SourcingComparison;
import com.hjxh.srm.vo.sourcing.SourcingComparisonVO;

/**
 * 比价分析服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface SourcingComparisonService extends IService<SourcingComparison> {

    /**
     * 根据询价单ID获取比价分析
     */
    SourcingComparisonVO getByInquiryId(Long inquiryId);

    /**
     * 生成比价分析
     */
    SourcingComparisonVO generateComparison(Long inquiryId, Integer comparisonMethod);

    /**
     * 保存比价分析
     */
    void saveComparison(SourcingComparisonDTO dto);

    /**
     * 确认比价结果
     */
    void confirmComparison(Long id);

    /**
     * 获取比价详情
     */
    SourcingComparisonVO getDetailById(Long id);
}
