package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.bidding.*;
import com.hjxh.srm.entity.BidProject;
import com.hjxh.srm.vo.bidding.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 招标项目服务接口（增强版）
 *
 * @author hjxh
 * @date 2026
 */
public interface BidProjectService extends IService<BidProject> {

    // ==================== 招标项目管理 ====================

    /**
     * 分页查询招标项目
     */
    PageResult<BidProjectVO> queryPage(BidProjectQueryDTO query);

    /**
     * 获取招标项目详情（含物料明细、文件、邀请供应商）
     */
    BidProjectVO getDetailById(Long id);

    /**
     * 保存招标项目（含物料明细）
     */
    void saveProject(BidProjectSaveDTO dto);

    /**
     * 更新招标项目（含物料明细）
     */
    void updateProject(BidProjectSaveDTO dto);

    /**
     * 删除招标项目
     */
    void deleteProjects(List<Long> ids);

    /**
     * 发布招标
     */
    void publishProject(Long id);

    /**
     * 撤销招标
     */
    void revokeProject(Long id);

    /**
     * 克隆招标项目
     */
    Long cloneProject(Long id);

    // ==================== 物料明细管理 ====================

    /**
     * 获取招标物料明细列表
     */
    List<BidProjectItemVO> getProjectItems(Long projectId);

    /**
     * 保存物料明细
     */
    void saveProjectItems(Long projectId, List<BidProjectSaveDTO.BidItemDTO> items);

    /**
     * 删除物料明细
     */
    void deleteProjectItems(List<Long> itemIds);

    // ==================== 文件管理 ====================

    /**
     * 获取招标文件列表
     */
    List<BidProjectFileVO> getProjectFiles(Long projectId);

    /**
     * 上传招标文件
     */
    void uploadProjectFile(Long projectId, Integer fileType, String fileName, String filePath, Long fileSize);

    /**
     * 删除招标文件
     */
    void deleteProjectFile(Long fileId);

    /**
     * 下载招标文件
     */
    BidProjectFileVO downloadProjectFile(Long fileId);

    // ==================== 邀请供应商管理 ====================

    /**
     * 获取邀请供应商列表
     */
    List<BidInviteSupplierVO> getInviteSuppliers(Long projectId);

    /**
     * 添加邀请供应商
     */
    void addInviteSuppliers(Long projectId, List<Long> supplierIds);

    /**
     * 发送邀请通知
     */
    void sendInviteNotification(Long projectId, Long supplierId);

    /**
     * 批量发送邀请通知
     */
    void sendInviteNotifications(Long projectId);

    /**
     * 撤回邀请
     */
    void cancelInvite(Long projectId, Long supplierId);

    /**
     * 供应商接受/拒绝邀请
     */
    void respondInvite(Long projectId, Integer accept, String refuseReason);

    // ==================== 投标管理 ====================

    /**
     * 投标
     */
    void submitBid(Long projectId, BidSubmitDTO dto);

    /**
     * 获取供应商可见的招标项目
     */
    List<BidProjectVO> listForSupplier(Long supplierId);

    /**
     * 获取招标项目的投标记录列表
     */
    List<BidRecordVO> getBidRecords(Long projectId);

    /**
     * 获取供应商的投标记录列表
     */
    List<BidRecordVO> getSupplierBidRecords(Long supplierId);

    /**
     * 获取投标详情（含物料明细报价）
     */
    BidRecordVO getTenderDetail(Long tenderId);

    // ==================== 开标管理 ====================

    /**
     * 开标
     */
    void openBid(Long id);

    /**
     * 获取开标记录
     */
    List<BidOpeningRecordVO> getOpeningRecords(Long projectId);

    /**
     * 废标处理
     */
    void invalidBid(Long tenderId, String invalidReason);

    // ==================== 评标管理 ====================

    /**
     * 获取评标委员会
     */
    List<BidCommitteeVO> getEvaluationCommittee(Long projectId);

    /**
     * 设置评标委员会
     */
    void setEvaluationCommittee(BidCommitteeDTO dto);

    /**
     * 获取评标标准
     */
    List<BidCriteriaVO> getEvaluationCriteria(Long projectId);

    /**
     * 设置评标标准
     */
    void setEvaluationCriteria(BidCriteriaDTO dto);

    /**
     * 评委提交评分
     */
    void submitEvaluationScore(List<BidEvaluationScoreDTO> scores);

    /**
     * 获取评委的评分情况
     */
    List<BidEvaluationScoreVO> getEvaluatorScores(Long projectId, Long evaluatorId);

    /**
     * 计算评标结果
     */
    void calculateEvaluationResult(Long projectId);

    /**
     * 获取评标结果
     */
    List<BidEvaluationResultVO> getEvaluationResults(Long projectId);

    // ==================== 定标管理 ====================

    /**
     * 定标
     */
    void awardBid(Long projectId, BidAwardDTO dto);

    /**
     * 获取定标记录
     */
    BidAwardRecordVO getAwardRecord(Long projectId);

    /**
     * 发送中标通知书
     */
    void sendAwardNotice(Long projectId);

    /**
     * 退还保证金
     */
    void refundBond(Long projectId, Long supplierId);

    // ==================== 公告管理 ====================

    /**
     * 获取公告列表
     */
    List<BidAnnouncementVO> getAnnouncements(Long projectId);

    /**
     * 保存公告
     */
    void saveAnnouncement(BidAnnouncementSaveDTO dto);

    /**
     * 发布公告
     */
    void publishAnnouncement(Long announcementId);

    /**
     * 删除公告
     */
    void deleteAnnouncement(Long announcementId);

    // ==================== 历史价格 ====================

    /**
     * 查询历史价格
     */
    List<BidHistoryPriceVO> getHistoryPrices(String itemCode, String itemName);

    // ==================== 模板管理 ====================

    /**
     * 获取模板列表
     */
    List<BidTemplateVO> getTemplates(Integer templateType);

    /**
     * 保存模板
     */
    void saveTemplate(BidTemplateVO dto);

    /**
     * 删除模板
     */
    void deleteTemplate(Long templateId);
}
