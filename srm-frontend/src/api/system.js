import request from '@/utils/request'

// 获取角色列表
export function getRoleList(params) {
  return request({
    url: '/system/role/list',
    method: 'get',
    params
  })
}

// 获取角色分页
export function getRolePage(params) {
  return request({
    url: '/system/role/page',
    method: 'get',
    params
  })
}

// 修改角色状态
export function changeRoleStatus(data) {
  return request({
    url: '/system/role/changeStatus',
    method: 'put',
    data
  })
}

// 分配角色权限（按角色ID）
export function assignPermission(roleId, permissionIds) {
  return request({
    url: '/system/role/assignPermission',
    method: 'put',
    params: { roleId, permissionIds }
  })
}

// 获取角色详情
export function getRoleDetail(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'get'
  })
}

// 新增角色
export function addRole(data) {
  return request({
    url: '/system/role',
    method: 'post',
    data
  })
}

// 修改角色
export function updateRole(data) {
  return request({
    url: '/system/role',
    method: 'put',
    data
  })
}

// 删除角色
export function deleteRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'delete'
  })
}

// 获取权限列表
export function getPermissionList(params) {
  return request({
    url: '/system/permission/list',
    method: 'get',
    params
  })
}

// 获取权限树
export function getPermissionTree() {
  return request({
    url: '/system/permission/tree',
    method: 'get'
  })
}

// 新增权限
export function addPermission(data) {
  return request({
    url: '/system/permission',
    method: 'post',
    data
  })
}

// 修改权限
export function updatePermission(data) {
  return request({
    url: '/system/permission',
    method: 'put',
    data
  })
}

// 删除权限
export function deletePermission(id) {
  return request({
    url: `/system/permission/${id}`,
    method: 'delete'
  })
}

// 获取角色权限
export function getRolePermissions(roleId) {
  return request({
    url: `/system/role/permissions/${roleId}`,
    method: 'get'
  })
}

// 分配角色权限
export function assignRolePermissions(roleId, permissionIds) {
  return request({
    url: `/system/role/permissions/${roleId}`,
    method: 'post',
    data: permissionIds
  })
}

// ==================== 部门管理 ====================

// 获取部门树
export function getDeptTree() {
  return request({
    url: '/system/dept/tree',
    method: 'get'
  })
}

// 获取部门列表
export function getDeptList() {
  return request({
    url: '/system/dept/list',
    method: 'get'
  })
}

// 获取部门详情
export function getDeptDetail(id) {
  return request({
    url: `/system/dept/${id}`,
    method: 'get'
  })
}

// 新增部门
export function addDept(data) {
  return request({
    url: '/system/dept',
    method: 'post',
    data
  })
}

// 修改部门
export function updateDept(data) {
  return request({
    url: '/system/dept',
    method: 'put',
    data
  })
}

// 删除部门
export function deleteDept(id) {
  return request({
    url: `/system/dept/${id}`,
    method: 'delete'
  })
}

// ==================== 在线用户 ====================

// 获取在线用户列表
export function getOnlineUserList(params) {
  return request({
    url: '/monitor/online/list',
    method: 'get',
    params
  })
}

// 获取在线用户统计
export function getOnlineStatistics() {
  return request({
    url: '/monitor/online/statistics',
    method: 'get'
  })
}

// 强制用户下线
export function forceLogout(tokenId) {
  return request({
    url: `/monitor/online/force-logout/${tokenId}`,
    method: 'post'
  })
}

// 批量强制下线
export function forceLogoutBatch(tokenIds) {
  return request({
    url: '/monitor/online/force-logout-batch',
    method: 'post',
    data: tokenIds
  })
}

// ==================== 操作日志 ====================

// 获取操作日志列表
export function getOperLogList(params) {
  return request({
    url: '/monitor/log/list',
    method: 'get',
    params
  })
}

// 获取操作日志统计
export function getOperLogStatistics() {
  return request({
    url: '/monitor/log/statistics',
    method: 'get'
  })
}

// 清空操作日志
export function clearOperLog() {
  return request({
    url: '/monitor/log/clear',
    method: 'delete'
  })
}
