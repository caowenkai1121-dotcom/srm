package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.dto.quality.CorrectiveActionDTO;
import com.hjxh.srm.dto.quality.NonConformanceReportDTO;
import com.hjxh.srm.entity.CorrectiveAction;
import com.hjxh.srm.entity.NonConformanceReport;
import com.hjxh.srm.mapper.CorrectiveActionMapper;
import com.hjxh.srm.mapper.NonConformanceReportMapper;
import com.hjxh.srm.service.NonConformanceReportService;
import com.hjxh.srm.vo.quality.CorrectiveActionVO;
import com.hjxh.srm.vo.quality.NonConformanceReportVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 不合格品处理报告服务实现（8D报告）
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class NonConformanceReportServiceImpl extends ServiceImpl<NonConformanceReportMapper, NonConformanceReport> implements NonConformanceReportService {

    @Autowired
    private CorrectiveActionMapper correctiveActionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReport(NonConformanceReportDTO dto) {
        NonConformanceReport report = new NonConformanceReport();
        BeanUtils.copyProperties(dto, report);
        report.setReportCode("NC" + System.currentTimeMillis());
        report.setStatus(0); // 待分配
        save(report);

        // 创建纠正预防措施
        if (dto.getActionList() != null && !dto.getActionList().isEmpty()) {
            for (CorrectiveActionDTO actionDTO : dto.getActionList()) {
                CorrectiveAction action = new CorrectiveAction();
                BeanUtils.copyProperties(actionDTO, action);
                action.setReportId(report.getId());
                action.setActionCode("CA" + System.currentTimeMillis());
                action.setStatus(0); // 待实施
                correctiveActionMapper.insert(action);
            }
        }

        return report.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReport(NonConformanceReportDTO dto) {
        NonConformanceReport report = getById(dto.getId());
        if (report == null) {
            throw new RuntimeException("8D报告不存在");
        }
        BeanUtils.copyProperties(dto, report);
        updateById(report);
    }

    @Override
    public void submitForReview(Long id) {
        NonConformanceReport report = getById(id);
        if (report == null) {
            throw new RuntimeException("8D报告不存在");
        }
        report.setStatus(2); // 待审核
        updateById(report);
    }

    @Override
    public void reviewReport(Long id, Boolean approved, String remark) {
        NonConformanceReport report = getById(id);
        if (report == null) {
            throw new RuntimeException("8D报告不存在");
        }

        if (approved) {
            report.setStatus(3); // 实施中
        } else {
            report.setStatus(1); // 分析中，需要重新分析
        }
        report.setRemark(remark);
        report.setReviewTime(LocalDateTime.now());
        updateById(report);
    }

    @Override
    public void completeImplementation(Long id) {
        NonConformanceReport report = getById(id);
        if (report == null) {
            throw new RuntimeException("8D报告不存在");
        }
        report.setStatus(4); // 验证中
        report.setCompleteDate(LocalDate.now());
        updateById(report);
    }

    @Override
    public void verifyEffectiveness(Long id, Boolean effective, String note) {
        NonConformanceReport report = getById(id);
        if (report == null) {
            throw new RuntimeException("8D报告不存在");
        }

        if (effective) {
            report.setStatus(5); // 已完成
        } else {
            report.setStatus(3); // 实施中，需要重新实施
        }
        report.setRemark(note);
        updateById(report);
    }

    @Override
    public void closeReport(Long id) {
        NonConformanceReport report = getById(id);
        if (report == null) {
            throw new RuntimeException("8D报告不存在");
        }
        report.setStatus(6); // 已关闭
        updateById(report);
    }

    @Override
    public NonConformanceReportVO getReportDetail(Long id) {
        NonConformanceReport report = getById(id);
        if (report == null) {
            return null;
        }

        NonConformanceReportVO vo = new NonConformanceReportVO();
        BeanUtils.copyProperties(report, vo);
        vo.setDefectLevelName(getDefectLevelName(report.getDefectLevel()));
        vo.setHandlingMethodName(getHandlingMethodName(report.getHandlingMethod()));
        vo.setStatusName(getStatusName(report.getStatus()));

        // 查询纠正预防措施
        LambdaQueryWrapper<CorrectiveAction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CorrectiveAction::getReportId, id);
        wrapper.eq(CorrectiveAction::getDeleted, 0);
        List<CorrectiveAction> actions = correctiveActionMapper.selectList(wrapper);

        List<CorrectiveActionVO> actionVOs = new ArrayList<>();
        for (CorrectiveAction action : actions) {
            CorrectiveActionVO actionVO = new CorrectiveActionVO();
            BeanUtils.copyProperties(action, actionVO);
            actionVO.setActionTypeName(action.getActionType() == 1 ? "纠正措施" : "预防措施");
            actionVO.setCauseTypeName(getCauseTypeName(action.getCauseType()));
            actionVO.setStatusName(getActionStatusName(action.getStatus()));
            actionVO.setVerificationResultName(getVerificationResultName(action.getVerificationResult()));
            actionVOs.add(actionVO);
        }
        vo.setActionList(actionVOs);

        return vo;
    }

    @Override
    public List<NonConformanceReportVO> listBySupplierId(Long supplierId) {
        LambdaQueryWrapper<NonConformanceReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NonConformanceReport::getSupplierId, supplierId);
        wrapper.eq(NonConformanceReport::getDeleted, 0);
        wrapper.orderByDesc(NonConformanceReport::getCreateTime);
        List<NonConformanceReport> list = list(wrapper);

        List<NonConformanceReportVO> voList = new ArrayList<>();
        for (NonConformanceReport report : list) {
            NonConformanceReportVO vo = new NonConformanceReportVO();
            BeanUtils.copyProperties(report, vo);
            vo.setDefectLevelName(getDefectLevelName(report.getDefectLevel()));
            vo.setHandlingMethodName(getHandlingMethodName(report.getHandlingMethod()));
            vo.setStatusName(getStatusName(report.getStatus()));
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public NonConformanceReportVO getByInspectionId(Long inspectionId) {
        LambdaQueryWrapper<NonConformanceReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NonConformanceReport::getInspectionId, inspectionId);
        wrapper.eq(NonConformanceReport::getDeleted, 0);
        NonConformanceReport report = getOne(wrapper);

        if (report == null) {
            return null;
        }
        return getReportDetail(report.getId());
    }

    private String getDefectLevelName(Integer level) {
        if (level == null) return "";
        switch (level) {
            case 1: return "轻微";
            case 2: return "一般";
            case 3: return "严重";
            case 4: return "致命";
            default: return "";
        }
    }

    private String getHandlingMethodName(Integer method) {
        if (method == null) return "";
        switch (method) {
            case 1: return "退货";
            case 2: return "换货";
            case 3: return "返工";
            case 4: return "特采";
            case 5: return "报废";
            default: return "";
        }
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待分配";
            case 1: return "分析中";
            case 2: return "待审核";
            case 3: return "实施中";
            case 4: return "验证中";
            case 5: return "已完成";
            case 6: return "已关闭";
            default: return "";
        }
    }

    private String getCauseTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "人";
            case 2: return "机";
            case 3: return "料";
            case 4: return "法";
            case 5: return "环";
            case 6: return "测";
            default: return "";
        }
    }

    private String getActionStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待实施";
            case 1: return "进行中";
            case 2: return "待验证";
            case 3: return "已完成";
            case 4: return "已关闭";
            case 5: return "已逾期";
            default: return "";
        }
    }

    private String getVerificationResultName(Integer result) {
        if (result == null) return "";
        switch (result) {
            case 1: return "有效";
            case 2: return "部分有效";
            case 3: return "无效";
            default: return "";
        }
    }
}