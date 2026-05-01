import request from '@/utils/request'

// ==================== ESG评分 ====================

// 获取ESG评分详情（最新）
export function getESGDetail(supplierId) {
  return request({
    url: `/esg/${supplierId}`,
    method: 'get'
  })
}

// 获取ESG历史记录
export function getESGHistory(supplierId, params) {
  return request({
    url: `/esg/${supplierId}/history`,
    method: 'get',
    params
  })
}

// 提交ESG评分
export function submitESGScore(data) {
  return request({
    url: '/esg/score',
    method: 'post',
    data
  })
}

// 获取ESG排名
export function getESGRanking(params) {
  return request({
    url: '/esg/ranking',
    method: 'get',
    params
  })
}
