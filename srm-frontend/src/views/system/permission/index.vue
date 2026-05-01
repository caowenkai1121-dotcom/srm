<template>
  <div class="system-permission-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>权限管理</h2>
        <p>管理系统菜单、按钮权限配置</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd(null)">
          <el-icon><Plus /></el-icon>新增权限
        </el-button>
        <el-button @click="handleExpandAll">
          <el-icon><Sort /></el-icon>{{ isExpandAll ? '折叠全部' : '展开全部' }}
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card primary">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><Menu /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.menuCount }}</div>
              <div class="stat-label">菜单权限</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card success">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><Position /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.buttonCount }}</div>
              <div class="stat-label">按钮权限</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warning">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><Connection /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.apiCount }}</div>
              <div class="stat-label">接口权限</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card info">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.activeCount }}</div>
              <div class="stat-label">启用权限</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table ref="tableRef" :data="tableData" v-loading="loading" border stripe row-key="id"
        :tree-props="{ children: 'children' }" :default-expand-all="isExpandAll">
        <el-table-column prop="permissionName" label="权限名称" min-width="220">
          <template #default="{ row }">
            <div class="permission-name">
              <el-icon v-if="row.permissionType === 1" :size="18" :style="{ color: '#F0C041' }">
                <Menu />
              </el-icon>
              <el-icon v-else-if="row.permissionType === 2" :size="18" :style="{ color: '#67c23a' }">
                <Position />
              </el-icon>
              <el-icon v-else :size="18" :style="{ color: '#409eff' }">
                <Connection />
              </el-icon>
              <span>{{ row.permissionName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="permissionCode" label="权限编码" min-width="180">
          <template #default="{ row }">
            <el-tag effect="plain" size="small">{{ row.permissionCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="permissionType" label="权限类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.permissionType === 1 ? '' : row.permissionType === 2 ? 'success' : 'info'" effect="plain">
              {{ row.permissionType === 1 ? '菜单' : row.permissionType === 2 ? '按钮' : '接口' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.path || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="component" label="组件路径" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.component || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" min-width="80" align="center" />
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
              @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleAdd(row)">
                <el-icon><Plus /></el-icon>新增
              </el-button>
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="handleDialogClose"
      destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级权限" prop="parentId">
          <el-tree-select v-model="form.parentId" :data="permissionTree" :props="{ label: 'permissionName', value: 'id' }"
            check-strictly placeholder="请选择上级权限" clearable style="width: 100%" />
        </el-form-item>
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="form.permissionName" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input v-model="form.permissionCode" placeholder="请输入权限编码" />
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-select v-model="form.permissionType" placeholder="请选择权限类型" style="width: 100%">
            <el-option label="菜单" :value="1" />
            <el-option label="按钮" :value="2" />
            <el-option label="接口" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="form.permissionType === 1">
          <el-input v-model="form.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="form.permissionType === 1">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="form.permissionType === 1">
          <el-input v-model="form.icon" placeholder="请输入图标名称">
            <template #prefix>
              <el-icon><Picture /></el-icon>
            </template>
          </el-input>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Sort, Menu, Position, Connection, CircleCheck, Edit, Delete, Picture
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 表格数据
const tableData = ref([])
const loading = ref(false)
const tableRef = ref()
const isExpandAll = ref(true)

// 统计数据
const statistics = reactive({
  menuCount: 0,
  buttonCount: 0,
  apiCount: 0,
  activeCount: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const submitLoading = ref(false)

// 权限树
const permissionTree = ref([])

// 表单数据
const form = reactive({
  id: undefined,
  parentId: null,
  permissionName: '',
  permissionCode: '',
  permissionType: 1,
  path: '',
  component: '',
  icon: '',
  sort: 0,
  status: 1,
  remark: ''
})

// 表单验证规则
const rules = {
  permissionName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  permissionCode: [{ required: true, message: '请输入权限编码', trigger: 'blur' }],
  permissionType: [{ required: true, message: '请选择权限类型', trigger: 'change' }]
}

// 权限检查
const hasPermission = (permission) => {
  return userStore.permissions?.includes(permission)
}

// 计算统计数据
const calculateStatistics = (data) => {
  let menuCount = 0
  let buttonCount = 0
  let apiCount = 0
  let activeCount = 0

  const countRecursive = (items) => {
    items.forEach(item => {
      if (item.permissionType === 1) menuCount++
      else if (item.permissionType === 2) buttonCount++
      else if (item.permissionType === 3) apiCount++
      if (item.status === 1) activeCount++
      if (item.children && item.children.length > 0) {
        countRecursive(item.children)
      }
    })
  }

  countRecursive(data)
  statistics.menuCount = menuCount
  statistics.buttonCount = buttonCount
  statistics.apiCount = apiCount
  statistics.activeCount = activeCount
}

// 获取权限树
const getList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/system/permission/tree',
      method: 'get'
    })
    tableData.value = res.data || []
    permissionTree.value = [{ id: 0, permissionName: '根目录', children: res.data || [] }]
    calculateStatistics(tableData.value)
  } catch (error) {
    console.error('获取权限树失败：', error)
  } finally {
    loading.value = false
  }
}

// 展开/折叠全部
const handleExpandAll = () => {
  isExpandAll.value = !isExpandAll.value
  nextTick(() => {
    toggleExpand(tableData.value, isExpandAll.value)
  })
}

const toggleExpand = (data, expand) => {
  data.forEach(item => {
    if (tableRef.value) {
      tableRef.value.toggleRowExpansion(item, expand)
    }
    if (item.children && item.children.length > 0) {
      toggleExpand(item.children, expand)
    }
  })
}

// 新增
const handleAdd = (row) => {
  dialogTitle.value = '新增权限'
  form.parentId = row ? row.id : 0
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑权限'
  try {
    const res = await request({
      url: `/system/permission/${row.id}`,
      method: 'get'
    })
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取权限详情失败：', error)
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除权限【${row.permissionName}】吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/system/permission/${row.id}`,
        method: 'delete'
      })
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
    await request({
      url: '/system/permission/changeStatus',
      method: 'put',
      data: { id: row.id, status: row.status }
    })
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
    parentId: null,
    permissionName: '',
    permissionCode: '',
    permissionType: 1,
    path: '',
    component: '',
    icon: '',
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
      await request({
        url: '/system/permission',
        method: 'put',
        data: form
      })
      ElMessage.success('修改成功')
    } else {
      await request({
        url: '/system/permission',
        method: 'post',
        data: form
      })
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
    }

    &.success {
      background: linear-gradient(135deg, #52C41A 0%, #73D13D 100%);
      color: #fff;
    }

    &.warning {
      background: linear-gradient(135deg, #FAAD14 0%, #FFC53D 100%);
      color: #fff;
    }

    &.info {
      background: linear-gradient(135deg, #1890FF 0%, #40A9FF 100%);
      color: #fff;
    }

    .stat-label, .stat-value {
      color: #fff;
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

  .permission-name {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: #1A1A1A;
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
