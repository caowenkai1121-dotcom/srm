package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.common.BusinessException;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierEvaluationTask;
import com.hjxh.srm.mapper.SupplierEvaluationTaskMapper;
import com.hjxh.srm.service.SupplierEvaluationTaskService;
import com.hjxh.srm.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 供应商评估任务服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class SupplierEvaluationTaskServiceImpl extends ServiceImpl<SupplierEvaluationTaskMapper, SupplierEvaluationTask> implements SupplierEvaluationTaskService {

    @Override
    public PageResult<SupplierEvaluationTask> queryPage(String taskName, Integer status, Integer page, Integer pageSize) {
        Page<SupplierEvaluationTask> pageParam = new Page<>(page, pageSize);

        LambdaQueryWrapper<SupplierEvaluationTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(taskName), SupplierEvaluationTask::getTaskName, taskName);
        wrapper.eq(status != null, SupplierEvaluationTask::getStatus, status);
        wrapper.eq(SupplierEvaluationTask::getDeleted, 0);
        wrapper.orderByDesc(SupplierEvaluationTask::getCreateTime);

        Page<SupplierEvaluationTask> result = page(pageParam, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTask(SupplierEvaluationTask task) {
        // 生成任务编号
        task.setTaskNo(generateTaskNo());
        task.setStatus(0); // 待分配
        task.setCreateTime(LocalDateTime.now());
        task.setCreateBy(SecurityUtils.getUsername());
        save(task);
        return task.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTask(SupplierEvaluationTask task) {
        task.setUpdateTime(LocalDateTime.now());
        task.setUpdateBy(SecurityUtils.getUsername());
        updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        SupplierEvaluationTask task = new SupplierEvaluationTask();
        task.setId(id);
        task.setDeleted(1);
        task.setUpdateTime(LocalDateTime.now());
        updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignEvaluators(Long taskId, List<Long> supplierIds, List<Long> evaluatorIds) {
        SupplierEvaluationTask task = getById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (task.getStatus() != 0) {
            throw new BusinessException("只有待分配状态的任务才能分配评估人");
        }
        // TODO: 创建评估明细记录
        // 这里需要根据模板维度和供应商、评估人创建评估明细记录
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startTask(Long id) {
        SupplierEvaluationTask task = getById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        task.setStatus(1); // 进行中
        task.setUpdateTime(LocalDateTime.now());
        updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(Long id) {
        SupplierEvaluationTask task = getById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        task.setStatus(2); // 已完成
        task.setUpdateTime(LocalDateTime.now());
        updateById(task);
    }

    @Override
    public SupplierEvaluationTask getTaskDetail(Long id) {
        return getById(id);
    }

    /**
     * 生成任务编号
     */
    private String generateTaskNo() {
        return "EVAL" + System.currentTimeMillis();
    }
}
