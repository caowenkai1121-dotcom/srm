import request from '@/utils/request'

// ==================== 8D CAPA管理 ====================

// 获取8D报告列表
export function getCAPAList(params) {
  return request({
    url: '/quality/capa/list',
    method: 'get',
    params
  })
}

// 获取8D报告详情
export function getCAPADetail(id) {
  return request({
    url: `/quality/capa/${id}`,
    method: 'get'
  })
}

// 创建8D报告
export function createCAPA(data) {
  return request({
    url: '/quality/capa',
    method: 'post',
    data
  })
}

// 更新8D报告
export function updateCAPA(data) {
  return request({
    url: '/quality/capa',
    method: 'put',
    data
  })
}

// 删除8D报告
export function deleteCAPA(id) {
  return request({
    url: `/quality/capa/${id}`,
    method: 'delete'
  })
}

// ==================== 8D步骤管理 ====================

// 获取8D步骤列表
export function getCAPASteps(capaId) {
  return request({
    url: `/quality/capa/${capaId}/steps`,
    method: 'get'
  })
}

// 更新8D步骤
export function updateCAPAStep(capaId, stepId, data) {
  return request({
    url: `/quality/capa/${capaId}/steps/${stepId}`,
    method: 'put',
    data
  })
}

// 完成8D步骤
export function completeCAPAStep(capaId, stepId, data) {
  return request({
    url: `/quality/capa/${capaId}/steps/${stepId}/complete`,
    method: 'put',
    data
  })
}

// ==================== CAPA任务 ====================

// 获取CAPA任务列表
export function getCAPATaskList(capaId) {
  return request({
    url: `/quality/capa/${capaId}/tasks`,
    method: 'get'
  })
}

// 添加CAPA任务
export function addCAPATask(capaId, data) {
  return request({
    url: `/quality/capa/${capaId}/tasks`,
    method: 'post',
    data
  })
}

// 更新CAPA任务
export function updateCAPATask(capaId, taskId, data) {
  return request({
    url: `/quality/capa/${capaId}/tasks/${taskId}`,
    method: 'put',
    data
  })
}

// 完成CAPA任务
export function completeCAPATask(capaId, taskId) {
  return request({
    url: `/quality/capa/${capaId}/tasks/${taskId}/complete`,
    method: 'put'
  })
}

// 删除CAPA任务
export function deleteCAPATask(capaId, taskId) {
  return request({
    url: `/quality/capa/${capaId}/tasks/${taskId}`,
    method: 'delete'
  })
}

// ==================== 验证 ====================

// 提交验证结果
export function submitVerification(capaId, data) {
  return request({
    url: `/quality/capa/${capaId}/verification`,
    method: 'post',
    data
  })
}

// 获取CAPA统计
export function getCAPAStats() {
  return request({
    url: '/quality/capa/stats',
    method: 'get'
  })
}
