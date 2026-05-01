package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.finance.*;
import com.hjxh.srm.entity.FinanceReconciliation;
import com.hjxh.srm.vo.finance.FinanceDiffHandleVO;
import com.hjxh.srm.vo.finance.FinanceReconciliationVO;

import java.util.List;

/**
 * 对账服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface FinanceReconciliationService extends IService<FinanceReconciliation> {

    /**
     * 分页查询对账单列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<FinanceReconciliationVO> queryPage(FinanceReconciliationQueryDTO query);

    /**
     * 根据ID查询对账单详情
     *
     * @param id 对账单ID
     * @return 对账单详情
     */
    FinanceReconciliationVO getDetailById(Long id);

    /**
     * 自动生成对账单
     *
     * @param dto 生成参数
     * @return 对账单ID
     */
    Long generateReconciliation(FinanceReconciliationGenerateDTO dto);

    /**
     * 在线确认对账
     *
     * @param dto 确认参数
     */
    void confirmReconciliation(FinanceReconciliationConfirmDTO dto);

    /**
     * 提出异议
     *
     * @param id 对账单ID
     * @param reason 异议原因
     */
    void objectReconciliation(Long id, String reason);

    /**
     * 处理差异
     *
     * @param dto 处理参数
     */
    void handleDiff(FinanceDiffHandleDTO dto);

    /**
     * 审核差异处理
     *
     * @param handleId 处理记录ID
     * @param approved 是否通过
     * @param opinion 审核意见
     */
    void auditDiffHandle(Long handleId, Boolean approved, String opinion);

    /**
     * 获取差异处理记录列表
     *
     * @param reconciliationId 对账单ID
     * @return 处理记录列表
     */
    List<FinanceDiffHandleVO> getDiffHandleList(Long reconciliationId);

    /**
     * 删除对账单
     *
     * @param ids 对账单ID列表
     */
    void deleteReconciliations(List<Long> ids);
}