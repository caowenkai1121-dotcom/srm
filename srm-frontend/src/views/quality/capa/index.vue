<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="报告编号">
          <el-input v-model="queryParams.reportNo" placeholder="请输入报告编号" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="queryParams.severity" placeholder="请选择严重程度" clearable>
            <el-option label="严重" value="critical" />
            <el-option label="重大" value="major" />
            <el-option label="一般" value="minor" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计概览 -->
    <div class="overview-section">
      <div class="overview-card" v-for="item in overviewCards" :key="item.title">
        <div class="card-icon" :style="{ background: item.gradient }">
          <el-icon :size="24"><component :is="item.icon" /></el-icon>
        </div>
        <div class="card-content">
          <div class="card-title">{{ item.title }}</div>
          <div class="card-value">{{ item.value }}</div>
        </div>
      </div>
    </div>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <div class="table-header">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>新建8D报告
        </el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="reportNo" label="报告编号" min-width="150" />
        <el-table-column prop="supplierName" label="责任供应商" min-width="150" />
        <el-table-column prop="problemDescription" label="问题描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="severityName" label="严重程度" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityTag(row.severity)" size="small">{{ row.severityName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentStep" label="当前步骤" min-width="120">
          <template #default="{ row }">
            <span>{{ row.currentStep || 'D1' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createByName" label="创建人" min-width="100" />
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 1" type="success" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getCAPAList, deleteCAPA } from '@/api/capa'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  reportNo: '',
  supplierName: '',
  severity: null,
  status: null,
  page: 1,
  pageSize: 10
})

const overviewCards = ref([
  { title: '进行中', value: 0, icon: 'Loading', gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)' },
  { title: '已完成', value: 0, icon: 'CircleCheck', gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)' },
  { title: '超期未完成', value: 0, icon: 'Warning', gradient: 'linear-gradient(135deg, #FF4D4F 0%, #FF7875 100%)' },
  { title: '本月新建', value: 0, icon: 'Document', gradient: 'linear-gradient(135deg, #722ED1 0%, #9254DE 100%)' }
])

const getList = async () => {
  loading.value = true
  try {
    const res = await getCAPAList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    if (res.data?.statistics) {
      overviewCards.value[0].value = res.data.statistics.inProgress || 0
      overviewCards.value[1].value = res.data.statistics.completed || 0
      overviewCards.value[2].value = res.data.statistics.overdue || 0
      overviewCards.value[3].value = res.data.statistics.monthNew || 0
    }
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getList()
}

const resetQuery = () => {
  queryParams.reportNo = ''
  queryParams.supplierName = ''
  queryParams.severity = null
  queryParams.status = null
  handleQuery()
}

const handleCreate = () => {
  router.push({ name: 'CAPACreate' })
}

const handleView = (row) => {
  router.push({ name: 'CAPADetail', params: { id: row.id } })
}

const handleEdit = (row) => {
  router.push({ name: 'CAPACreate', query: { id: row.id } })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该8D报告吗？', '提示', { type: 'warning' })
    await deleteCAPA(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败：', error)
    }
  }
}

const getSeverityTag = (severity) => {
  const types = { critical: 'danger', major: 'warning', minor: 'info' }
  return types[severity] || 'info'
}

const getStatusTag = (status) => {
  const types = { 1: 'primary', 2: 'success', 3: 'info' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.app-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

.search-bar {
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

  :deep(.el-button--primary) {
    background: #F0C041;
    border-color: #F0C041;
    &:hover {
      background: #D4A830;
      border-color: #D4A830;
    }
  }
}

.overview-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;

  .overview-card {
    background: #fff;
    border-radius: 16px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    border: 1px solid #F0F0F0;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    transition: all 0.25s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    }

    .card-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
    }

    .card-content {
      flex: 1;

      .card-title {
        font-size: 13px;
        color: #7A7A7A;
        margin-bottom: 4px;
      }

      .card-value {
        font-size: 24px;
        font-weight: 700;
        color: #1A1A1A;
      }
    }
  }
}

.content-card {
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
  }
}

.table-header {
  margin-bottom: 16px;

  .el-button--primary {
    background: #F0C041;
    border-color: #F0C041;
    &:hover {
      background: #D4A830;
      border-color: #D4A830;
    }
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media screen and (max-width: 1200px) {
  .overview-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 768px) {
  .overview-section {
    grid-template-columns: 1fr;
  }
}
</style>
