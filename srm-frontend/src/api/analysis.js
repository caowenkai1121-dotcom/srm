import request from '@/utils/request'

// 综合看板
export function getOverview() {
  return request({ url: '/analysis/overview', method: 'get' })
}

// 预警提醒
export function getAlerts() {
  return request({ url: '/analysis/alerts', method: 'get' })
}

// 供应商排名
export function getSupplierRanking(params) {
  return request({ url: '/analysis/supplier/ranking', method: 'get', params })
}

// 待办事项
export function getTodoList() {
  return request({ url: '/analysis/todo', method: 'get' })
}

// 供应商等级分布
export function getSupplierLevel() {
  return request({ url: '/analysis/supplier/level', method: 'get' })
}

// 供应商绩效排名
export function getSupplierPerformanceRank(params) {
  return request({
    url: '/analysis/supplier/performance-rank',
    method: 'get',
    params
  })
}

// 供应商风险分布
export function getSupplierRiskDistribution(params) {
  return request({
    url: '/analysis/supplier/risk-distribution',
    method: 'get',
    params
  })
}

// 供应商集中度分析
export function getSupplierConcentration(params) {
  return request({
    url: '/analysis/supplier/concentration',
    method: 'get',
    params
  })
}

// 采购金额统计
export function getPurchaseAmountStats(params) {
  return request({
    url: '/analysis/purchase/amount-stats',
    method: 'get',
    params
  })
}

// 采购趋势分析
export function getPurchaseTrend(params) {
  return request({
    url: '/analysis/purchase/trend',
    method: 'get',
    params
  })
}

// 品类采购分析
export function getCategoryPurchaseAnalysis(params) {
  return request({
    url: '/analysis/purchase/category-analysis',
    method: 'get',
    params
  })
}

// 成本分析（同比环比）
export function getCostAnalysis(params) {
  return request({
    url: '/analysis/purchase/cost-analysis',
    method: 'get',
    params
  })
}

// 订单满足率统计
export function getOrderFulfillmentRate(params) {
  return request({
    url: '/analysis/purchase/fulfillment-rate',
    method: 'get',
    params
  })
}

// 准时交付率统计
export function getOnTimeDeliveryRate(params) {
  return request({
    url: '/analysis/purchase/on-time-rate',
    method: 'get',
    params
  })
}

// 质检合格率统计
export function getQualityPassRate(params) {
  return request({
    url: '/analysis/quality/pass-rate',
    method: 'get',
    params
  })
}

// 质量合格率趋势
export function getQualityPassRateTrend(params) {
  return request({
    url: '/analysis/quality/pass-rate-trend',
    method: 'get',
    params
  })
}

// 供应商质量对比
export function getSupplierQualityCompare(params) {
  return request({
    url: '/analysis/quality/supplier-compare',
    method: 'get',
    params
  })
}

// 异常品类统计
export function getAbnormalCategoryStats(params) {
  return request({
    url: '/analysis/quality/abnormal-stats',
    method: 'get',
    params
  })
}

// 导出供应商绩效分析
export function exportSupplierAnalysis(params) {
  return request({
    url: '/analysis/supplier/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出采购分析
export function exportPurchaseAnalysis(params) {
  return request({
    url: '/analysis/purchase/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出质量分析
export function exportQualityAnalysis(params) {
  return request({
    url: '/analysis/quality/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
