package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.sourcing.SourcingRequestQueryDTO;
import com.hjxh.srm.dto.sourcing.SourcingRequestSaveDTO;
import com.hjxh.srm.entity.SourcingRequest;
import com.hjxh.srm.vo.sourcing.SourcingRequestVO;

import java.util.List;

/**
 * 寻源需求服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface SourcingRequestService extends IService<SourcingRequest> {

    /**
     * 分页查询寻源需求
     */
    PageResult<SourcingRequestVO> queryPage(SourcingRequestQueryDTO query);

    /**
     * 获取需求详情（含物料明细）
     */
    SourcingRequestVO getDetailById(Long id);

    /**
     * 保存需求（含物料明细）
     */
    void saveRequest(SourcingRequestSaveDTO dto);

    /**
     * 更新需求（含物料明细）
     */
    void updateRequest(SourcingRequestSaveDTO dto);

    /**
     * 删除需求
     */
    void deleteRequests(List<Long> ids);

    /**
     * 提交审批
     */
    void submitApproval(Long id);

    /**
     * 审批通过
     */
    void approve(Long id, String approvalOpinion);

    /**
     * 审批驳回
     */
    void reject(Long id, String approvalOpinion);

    /**
     * 取消需求
     */
    void cancelRequest(Long id);

    /**
     * 转招标项目
     */
    Long convertToProject(Long id);

    /**
     * 获取待审批需求列表
     */
    List<SourcingRequestVO> listPendingApproval();

    /**
     * 获取当前用户可操作的需求列表
     */
    List<SourcingRequestVO> listForCurrentUser();
}
