import request from '@/utils/request'

// 获取消息列表
export function getMessageList(params) {
  return request({
    url: '/message/list',
    method: 'get',
    params
  })
}

// 获取未读消息数量
export function getUnreadCount() {
  return request({
    url: '/message/unread-count',
    method: 'get'
  })
}

// 标记单条已读
export function markRead(id) {
  return request({
    url: `/message/mark-read/${id}`,
    method: 'post'
  })
}

// 标记全部已读
export function markAllRead() {
  return request({
    url: '/message/mark-all-read',
    method: 'post'
  })
}

// 删除消息
export function deleteMessage(id) {
  return request({
    url: `/message/${id}`,
    method: 'delete'
  })
}

// 批量删除
export function batchDelete(ids) {
  return request({
    url: '/message/batch-delete',
    method: 'post',
    data: ids
  })
}

// 发送消息
export function sendMessage(data) {
  return request({
    url: '/message/send',
    method: 'post',
    data
  })
}
