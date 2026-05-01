import request from '@/utils/request'

// 导出供应商列表
export function exportSupplier(params) {
  return request({
    url: '/export/supplier',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出采购订单
export function exportPurchaseOrder(params) {
  return request({
    url: '/export/purchase-order',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出风险预警
export function exportRisk(params) {
  return request({
    url: '/export/risk',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出绩效评估数据
export function exportPerformance(params) {
  return request({
    url: '/export/performance',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 通用下载处理函数
export function downloadFile(response, defaultName) {
  const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)

  // 从响应头获取文件名
  const filename = response.headers?.['content-disposition']?.split('filename=')[1] || defaultName
  link.download = decodeURIComponent(filename)

  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(link.href)
}