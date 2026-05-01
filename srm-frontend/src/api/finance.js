import request from '@/utils/request'

// 获取对账单列表
export function getReconciliationList(params) {
  return request({
    url: '/finance/reconciliation/list',
    method: 'get',
    params
  })
}

// 获取对账单详情
export function getReconciliationDetail(id) {
  return request({
    url: `/finance/reconciliation/${id}`,
    method: 'get'
  })
}

// 确认对账单
export function confirmReconciliation(id, data) {
  return request({
    url: `/finance/reconciliation/confirm/${id}`,
    method: 'post',
    data
  })
}

// 获取发票列表
export function getInvoiceList(params) {
  return request({
    url: '/finance/invoice/list',
    method: 'get',
    params
  })
}

// 获取发票详情
export function getInvoiceDetail(id) {
  return request({
    url: `/finance/invoice/${id}`,
    method: 'get'
  })
}

// 上传发票
export function uploadInvoice(data) {
  return request({
    url: '/finance/invoice',
    method: 'post',
    data
  })
}

// 审核发票
export function auditInvoice(id, data) {
  return request({
    url: `/finance/invoice/audit/${id}`,
    method: 'post',
    data
  })
}

// 获取付款列表
export function getPaymentList(params) {
  return request({
    url: '/finance/payment/list',
    method: 'get',
    params
  })
}

// 获取付款详情
export function getPaymentDetail(id) {
  return request({
    url: `/finance/payment/${id}`,
    method: 'get'
  })
}

// 申请付款
export function applyPayment(data) {
  return request({
    url: '/finance/payment',
    method: 'post',
    data
  })
}

// 审批付款
export function approvePayment(id, data) {
  return request({
    url: `/finance/payment/approve/${id}`,
    method: 'post',
    data
  })
}

// 生成对账单
export function createReconciliation(data) {
  return request({
    url: '/finance/reconciliation',
    method: 'post',
    data
  })
}

// 提交对账异议
export function submitDispute(id, data) {
  return request({
    url: `/finance/reconciliation/dispute/${id}`,
    method: 'post',
    data
  })
}

// 处理对账差异
export function handleDifference(id, data) {
  return request({
    url: `/finance/reconciliation/difference/${id}`,
    method: 'post',
    data
  })
}

// 获取对账统计数据
export function getReconciliationStatistics(params) {
  return request({
    url: '/finance/reconciliation/statistics',
    method: 'get',
    params
  })
}

// 发票验真
export function verifyInvoice(id) {
  return request({
    url: `/finance/invoice/verify/${id}`,
    method: 'post'
  })
}

// 发票勾稽关联
export function linkInvoice(data) {
  return request({
    url: '/finance/invoice/link',
    method: 'post',
    data
  })
}

// 获取可关联订单列表
export function getLinkableOrders(invoiceId) {
  return request({
    url: `/finance/invoice/linkable-orders/${invoiceId}`,
    method: 'get'
  })
}

// 确认付款
export function confirmPayment(id, data) {
  return request({
    url: `/finance/payment/pay/${id}`,
    method: 'post',
    data
  })
}

// 获取付款统计数据
export function getPaymentStatistics(params) {
  return request({
    url: '/finance/payment/statistics',
    method: 'get',
    params
  })
}

// 获取财务概览数据
export function getFinanceOverview() {
  return request({
    url: '/finance/overview',
    method: 'get'
  })
}

// 获取财务趋势数据
export function getFinanceTrend(params) {
  return request({
    url: '/finance/trend',
    method: 'get',
    params
  })
}
