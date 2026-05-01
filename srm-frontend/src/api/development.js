import request from '@/utils/request'

// ==================== 发展计划管理 ====================

// 获取发展计划列表
export function getDevelopmentPlanList(params) {
  return request({
    url: '/supplier/development/list',
    method: 'get',
    params
  })
}

// 获取发展计划详情
export function getDevelopmentPlanDetail(id) {
  return request({
    url: `/supplier/development/${id}`,
    method: 'get'
  })
}

// 创建发展计划
export function createDevelopmentPlan(data) {
  return request({
    url: '/supplier/development',
    method: 'post',
    data
  })
}

// 更新发展计划
export function updateDevelopmentPlan(data) {
  return request({
    url: '/supplier/development',
    method: 'put',
    data
  })
}

// 删除发展计划
export function deleteDevelopmentPlan(id) {
  return request({
    url: `/supplier/development/${id}`,
    method: 'delete'
  })
}

// ==================== 里程碑管理 ====================

// 获取里程碑列表
export function getMilestoneList(planId) {
  return request({
    url: `/supplier/development/${planId}/milestones`,
    method: 'get'
  })
}

// 添加里程碑
export function addMilestone(planId, data) {
  return request({
    url: `/supplier/development/${planId}/milestones`,
    method: 'post',
    data
  })
}

// 更新里程碑
export function updateMilestone(planId, milestoneId, data) {
  return request({
    url: `/supplier/development/${planId}/milestones/${milestoneId}`,
    method: 'put',
    data
  })
}

// 删除里程碑
export function deleteMilestone(planId, milestoneId) {
  return request({
    url: `/supplier/development/${planId}/milestones/${milestoneId}`,
    method: 'delete'
  })
}

// 完成里程碑
export function completeMilestone(planId, milestoneId) {
  return request({
    url: `/supplier/development/${planId}/milestones/${milestoneId}/complete`,
    method: 'put'
  })
}

// ==================== 证据管理 ====================

// 获取证据列表
export function getEvidenceList(planId, milestoneId) {
  return request({
    url: `/supplier/development/${planId}/milestones/${milestoneId}/evidence`,
    method: 'get'
  })
}

// 上传证据
export function uploadEvidence(planId, milestoneId, data) {
  return request({
    url: `/supplier/development/${planId}/milestones/${milestoneId}/evidence`,
    method: 'post',
    data
  })
}

// 删除证据
export function deleteEvidence(planId, milestoneId, evidenceId) {
  return request({
    url: `/supplier/development/${planId}/milestones/${milestoneId}/evidence/${evidenceId}`,
    method: 'delete'
  })
}

// ==================== 统计 ====================

// 获取发展计划统计
export function getDevelopmentStats() {
  return request({
    url: '/supplier/development/stats',
    method: 'get'
  })
}
