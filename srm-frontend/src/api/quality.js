import request from '@/utils/request'

// ==================== 质检标准管理 ====================
// 获取质检标准列表
export function getStandardList(params) {
  return request({
    url: '/quality/standard/list',
    method: 'get',
    params
  })
}

// 获取质检标准详情
export function getStandardDetail(id) {
  return request({
    url: `/quality/standard/${id}`,
    method: 'get'
  })
}

// 新增质检标准
export function addStandard(data) {
  return request({
    url: '/quality/standard',
    method: 'post',
    data
  })
}

// 修改质检标准
export function updateStandard(data) {
  return request({
    url: '/quality/standard',
    method: 'put',
    data
  })
}

// 删除质检标准
export function deleteStandard(id) {
  return request({
    url: `/quality/standard/${id}`,
    method: 'delete'
  })
}

// ==================== 质检记录管理 ====================
// 获取质检记录列表
export function getInspectionList(params) {
  return request({
    url: '/quality/inspection/list',
    method: 'get',
    params
  })
}

// 获取质检记录详情
export function getInspectionDetail(id) {
  return request({
    url: `/quality/inspection/${id}`,
    method: 'get'
  })
}

// 新增质检记录
export function addInspection(data) {
  return request({
    url: '/quality/inspection',
    method: 'post',
    data
  })
}

// 质检异常处理
export function handleInspectionException(id, data) {
  return request({
    url: `/quality/inspection/exception/${id}`,
    method: 'post',
    data
  })
}

// 获取检验结果统计
export function getInspectionStatistics(params) {
  return request({
    url: '/quality/inspection/statistics',
    method: 'get',
    params
  })
}

// 获取质量趋势数据
export function getQualityTrend(params) {
  return request({
    url: '/quality/inspection/trend',
    method: 'get',
    params
  })
}

// ==================== 客诉管理 ====================
// 获取客诉列表
export function getComplaintList(params) {
  return request({
    url: '/quality/complaint/list',
    method: 'get',
    params
  })
}

// 获取客诉详情
export function getComplaintDetail(id) {
  return request({
    url: `/quality/complaint/${id}`,
    method: 'get'
  })
}

// 新增客诉
export function addComplaint(data) {
  return request({
    url: '/quality/complaint',
    method: 'post',
    data
  })
}

// 处理客诉
export function handleComplaint(data) {
  return request({
    url: '/quality/complaint/handle',
    method: 'put',
    data
  })
}

// 关闭客诉
export function closeComplaint(id) {
  return request({
    url: `/quality/complaint/close/${id}`,
    method: 'put'
  })
}

// ==================== 8D报告 ====================
// 获取8D报告列表
export function get8DReportList(params) {
  return request({
    url: '/quality/8d-report/list',
    method: 'get',
    params
  })
}

// 获取8D报告详情
export function get8DReportDetail(id) {
  return request({
    url: `/quality/8d-report/${id}`,
    method: 'get'
  })
}

// 新增8D报告
export function add8DReport(data) {
  return request({
    url: '/quality/8d-report',
    method: 'post',
    data
  })
}

// 更新8D报告
export function update8DReport(data) {
  return request({
    url: '/quality/8d-report',
    method: 'put',
    data
  })
}

// ==================== 批次追溯 ====================
// 获取批次追溯列表
export function getTraceList(params) {
  return request({
    url: '/quality/trace/list',
    method: 'get',
    params
  })
}

// 正向追溯
export function forwardTrace(batchNo) {
  return request({
    url: '/quality/trace/forward',
    method: 'get',
    params: { batchNo }
  })
}

// 逆向追溯
export function reverseTrace(batchNo) {
  return request({
    url: '/quality/trace/reverse',
    method: 'get',
    params: { batchNo }
  })
}

// 获取批次详情
export function getBatchDetail(batchNo) {
  return request({
    url: '/quality/trace/batch',
    method: 'get',
    params: { batchNo }
  })
}
