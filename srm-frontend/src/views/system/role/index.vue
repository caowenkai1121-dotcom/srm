<template>
  <div class="system-role-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>角色管理</h2>
        <p>管理系统角色及权限配置</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增角色
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card primary">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalRoles }}</div>
              <div class="stat-label">角色总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card success">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.platformRoles }}</div>
              <div class="stat-label">平台角色</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card warning">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><Connection /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.supplierRoles }}</div>
              <div class="stat-label">供应商角色</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="角色名称">
          <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable
            @keyup.enter="handleQuery" style="width: 180px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="角色编码">
          <el-input v-model="queryParams.roleCode" placeholder="请输入角色编码" clearable
            @keyup.enter="handleQuery" style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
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
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="roleName" label="角色名称" min-width="150">
          <template #default="{ row }">
            <div class="role-name">
              <el-icon :size="18" :style="{ color: row.roleType === 1 ? '#F0C041' : '#67c23a' }">
                <Avatar />
              </el-icon>
              <span>{{ row.roleName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="roleCode" label="角色编码" min-width="150">
          <template #default="{ row }">
            <el-tag effect="plain" size="small">{{ row.roleCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="roleType" label="角色类型" min-width="120">
          <template #default="{ row }">
            <el-tag :type="row.roleType === 1 ? '' : 'success'" effect="plain">
              {{ row.roleType === 1 ? '平台角色' : '供应商角色' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" min-width="80" align="center" />
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
              @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170">
          <template #default="{ row }">
            <span>{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="warning" link @click="handlePermission(row)">
                <el-icon><Key /></el-icon>权限
              </el-button>
              <el-button type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]" :total="total" layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange" @current-change="handlePageChange" />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @close="handleDialogClose"
      destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称">
            <template #prefix>
              <el-icon><Avatar /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="角色类型" prop="roleType">
          <el-select v-model="form.roleType" placeholder="请选择角色类型" style="width: 100%">
            <el-option label="平台角色" :value="1" />
            <el-option label="供应商角色" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 权限分配对话框 -->
    <el-dialog v-model="permDialogVisible" title="分配权限" width="550px" destroy-on-close>
      <div class="permission-header">
        <el-alert type="info" :closable="false" show-icon>
          <template #title>
            请勾选需要分配给该角色的权限，菜单权限将控制菜单显示，按钮权限将控制操作按钮
          </template>
        </el-alert>
      </div>
      <el-tree ref="permTreeRef" :data="permissionTree" :props="{ label: 'permissionName', children: 'children' }"
        show-checkbox node-key="id" :default-checked-keys="checkedPermIds" :default-expand-all="true"
        class="permission-tree" />
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePermSubmit" :loading="permLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  UserFilled, OfficeBuilding, Connection, Plus, Search, Refresh,
  Edit, Key, Delete, Avatar
} from '@element-plus/icons-vue'
import { getRolePage, getRoleDetail, addRole, updateRole, deleteRole, changeRoleStatus, getRolePermissions, assignPermission, getPermissionTree } from '@/api/system'
import { useTable } from '@/composables/useTable'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 表格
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
} = useTable(getRolePage, {
  roleName: '',
  roleCode: '',
  status: null
})

// 统计数据
const statistics = reactive({
  totalRoles: 0,
  platformRoles: 0,
  supplierRoles: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const submitLoading = ref(false)

// 权限对话框
const permDialogVisible = ref(false)
const permTreeRef = ref()
const permissionTree = ref([])
const checkedPermIds = ref([])
const currentRoleId = ref(null)
const permLoading = ref(false)

// 表单数据
const form = reactive({
  id: undefined,
  roleName: '',
  roleCode: '',
  roleType: 1,
  sort: 0,
  status: 1,
  remark: ''
})

// 表单验证规则
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleType: [{ required: true, message: '请选择角色类型', trigger: 'change' }]
}

// 权限检查
const hasPermission = (permission) => {
  return userStore.permissions?.includes(permission)
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

// 获取角色列表（包装统计）
const getList = async () => {
  await _getList()
  statistics.totalRoles = total.value
  statistics.platformRoles = tableData.value.filter(r => r.roleType === 1).length
  statistics.supplierRoles = tableData.value.filter(r => r.roleType === 2).length
}

// 获取权限树
const loadPermissionTree = async () => {
  try {
    const res = await getPermissionTree()
    permissionTree.value = res.data || []
  } catch (error) {
    console.error('获取权限树失败：', error)
  }
}

// 重置
const handleReset = () => {
  resetQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑角色'
  try {
    const res = await getRoleDetail(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取角色详情失败：', error)
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除角色【${row.roleName}】吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteRole(row.id)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

// 修改状态
const handleStatusChange = async (row) => {
  try {
    await changeRoleStatus({ id: row.id, status: row.status })
    ElMessage.success('修改成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    console.error('修改状态失败：', error)
  }
}

// 分配权限
const handlePermission = async (row) => {
  currentRoleId.value = row.id
  try {
    const res = await getRolePermissions(row.id)
    checkedPermIds.value = res.data || []
    permDialogVisible.value = true
  } catch (error) {
    console.error('获取角色权限失败：', error)
  }
}

// 提交权限分配
const handlePermSubmit = async () => {
  const checkedIds = permTreeRef.value?.getCheckedKeys() || []
  permLoading.value = true
  try {
    await assignPermission(currentRoleId.value, checkedIds.join(','))
    ElMessage.success('分配成功')
    permDialogVisible.value = false
  } catch (error) {
    console.error('分配权限失败：', error)
  } finally {
    permLoading.value = false
  }
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: undefined,
    roleName: '',
    roleCode: '',
    roleType: 1,
    sort: 0,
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
      await updateRole(form)
      ElMessage.success('修改成功')
    } else {
      await addRole(form)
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
  loadPermissionTree()
})
</script>

<style lang="scss" scoped>
.page-container {
  animation: fadeIn 0.3s ease;
}

// 页面头部
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;

  .header-info {
    h2 {
      margin: 0;
      font-size: 20px;
      color: #1A1A1A;
      font-weight: 600;
    }

    p {
      margin: 4px 0 0;
      font-size: 13px;
      color: #999;
    }
  }

  .header-actions {
    display: flex;
    gap: 12px;
  }
}

// 统计卡片
.stat-cards {
  margin-bottom: 20px;

  .stat-card {
    border-radius: 16px;
    border: none;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    transition: all 0.2s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    }

    :deep(.el-card__body) {
      padding: 20px;
    }

    &.primary {
      background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
      color: #fff;

      .stat-label, .stat-value {
        color: #fff;
      }
    }

    &.success {
      background: linear-gradient(135deg, #52C41A 0%, #73D13D 100%);
      color: #fff;

      .stat-label, .stat-value {
        color: #fff;
      }
    }

    &.warning {
      background: linear-gradient(135deg, #FAAD14 0%, #FFC53D 100%);
      color: #fff;

      .stat-label, .stat-value {
        color: #fff;
      }
    }

    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;
    }

    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: rgba(255, 255, 255, 0.2);
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      line-height: 1.2;
    }

    .stat-label {
      font-size: 13px;
      margin-top: 4px;
      opacity: 0.9;
    }
  }
}

// 搜索区域
.search-card {
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 16px;
  }
}

// 表格区域
.table-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  :deep(.el-table) {
    --el-table-border-color: #F0F0F0;
    --el-table-header-bg-color: #FAFAFA;
    --el-table-header-text-color: #666;
    --el-table-row-hover-bg-color: #FFF8E6;

    .el-table__inner-wrapper::before {
      display: none;
    }

    th.el-table__cell {
      font-weight: 500;
      font-size: 13px;
    }

    td.el-table__cell {
      font-size: 13px;
      color: #4A4A4A;
    }

    // 确保单元格内容不换行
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

  .role-name {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: #1A1A1A;
  }
}

// 分页
.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

// 权限树
.permission-header {
  margin-bottom: 16px;
}

.permission-tree {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #EBEBEB;
  border-radius: 12px;
  padding: 16px;
  background: #FAFAFA;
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

// 响应式
@media screen and (max-width: 1200px) {
  .stat-cards {
    :deep(.el-col) {
      width: 50%;
      margin-bottom: 16px;
    }
  }
}

@media screen and (max-width: 768px) {
  .stat-cards {
    :deep(.el-col) {
      width: 100%;
    }
  }

  .page-header {
    flex-direction: column;
    gap: 16px;

    .header-actions {
      width: 100%;
    }
  }
}
</style>
