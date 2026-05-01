/** 通用 API 响应 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/** 分页查询参数 */
export interface PageParams {
  page: number
  pageSize: number
}

/** 用户类型 */
export interface UserInfo {
  id: number
  username: string
  realName: string
  phone: string
  email: string
  avatar?: string
  deptId?: number
  deptName?: string
  userType: 1 | 2 // 1-内部用户 2-供应商用户
  status: 0 | 1
  roles?: string[]
  createTime?: string
}

/** 供应商 */
export interface Supplier {
  id: number
  supplierCode: string
  supplierName: string
  contactPerson: string
  contactPhone: string
  email?: string
  address?: string
  supplierStatus: number
  approveStatus?: number
  remark?: string
  createTime?: string
}

/** 看板概览 */
export interface DashboardOverview {
  totalSuppliers: number
  activeSuppliers: number
  pendingApprovals: number
  totalOrders: number
  monthlyProcurement: number
}

/** 选项/下拉 */
export interface SelectOption {
  label: string
  value: string | number
}
