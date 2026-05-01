package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.entity.SupplierEvaluationTask;

import java.util.List;

/**
 * 供应商评估任务服务接口
 *
 * @author hjxh
 * @date 2024
 */
public interface SupplierEvaluationTaskService extends IService<SupplierEvaluationTask> {

    /**
     * 分页查询评估任务
     *
     * @param taskName 任务名称
     * @param status 状态
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<SupplierEvaluationTask> queryPage(String taskName, Integer status, Integer page, Integer pageSize);

    /**
     * 创建评估任务
     *
     * @param task 任务信息
     * @return 任务ID
     */
    Long createTask(SupplierEvaluationTask task);

    /**
     * 更新评估任务
     *
     * @param task 任务信息
     */
    void updateTask(SupplierEvaluationTask task);

    /**
     * 删除评估任务
     *
     * @param id 任务ID
     */
    void deleteTask(Long id);

    /**
     * 分配评估人
     *
     * @param taskId 任务ID
     * @param supplierIds 供应商ID列表
     * @param evaluatorIds 评估人ID列表
     */
    void assignEvaluators(Long taskId, List<Long> supplierIds, List<Long> evaluatorIds);

    /**
     * 启动评估任务
     *
     * @param id 任务ID
     */
    void startTask(Long id);

    /**
     * 完成评估任务
     *
     * @param id 任务ID
     */
    void completeTask(Long id);

    /**
     * 获取任务详情
     *
     * @param id 任务ID
     * @return 任务详情
     */
    SupplierEvaluationTask getTaskDetail(Long id);
}
