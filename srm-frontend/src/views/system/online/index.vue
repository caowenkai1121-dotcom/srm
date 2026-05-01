<template>
  <div class="page-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <h2>在线用户</h2>
        <p>实时监控当前在线用户状态</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :disabled="selectedUsers.length === 0" @click="handleBatchForceLogout">
          <el-icon><SwitchButton /></el-icon>强制下线 ({{ selectedUsers.length }})
        </el-button>
        <el-button @click="getList">
          <el-icon><Refresh /></el-icon>刷新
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
          <div class="stat-value">{{ statistics.onlineCount }}</div>
          <div class="stat-label">在线人数</div>
        </div>
        <div class="stat-pulse"></div>
      </div>
      <div class="stat-card success">
        <div class="stat-icon">
          <el-icon :size="24"><Monitor /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.pcCount }}</div>
          <div class="stat-label">PC端在线</div>
        </div>
      </div>
      <div class="stat-card warning">
        <div class="stat-icon">
          <el-icon :size="24"><Iphone /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.mobileCount }}</div>
          <div class="stat-label">移动端在线</div>
        </div>
      </div>
      <div class="stat-card info">
        <div class="stat-icon">
          <el-icon :size="24"><Timer /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.avgOnlineTime }}min</div>
          <div class="stat-label">平均在线时长</div>
        </div>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-section">
      <el-form :inline="true">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.operator" placeholder="请输入用户名" clearable
            @keyup.enter="getList" style="width: 180px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="终端类型">
          <el-select v-model="queryParams.deviceType" placeholder="全部" clearable style="width: 120px">
            <el-option label="PC端" value="pc" />
            <el-option label="移动端" value="mobile" />
          </el-select>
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
    </div>

    <!-- 用户列表 -->
    <div class="table-section">
      <el-table
        ref="tableRef"
        :data="tableData"
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" min-width="50" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="姓名" min-width="130">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" class="user-avatar">
                {{ row.realName?.charAt(0) }}
              </el-avatar>
              <span>{{ row.realName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="部门" min-width="120">
          <template #default="{ row }">
            <span>{{ row.deptName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" min-width="140" />
        <el-table-column prop="browser" label="浏览器" min-width="110">
          <template #default="{ row }">
            <el-tooltip :content="row.browser" placement="top">
              <span class="browser-info">{{ row.browser?.split(' ')[0] || '-' }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="os" label="操作系统" min-width="100">
          <template #default="{ row }">
            <el-tooltip :content="row.os" placement="top">
              <span class="os-info">{{ row.os?.split(' ')[0] || '-' }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="deviceType" label="终端类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.deviceType === 'mobile' ? 'warning' : 'success'" effect="light" size="small">
              {{ row.deviceType === 'mobile' ? '移动端' : 'PC端' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="loginTime" label="登录时间" min-width="160">
          <template #default="{ row }">
            <span class="time-text">{{ formatTime(row.loginTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="onlineDuration" label="在线时长" min-width="100">
          <template #default="{ row }">
            <span>{{ formatDuration(row.onlineDuration) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="90">
          <template #default>
            <div class="status-online">
              <span class="online-dot"></span>
              <span>在线</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="160" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleView(row)">
                <el-icon><View /></el-icon>详情
              </el-button>
              <el-button type="danger" link size="small" @click="handleForceLogout(row)">
                <el-icon><SwitchButton /></el-icon>下线
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 用户详情对话框 -->
    <el-dialog v-model="detailVisible" title="在线用户详情" width="650px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ detail.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detail.realName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detail.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ detail.positionName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detail.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="登录地点">{{ detail.location || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="浏览器" :span="2">{{ detail.browser || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作系统" :span="2">{{ detail.os || '-' }}</el-descriptions-item>
        <el-descriptions-item label="终端类型">{{ detail.deviceType === 'mobile' ? '移动端' : 'PC端' }}</el-descriptions-item>
        <el-descriptions-item label="终端信息">{{ detail.deviceInfo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="登录时间">{{ formatTime(detail.loginTime) }}</el-descriptions-item>
        <el-descriptions-item label="在线时长">{{ formatDuration(detail.onlineDuration) }}</el-descriptions-item>
        <el-descriptions-item label="Token过期时间" :span="2">{{ formatTime(detail.tokenExpireTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="danger" @click="handleForceLogout(detail); detailVisible = false;">强制下线</el-button>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, Monitor, Iphone, Timer, Refresh, SwitchButton, Search, View
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const tableRef = ref(null)
const detailVisible = ref(false)
const detail = ref({})
const selectedUsers = ref([])

const statistics = reactive({
  onlineCount: 0,
  pcCount: 0,
  mobileCount: 0,
  avgOnlineTime: 0
})

const queryParams = reactive({
  operator: '',
  deviceType: ''
})

const tableData = ref([])

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const formatDuration = (minutes) => {
  if (!minutes) return '-'
  if (minutes < 60) return `${minutes}分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
}

const loadStatistics = async () => {
  try {
    const res = await request({ url: '/monitor/online/statistics', method: 'get' })
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (e) {
    statistics.onlineCount = tableData.value.length
    statistics.pcCount = tableData.value.filter(u => u.deviceType !== 'mobile').length
    statistics.mobileCount = tableData.value.filter(u => u.deviceType === 'mobile').length
  }
}

const getList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/monitor/online/list', method: 'get', params: queryParams })
    tableData.value = res.data || []
    loadStatistics()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.operator = ''
  queryParams.deviceType = ''
  getList()
}

const handleSelectionChange = (selection) => {
  selectedUsers.value = selection
}

const handleView = (row) => {
  detail.value = row
  detailVisible.value = true
}

const handleForceLogout = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要强制用户"${row.realName}"下线吗？`, '提示', { type: 'warning' })
    await request({ url: `/monitor/online/force-logout/${row.id}`, method: 'post' })
    ElMessage.success('已强制下线')
    getList()
    loadStatistics()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleBatchForceLogout = async () => {
  try {
    await ElMessageBox.confirm(`确定要强制选中的 ${selectedUsers.value.length} 个用户下线吗？`, '提示', { type: 'warning' })
    const ids = selectedUsers.value.map(u => u.id)
    await request({ url: '/monitor/online/force-logout-batch', method: 'post', data: ids })
    ElMessage.success('已批量强制下线')
    getList()
    loadStatistics()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

let refreshTimer = null

onMounted(() => {
  getList()
  loadStatistics()
  refreshTimer = setInterval(() => {
    loadStatistics()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style lang="scss" scoped>
// 统计卡片区域
.stat-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
  position: relative;
  overflow: hidden;
  transition: all 0.2s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  }

  &.primary {
    background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
    color: #fff;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.2);
    }
  }

  &.success {
    background: linear-gradient(135deg, #52C41A 0%, #73D13D 100%);
    color: #fff;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.2);
    }
  }

  &.warning {
    background: linear-gradient(135deg, #FAAD14 0%, #FFC53D 100%);
    color: #fff;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.2);
    }
  }

  &.info {
    background: linear-gradient(135deg, #1890FF 0%, #40A9FF 100%);
    color: #fff;

    .stat-label, .stat-value {
      color: #fff;
    }

    .stat-icon {
      background: rgba(255, 255, 255, 0.2);
    }
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(240, 192, 65, 0.1);
    color: inherit;
    flex-shrink: 0;
  }

  .stat-info {
    flex: 1;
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

  .stat-pulse {
    position: absolute;
    top: 16px;
    right: 16px;
    width: 10px;
    height: 10px;
    background: #52C41A;
    border-radius: 50%;
    animation: pulse 2s infinite;
  }
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(82, 196, 26, 0.6);
  }
  70% {
    box-shadow: 0 0 0 8px rgba(82, 196, 26, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(82, 196, 26, 0);
  }
}

// 搜索区域
.search-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;

  .el-form-item {
    margin-bottom: 0;
    margin-right: 16px;
  }
}

// 表格区域
.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;

  :deep(.el-table) {
    .cell {
      white-space: nowrap;
      overflow: visible;
    }
  }

  .user-cell {
    display: flex;
    align-items: center;
    gap: 10px;

    .user-avatar {
      background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
      color: #fff;
      font-weight: 600;
      font-size: 13px;
      flex-shrink: 0;
    }
  }

  .browser-info,
  .os-info {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    display: inline-block;
    max-width: 80px;
    color: #4A4A4A;
    font-size: 13px;
  }

  .time-text {
    color: #A0A0A0;
    font-size: 13px;
  }

  .status-online {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #52C41A;
    font-size: 13px;
    font-weight: 500;

    .online-dot {
      width: 6px;
      height: 6px;
      background: #52C41A;
      border-radius: 50%;
      animation: blink 1.5s infinite;
    }
  }
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

// 响应式
@media screen and (max-width: 1200px) {
  .stat-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 768px) {
  .stat-section {
    grid-template-columns: 1fr;
  }
}
</style>
