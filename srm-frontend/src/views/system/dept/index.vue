<template>
  <div class="system-dept-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>部门管理</h2>
        <p>管理组织架构及部门信息</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增部门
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
              <el-icon :size="28"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalDepts }}</div>
              <div class="stat-label">部门总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card success">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.activeDepts }}</div>
              <div class="stat-label">启用部门</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warning">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalUsers }}</div>
              <div class="stat-label">部门人员</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card info">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.maxLevel }}</div>
              <div class="stat-label">组织层级</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table ref="tableRef" :data="deptTree" v-loading="loading" border stripe row-key="id"
        :default-expand-all="isExpandAll">
        <el-table-column prop="deptName" label="部门名称" min-width="200">
          <template #default="{ row }">
            <div class="dept-name">
              <el-icon :size="18" :style="{ color: '#F0C041' }">
                <OfficeBuilding />
              </el-icon>
              <span>{{ row.deptName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="deptCode" label="部门编码" min-width="120">
          <template #default="{ row }">
            <el-tag effect="plain" size="small">{{ row.deptCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="leaderName" label="负责人" min-width="100">
          <template #default="{ row }">
            <span>{{ row.leaderName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" min-width="130">
          <template #default="{ row }">
            <span>{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180">
          <template #default="{ row }">
            <span>{{ row.email || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="plain">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" min-width="80" align="center" />
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="primary" link @click="handleAddChild(row)">
                <el-icon><Plus /></el-icon>新增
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" @close="handleDialogClose"
      destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级部门" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="deptTree"
            :props="{ label: 'deptName', value: 'id' }"
            placeholder="请选择上级部门"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入部门名称">
            <template #prefix>
              <el-icon><OfficeBuilding /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="form.deptCode" placeholder="请输入部门编码" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="负责人" prop="leaderName">
              <el-input v-model="form.leaderName" placeholder="请输入负责人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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
  OfficeBuilding, Plus, Sort, CircleCheck, UserFilled, DataLine,
  Edit, Delete
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loading = ref(false)
const deptTree = ref([])
const tableRef = ref()
const isExpandAll = ref(true)

// 统计数据
const statistics = reactive({
  totalDepts: 0,
  activeDepts: 0,
  totalUsers: 0,
  maxLevel: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const submitLoading = ref(false)

const form = reactive({
  id: undefined,
  parentId: 0,
  deptName: '',
  deptCode: '',
  leaderId: null,
  leaderName: '',
  phone: '',
  email: '',
  status: 1,
  sort: 0,
  remark: ''
})

const rules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

const hasPermission = (permission) => {
  return userStore.permissions?.includes(permission)
}

// 计算统计数据
const calculateStatistics = (data, level = 1) => {
  let count = 0
  let active = 0
  let maxLvl = level

  data.forEach(item => {
    count++
    if (item.status === 1) active++
    if (item.children && item.children.length > 0) {
      const childStats = calculateStatistics(item.children, level + 1)
      count += childStats.count
      active += childStats.active
      maxLvl = Math.max(maxLvl, childStats.maxLevel)
    }
  })

  return { count, active, maxLevel: maxLvl }
}

const getDeptTree = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/system/dept/tree',
      method: 'get',
      silent: true // 静默模式，不显示错误提示
    })
    deptTree.value = res.data || []
    const stats = calculateStatistics(deptTree.value)
    statistics.totalDepts = stats.count
    statistics.activeDepts = stats.active
    statistics.maxLevel = stats.maxLevel
  } catch (error) {
    console.warn('获取部门树失败')
    deptTree.value = []
  } finally {
    loading.value = false
  }
}

const handleExpandAll = () => {
  isExpandAll.value = !isExpandAll.value
  nextTick(() => {
    toggleExpand(deptTree.value, isExpandAll.value)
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

const handleAdd = () => {
  dialogTitle.value = '新增部门'
  Object.assign(form, {
    id: undefined,
    parentId: 0,
    deptName: '',
    deptCode: '',
    leaderId: null,
    leaderName: '',
    phone: '',
    email: '',
    status: 1,
    sort: 0,
    remark: ''
  })
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  dialogTitle.value = '新增部门'
  Object.assign(form, {
    id: undefined,
    parentId: row.id,
    deptName: '',
    deptCode: '',
    leaderId: null,
    leaderName: '',
    phone: '',
    email: '',
    status: 1,
    sort: 0,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑部门'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除部门【${row.deptName}】吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/system/dept/${row.id}`,
        method: 'delete'
      })
      ElMessage.success('删除成功')
      getDeptTree()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await request({
        url: '/system/dept',
        method: 'put',
        data: form
      })
      ElMessage.success('修改成功')
    } else {
      await request({
        url: '/system/dept',
        method: 'post',
        data: form
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getDeptTree()
  } catch (error) {
    console.error('保存失败：', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  getDeptTree()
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

  .dept-name {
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
