package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.dto.quality.CorrectiveActionDTO;
import com.hjxh.srm.entity.CorrectiveAction;
import com.hjxh.srm.mapper.CorrectiveActionMapper;
import com.hjxh.srm.service.CorrectiveActionService;
import com.hjxh.srm.vo.quality.CorrectiveActionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 纠正预防措施服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class CorrectiveActionServiceImpl extends ServiceImpl<CorrectiveActionMapper, CorrectiveAction> implements CorrectiveActionService {

    @Override
    public Long createAction(CorrectiveActionDTO dto) {
        CorrectiveAction action = new CorrectiveAction();
        BeanUtils.copyProperties(dto, action);
        action.setActionCode("CA" + System.currentTimeMillis());
        action.setStatus(0); // 待实施
        save(action);
        return action.getId();
    }

    @Override
    public void updateAction(CorrectiveActionDTO dto) {
        CorrectiveAction action = getById(dto.getId());
        if (action == null) {
            throw new RuntimeException("纠正预防措施不存在");
        }
        BeanUtils.copyProperties(dto, action);
        updateById(action);
    }

    @Override
    public void startImplementation(Long id) {
        CorrectiveAction action = getById(id);
        if (action == null) {
            throw new RuntimeException("纠正预防措施不存在");
        }
        action.setStatus(1); // 进行中
        action.setActualStartDate(LocalDate.now());
        updateById(action);
    }

    @Override
    public void completeImplementation(Long id) {
        CorrectiveAction action = getById(id);
        if (action == null) {
            throw new RuntimeException("纠正预防措施不存在");
        }
        action.setStatus(2); // 待验证
        action.setActualEndDate(LocalDate.now());
        updateById(action);
    }

    @Override
    public void verifyAction(Long id, Integer result, String note) {
        CorrectiveAction action = getById(id);
        if (action == null) {
            throw new RuntimeException("纠正预防措施不存在");
        }

        if (result == 1) {
            action.setStatus(3); // 已完成
        } else if (result == 3) {
            action.setStatus(1); // 进行中，需要重新实施
        }

        action.setVerificationResult(result);
        action.setVerificationNote(note);
        action.setVerificationTime(LocalDateTime.now());
        updateById(action);
    }

    @Override
    public void closeAction(Long id) {
        CorrectiveAction action = getById(id);
        if (action == null) {
            throw new RuntimeException("纠正预防措施不存在");
        }
        action.setStatus(4); // 已关闭
        updateById(action);
    }

    @Override
    public CorrectiveActionVO getActionDetail(Long id) {
        CorrectiveAction action = getById(id);
        if (action == null) {
            return null;
        }

        CorrectiveActionVO vo = new CorrectiveActionVO();
        BeanUtils.copyProperties(action, vo);
        vo.setActionTypeName(action.getActionType() == 1 ? "纠正措施" : "预防措施");
        vo.setCauseTypeName(getCauseTypeName(action.getCauseType()));
        vo.setStatusName(getActionStatusName(action.getStatus()));
        vo.setVerificationResultName(getVerificationResultName(action.getVerificationResult()));
        return vo;
    }

    @Override
    public List<CorrectiveActionVO> listByReportId(Long reportId) {
        LambdaQueryWrapper<CorrectiveAction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CorrectiveAction::getReportId, reportId);
        wrapper.eq(CorrectiveAction::getDeleted, 0);
        wrapper.orderByAsc(CorrectiveAction::getActionType);
        List<CorrectiveAction> list = list(wrapper);

        List<CorrectiveActionVO> voList = new ArrayList<>();
        for (CorrectiveAction action : list) {
            CorrectiveActionVO vo = new CorrectiveActionVO();
            BeanUtils.copyProperties(action, vo);
            vo.setActionTypeName(action.getActionType() == 1 ? "纠正措施" : "预防措施");
            vo.setCauseTypeName(getCauseTypeName(action.getCauseType()));
            vo.setStatusName(getActionStatusName(action.getStatus()));
            vo.setVerificationResultName(getVerificationResultName(action.getVerificationResult()));
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public List<CorrectiveActionVO> listOverdueActions() {
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<CorrectiveAction> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(CorrectiveAction::getPlannedEndDate, today);
        wrapper.in(CorrectiveAction::getStatus, 0, 1); // 待实施或进行中
        wrapper.eq(CorrectiveAction::getDeleted, 0);
        List<CorrectiveAction> list = list(wrapper);

        // 更新逾期状态
        for (CorrectiveAction action : list) {
            action.setStatus(5); // 已逾期
            updateById(action);
        }

        List<CorrectiveActionVO> voList = new ArrayList<>();
        for (CorrectiveAction action : list) {
            CorrectiveActionVO vo = new CorrectiveActionVO();
            BeanUtils.copyProperties(action, vo);
            vo.setActionTypeName(action.getActionType() == 1 ? "纠正措施" : "预防措施");
            vo.setCauseTypeName(getCauseTypeName(action.getCauseType()));
            vo.setStatusName("已逾期");
            vo.setVerificationResultName(getVerificationResultName(action.getVerificationResult()));
            voList.add(vo);
        }
        return voList;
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