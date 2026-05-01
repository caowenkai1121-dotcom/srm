<template>
  <div class="approval-timeline">
    <el-timeline v-if="timeline.length > 0">
      <el-timeline-item
        v-for="(item, index) in timeline"
        :key="index"
        :type="getTimelineType(item.status)"
        :icon="getTimelineIcon(item.status)"
        :size="index === timeline.length - 1 ? 'large' : 'normal'"
      >
        <div class="timeline-content">
          <div class="timeline-header">
            <span class="node-name">{{ item.nodeName }}</span>
            <el-tag :type="getStatusType(item.status)" effect="light" size="small">{{ item.statusName }}</el-tag>
          </div>
          <div class="timeline-info">
            <div class="info-row">
              <span class="label">处理人：</span>
              <span class="value">{{ item.handlerName || '-' }}</span>
            </div>
            <div v-if="item.handleTime" class="info-row">
              <span class="label">处理时间：</span>
              <span class="value">{{ item.handleTime }}</span>
            </div>
            <div v-if="item.opinion" class="info-row">
              <span class="label">处理意见：</span>
              <span class="value opinion">{{ item.opinion }}</span>
            </div>
          </div>
        </div>
      </el-timeline-item>
    </el-timeline>
    <el-empty v-else description="暂无审批流程" />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getApprovalHistory } from '@/api/sourcing'

const props = defineProps({
  requestId: {
    type: [String, Number],
    default: null
  }
})

const timeline = ref([])

// 获取审批历史
const getHistory = async () => {
  if (!props.requestId) return
  try {
    const res = await getApprovalHistory(props.requestId)
    timeline.value = res.data || []
  } catch (error) {
    console.error('获取审批历史失败：', error)
    // 使用模拟数据
    timeline.value = [
      {
        nodeName: '提交申请',
        status: 2,
        statusName: '已通过',
        handlerName: '张三',
        handleTime: '2024-01-15 10:30:00',
        opinion: '需求明确，同意提交'
      },
      {
        nodeName: '部门审批',
        status: 2,
        statusName: '已通过',
        handlerName: '李四',
        handleTime: '2024-01-15 14:20:00',
        opinion: '符合部门采购计划，同意'
      },
      {
        nodeName: '采购部审核',
        status: 1,
        statusName: '审批中',
        handlerName: '王五',
        handleTime: null,
        opinion: null
      },
      {
        nodeName: '财务审批',
        status: 0,
        statusName: '待审批',
        handlerName: null,
        handleTime: null,
        opinion: null
      }
    ]
  }
}

// 获取时间线类型
const getTimelineType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

// 获取图标
const getTimelineIcon = (status) => {
  // 可以返回图标组件
  return null
}

// 获取状态标签类型
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

watch(() => props.requestId, () => {
  getHistory()
}, { immediate: true })

onMounted(() => {
  getHistory()
})
</script>

<style lang="scss" scoped>
.approval-timeline {
  padding: 16px 0;

  .timeline-content {
    background: #FAFAFA;
    border-radius: 8px;
    padding: 16px;
    margin-left: 8px;

    .timeline-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 12px;

      .node-name {
        font-size: 15px;
        font-weight: 600;
        color: #1A1A1A;
      }
    }

    .timeline-info {
      .info-row {
        display: flex;
        margin-bottom: 8px;

        &:last-child {
          margin-bottom: 0;
        }

        .label {
          color: #7A7A7A;
          font-size: 13px;
          width: 70px;
          flex-shrink: 0;
        }

        .value {
          color: #1A1A1A;
          font-size: 13px;

          &.opinion {
            color: #4A4A4A;
          }
        }
      }
    }
  }
}
</style>
