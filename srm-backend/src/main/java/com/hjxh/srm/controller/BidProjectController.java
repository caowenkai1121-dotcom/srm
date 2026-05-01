package com.hjxh.srm.controller;

import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.bidding.*;
import com.hjxh.srm.service.BidProjectService;
import com.hjxh.srm.vo.bidding.*;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 招标项目管理控制器（增强版）
 *
 * @author hjxh
 * @date 2026
 */
@RestController
@RequestMapping("/bidding/project")
public class BidProjectController {

    @Autowired
    private BidProjectService bidProjectService;

    // ==================== 招标项目管理 ====================

    @PreAuthorize("hasAuthority('bidding:project')")
    @GetMapping("/list")
    public Result<PageResult<BidProjectVO>> list(BidProjectQueryDTO query) {
        PageResult<BidProjectVO> result = bidProjectService.queryPage(query);
        return Result.success(result);
    }

    @PreAuthorize("hasAuthority('bidding:project')")
    @GetMapping("/{id}")
    public Result<BidProjectVO> getInfo(@PathVariable Long id) {
        BidProjectVO vo = bidProjectService.getDetailById(id);
        return Result.success(vo);
    }

    @PreAuthorize("hasAuthority('bidding:project:add')")
    @PostMapping
    public Result<Void> add(@Validated @RequestBody BidProjectSaveDTO dto) {
        bidProjectService.saveProject(dto);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:edit')")
    @PutMapping
    public Result<Void> edit(@Validated @RequestBody BidProjectSaveDTO dto) {
        if (dto.getId() == null) {
            return Result.error("项目ID不能为空");
        }
        bidProjectService.updateProject(dto);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:remove')")
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        bidProjectService.deleteProjects(ids);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:publish')")
    @PostMapping("/publish/{id}")
    public Result<Void> publish(@PathVariable Long id) {
        bidProjectService.publishProject(id);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:revoke')")
    @PostMapping("/revoke/{id}")
    public Result<Void> revoke(@PathVariable Long id) {
        bidProjectService.revokeProject(id);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:add')")
    @PostMapping("/clone/{id}")
    public Result<Long> cloneProject(@PathVariable Long id) {
        Long newId = bidProjectService.cloneProject(id);
        return Result.success(newId);
    }

    // ==================== 物料明细管理 ====================

    @GetMapping("/item/list/{projectId}")
    public Result<List<BidProjectItemVO>> getProjectItems(@PathVariable Long projectId) {
        List<BidProjectItemVO> items = bidProjectService.getProjectItems(projectId);
        return Result.success(items);
    }

    @PreAuthorize("hasAuthority('bidding:project:edit')")
    @PostMapping("/item/save/{projectId}")
    public Result<Void> saveProjectItems(@PathVariable Long projectId, @RequestBody List<BidProjectSaveDTO.BidItemDTO> items) {
        bidProjectService.saveProjectItems(projectId, items);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:edit')")
    @DeleteMapping("/item/{itemIds}")
    public Result<Void> deleteProjectItems(@PathVariable List<Long> itemIds) {
        bidProjectService.deleteProjectItems(itemIds);
        return Result.success();
    }

    // ==================== 文件管理 ====================

    @GetMapping("/file/list/{projectId}")
    public Result<List<BidProjectFileVO>> getProjectFiles(@PathVariable Long projectId) {
        List<BidProjectFileVO> files = bidProjectService.getProjectFiles(projectId);
        return Result.success(files);
    }

    @PreAuthorize("hasAuthority('bidding:project:edit')")
    @DeleteMapping("/file/{fileId}")
    public Result<Void> deleteProjectFile(@PathVariable Long fileId) {
        bidProjectService.deleteProjectFile(fileId);
        return Result.success();
    }

    @GetMapping("/file/download/{fileId}")
    public Result<BidProjectFileVO> downloadProjectFile(@PathVariable Long fileId) {
        BidProjectFileVO file = bidProjectService.downloadProjectFile(fileId);
        return Result.success(file);
    }

    // ==================== 邀请供应商管理 ====================

    @GetMapping("/invite/list/{projectId}")
    public Result<List<BidInviteSupplierVO>> getInviteSuppliers(@PathVariable Long projectId) {
        List<BidInviteSupplierVO> suppliers = bidProjectService.getInviteSuppliers(projectId);
        return Result.success(suppliers);
    }

    @PreAuthorize("hasAuthority('bidding:project:invite')")
    @PostMapping("/invite/{projectId}")
    public Result<Void> addInviteSuppliers(@PathVariable Long projectId, @RequestBody List<Long> supplierIds) {
        bidProjectService.addInviteSuppliers(projectId, supplierIds);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:invite')")
    @PostMapping("/invite/send/{projectId}/{supplierId}")
    public Result<Void> sendInviteNotification(@PathVariable Long projectId, @PathVariable Long supplierId) {
        bidProjectService.sendInviteNotification(projectId, supplierId);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:invite')")
    @PostMapping("/invite/send-all/{projectId}")
    public Result<Void> sendInviteNotifications(@PathVariable Long projectId) {
        bidProjectService.sendInviteNotifications(projectId);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:project:invite')")
    @DeleteMapping("/invite/{projectId}/{supplierId}")
    public Result<Void> cancelInvite(@PathVariable Long projectId, @PathVariable Long supplierId) {
        bidProjectService.cancelInvite(projectId, supplierId);
        return Result.success();
    }

    // ==================== 投标管理 ====================

    @PreAuthorize("hasAuthority('bidding:project:bid')")
    @PostMapping("/bid/{projectId}")
    public Result<Void> submitBid(@PathVariable Long projectId, @RequestBody BidSubmitDTO dto) {
        bidProjectService.submitBid(projectId, dto);
        return Result.success();
    }

    @GetMapping("/supplier")
    public Result<List<BidProjectVO>> listForSupplier() {
        Long supplierId = getCurrentSupplierId();
        if (supplierId == null) {
            return Result.error("当前用户不是供应商用户");
        }
        List<BidProjectVO> list = bidProjectService.listForSupplier(supplierId);
        return Result.success(list);
    }

    @PreAuthorize("hasAuthority('bidding:project:view-bid')")
    @GetMapping("/records/{projectId}")
    public Result<List<BidRecordVO>> getBidRecords(@PathVariable Long projectId) {
        List<BidRecordVO> list = bidProjectService.getBidRecords(projectId);
        return Result.success(list);
    }

    @GetMapping("/supplier/records")
    public Result<List<BidRecordVO>> getSupplierBidRecords() {
        Long supplierId = getCurrentSupplierId();
        if (supplierId == null) {
            return Result.error("当前用户不是供应商用户");
        }
        List<BidRecordVO> list = bidProjectService.getSupplierBidRecords(supplierId);
        return Result.success(list);
    }

    @GetMapping("/tender/{tenderId}")
    public Result<BidRecordVO> getTenderDetail(@PathVariable Long tenderId) {
        BidRecordVO vo = bidProjectService.getTenderDetail(tenderId);
        return Result.success(vo);
    }

    // ==================== 开标管理 ====================

    @PreAuthorize("hasAuthority('bidding:project:open')")
    @PostMapping("/open/{id}")
    public Result<Void> openBid(@PathVariable Long id) {
        bidProjectService.openBid(id);
        return Result.success();
    }

    @GetMapping("/opening/{projectId}")
    public Result<List<BidOpeningRecordVO>> getOpeningRecords(@PathVariable Long projectId) {
        List<BidOpeningRecordVO> records = bidProjectService.getOpeningRecords(projectId);
        return Result.success(records);
    }

    @PreAuthorize("hasAuthority('bidding:project:abort')")
    @PostMapping("/invalid/{tenderId}")
    public Result<Void> invalidBid(@PathVariable Long tenderId, @RequestParam String invalidReason) {
        bidProjectService.invalidBid(tenderId, invalidReason);
        return Result.success();
    }

    // ==================== 评标管理 ====================

    @GetMapping("/committee/{projectId}")
    public Result<List<BidCommitteeVO>> getEvaluationCommittee(@PathVariable Long projectId) {
        List<BidCommitteeVO> committee = bidProjectService.getEvaluationCommittee(projectId);
        return Result.success(committee);
    }

    @PreAuthorize("hasAuthority('bidding:project:evaluate')")
    @PostMapping("/committee")
    public Result<Void> setEvaluationCommittee(@RequestBody BidCommitteeDTO dto) {
        bidProjectService.setEvaluationCommittee(dto);
        return Result.success();
    }

    @GetMapping("/criteria/{projectId}")
    public Result<List<BidCriteriaVO>> getEvaluationCriteria(@PathVariable Long projectId) {
        List<BidCriteriaVO> criteria = bidProjectService.getEvaluationCriteria(projectId);
        return Result.success(criteria);
    }

    @PreAuthorize("hasAuthority('bidding:project:evaluate')")
    @PostMapping("/criteria")
    public Result<Void> setEvaluationCriteria(@RequestBody BidCriteriaDTO dto) {
        bidProjectService.setEvaluationCriteria(dto);
        return Result.success();
    }

    @PostMapping("/score")
    public Result<Void> submitEvaluationScore(@RequestBody List<BidEvaluationScoreDTO> scores) {
        bidProjectService.submitEvaluationScore(scores);
        return Result.success();
    }

    @GetMapping("/score/{projectId}/{evaluatorId}")
    public Result<List<BidEvaluationScoreVO>> getEvaluatorScores(@PathVariable Long projectId, @PathVariable Long evaluatorId) {
        List<BidEvaluationScoreVO> scores = bidProjectService.getEvaluatorScores(projectId, evaluatorId);
        return Result.success(scores);
    }

    @PreAuthorize("hasAuthority('bidding:project:evaluate')")
    @PostMapping("/calculate/{projectId}")
    public Result<Void> calculateEvaluationResult(@PathVariable Long projectId) {
        bidProjectService.calculateEvaluationResult(projectId);
        return Result.success();
    }

    @GetMapping("/result/{projectId}")
    public Result<List<BidEvaluationResultVO>> getEvaluationResults(@PathVariable Long projectId) {
        List<BidEvaluationResultVO> results = bidProjectService.getEvaluationResults(projectId);
        return Result.success(results);
    }

    // ==================== 定标管理 ====================

    @PreAuthorize("hasAuthority('bidding:project:award')")
    @PostMapping("/award/{projectId}")
    public Result<Void> award(@PathVariable Long projectId, @RequestBody BidAwardDTO dto) {
        bidProjectService.awardBid(projectId, dto);
        return Result.success();
    }

    @GetMapping("/award-record/{projectId}")
    public Result<BidAwardRecordVO> getAwardRecord(@PathVariable Long projectId) {
        BidAwardRecordVO record = bidProjectService.getAwardRecord(projectId);
        return Result.success(record);
    }

    @PostMapping("/notice/{projectId}")
    public Result<Void> sendAwardNotice(@PathVariable Long projectId) {
        bidProjectService.sendAwardNotice(projectId);
        return Result.success();
    }

    @PostMapping("/bond/refund/{projectId}/{supplierId}")
    public Result<Void> refundBond(@PathVariable Long projectId, @PathVariable Long supplierId) {
        bidProjectService.refundBond(projectId, supplierId);
        return Result.success();
    }

    // ==================== 公告管理 ====================

    @GetMapping("/announcement/{projectId}")
    public Result<List<BidAnnouncementVO>> getAnnouncements(@PathVariable Long projectId) {
        List<BidAnnouncementVO> announcements = bidProjectService.getAnnouncements(projectId);
        return Result.success(announcements);
    }

    @PreAuthorize("hasAuthority('bidding:announcement')")
    @PostMapping("/announcement")
    public Result<Void> saveAnnouncement(@RequestBody BidAnnouncementSaveDTO dto) {
        bidProjectService.saveAnnouncement(dto);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:announcement')")
    @PostMapping("/announcement/publish/{id}")
    public Result<Void> publishAnnouncement(@PathVariable Long id) {
        bidProjectService.publishAnnouncement(id);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:announcement')")
    @DeleteMapping("/announcement/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        bidProjectService.deleteAnnouncement(id);
        return Result.success();
    }

    // ==================== 历史价格 ====================

    @GetMapping("/history-price")
    public Result<List<BidHistoryPriceVO>> getHistoryPrices(
            @RequestParam(required = false) String itemCode,
            @RequestParam(required = false) String itemName) {
        List<BidHistoryPriceVO> prices = bidProjectService.getHistoryPrices(itemCode, itemName);
        return Result.success(prices);
    }

    // ==================== 模板管理 ====================

    @GetMapping("/template")
    public Result<List<BidTemplateVO>> getTemplates(@RequestParam(required = false) Integer templateType) {
        List<BidTemplateVO> templates = bidProjectService.getTemplates(templateType);
        return Result.success(templates);
    }

    @PreAuthorize("hasAuthority('bidding:template')")
    @PostMapping("/template")
    public Result<Void> saveTemplate(@RequestBody BidTemplateVO dto) {
        bidProjectService.saveTemplate(dto);
        return Result.success();
    }

    @PreAuthorize("hasAuthority('bidding:template')")
    @DeleteMapping("/template/{id}")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        bidProjectService.deleteTemplate(id);
        return Result.success();
    }

    // ==================== 辅助方法 ====================

    private Long getCurrentSupplierId() {
        try {
            return com.hjxh.srm.utils.SecurityUtils.getCurrentSupplierId();
        } catch (Exception e) {
            return null;
        }
    }
}
