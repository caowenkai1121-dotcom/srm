import request from '@/utils/request'

// ==================== 通知管理 ====================

// 获取通知列表
export function getNotificationList(params) {
  return request({
    url: '/notification/list',
    method: 'get',
    params
  })
}

// 获取未读通知数
export function getUnreadCount(userId) {
  return request({
    url: '/notification/unread-count',
    method: 'get',
    params: { userId }
  })
}

// 标记单个为已读
export function markAsRead(id) {
  return request({
    url: `/notification/${id}/read`,
    method: 'put'
  })
}

// 批量标记已读
export function batchMarkAsRead(ids) {
  return request({
    url: '/notification/batch-read',
    method: 'put',
    data: ids
  })
}

// 发送通知
export function sendNotification(data) {
  return request({
    url: '/notification/send',
    method: 'post',
    params: data
  })
}

// 获取在线用户数
export function getOnlineCount() {
  return request({
    url: '/notification/online-count',
    method: 'get'
  })
}
