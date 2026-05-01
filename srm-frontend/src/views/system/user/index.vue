<template>
  <div class="page-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>用户管理</h2>
        <p>管理系统用户账号、权限分配等信息</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增用户
        </el-button>
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>导出
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-section">
      <div class="stat-card primary">
        <div class="stat-icon">
          <el-icon :size="24"><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.totalUsers }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      <div class="stat-card success">
        <div class="stat-icon">
          <el-icon :size="24"><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.activeUsers }}</div>
          <div class="stat-label">启用用户</div>
        </div>
      </div>
      <div class="stat-card warning">
        <div class="stat-icon">
          <el-icon :size="24"><UserFilled /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.internalUsers }}</div>
          <div class="stat-label">内部用户</div>
        </div>
      </div>
      <div class="stat-card info">
        <div class="stat-icon">
          <el-icon :size="24"><OfficeBuilding /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.supplierUsers }}</div>
          <div class="stat-label">供应商用户</div>
        </div>
      </div>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <el-form :model="queryParams" inline>
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable
            @keyup.enter="handleQuery" style="width: 180px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="queryParams.realName" placeholder="请输入姓名" clearable
            @keyup.enter="handleQuery" style="width: 160px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable
            @keyup.enter="handleQuery" style="width: 160px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户类型">
          <el-select v-model="queryParams.userType" placeholder="全部类型" clearable style="width: 130px">
            <el-option label="内部用户" :value="1" />
            <el-option label="供应商用户" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-section">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="username" label="用户名" min-width="150">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" class="user-avatar">
                {{ row.realName?.charAt(0) || row.username?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="姓名" min-width="90" show-overflow-tooltip />
        <el-table-column prop="deptName" label="部门" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.deptName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130">
          <template #default="{ row }">
            <span>{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.email || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userType" label="用户类型" min-width="110">
          <template #default="{ row }">
            <el-tag :type="row.userType === 1 ? 'primary' : 'success'" effect="light" size="small">
              {{ row.userType === 1 ? '内部用户' : '供应商用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="80" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
              @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170">
          <template #default="{ row }">
            <span class="time-text">{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="primary" link size="small" @click="handleAssignRole(row)">
                <el-icon><Key /></el-icon>角色
              </el-button>
              <el-dropdown trigger="click">
                <el-button type="primary" link size="small">
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="handleResetPwd(row)">
                      <el-icon><Lock /></el-icon>重置密码
                    </el-dropdown-item>
                    <el-dropdown-item @click="handleDelete(row)" divided>
                      <el-icon><Delete /></el-icon>删除
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]" :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange" @current-change="handlePageChange" />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="handleDialogClose"
      destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" :disabled="form.id !== undefined">
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="密码" prop="password" v-if="!form.id">
              <el-input v-model="form.password" type="password" placeholder="默认密码123456" show-password>
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门" prop="deptId">
              <el-input v-model="form.deptId" placeholder="请输入部门ID" type="number" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio :value="0">未知</el-radio>
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户类型" prop="userType">
              <el-select v-model="form.userType" placeholder="请选择用户类型" style="width: 100%">
                <el-option label="内部用户" :value="1" />
                <el-option label="供应商用户" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">正常</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色对话框 -->
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="450px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="用户名">
          <el-input :value="currentUser.username" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input :value="currentUser.realName" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="selectedRoleIds" class="role-checkbox-group">
            <el-checkbox v-for="role in roleOptions" :key="role.id" :label="role.id">
              {{ role.roleName }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRoleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, UserFilled, CircleCheck, OfficeBuilding, Plus, Download,
  Search, Refresh, Edit, Key, Lock, Delete, ArrowDown
} from '@element-plus/icons-vue'
import { getUserList, getUserDetail, addUser, updateUser, deleteUser, resetPwd, changeStatus, getUserStatistics, getUserRoles, assignUserRoles } from '@/api/user'
import { getRoleList as getRoleListApi } from '@/api/system'
import { useTable } from '@/composables/useTable'

const {
  queryParams,
  loading,
  tableData,
  total,
  getList: _getList,
  handleQuery,
  resetQuery,
  handleSizeChange,
  handlePageChange
} = useTable(getUserList, {
  username: '',
  realName: '',
  phone: '',
  status: null,
  userType: null
})

// 统计数据
const statistics = reactive({
  totalUsers: 0,
  activeUsers: 0,
  internalUsers: 0,
  supplierUsers: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const submitLoading = ref(false)

// 角色选项
const roleOptions = ref([])

// 表单数据
const form = reactive({
  id: undefined,
  username: '',
  password: '',
  realName: '',
  deptId: null,
  phone: '',
  email: '',
  gender: 0,
  userType: 1,
  status: 1,
  remark: ''
})

// 表单验证规则
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }]
}

// 角色对话框
const roleDialogVisible = ref(false)
const currentUser = ref({})
const selectedRoleIds = ref([])

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

// 获取统计数据
const loadStatistics = async () => {
  statistics.totalUsers = total.value || tableData.value.length
  statistics.activeUsers = tableData.value.filter(u => u.status === 1).length
  statistics.internalUsers = tableData.value.filter(u => u.userType === 1).length
  statistics.supplierUsers = tableData.value.filter(u => u.userType === 2).length

  try {
    const res = await getUserStatistics()
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (error) {
    // 使用表格数据计算的默认值
  }
}

// 获取用户列表（包装器 — 加载统计）
const getList = async () => {
  await _getList()
  loadStatistics()
}

// 获取角色列表
const getRoleList = async () => {
  try {
    const res = await getRoleListApi({ page: 1, pageSize: 100 })
    roleOptions.value = res.data?.records || []
  } catch (error) {
    console.error('获取角色列表失败：', error)
  }
}

// 重置
const handleReset = () => {
  resetQuery()
}

// 导出
const handleExport = () => {
  ElMessage.success('导出功能开发中...')
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增用户'
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑用户'
  try {
    const res = await getUserDetail(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取用户详情失败：', error)
  }
}

// 分配角色
const handleAssignRole = async (row) => {
  currentUser.value = row
  try {
    const res = await getUserRoles(row.id)
    selectedRoleIds.value = res.data || []
    roleDialogVisible.value = true
  } catch (error) {
    console.error('获取用户角色失败：', error)
  }
}

// 提交角色分配
const handleRoleSubmit = async () => {
  try {
    await assignUserRoles(currentUser.value.id, selectedRoleIds.value)
    ElMessage.success('分配成功')
    roleDialogVisible.value = false
    getList()
  } catch (error) {
    console.error('分配角色失败：', error)
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除用户【${row.username}】吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

// 重置密码
const handleResetPwd = (row) => {
  ElMessageBox.confirm(`确定要重置用户【${row.username}】的密码吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await resetPwd(row.id)
      ElMessage.success('密码已重置为123456')
    } catch (error) {
      console.error('重置密码失败：', error)
    }
  })
}

// 修改状态
const handleStatusChange = async (row) => {
  try {
    await changeStatus({ id: row.id, status: row.status })
    ElMessage.success('修改成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    console.error('修改状态失败：', error)
  }
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: undefined,
    username: '',
    password: '',
    realName: '',
    deptId: null,
    phone: '',
    email: '',
    gender: 0,
    userType: 1,
    status: 1,
    remark: ''
  })
}

// 提交
const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateUser(form)
      ElMessage.success('修改成功')
    } else {
      await addUser(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存失败：', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  getList()
  getRoleList()
})
</script>

<style lang="scss" scoped>
.page-container {
  animation: fadeIn 0.3s ease;
}

// 统计卡片区域
.stat-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  cursor: pointer;

  // 悬浮光效
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.3) 0%, transparent 70%);
    opacity: 0;
    transition: opacity 0.3s ease;
    pointer-events: none;
  }

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
    border-color: transparent;
  }

  &:hover::before {
    opacity: 1;
  }

  &.primary {
    background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
    color: #fff;
    border: none;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.25);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    &:hover {
      box-shadow: 0 8px 28px rgba(240, 192, 65, 0.4);
    }
  }

  &.success {
    background: linear-gradient(135deg, #52C41A 0%, #73D13D 100%);
    color: #fff;
    border: none;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.25);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    &:hover {
      box-shadow: 0 8px 28px rgba(82, 196, 26, 0.4);
    }
  }

  &.warning {
    background: linear-gradient(135deg, #FAAD14 0%, #FFC53D 100%);
    color: #fff;
    border: none;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.25);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    &:hover {
      box-shadow: 0 8px 28px rgba(250, 173, 20, 0.4);
    }
  }

  &.info {
    background: linear-gradient(135deg, #1890FF 0%, #40A9FF 100%);
    color: #fff;
    border: none;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.25);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    &:hover {
      box-shadow: 0 8px 28px rgba(24, 144, 255, 0.4);
    }
  }

  .stat-icon {
    width: 52px;
    height: 52px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(240, 192, 65, 0.1);
    color: inherit;
    flex-shrink: 0;
    transition: transform 0.3s ease;
  }

  &:hover .stat-icon {
    transform: scale(1.1) rotate(-5deg);
  }

  .stat-value {
    font-size: 32px;
    font-weight: 700;
    line-height: 1.2;
  }

  .stat-label {
    font-size: 14px;
    margin-top: 6px;
    opacity: 0.9;
  }
}

// 搜索区域
.search-section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
  position: relative;
  overflow: hidden;
  transition: all 0.25s ease;

  // 顶部装饰线
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(90deg, #F0C041, #D4A830, #F0C041);
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    border-color: transparent;
  }

  &:hover::before {
    opacity: 1;
  }

  :deep(.el-form) {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-end;
    gap: 16px 24px;
  }

  .el-form-item {
    margin-bottom: 0;
    margin-right: 0;
    flex-shrink: 0;

    :deep(.el-form-item__label) {
      font-weight: 500;
      color: #4A4A4A;
      font-size: 13px;
      margin-bottom: 8px;
      white-space: nowrap;
    }

    :deep(.el-input),
    :deep(.el-select) {
      min-width: 140px;
    }
  }

  // 按钮组
  .el-form-item:last-child {
    margin-left: auto;
    display: flex;
    gap: 8px;
    flex-shrink: 0;

    .el-button {
      min-width: 88px;
      white-space: nowrap;
    }
  }
}

// 表格区域
.table-section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
  transition: all 0.25s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    border-color: transparent;
  }

  .user-cell {
    display: flex;
    align-items: center;
    gap: 12px;

    .user-avatar {
      background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
      color: #fff;
      font-weight: 600;
      font-size: 13px;
      flex-shrink: 0;
      box-shadow: 0 2px 8px rgba(240, 192, 65, 0.3);
    }

    .username {
      font-weight: 500;
      color: #1A1A1A;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }

  .time-text {
    color: #A0A0A0;
    font-size: 13px;
    white-space: nowrap;
  }

  // 表格单元格样式
  :deep(.el-table) {
    .cell {
      white-space: nowrap;
      overflow: visible;

      // 标签完整显示
      .el-tag {
        white-space: nowrap;
        flex-shrink: 0;
        overflow: visible;
        text-overflow: unset;
      }
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #F0F0F0;
  }

  // 操作按钮
  .action-buttons {
    display: flex;
    align-items: center;
    gap: 4px;
    white-space: nowrap;
    flex-shrink: 0;

    .el-button {
      padding: 4px 12px;
      height: auto;
      font-size: 13px;
      white-space: nowrap;

      .el-icon {
        margin-right: 4px;
        font-size: 14px;
      }
    }
  }
}

// 角色复选框组
.role-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;

  :deep(.el-checkbox) {
    margin-right: 0;

    .el-checkbox__label {
      font-size: 14px;
      color: #4A4A4A;
    }
  }
}

// 响应式
@media screen and (max-width: 1400px) {
  .stat-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 768px) {
  .stat-section {
    grid-template-columns: 1fr;
  }

  .search-section {
    :deep(.el-form) {
      flex-direction: column;
      align-items: stretch;
    }

    .el-form-item {
      margin-right: 0;

      &:last-child {
        margin-left: 0;
        justify-content: flex-start;
      }
    }
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
