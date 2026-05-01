<template>
  <div class="operation-log-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>操作日志</h2>
        <p>记录用户操作行为，便于审计追踪</p>
      </div>
      <div class="header-actions">
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>导出
        </el-button>
        <el-button type="danger" @click="handleClear">
          <el-icon><Delete /></el-icon>清空日志
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card primary">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayCount }}</div>
              <div class="stat-label">今日操作</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card success">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><SuccessFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.successCount }}</div>
              <div class="stat-label">成功次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card danger">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><CircleCloseFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.failCount }}</div>
              <div class="stat-label">失败次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card info">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.activeUsers }}</div>
              <div class="stat-label">活跃用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true">
        <el-form-item label="操作模块">
          <el-select v-model="queryParams.module" placeholder="全部" clearable style="width: 140px">
            <el-option label="用户管理" value="user" />
            <el-option label="角色管理" value="role" />
            <el-option label="部门管理" value="dept" />
            <el-option label="供应商管理" value="supplier" />
            <el-option label="采购管理" value="purchase" />
            <el-option label="系统设置" value="system" />
            <el-option label="登录登出" value="login" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="queryParams.operationType" placeholder="全部" clearable style="width: 120px">
            <el-option label="新增" value="add" />
            <el-option label="修改" value="update" />
            <el-option label="删除" value="delete" />
            <el-option label="查询" value="query" />
            <el-option label="导出" value="export" />
            <el-option label="登录" value="login" />
            <el-option label="登出" value="logout" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="queryParams.operator" placeholder="用户名" clearable style="width: 120px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="queryParams.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 360px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 日志列表 -->
    <el-card class="list-card">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="moduleText" label="操作模块" min-width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.moduleText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationTypeText" label="操作类型" min-width="90">
          <template #default="{ row }">
            <el-tag :type="getOperationType(row.operationType)" size="small">
              {{ row.operationTypeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="操作人" min-width="100">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="24" :style="{ backgroundColor: '#F0C041' }">
                {{ row.operatorName?.charAt(0) }}
              </el-avatar>
              <span>{{ row.operatorName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" min-width="130" />
        <el-table-column prop="statusText" label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="耗时" min-width="80">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.duration > 1000 }">
              {{ row.duration ? row.duration + 'ms' : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" min-width="160" sortable>
          <template #default="{ row }">
            <span>{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="80" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleDetail(row)">
                <el-icon><View /></el-icon>详情
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[20, 50, 100, 200]"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="操作日志详情" width="750px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="操作模块">{{ detail.moduleText }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ detail.operationTypeText }}</el-descriptions-item>
        <el-descriptions-item label="操作描述" :span="2">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detail.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="操作账号">{{ detail.operatorUsername }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detail.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="操作地点">{{ detail.location || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="浏览器">{{ detail.browser || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ detail.os || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">{{ detail.requestMethod }}</el-descriptions-item>
        <el-descriptions-item label="请求URL" :span="2">{{ detail.requestUrl }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <el-input v-model="detail.requestParams" type="textarea" rows="3" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="响应结果" :span="2">
          <el-input v-model="detail.responseResult" type="textarea" rows="3" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.duration ? detail.duration + 'ms' : '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="detail.errorMsg" label="错误信息" :span="2">
          <span style="color: #f56c6c;">{{ detail.errorMsg }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="操作时间" :span="2">{{ formatTime(detail.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Download, Delete, Document, SuccessFilled, CircleCloseFilled, User, Search, Refresh, View
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import dayjs from 'dayjs'

const loading = ref(false)
const detailVisible = ref(false)
const detail = ref({})

const statistics = reactive({
  todayCount: 0,
  successCount: 0,
  failCount: 0,
  activeUsers: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 20,
  module: '',
  operationType: '',
  status: null,
  operator: '',
  timeRange: null
})

const tableData = ref([])
const total = ref(0)

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const getOperationType = (type) => {
  const map = {
    add: 'success',
    update: 'warning',
    delete: 'danger',
    query: 'info',
    export: 'info',
    login: 'primary',
    logout: 'info'
  }
  return map[type] || 'info'
}

const loadStatistics = async () => {
  try {
    const res = await request({ url: '/monitor/log/statistics', method: 'get' })
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (e) {
    // 计算统计
    statistics.todayCount = tableData.value.length
    statistics.successCount = tableData.value.filter(l => l.status === 1).length
    statistics.failCount = tableData.value.filter(l => l.status === 0).length
  }
}

const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.timeRange && params.timeRange.length === 2) {
      params.startTime = params.timeRange[0]
      params.endTime = params.timeRange[1]
      delete params.timeRange
    }

    const res = await request({ url: '/monitor/log/list', method: 'get', params })
    tableData.value = res.data || []
    total.value = res.total || 0
    loadStatistics()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.module = ''
  queryParams.operationType = ''
  queryParams.status = null
  queryParams.operator = ''
  queryParams.timeRange = null
  queryParams.pageNum = 1
  getList()
}

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

const handleExport = () => {
  const exportData = tableData.value.map(item => ({
    '操作模块': item.moduleText,
    '操作类型': item.operationTypeText,
    '操作描述': item.title,
    '操作人': item.operatorName,
    'IP地址': item.ipAddress,
    '状态': item.statusText,
    '耗时(ms)': item.duration || '-',
    '操作时间': item.createTime
  }))

  // 简单导出为CSV
  const headers = Object.keys(exportData[0] || {})
  const csv = [
    headers.join(','),
    ...exportData.map(row => headers.map(h => `"${row[h] || ''}"`).join(','))
  ].join('\n')

  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `操作日志_${dayjs().format('YYYYMMDDHHmmss')}.csv`
  link.click()
  ElMessage.success('导出成功')
}

const handleClear = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有操作日志吗？此操作不可恢复！', '警告', { type: 'warning' })
    await request({ url: '/monitor/log/clear', method: 'delete' })
    ElMessage.success('清空成功')
    getList()
    loadStatistics()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadStatistics()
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

    &.danger {
      background: linear-gradient(135deg, #FF4D4F 0%, #FF7875 100%);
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

// 列表卡片
.list-card {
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
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #1A1A1A;

  :deep(.el-avatar) {
    background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
    color: #fff;
    font-weight: 600;
    font-size: 12px;
  }
}

.text-danger {
  color: #FF4D4F;
  font-weight: 500;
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
