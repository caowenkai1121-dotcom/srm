<template>
  <div class="page-container">
    <!-- 标签页 -->
    <div class="tabs-section">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部消息" name="all">
          <el-badge :value="totalCount" :max="99" class="tab-badge" />
        </el-tab-pane>
        <el-tab-pane label="未读消息" name="unread">
          <el-badge :value="unreadCount" :max="99" class="tab-badge" type="primary" />
        </el-tab-pane>
        <el-tab-pane label="系统通知" name="system" />
        <el-tab-pane label="审批提醒" name="approval" />
      </el-tabs>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <div class="action-left">
        <el-button @click="handleMarkAllRead" :disabled="unreadCount === 0">
          <el-icon><Check /></el-icon>
          全部标记已读
        </el-button>
        <el-button @click="handleDeleteSelected" :disabled="selectedIds.length === 0">
          <el-icon><Delete /></el-icon>
          删除选中
        </el-button>
      </div>
      <div class="action-right">
        <el-select v-model="filterType" placeholder="消息类型" clearable size="default" style="width: 150px">
          <el-option label="全部类型" value="" />
          <el-option label="系统通知" value="system" />
          <el-option label="审批提醒" value="approval" />
          <el-option label="订单提醒" value="order" />
        </el-select>
      </div>
    </div>

    <!-- 消息列表 -->
    <div class="message-list">
      <el-table
        v-loading="loading"
        :data="messageList"
        @selection-change="handleSelectionChange"
        class="message-table"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column width="80" align="center">
          <template #default="{ row }">
            <div class="status-dot" :class="{ unread: !row.isRead }"></div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small" effect="light">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="message-title" :class="{ unread: !row.isRead }">
              {{ row.title }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="170">
          <template #default="{ row }">
            <span class="time-text">{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleView(row)">
                查看
              </el-button>
              <el-button type="primary" link size="small" @click="handleMarkRead(row)" v-if="!row.isRead">
                标记已读
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </div>

    <!-- 消息详情对话框 -->
    <el-dialog v-model="detailVisible" title="消息详情" width="600px" class="detail-dialog">
      <div class="message-detail" v-if="currentMessage">
        <div class="detail-header">
          <el-tag :type="getTypeTagType(currentMessage.type)" size="small">
            {{ getTypeName(currentMessage.type) }}
          </el-tag>
          <span class="detail-time">{{ formatTime(currentMessage.createTime) }}</span>
        </div>
        <h3 class="detail-title">{{ currentMessage.title }}</h3>
        <div class="detail-content">{{ currentMessage.content }}</div>
        <div class="detail-link" v-if="currentMessage.linkUrl">
          <el-button type="primary" @click="handleGoToLink(currentMessage)">
            查看详情
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('all')
const filterType = ref('')
const messageList = ref([])
const total = ref(0)
const selectedIds = ref([])
const detailVisible = ref(false)
const currentMessage = ref(null)

const queryParams = reactive({
  page: 1,
  pageSize: 10,
  isRead: null,
  type: null
})

const unreadCount = ref(0)
const totalCount = ref(0)

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (activeTab.value === 'unread') {
      params.isRead = 0
    } else if (activeTab.value !== 'all') {
      params.type = activeTab.value
    }
    if (filterType.value) {
      params.type = filterType.value
    }

    const res = await request({ url: '/message/list', method: 'get', params })
    messageList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取消息列表失败：', error)
    // 模拟数据
    messageList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 获取未读数量
const getUnreadCount = async () => {
  try {
    const res = await request({ url: '/message/unread-count', method: 'get' })
    unreadCount.value = res.data || 0
  } catch (error) {
    unreadCount.value = 0
  }
}

// 标签页切换
const handleTabChange = () => {
  queryParams.page = 1
  getList()
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 查看详情
const handleView = (row) => {
  currentMessage.value = row
  detailVisible.value = true
  if (!row.isRead) {
    handleMarkRead(row)
  }
}

// 标记已读
const handleMarkRead = async (row) => {
  try {
    await request({ url: `/message/mark-read/${row.id}`, method: 'post' })
    row.isRead = 1
    unreadCount.value--
    ElMessage.success('已标记为已读')
  } catch (error) {
    // 模拟成功
    row.isRead = 1
    unreadCount.value--
  }
}

// 全部标记已读
const handleMarkAllRead = async () => {
  try {
    await ElMessageBox.confirm('确定将所有未读消息标记为已读吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await request({ url: '/message/mark-all-read', method: 'post' })
    messageList.value.forEach(item => item.isRead = 1)
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    // 用户取消或失败
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({ url: `/message/${row.id}`, method: 'delete' })
    getList()
    ElMessage.success('删除成功')
  } catch (error) {
    // 用户取消或失败
  }
}

// 批量删除
const handleDeleteSelected = async () => {
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条消息吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({ url: '/message/batch-delete', method: 'post', data: selectedIds.value })
    getList()
    ElMessage.success('删除成功')
  } catch (error) {
    // 用户取消或失败
  }
}

// 跳转链接
const handleGoToLink = (message) => {
  if (message.linkUrl) {
    router.push(message.linkUrl)
    detailVisible.value = false
  }
}

// 获取类型标签颜色
const getTypeTagType = (type) => {
  const types = {
    system: 'info',
    approval: 'warning',
    order: 'primary',
    quality: 'danger'
  }
  return types[type] || 'info'
}

// 获取类型名称
const getTypeName = (type) => {
  const names = {
    system: '系统',
    approval: '审批',
    order: '订单',
    quality: '质量'
  }
  return names[type] || '其他'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = dayjs(time)
  const now = dayjs()
  const diff = now.diff(date, 'day')
  if (diff === 0) {
    return date.format('HH:mm')
  } else if (diff === 1) {
    return '昨天 ' + date.format('HH:mm')
  } else if (diff < 7) {
    return diff + '天前'
  } else {
    return date.format('MM-DD HH:mm')
  }
}

onMounted(() => {
  getList()
  getUnreadCount()
})
</script>

<style lang="scss" scoped>
.page-container {
  animation: fadeIn 0.3s ease;

  .tabs-section {
    background: #fff;
    border-radius: 16px;
    padding: 20px 24px 0;
    margin-bottom: 20px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid #F0F0F0;

    .el-tabs {
      :deep(.el-tabs__header) {
        margin-bottom: 0;
      }

      :deep(.el-tabs__item) {
        font-size: 14px;
        padding: 0 20px;

        .tab-badge {
          margin-left: 8px;
        }
      }
    }
  }

  .action-bar {
    background: #fff;
    border-radius: 16px;
    padding: 16px 24px;
    margin-bottom: 20px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid #F0F0F0;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .action-left {
      display: flex;
      gap: 12px;
    }
  }

  .message-list {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid #F0F0F0;

    .status-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #D4D4D4;

      &.unread {
        background: #F0C041;
        animation: pulse 2s ease-in-out infinite;
      }
    }

    .message-title {
      font-weight: 500;
      color: #4A4A4A;

      &.unread {
        color: #1A1A1A;
        font-weight: 600;
      }
    }

    .time-text {
      color: #A0A0A0;
      font-size: 13px;
    }

    .pagination-wrapper {
      display: flex;
      justify-content: flex-end;
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #F0F0F0;
    }
  }
}

.detail-dialog {
  .message-detail {
    .detail-header {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 16px;

      .detail-time {
        color: #A0A0A0;
        font-size: 13px;
      }
    }

    .detail-title {
      font-size: 18px;
      font-weight: 600;
      color: #1A1A1A;
      margin: 0 0 20px;
    }

    .detail-content {
      font-size: 14px;
      color: #4A4A4A;
      line-height: 1.8;
      padding: 20px;
      background: #FAFAFA;
      border-radius: 12px;
      margin-bottom: 20px;
    }

    .detail-link {
      display: flex;
      justify-content: flex-end;
    }
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.2); }
}
</style>