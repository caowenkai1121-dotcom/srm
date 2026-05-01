import request from '@/utils/request'

// 获取用户列表
export function getUserList(params) {
  return request({
    url: '/system/user/list',
    method: 'get',
    params
  })
}

// 获取用户详情
export function getUserDetail(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

// 新增用户
export function addUser(data) {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

// 修改用户
export function updateUser(data) {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(ids) {
  return request({
    url: `/system/user/${ids}`,
    method: 'delete'
  })
}

// 重置密码
export function resetPwd(id) {
  return request({
    url: `/system/user/resetPwd/${id}`,
    method: 'put'
  })
}

// 修改密码
export function updatePwd(data) {
  return request({
    url: '/system/user/updatePwd',
    method: 'put',
    data
  })
}

// 修改用户状态
export function changeStatus(data) {
  return request({
    url: '/system/user/changeStatus',
    method: 'put',
    data
  })
}

// 获取用户统计
export function getUserStatistics() {
  return request({
    url: '/system/user/statistics',
    method: 'get'
  })
}

// 获取用户角色
export function getUserRoles(userId) {
  return request({
    url: `/system/user/roles/${userId}`,
    method: 'get'
  })
}

// 分配用户角色
export function assignUserRoles(userId, roleIds) {
  return request({
    url: `/system/user/roles/${userId}`,
    method: 'post',
    data: roleIds
  })
}
