import request from '@/utils/request'

// 获取寻源需求列表
export function getSourcingRequestList(params) {
  return request({
    url: '/sourcing/request/list',
    method: 'get',
    params
  })
}

// 获取寻源需求详情
export function getSourcingRequestDetail(id) {
  return request({
    url: `/sourcing/request/${id}`,
    method: 'get'
  })
}

// 新增寻源需求
export function addSourcingRequest(data) {
  return request({
    url: '/sourcing/request',
    method: 'post',
    data
  })
}

// 修改寻源需求
export function updateSourcingRequest(data) {
  return request({
    url: '/sourcing/request',
    method: 'put',
    data
  })
}

// 删除寻源需求
export function deleteSourcingRequest(ids) {
  return request({
    url: `/sourcing/request/${ids}`,
    method: 'delete'
  })
}

// 提交审批
export function submitSourcingRequest(id) {
  return request({
    url: `/sourcing/request/submit/${id}`,
    method: 'post'
  })
}

// 审批通过
export function approveSourcingRequest(id, approvalOpinion) {
  return request({
    url: `/sourcing/request/approve/${id}`,
    method: 'post',
    params: { approvalOpinion }
  })
}

// 审批驳回
export function rejectSourcingRequest(id, approvalOpinion) {
  return request({
    url: `/sourcing/request/reject/${id}`,
    method: 'post',
    params: { approvalOpinion }
  })
}

// 取消需求
export function cancelSourcingRequest(id) {
  return request({
    url: `/sourcing/request/cancel/${id}`,
    method: 'post'
  })
}

// 转招标项目
export function convertToProject(id) {
  return request({
    url: `/sourcing/request/convert/${id}`,
    method: 'post'
  })
}

// 获取待审批需求列表
export function getPendingRequests(params) {
  return request({
    url: '/sourcing/request/pending',
    method: 'get',
    params
  })
}

// 获取当前用户的需求列表
export function getMyRequests() {
  return request({
    url: '/sourcing/request/my',
    method: 'get'
  })
}

// 获取统计数据
export function getSourcingStats() {
  return request({
    url: '/sourcing/request/stats',
    method: 'get'
  })
}

// 导出寻源需求
export function exportSourcingRequest(params) {
  return request({
    url: '/sourcing/request/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ========== 询价管理 ==========

// 获取询价单列表
export function getInquiryList(params) {
  return request({
    url: '/sourcing/inquiry/list',
    method: 'get',
    params
  })
}

// 获取询价单详情
export function getInquiryDetail(id) {
  return request({
    url: `/sourcing/inquiry/${id}`,
    method: 'get'
  })
}

// 新增询价单
export function addInquiry(data) {
  return request({
    url: '/sourcing/inquiry',
    method: 'post',
    data
  })
}

// 修改询价单
export function updateInquiry(data) {
  return request({
    url: '/sourcing/inquiry',
    method: 'put',
    data
  })
}

// 删除询价单
export function deleteInquiry(ids) {
  return request({
    url: `/sourcing/inquiry/${ids}`,
    method: 'delete'
  })
}

// 发布询价
export function publishInquiry(id) {
  return request({
    url: `/sourcing/inquiry/publish/${id}`,
    method: 'post'
  })
}

// 关闭询价
export function closeInquiry(id) {
  return request({
    url: `/sourcing/inquiry/close/${id}`,
    method: 'post'
  })
}

// 获取询价报价列表
export function getInquiryQuotes(inquiryId) {
  return request({
    url: `/sourcing/inquiry/quotes/${inquiryId}`,
    method: 'get'
  })
}

// ========== 报价对比 ==========

// 获取报价对比数据
export function getQuoteCompare(inquiryId) {
  return request({
    url: `/sourcing/quote/compare/${inquiryId}`,
    method: 'get'
  })
}

// 报价评分
export function scoreQuote(quoteId, scoreData) {
  return request({
    url: `/sourcing/quote/score/${quoteId}`,
    method: 'post',
    data: scoreData
  })
}

// 选择中标报价
export function selectWinningQuote(quoteId) {
  return request({
    url: `/sourcing/quote/select/${quoteId}`,
    method: 'post'
  })
}

// ========== 历史价格 ==========

// 获取物料历史价格
export function getHistoryPrice(params) {
  return request({
    url: '/sourcing/price/history',
    method: 'get',
    params
  })
}

// 获取价格趋势
export function getPriceTrend(itemCode) {
  return request({
    url: `/sourcing/price/trend/${itemCode}`,
    method: 'get'
  })
}

// 获取价格对比分析
export function getPriceAnalysis(params) {
  return request({
    url: '/sourcing/price/analysis',
    method: 'get',
    params
  })
}

// ========== 询价模板 ==========

// 获取询价模板列表
export function getTemplateList(params) {
  return request({
    url: '/sourcing/template/list',
    method: 'get',
    params
  })
}

// 获取模板详情
export function getTemplateDetail(id) {
  return request({
    url: `/sourcing/template/${id}`,
    method: 'get'
  })
}

// 新增模板
export function addTemplate(data) {
  return request({
    url: '/sourcing/template',
    method: 'post',
    data
  })
}

// 修改模板
export function updateTemplate(data) {
  return request({
    url: '/sourcing/template',
    method: 'put',
    data
  })
}

// 删除模板
export function deleteTemplate(ids) {
  return request({
    url: `/sourcing/template/${ids}`,
    method: 'delete'
  })
}

// ========== 审批流程 ==========

// 获取审批流程列表
export function getApprovalList(params) {
  return request({
    url: '/sourcing/approval/list',
    method: 'get',
    params
  })
}

// 获取审批历史
export function getApprovalHistory(requestId) {
  return request({
    url: `/sourcing/approval/history/${requestId}`,
    method: 'get'
  })
}

// 获取审批流程配置
export function getApprovalConfig() {
  return request({
    url: '/sourcing/approval/config',
    method: 'get'
  })
}