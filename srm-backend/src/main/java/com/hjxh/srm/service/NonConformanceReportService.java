package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.dto.quality.NonConformanceReportDTO;
import com.hjxh.srm.entity.NonConformanceReport;
import com.hjxh.srm.vo.quality.NonConformanceReportVO;

import java.util.List;

/**
 * 不合格品处理报告服务接口（8D报告）
 *
 * @author hjxh
 * @date 2024
 */
public interface NonConformanceReportService extends IService<NonConformanceReport> {

    /**
     * 创建8D报告
     *
     * @param dto 8D报告DTO
     * @return 报告ID
     */
    Long createReport(NonConformanceReportDTO dto);

    /**
     * 更新8D报告
     *
     * @param dto 8D报告DTO
     */
    void updateReport(NonConformanceReportDTO dto);

    /**
     * 提交8D报告审核
     *
     * @param id 报告ID
     */
    void submitForReview(Long id);

    /**
     * 审核8D报告
     *
     * @param id 报告ID
     * @param approved 是否通过
     * @param remark 备注
     */
    void reviewReport(Long id, Boolean approved, String remark);

    /**
     * 完成措施实施
     *
     * @param id 报告ID
     */
    void completeImplementation(Long id);

    /**
     * 验证措施效果
     *
     * @param id 报告ID
     * @param effective 是否有效
     * @param note 验证说明
     */
    void verifyEffectiveness(Long id, Boolean effective, String note);

    /**
     * 关闭8D报告
     *
     * @param id 报告ID
     */
    void closeReport(Long id);

    /**
     * 获取报告详情
     *
     * @param id 报告ID
     * @return 报告详情
     */
    NonConformanceReportVO getReportDetail(Long id);

    /**
     * 根据供应商ID查询8D报告列表
     *
     * @param supplierId 供应商ID
     * @return 8D报告列表
     */
    List<NonConformanceReportVO> listBySupplierId(Long supplierId);

    /**
     * 根据来料检验ID查询8D报告
     *
     * @param inspectionId 来料检验ID
     * @return 8D报告
     */
    NonConformanceReportVO getByInspectionId(Long inspectionId);
}