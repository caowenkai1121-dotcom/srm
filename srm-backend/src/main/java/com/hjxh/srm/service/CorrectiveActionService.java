package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.dto.quality.CorrectiveActionDTO;
import com.hjxh.srm.entity.CorrectiveAction;
import com.hjxh.srm.vo.quality.CorrectiveActionVO;

import java.util.List;

/**
 * 纠正预防措施服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface CorrectiveActionService extends IService<CorrectiveAction> {

    /**
     * 创建纠正预防措施
     *
     * @param dto 措施DTO
     * @return 措施ID
     */
    Long createAction(CorrectiveActionDTO dto);

    /**
     * 更新纠正预防措施
     *
     * @param dto 措施DTO
     */
    void updateAction(CorrectiveActionDTO dto);

    /**
     * 开始实施
     *
     * @param id 措施ID
     */
    void startImplementation(Long id);

    /**
     * 完成实施
     *
     * @param id 措施ID
     */
    void completeImplementation(Long id);

    /**
     * 验证措施效果
     *
     * @param id 措施ID
     * @param result 验证结果：1-有效，2-部分有效，3-无效
     * @param note 验证说明
     */
    void verifyAction(Long id, Integer result, String note);

    /**
     * 关闭措施
     *
     * @param id 措施ID
     */
    void closeAction(Long id);

    /**
     * 获取措施详情
     *
     * @param id 措施ID
     * @return 措施详情
     */
    CorrectiveActionVO getActionDetail(Long id);

    /**
     * 根据8D报告ID查询措施列表
     *
     * @param reportId 8D报告ID
     * @return 措施列表
     */
    List<CorrectiveActionVO> listByReportId(Long reportId);

    /**
     * 查询逾期的措施
     *
     * @return 逾期措施列表
     */
    List<CorrectiveActionVO> listOverdueActions();
}