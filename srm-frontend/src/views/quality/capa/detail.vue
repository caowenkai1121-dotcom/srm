<template>
  <div class="detail-container">
    <!-- 返回导航 -->
    <div class="nav-header">
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-content">
            <span class="report-title">{{ detailData.reportNo || '8D报告详情' }}</span>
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
            <el-button @click="handlePrint">
              <el-icon><Printer /></el-icon>打印
            </el-button>
          </div>
        </template>
      </el-page-header>
    </div>

    <!-- 基本信息 -->
    <el-card class="info-card">
      <template #header>
        <span class="card-title"><el-icon><InfoFilled /></el-icon>基本信息</span>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="报告编号">{{ detailData.reportNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="责任供应商">{{ detailData.supplierName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="严重程度">
          <el-tag :type="getSeverityTag(detailData.severity)" size="small">{{ detailData.severityName || '-' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发现日期">{{ detailData.discoverDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.createByName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="3">{{ detailData.problemDescription || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- D1-D6 工作流步骤 -->
    <el-card class="workflow-card">
      <template #header>
        <span class="card-title"><el-icon><List /></el-icon>8D工作流</span>
      </template>

      <el-steps :active="currentActiveStep" finish-status="success" align-center>
        <el-step title="D1" description="团队组建" />
        <el-step title="D2" description="问题描述" />
        <el-step title="D3" description="临时对策" />
        <el-step title="D4" description="根本原因" />
        <el-step title="D5" description="永久对策" />
        <el-step title="D6" description="预防措施" />
      </el-steps>

      <div class="step-detail" v-if="currentStep">
        <!-- D1 团队组建 -->
        <div v-if="currentStep.stepKey === 'D1'" class="step-content-card">
          <div class="step-title">D1 - 问题解决团队组建</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="团队负责人">{{ currentStep.teamLeader || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ currentStep.leaderPhone || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-table :data="currentStep.teamMembers || []" border class="team-table" v-if="currentStep.teamMembers && currentStep.teamMembers.length > 0">
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="department" label="部门" width="150" />
            <el-table-column prop="role" label="职责" min-width="200" />
          </el-table>
          <el-empty v-else description="暂无团队成员信息" :image-size="60" />
        </div>

        <!-- D2 问题描述 -->
        <div v-else-if="currentStep.stepKey === 'D2'" class="step-content-card">
          <div class="step-title">D2 - 问题描述 (5W2H分析法)</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="What-是什么">{{ currentStep.what || '-' }}</el-descriptions-item>
            <el-descriptions-item label="When-何时发生">{{ currentStep.when || '-' }}</el-descriptions-item>
            <el-descriptions-item label="Where-何处发生">{{ currentStep.where || '-' }}</el-descriptions-item>
            <el-descriptions-item label="Who-谁发现的">{{ currentStep.who || '-' }}</el-descriptions-item>
            <el-descriptions-item label="Which-涉及哪些">{{ currentStep.which || '-' }}</el-descriptions-item>
            <el-descriptions-item label="Why-为什么重要">{{ currentStep.why || '-' }}</el-descriptions-item>
            <el-descriptions-item label="How-如何发生" :span="2">{{ currentStep.how || '-' }}</el-descriptions-item>
            <el-descriptions-item label="How Much-影响程度">{{ currentStep.howMuch || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- D3 临时对策 -->
        <div v-else-if="currentStep.stepKey === 'D3'" class="step-content-card">
          <div class="step-title">D3 - 临时对策 (围堵措施)</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="临时对策" :span="2">{{ currentStep.interimAction || '-' }}</el-descriptions-item>
            <el-descriptions-item label="执行日期">{{ currentStep.interimDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="执行人">{{ currentStep.interimExecutor || '-' }}</el-descriptions-item>
            <el-descriptions-item label="围堵数量">{{ currentStep.containmentQty || '-' }}</el-descriptions-item>
            <el-descriptions-item label="已检验数量">{{ currentStep.inspectedQty || '-' }}</el-descriptions-item>
            <el-descriptions-item label="不良数量">{{ currentStep.defectQty || '-' }}</el-descriptions-item>
            <el-descriptions-item label="验证结果" :span="2">{{ currentStep.interimVerifyResult || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- D4 根本原因 -->
        <div v-else-if="currentStep.stepKey === 'D4'" class="step-content-card">
          <div class="step-title">D4 - 根本原因分析 (5Why分析法)</div>
          <div class="why-list" v-if="currentStep.whyAnalysis && currentStep.whyAnalysis.length > 0">
            <div class="why-item" v-for="(item, index) in currentStep.whyAnalysis" :key="index">
              <span class="why-label">第{{ index + 1 }}个Why：</span>
              <span>{{ item || '-' }}</span>
            </div>
          </div>
          <el-descriptions :column="1" border style="margin-top: 16px">
            <el-descriptions-item label="直接原因">{{ currentStep.directCause || '-' }}</el-descriptions-item>
            <el-descriptions-item label="根本原因">{{ currentStep.rootCause || '-' }}</el-descriptions-item>
            <el-descriptions-item label="原因分类">{{ (currentStep.causeCategory || []).join('、') || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- D5 永久对策 -->
        <div v-else-if="currentStep.stepKey === 'D5'" class="step-content-card">
          <div class="step-title">D5 - 永久纠正对策</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="永久对策" :span="2">{{ currentStep.permanentAction || '-' }}</el-descriptions-item>
            <el-descriptions-item label="对策类型" :span="2">{{ (currentStep.actionType || []).join('、') || '-' }}</el-descriptions-item>
            <el-descriptions-item label="计划完成日期">{{ currentStep.permanentDueDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="责任人">{{ currentStep.permanentOwner || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- D6 预防措施 -->
        <div v-else-if="currentStep.stepKey === 'D6'" class="step-content-card">
          <div class="step-title">D6 - 预防措施实施</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="预防措施" :span="2">{{ currentStep.preventiveAction || '-' }}</el-descriptions-item>
            <el-descriptions-item label="文件更新" :span="2">{{ (currentStep.docUpdate || []).join('、') || '-' }}</el-descriptions-item>
            <el-descriptions-item label="实施日期">{{ currentStep.implementDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="验证结论">
              <el-tag v-if="currentStep.verifyConclusion === 'effective'" type="success" size="small">有效</el-tag>
              <el-tag v-else-if="currentStep.verifyConclusion === 'partial'" type="warning" size="small">部分有效</el-tag>
              <el-tag v-else-if="currentStep.verifyConclusion === 'ineffective'" type="danger" size="small">无效</el-tag>
              <span v-else>-</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>

      <el-empty v-if="steps.length === 0" description="暂无步骤数据" :image-size="80" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Edit, Printer, InfoFilled, List } from '@element-plus/icons-vue'
import { getCAPADetail, getCAPASteps } from '@/api/capa'

const router = useRouter()
const route = useRoute()
const detailData = ref({})
const steps = ref([])
const currentStepIndex = ref(0)

const stepKeys = ['D1', 'D2', 'D3', 'D4', 'D5', 'D6']

const currentActiveStep = computed(() => {
  return stepKeys.indexOf(currentStep.value?.stepKey || 'D1')
})

const currentStep = computed(() => {
  return steps.value[currentStepIndex.value] || null
})

const getDetail = async () => {
  try {
    const id = route.params.id
    const res = await getCAPADetail(id)
    detailData.value = res.data || {}
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

const getSteps = async () => {
  try {
    const id = route.params.id
    const res = await getCAPASteps(id)
    steps.value = res.data || []
    if (steps.value.length > 0) {
      const lastCompleted = steps.value.filter(s => s.status === 2).length
      currentStepIndex.value = Math.min(lastCompleted, steps.value.length - 1)
    }
  } catch (error) {
    console.error('获取步骤失败：', error)
    steps.value = []
  }
}

const goBack = () => {
  router.push({ name: 'CAPA' })
}

const handleEdit = () => {
  router.push({ name: 'CAPACreate', query: { id: route.params.id } })
}

const handlePrint = () => {
  window.print()
}

const getStatusTag = (status) => {
  const types = { 1: 'primary', 2: 'success', 3: 'info' }
  return types[status] || 'info'
}

const getSeverityTag = (severity) => {
  const types = { critical: 'danger', major: 'warning', minor: 'info' }
  return types[severity] || 'info'
}

onMounted(() => {
  getDetail()
  getSteps()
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

      .report-title {
        font-size: 18px;
        font-weight: 600;
        color: #1A1A1A;
      }
    }
  }
}

.info-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 20px 24px;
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
}

.workflow-card {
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

  :deep(.el-steps) {
    margin-bottom: 32px;

    .el-step__head.is-success {
      color: #52C41A;
      border-color: #52C41A;
    }

    .el-step__head.is-process {
      color: #F0C041;
      border-color: #F0C041;
    }

    .el-step__title {
      font-weight: 600;
      font-size: 15px;

      &.is-success { color: #52C41A; }
      &.is-process { color: #F0C041; }
    }

    .el-step__description {
      font-size: 12px;
      margin-top: 4px;

      &.is-success { color: #52C41A; }
      &.is-process { color: #F0C041; }
    }
  }
}

.step-detail {
  .step-content-card {
    background: #FAFAFA;
    border-radius: 12px;
    padding: 24px;

    .step-title {
      font-size: 15px;
      font-weight: 600;
      color: #1A1A1A;
      margin-bottom: 20px;
      display: flex;
      align-items: center;
      gap: 8px;

      &::before {
        content: '';
        width: 4px;
        height: 18px;
        background: linear-gradient(180deg, #F0C041, #D4A830);
        border-radius: 2px;
      }
    }
  }

  .team-table {
    margin-top: 16px;
  }

  .why-list {
    .why-item {
      padding: 10px 16px;
      background: #fff;
      border-radius: 8px;
      margin-bottom: 8px;
      border: 1px solid #F0F0F0;

      .why-label {
        font-weight: 600;
        color: #F0C041;
        margin-right: 8px;
      }
    }
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
