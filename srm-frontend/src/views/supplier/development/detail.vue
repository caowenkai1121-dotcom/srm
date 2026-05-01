<template>
  <div class="detail-container">
    <!-- 返回导航 -->
    <div class="nav-header">
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-content">
            <span class="plan-title">{{ detailData.planName || '发展计划详情' }}</span>
            <el-tag :type="getStatusTag(detailData.status)" size="small" effect="light">
              {{ detailData.statusName || '进行中' }}
            </el-tag>
          </div>
        </template>
        <template #extra>
          <div class="header-actions">
            <el-button type="primary" @click="handleEdit">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
          </div>
        </template>
      </el-page-header>
    </div>

    <!-- 基本信息与进度 -->
    <el-row :gutter="20" class="top-section">
      <el-col :span="16">
        <el-card class="info-card">
          <template #header>
            <span class="card-title"><el-icon><InfoFilled /></el-icon>基本信息</span>
          </template>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="计划名称">{{ detailData.planName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="供应商">{{ detailData.supplierName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusTag(detailData.status)" size="small">{{ detailData.statusName || '-' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="开始时间">{{ detailData.startDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="预计完成">{{ detailData.endDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建人">{{ detailData.createByName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="计划目标" :span="3">{{ detailData.objective || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="progress-card">
          <template #header>
            <span class="card-title"><el-icon><DataAnalysis /></el-icon>总体进度</span>
          </template>
          <div class="progress-content">
            <el-progress
              type="dashboard"
              :percentage="detailData.progress || 0"
              :color="getProgressColor(detailData.progress || 0)"
              :width="140"
            >
              <template #default="{ percentage }">
                <span class="dashboard-percent">{{ percentage }}%</span>
                <span class="dashboard-label">完成率</span>
              </template>
            </el-progress>
            <div class="progress-stats">
              <div class="stat-item">
                <span class="stat-value">{{ completedMilestones }}</span>
                <span class="stat-label">已完成里程碑</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ totalMilestones }}</span>
                <span class="stat-label">总里程碑</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 里程碑时间线 -->
    <el-card class="milestone-card">
      <template #header>
        <span class="card-title"><el-icon><Clock /></el-icon>里程碑计划</span>
      </template>

      <el-timeline v-if="milestones.length > 0">
        <el-timeline-item
          v-for="milestone in milestones"
          :key="milestone.id"
          :timestamp="milestone.plannedDate || ''"
          placement="top"
          :type="getMilestoneType(milestone.status)"
          :hollow="milestone.status === 0"
        >
          <el-card :class="['milestone-item', getMilestoneClass(milestone.status)]">
            <template #header>
              <div class="milestone-header">
                <div class="milestone-title">
                  <span class="milestone-order">{{ milestone.sortOrder || '-' }}</span>
                  {{ milestone.milestoneName }}
                </div>
                <el-tag :type="getMilestoneTagType(milestone.status)" size="small">
                  {{ getMilestoneStatusName(milestone.status) }}
                </el-tag>
              </div>
            </template>
            <div class="milestone-desc">{{ milestone.description || '暂无描述' }}</div>
            <div class="milestone-meta" v-if="milestone.actualDate">
              <span><el-icon><Check /></el-icon>实际完成：{{ milestone.actualDate }}</span>
            </div>
            <div class="milestone-meta" v-if="milestone.ownerName">
              <span><el-icon><User /></el-icon>负责人：{{ milestone.ownerName }}</span>
            </div>
            <div class="milestone-evidence" v-if="milestone.evidenceList && milestone.evidenceList.length > 0">
              <div class="evidence-label">佐证材料：</div>
              <div class="evidence-files">
                <el-link v-for="file in milestone.evidenceList" :key="file.url" type="primary" :href="file.url" target="_blank">
                  <el-icon><Link /></el-icon>{{ file.name }}
                </el-link>
              </div>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>

      <el-empty v-else description="暂无里程碑数据" :image-size="80" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Edit, InfoFilled, DataAnalysis, Clock, Check, User, Link } from '@element-plus/icons-vue'
import { getDevelopmentPlanDetail, getMilestoneList } from '@/api/development'

const router = useRouter()
const route = useRoute()
const detailData = ref({})
const milestones = ref([])

const totalMilestones = computed(() => milestones.value.length)
const completedMilestones = computed(() => milestones.value.filter(m => m.status === 2).length)

const getDetail = async () => {
  try {
    const id = route.params.id
    const res = await getDevelopmentPlanDetail(id)
    detailData.value = res.data || {}
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

const getMilestones = async () => {
  try {
    const id = route.params.id
    const res = await getMilestoneList(id)
    milestones.value = res.data || []
  } catch (error) {
    console.error('获取里程碑失败：', error)
    milestones.value = []
  }
}

const goBack = () => {
  router.push({ name: 'Development' })
}

const handleEdit = () => {
  router.push({ name: 'DevelopmentCreate', query: { id: route.params.id } })
}

const getStatusTag = (status) => {
  const types = { 0: 'info', 1: 'primary', 2: 'success', 3: 'warning' }
  return types[status] || 'info'
}

const getProgressColor = (progress) => {
  if (progress >= 80) return '#52C41A'
  if (progress >= 50) return '#F0C041'
  return '#1890FF'
}

const getMilestoneType = (status) => {
  const types = { 0: 'info', 1: 'primary', 2: 'success', 3: 'warning' }
  return types[status] || 'info'
}

const getMilestoneClass = (status) => {
  const classes = { 0: '', 1: 'active', 2: 'completed', 3: 'paused' }
  return classes[status] || ''
}

const getMilestoneTagType = (status) => {
  const types = { 0: 'info', 1: '', 2: 'success', 3: 'warning' }
  return types[status] || 'info'
}

const getMilestoneStatusName = (status) => {
  const names = { 0: '未开始', 1: '进行中', 2: '已完成', 3: '已暂停' }
  return names[status] || '未知'
}

onMounted(() => {
  getDetail()
  getMilestones()
})
</script>

<style lang="scss" scoped>
.detail-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

.nav-header {
  margin-bottom: 20px;

  :deep(.el-page-header) {
    .header-content {
      display: flex;
      align-items: center;
      gap: 12px;

      .plan-title {
        font-size: 18px;
        font-weight: 600;
        color: #1A1A1A;
      }
    }
  }
}

.top-section {
  margin-bottom: 20px;
}

.info-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 20px 24px;
  }
}

.progress-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  height: 100%;

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 20px 24px;
    display: flex;
    justify-content: center;
  }
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1A1A1A;

  .el-icon {
    color: #F0C041;
  }
}

.progress-content {
  text-align: center;

  .dashboard-percent {
    font-size: 28px;
    font-weight: 700;
    display: block;
  }

  .dashboard-label {
    font-size: 12px;
    color: #7A7A7A;
  }

  .progress-stats {
    display: flex;
    justify-content: center;
    gap: 32px;
    margin-top: 20px;

    .stat-item {
      display: flex;
      flex-direction: column;

      .stat-value {
        font-size: 22px;
        font-weight: 700;
        color: #1A1A1A;
      }

      .stat-label {
        font-size: 12px;
        color: #7A7A7A;
        margin-top: 4px;
      }
    }
  }
}

.milestone-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  :deep(.el-timeline) {
    padding-left: 20px;
  }
}

.milestone-item {
  border-radius: 12px;
  border: 1px solid #F0F0F0;
  transition: all 0.25s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  }

  &.completed {
    border-left: 4px solid #52C41A;
  }

  &.active {
    border-left: 4px solid #F0C041;
  }

  &.paused {
    border-left: 4px solid #FAAD14;
    opacity: 0.7;
  }

  :deep(.el-card__header) {
    padding: 12px 16px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 12px 16px;
  }
}

.milestone-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .milestone-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 600;
    color: #1A1A1A;

    .milestone-order {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 24px;
      height: 24px;
      background: linear-gradient(135deg, #F0C041, #D4A830);
      color: #fff;
      border-radius: 50%;
      font-size: 12px;
    }
  }
}

.milestone-desc {
  color: #4A4A4A;
  line-height: 1.6;
  margin-bottom: 8px;
}

.milestone-meta {
  display: flex;
  align-items: center;
  gap: 20px;
  font-size: 13px;
  color: #7A7A7A;
  margin-bottom: 4px;

  .el-icon {
    margin-right: 4px;
  }
}

.milestone-evidence {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #EBEBEB;

  .evidence-label {
    font-size: 13px;
    color: #7A7A7A;
    margin-bottom: 8px;
  }

  .evidence-files {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
