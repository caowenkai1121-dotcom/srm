import request from '@/utils/request'

// 获取概览数据
export function getOverview() {
  return request({
    url: '/analysis/overview',
    method: 'get'
  })
}

// 获取预警通知
export function getAlerts() {
  return request({
    url: '/analysis/alerts',
    method: 'get'
  })
}

// 获取供应商绩效排名
export function getSupplierRanking(limit) {
  return request({
    url: '/analysis/supplier/ranking',
    method: 'get',
    params: { limit }
  })
}

// 获取待办事项
export function getTodoList() {
  return request({
    url: '/analysis/todo',
    method: 'get'
  })
}

// 获取供应商等级分布
export function getSupplierLevelDistribution() {
  return request({
    url: '/analysis/supplier/level',
    method: 'get'
  })
}
