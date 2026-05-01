import request from '@/utils/request'

// 获取采购订单列表
export function getOrderList(params) {
  return request({
    url: '/purchase/order/list',
    method: 'get',
    params
  })
}

// 获取采购订单详情
export function getOrderDetail(id) {
  return request({
    url: `/purchase/order/${id}`,
    method: 'get'
  })
}

// 新增采购订单
export function addOrder(data) {
  return request({
    url: '/purchase/order',
    method: 'post',
    data
  })
}

// 修改采购订单
export function updateOrder(data) {
  return request({
    url: '/purchase/order',
    method: 'put',
    data
  })
}

// 删除采购订单
export function deleteOrder(ids) {
  return request({
    url: `/purchase/order/${ids}`,
    method: 'delete'
  })
}

// 确认订单
export function confirmOrder(id) {
  return request({
    url: `/purchase/order/confirm/${id}`,
    method: 'post'
  })
}

// 取消订单
export function cancelOrder(id, reason) {
  return request({
    url: `/purchase/order/cancel/${id}`,
    method: 'post',
    params: { reason }
  })
}

// 完结订单
export function completeOrder(id) {
  return request({
    url: `/purchase/order/complete/${id}`,
    method: 'post'
  })
}

// 发货订单
export function shipOrder(id, data) {
  return request({
    url: `/purchase/order/ship/${id}`,
    method: 'post',
    data
  })
}

// 收货订单
export function receiveOrder(id, data) {
  return request({
    url: `/purchase/order/receive/${id}`,
    method: 'post',
    data
  })
}

// 订单变更
export function changeOrder(id, data) {
  return request({
    url: `/purchase/order/change/${id}`,
    method: 'post',
    data
  })
}

// 批量确认订单
export function batchConfirmOrder(ids) {
  return request({
    url: '/purchase/order/batch-confirm',
    method: 'post',
    data: { ids }
  })
}

// 导出订单
export function exportOrder(ids) {
  return request({
    url: '/purchase/order/export',
    method: 'post',
    data: { ids }
  })
}

// 获取订单统计
export function getOrderStatistics() {
  return request({
    url: '/purchase/order/statistics',
    method: 'get'
  })
}

// ==================== 合同管理 ====================

// 获取合同列表
export function getContractList(params) {
  return request({
    url: '/contract/list',
    method: 'get',
    params
  })
}

// 获取合同详情
export function getContractDetail(id) {
  return request({
    url: `/contract/${id}`,
    method: 'get'
  })
}

// 新增合同
export function addContract(data) {
  return request({
    url: '/contract',
    method: 'post',
    data
  })
}

// 修改合同
export function updateContract(data) {
  return request({
    url: '/contract',
    method: 'put',
    data
  })
}

// 删除合同
export function deleteContract(ids) {
  return request({
    url: `/contract/${ids}`,
    method: 'delete'
  })
}

// 提交合同审批
export function submitContractApproval(id) {
  return request({
    url: `/contract/submit/${id}`,
    method: 'post'
  })
}

// 审批合同
export function approveContract(id, data) {
  return request({
    url: `/contract/approve/${id}`,
    method: 'post',
    data
  })
}

// 获取即将到期合同
export function getExpiringContracts(days = 60) {
  return request({
    url: '/contract/expiring',
    method: 'get',
    params: { days }
  })
}

// 获取合同审批记录
export function getContractApprovalRecords(id) {
  return request({
    url: `/contract/${id}/approval`,
    method: 'get'
  })
}

// 获取合同执行记录
export function getContractExecutionRecords(id) {
  return request({
    url: `/contract/${id}/execution`,
    method: 'get'
  })
}

// 获取合同付款计划
export function getContractPaymentPlan(id) {
  return request({
    url: `/contract/${id}/payment`,
    method: 'get'
  })
}

// 获取合同变更记录
export function getContractChangeRecords(id) {
  return request({
    url: `/contract/${id}/change`,
    method: 'get'
  })
}

// 获取合同附件
export function getContractAttachments(id) {
  return request({
    url: `/contract/${id}/attachment`,
    method: 'get'
  })
}

// 提交合同变更
export function submitContractChange(data) {
  return request({
    url: '/contract/change',
    method: 'post',
    data
  })
}

// 删除合同附件
export function deleteContractAttachment(id) {
  return request({
    url: `/contract/attachment/${id}`,
    method: 'delete'
  })
}

// 导出合同列表
export function exportContracts(data) {
  return request({
    url: '/contract/export',
    method: 'post',
    data,
    responseType: 'blob'
  })
}
