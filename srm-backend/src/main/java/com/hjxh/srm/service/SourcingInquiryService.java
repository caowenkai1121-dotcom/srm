package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.sourcing.SourcingInquiryQueryDTO;
import com.hjxh.srm.dto.sourcing.SourcingInquirySaveDTO;
import com.hjxh.srm.entity.SourcingInquiry;
import com.hjxh.srm.vo.sourcing.SourcingInquiryVO;

import java.util.List;

/**
 * 询价单服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface SourcingInquiryService extends IService<SourcingInquiry> {

    /**
     * 分页查询询价单列表
     */
    PageResult<SourcingInquiryVO> queryPage(SourcingInquiryQueryDTO query);

    /**
     * 根据ID查询询价单详情
     */
    SourcingInquiryVO getDetailById(Long id);

    /**
     * 保存询价单
     */
    void saveInquiry(SourcingInquirySaveDTO dto);

    /**
     * 更新询价单
     */
    void updateInquiry(SourcingInquirySaveDTO dto);

    /**
     * 删除询价单
     */
    void deleteInquiries(List<Long> ids);

    /**
     * 发布询价
     */
    void publishInquiry(Long id);

    /**
     * 截止询价
     */
    void closeInquiry(Long id);

    /**
     * 取消询价
     */
    void cancelInquiry(Long id);

    /**
     * 添加邀请供应商
     */
    void addSuppliers(Long inquiryId, List<Long> supplierIds);

    /**
     * 移除邀请供应商
     */
    void removeSupplier(Long inquiryId, Long supplierId);

    /**
     * 发送邀请通知
     */
    void sendInviteNotification(Long inquiryId, Long supplierId);

    /**
     * 批量发送邀请通知
     */
    void sendInviteNotifications(Long inquiryId);

    /**
     * 定标
     */
    void awardInquiry(Long inquiryId, Long supplierId, String reason);

    /**
     * 转招标项目
     */
    Long convertToProject(Long inquiryId);

    /**
     * 提交审批
     */
    void submitApproval(Long id);

    /**
     * 审批通过
     */
    void approve(Long id, String opinion);

    /**
     * 审批驳回
     */
    void reject(Long id, String opinion);

    /**
     * 获取供应商待报价列表
     */
    List<SourcingInquiryVO> listForSupplier(Long supplierId);
}
