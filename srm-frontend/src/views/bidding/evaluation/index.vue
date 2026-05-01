<template>
  <div class="evaluation-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="项目编号">
          <el-input v-model="queryParams.projectCode" placeholder="请输入项目编号" clearable />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="评标状态">
          <el-select v-model="queryParams.evaluationStatus" placeholder="请选择状态" clearable style="width: 140px">
            <el-option label="待评标" :value="1" />
            <el-option label="评标中" :value="2" />
            <el-option label="已完成" :value="3" />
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

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>评标任务列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleExport">
              <el-icon><Download /></el-icon>导出结果
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="projectCode" label="项目编号" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.projectCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="evaluationMethodName" label="评标方法" min-width="120" />
        <el-table-column prop="evaluatorCount" label="评委人数" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag effect="plain">{{ row.evaluatorCount || 0 }}人</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submittedCount" label="已提交评分" min-width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.submittedCount === row.evaluatorCount ? 'success' : 'warning'" effect="plain">
              {{ row.submittedCount || 0 }}/{{ row.evaluatorCount || 0 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="supplierCount" label="投标数" min-width="90" align="center">
          <template #default="{ row }">
            <el-badge :value="row.supplierCount || 0" type="primary" />
          </template>
        </el-table-column>
        <el-table-column prop="evaluationStatusName" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getEvaluationStatusTagType(row.evaluationStatus)" effect="dark">
              {{ row.evaluationStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="评标截止" min-width="160">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isExpired(row.deadline) }">
              {{ formatDateTime(row.deadline) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="280" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button v-if="row.evaluationStatus >= 1" type="primary" link @click="handleSetup(row)">
                <el-icon><Setting /></el-icon>设置评委
              </el-button>
              <el-button v-if="row.evaluationStatus >= 1" type="warning" link @click="handleCriteria(row)">
                <el-icon><Document /></el-icon>评标标准
              </el-button>
              <el-button v-if="row.evaluationStatus === 2" type="success" link @click="handleScore(row)">
                <el-icon><EditPen /></el-icon>评分
              </el-button>
              <el-button v-if="row.evaluationStatus >= 2" type="info" link @click="handleResult(row)">
                <el-icon><DataAnalysis /></el-icon>查看结果
              </el-button>
            </div>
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

    <!-- 设置评委对话框 -->
    <el-dialog v-model="committeeVisible" title="设置评标委员会" width="900px" destroy-on-close>
      <div class="dialog-toolbar">
        <el-button type="primary" @click="addEvaluator">
          <el-icon><Plus /></el-icon>添加评委
        </el-button>
        <el-button @click="batchAddEvaluators">
          <el-icon><Upload /></el-icon>批量添加
        </el-button>
      </div>
      <el-table :data="committeeList" border>
        <el-table-column prop="userName" label="评委姓名" min-width="140">
          <template #default="{ row }">
            <el-input v-if="row.editing" v-model="row.userName" size="small" placeholder="请输入姓名" />
            <span v-else>{{ row.userName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="所属部门" min-width="160">
          <template #default="{ row }">
            <el-input v-if="row.editing" v-model="row.department" size="small" placeholder="请输入部门" />
            <span v-else>{{ row.department }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="roleType" label="评委角色" min-width="130">
          <template #default="{ row }">
            <el-select v-if="row.editing" v-model="row.roleType" size="small" style="width: 100%">
              <el-option label="普通评委" :value="1" />
              <el-option label="组长" :value="2" />
              <el-option label="监督员" :value="3" />
            </el-select>
            <el-tag v-else :type="getRoleTypeTag(row.roleType)" size="small">
              {{ getRoleTypeName(row.roleType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expertise" label="专业领域" min-width="160">
          <template #default="{ row }">
            <el-input v-if="row.editing" v-model="row.expertise" size="small" placeholder="请输入专业领域" />
            <span v-else>{{ row.expertise }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="scoreStatus" label="评分状态" min-width="120">
          <template #default="{ row }">
            <el-tag :type="row.scoreStatus === 'completed' ? 'success' : 'info'" size="small">
              {{ row.scoreStatus === 'completed' ? '已完成' : '未提交' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row, $index }">
            <div class="action-buttons">
              <el-button v-if="row.editing" type="success" link size="small" @click="saveEvaluator(row)">保存</el-button>
              <el-button v-else type="danger" link size="small" @click="removeEvaluator($index)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="committeeVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 评标标准对话框 -->
    <el-dialog v-model="criteriaVisible" title="设置评标标准" width="1000px" destroy-on-close>
      <div class="dialog-toolbar">
        <el-button type="primary" @click="addCriteriaItem">
          <el-icon><Plus /></el-icon>添加评审项
        </el-button>
        <el-button @click="loadDefaultCriteria">
          <el-icon><Document /></el-icon>加载默认标准
        </el-button>
      </div>
      <el-table :data="criteriaList" border>
        <el-table-column prop="criteriaType" label="评审类型" min-width="120">
          <template #default="{ row }">
            <el-select v-model="row.criteriaType" size="small" style="width: 100%">
              <el-option label="技术评审" :value="1" />
              <el-option label="商务评审" :value="2" />
              <el-option label="价格评审" :value="3" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="criteriaName" label="评审项名称" min-width="150">
          <template #default="{ row }">
            <el-input v-model="row.criteriaName" size="small" placeholder="请输入评审项名称" />
          </template>
        </el-table-column>
        <el-table-column prop="criteriaDesc" label="评审项说明" min-width="180">
          <template #default="{ row }">
            <el-input v-model="row.criteriaDesc" size="small" placeholder="请输入说明" />
          </template>
        </el-table-column>
        <el-table-column prop="maxScore" label="满分分值" min-width="100">
          <template #default="{ row }">
            <el-input-number v-model="row.maxScore" size="small" :min="0" :max="100" controls-position="right" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="权重(%)" min-width="100">
          <template #default="{ row }">
            <el-input-number v-model="row.weight" size="small" :min="0" :max="100" controls-position="right" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column prop="scoringMethod" label="评分方式" min-width="120">
          <template #default="{ row }">
            <el-select v-model="row.scoringMethod" size="small" style="width: 100%">
              <el-option label="手动打分" :value="1" />
              <el-option label="公式计算" :value="2" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ $index }">
            <el-button type="danger" link size="small" @click="removeCriteriaItem($index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="criteria-summary" v-if="criteriaList.length > 0">
        <span>权重合计：<b :class="criteriaWeightTotal === 100 ? 'text-success' : 'text-danger'">{{ criteriaWeightTotal }}%</b></span>
        <span style="margin-left: 24px">总分：<b>{{ criteriaMaxScore }}</b> 分</span>
      </div>
      <template #footer>
        <el-button @click="criteriaVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCriteriaList">保存</el-button>
      </template>
    </el-dialog>

    <!-- 评标打分对话框 -->
    <el-dialog v-model="scoreVisible" title="评标打分" width="1100px" destroy-on-close>
      <div class="score-header">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="项目名称">{{ currentProject.projectName }}</el-descriptions-item>
          <el-descriptions-item label="评标方法">{{ currentProject.evaluationMethodName }}</el-descriptions-item>
          <el-descriptions-item label="投标数">{{ currentProject.supplierCount || 0 }}家</el-descriptions-item>
          <el-descriptions-item label="截止时间">
            <span :class="{ 'text-danger': isExpired(currentProject.deadline) }">
              {{ formatDateTime(currentProject.deadline) }}
            </span>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <el-tabs v-model="activeSupplier" type="card" class="score-tabs">
        <el-tab-pane
          v-for="tender in tenderList"
          :key="tender.id"
          :label="tender.supplierName"
          :name="String(tender.id)"
        >
          <div class="tender-info">
            <el-row :gutter="24">
              <el-col :span="8">
                <el-statistic title="投标金额" :value="tender.bidAmount || 0" :precision="2" prefix="¥" />
              </el-col>
              <el-col :span="8">
                <el-statistic title="投标时间" :value="formatDateTime(tender.bidTime)" />
              </el-col>
              <el-col :span="8">
                <el-statistic title="当前得分" :value="getTenderTotalScore(tender.id)" suffix="分" />
              </el-col>
            </el-row>
          </div>
          <el-divider />
          <el-table :data="scoreCriteria" border size="small">
            <el-table-column prop="criteriaTypeName" label="评审类型" min-width="100" />
            <el-table-column prop="criteriaName" label="评审项" min-width="150" />
            <el-table-column prop="criteriaDesc" label="说明" min-width="150" show-overflow-tooltip />
            <el-table-column prop="maxScore" label="满分" width="80" align="center" />
            <el-table-column label="得分" width="160" align="center">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.score"
                  size="small"
                  :min="0"
                  :max="row.maxScore"
                  :precision="1"
                  controls-position="right"
                />
              </template>
            </el-table-column>
            <el-table-column label="评分理由" min-width="200">
              <template #default="{ row }">
                <el-input v-model="row.scoreReason" size="small" placeholder="请输入评分理由" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="scoreVisible = false">取消</el-button>
        <el-button type="primary" @click="submitScore" :loading="scoreLoading">提交评分</el-button>
      </template>
    </el-dialog>

    <!-- 评标结果对话框 -->
    <el-dialog v-model="resultVisible" title="评标结果" width="1000px" destroy-on-close>
      <div class="result-header">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="项目名称">{{ currentProject.projectName }}</el-descriptions-item>
          <el-descriptions-item label="评标方法">{{ currentProject.evaluationMethodName }}</el-descriptions-item>
          <el-descriptions-item label="评委人数">{{ currentProject.evaluatorCount || 0 }}人</el-descriptions-item>
          <el-descriptions-item label="投标数">{{ currentProject.supplierCount || 0 }}家</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="result-chart" ref="resultChartRef"></div>

      <el-divider content-position="left">排名详情</el-divider>

      <el-table :data="resultList" border stripe>
        <el-table-column prop="ranking" label="排名" width="80" align="center">
          <template #default="{ row }">
            <div class="rank-badge" :class="'rank-' + row.ranking">
              <el-icon v-if="row.ranking === 1"><Trophy /></el-icon>
              <span v-else>{{ row.ranking }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="bidAmount" label="投标金额" min-width="120" align="right">
          <template #default="{ row }">¥{{ formatAmount(row.bidAmount) }}</template>
        </el-table-column>
        <el-table-column prop="technicalScore" label="技术得分" min-width="100" align="center">
          <template #default="{ row }">
            <span class="score-value" :class="getScoreClass(row.technicalScore)">
              {{ row.technicalScore?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="businessScore" label="商务得分" min-width="100" align="center">
          <template #default="{ row }">
            <span class="score-value" :class="getScoreClass(row.businessScore)">
              {{ row.businessScore?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="priceScore" label="价格得分" min-width="100" align="center">
          <template #default="{ row }">
            <span class="score-value" :class="getScoreClass(row.priceScore)">
              {{ row.priceScore?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="综合得分" min-width="100" align="center">
          <template #default="{ row }">
            <span class="score-value total" :class="getScoreClass(row.totalScore)">
              {{ row.totalScore?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="isRecommend" label="推荐" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isRecommend" type="success" effect="dark">推荐</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="result-actions">
        <el-button type="primary" @click="calculateResult" :loading="calcLoading">
          <el-icon><DataAnalysis /></el-icon>计算评标结果
        </el-button>
        <el-button type="success" @click="goToAward">
          <el-icon><Trophy /></el-icon>去定标
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import {
  getBidProjectList,
  getEvaluationCommittee,
  setEvaluationCommittee,
  getEvaluationCriteria,
  setEvaluationCriteria,
  getBidRecords,
  submitEvaluationScore,
  calculateEvaluationResult,
  getEvaluationResults
} from '@/api/bidding'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  projectCode: '',
  projectName: '',
  evaluationStatus: null,
  page: 1,
  pageSize: 10
})

// 当前项目
const currentProject = ref({})

// 评委管理
const committeeVisible = ref(false)
const committeeList = ref([])

// 评标标准
const criteriaVisible = ref(false)
const criteriaList = ref([])

// 评标打分
const scoreVisible = ref(false)
const tenderList = ref([])
const scoreCriteria = ref([])
const activeSupplier = ref('')
const scoreLoading = ref(false)

// 评标结果
const resultVisible = ref(false)
const resultList = ref([])
const resultChartRef = ref(null)
const calcLoading = ref(false)

// 计算权重合计
const criteriaWeightTotal = computed(() => {
  return criteriaList.value.reduce((sum, c) => sum + (c.weight || 0), 0)
})

// 计算总分
const criteriaMaxScore = computed(() => {
  return criteriaList.value.reduce((sum, c) => sum + (c.maxScore || 0), 0)
})

// 格式化金额
const formatAmount = (amount) => {
  if (!amount && amount !== 0) return '0.00'
  return Number(amount).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 判断是否过期
const isExpired = (datetime) => {
  if (!datetime) return false
  return new Date(datetime) < new Date()
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getBidProjectList({ ...queryParams, projectStatus: 4 })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.projectCode = ''
  queryParams.projectName = ''
  queryParams.evaluationStatus = null
  handleQuery()
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 设置评委
const handleSetup = async (row) => {
  currentProject.value = row
  try {
    const res = await getEvaluationCommittee(row.id)
    committeeList.value = res.data || []
  } catch (error) {
    committeeList.value = []
  }
  committeeVisible.value = true
}

// 添加评委
const addEvaluator = () => {
  committeeList.value.push({
    userId: null,
    userName: '',
    department: '',
    roleType: 1,
    expertise: '',
    scoreStatus: 'pending',
    editing: true
  })
}

// 批量添加评委
const batchAddEvaluators = () => {
  ElMessage.info('批量添加功能开发中')
}

// 保存评委
const saveEvaluator = async (row) => {
  if (!row.userName) {
    ElMessage.warning('请输入评委姓名')
    return
  }
  row.editing = false
  try {
    await setEvaluationCommittee({
      projectId: currentProject.value.id,
      evaluators: committeeList.value.filter(e => e.userName).map(e => ({
        userId: e.userId || Date.now(),
        userName: e.userName,
        department: e.department,
        roleType: e.roleType,
        expertise: e.expertise
      }))
    })
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败：', error)
  }
}

// 删除评委
const removeEvaluator = async (index) => {
  committeeList.value.splice(index, 1)
  try {
    await setEvaluationCommittee({
      projectId: currentProject.value.id,
      evaluators: committeeList.value.filter(e => e.userName).map(e => ({
        userId: e.userId,
        userName: e.userName,
        department: e.department,
        roleType: e.roleType,
        expertise: e.expertise
      }))
    })
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 获取角色名称
const getRoleTypeName = (type) => {
  const types = { 1: '普通评委', 2: '组长', 3: '监督员' }
  return types[type] || '普通评委'
}

// 获取角色标签类型
const getRoleTypeTag = (type) => {
  const types = { 1: 'info', 2: 'warning', 3: 'danger' }
  return types[type] || 'info'
}

// 评标标准
const handleCriteria = async (row) => {
  currentProject.value = row
  try {
    const res = await getEvaluationCriteria(row.id)
    criteriaList.value = res.data || []
  } catch (error) {
    criteriaList.value = []
  }
  if (criteriaList.value.length === 0) {
    loadDefaultCriteria()
  }
  criteriaVisible.value = true
}

// 添加评审项
const addCriteriaItem = () => {
  criteriaList.value.push({
    criteriaType: 1,
    criteriaName: '',
    criteriaDesc: '',
    maxScore: 10,
    weight: 10,
    scoringMethod: 1,
    sortOrder: criteriaList.value.length + 1
  })
}

// 移除评审项
const removeCriteriaItem = (index) => {
  criteriaList.value.splice(index, 1)
}

// 加载默认评审标准
const loadDefaultCriteria = () => {
  criteriaList.value = [
    { criteriaType: 1, criteriaName: '技术方案', criteriaDesc: '技术方案的可行性、完整性', maxScore: 30, weight: 30, scoringMethod: 1, sortOrder: 1 },
    { criteriaType: 1, criteriaName: '质量保证', criteriaDesc: '质量保证措施', maxScore: 20, weight: 20, scoringMethod: 1, sortOrder: 2 },
    { criteriaType: 2, criteriaName: '商务条款', criteriaDesc: '商务条款响应情况', maxScore: 15, weight: 15, scoringMethod: 1, sortOrder: 3 },
    { criteriaType: 2, criteriaName: '企业资质', criteriaDesc: '企业资质、业绩', maxScore: 10, weight: 10, scoringMethod: 1, sortOrder: 4 },
    { criteriaType: 3, criteriaName: '投标报价', criteriaDesc: '投标报价合理性', maxScore: 25, weight: 25, scoringMethod: 2, sortOrder: 5 }
  ]
}

// 保存评标标准
const saveCriteriaList = async () => {
  if (criteriaWeightTotal.value !== 100) {
    ElMessage.warning('权重之和必须为100%')
    return
  }
  try {
    await setEvaluationCriteria({
      projectId: currentProject.value.id,
      criteriaList: criteriaList.value.map((c, idx) => ({
        ...c,
        criteriaTypeName: getCriteriaTypeName(c.criteriaType),
        sortOrder: idx + 1
      }))
    })
    ElMessage.success('保存成功')
    criteriaVisible.value = false
  } catch (error) {
    console.error('保存失败：', error)
  }
}

// 获取评审类型名称
const getCriteriaTypeName = (type) => {
  const types = { 1: '技术评审', 2: '商务评审', 3: '价格评审' }
  return types[type] || '技术评审'
}

// 评标打分
const handleScore = async (row) => {
  currentProject.value = row
  try {
    // 获取投标列表
    const tenderRes = await getBidRecords(row.id)
    tenderList.value = (tenderRes.data || []).filter(t => t.bidStatus >= 2)

    // 获取评标标准
    const criteriaRes = await getEvaluationCriteria(row.id)
    const criteria = criteriaRes.data || []

    // 初始化评分数据
    scoreCriteria.value = criteria.map(c => ({
      ...c,
      criteriaTypeName: getCriteriaTypeName(c.criteriaType),
      score: 0,
      scoreReason: ''
    }))

    if (tenderList.value.length > 0) {
      activeSupplier.value = String(tenderList.value[0].id)
    }

    scoreVisible.value = true
  } catch (error) {
    console.error('获取数据失败：', error)
  }
}

// 获取供应商总分
const getTenderTotalScore = (tenderId) => {
  return scoreCriteria.value.reduce((sum, c) => sum + (c.score || 0), 0).toFixed(2)
}

// 提交评分
const submitScore = async () => {
  scoreLoading.value = true
  try {
    const scores = []
    for (const tender of tenderList.value) {
      for (const criteria of scoreCriteria.value) {
        scores.push({
          projectId: currentProject.value.id,
          tenderId: tender.id,
          criteriaId: criteria.id,
          score: criteria.score,
          scoreReason: criteria.scoreReason
        })
      }
    }
    await submitEvaluationScore(scores)
    ElMessage.success('评分提交成功')
    scoreVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  } finally {
    scoreLoading.value = false
  }
}

// 查看结果
const handleResult = async (row) => {
  currentProject.value = row
  try {
    const res = await getEvaluationResults(row.id)
    resultList.value = res.data || []
    resultVisible.value = true

    await nextTick()
    drawResultChart()
  } catch (error) {
    resultList.value = []
  }
}

// 绘制结果图表
const drawResultChart = () => {
  if (!resultChartRef.value || resultList.value.length === 0) return

  const chart = echarts.init(resultChartRef.value)
  const sortedList = [...resultList.value].sort((a, b) => a.ranking - b.ranking).slice(0, 5)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['技术得分', '商务得分', '价格得分', '综合得分'],
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: 60,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: sortedList.map(item => item.supplierName),
      axisLabel: { interval: 0, rotate: 15 }
    },
    yAxis: {
      type: 'value',
      name: '得分'
    },
    series: [
      {
        name: '技术得分',
        type: 'bar',
        data: sortedList.map(item => item.technicalScore || 0),
        itemStyle: { color: '#F0C041' }
      },
      {
        name: '商务得分',
        type: 'bar',
        data: sortedList.map(item => item.businessScore || 0),
        itemStyle: { color: '#1890FF' }
      },
      {
        name: '价格得分',
        type: 'bar',
        data: sortedList.map(item => item.priceScore || 0),
        itemStyle: { color: '#52C41A' }
      },
      {
        name: '综合得分',
        type: 'bar',
        data: sortedList.map(item => item.totalScore || 0),
        itemStyle: { color: '#722ED1' }
      }
    ]
  }
  chart.setOption(option)
  window.addEventListener('resize', () => chart.resize())
}

// 计算结果
const calculateResult = async () => {
  calcLoading.value = true
  try {
    await calculateEvaluationResult(currentProject.value.id)
    ElMessage.success('计算完成')
    const res = await getEvaluationResults(currentProject.value.id)
    resultList.value = res.data || []
    await nextTick()
    drawResultChart()
  } catch (error) {
    console.error('计算失败：', error)
  } finally {
    calcLoading.value = false
  }
}

// 去定标
const goToAward = () => {
  resultVisible.value = false
  router.push(`/procurement/bidding`)
}

// 查看项目
const handleView = (row) => {
  router.push(`/procurement/bidding?id=${row.id}`)
}

// 获取评标状态标签类型
const getEvaluationStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'success' }
  return types[status] || 'info'
}

// 获取分数样式类
const getScoreClass = (score) => {
  if (score >= 80) return 'excellent'
  if (score >= 60) return 'good'
  return 'poor'
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.evaluation-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

.search-bar {
  margin-bottom: 20px;
  border-radius: 16px;
  border: 1px solid #F0F0F0;

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 16px;
  }
}

.content-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;

      &::before {
        content: '';
        width: 4px;
        height: 18px;
        background: linear-gradient(180deg, #F0C041, #D4A830);
        border-radius: 2px;
        margin-right: 8px;
        display: inline-block;
        vertical-align: middle;
      }
    }
  }
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: nowrap;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-toolbar {
  margin-bottom: 16px;
  display: flex;
  gap: 12px;
}

.criteria-summary {
  margin-top: 16px;
  padding: 12px 16px;
  background: #FAFAFA;
  border-radius: 8px;
  font-size: 14px;

  b {
    font-size: 16px;
  }
}

.score-header {
  margin-bottom: 20px;
}

.score-tabs {
  :deep(.el-tabs__content) {
    padding: 16px 0;
  }
}

.tender-info {
  margin-bottom: 20px;
}

.result-header {
  margin-bottom: 20px;
}

.result-chart {
  height: 300px;
  margin-bottom: 20px;
}

.rank-badge {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  background: #F5F5F5;
  color: #7A7A7A;

  &.rank-1 {
    background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
    color: #fff;
    box-shadow: 0 2px 8px rgba(240, 192, 65, 0.4);
  }

  &.rank-2 {
    background: linear-gradient(135deg, #C0C0C0 0%, #A0A0A0 100%);
    color: #fff;
  }

  &.rank-3 {
    background: linear-gradient(135deg, #D4A830 0%, #B8922A 100%);
    color: #fff;
  }
}

.score-value {
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;

  &.excellent {
    background: rgba(240, 192, 65, 0.15);
    color: #D4A830;
  }

  &.good {
    background: rgba(24, 144, 255, 0.12);
    color: #1890FF;
  }

  &.poor {
    background: rgba(255, 77, 79, 0.12);
    color: #FF4D4F;
  }

  &.total {
    font-size: 14px;
  }
}

.result-actions {
  margin-top: 24px;
  text-align: center;
  display: flex;
  justify-content: center;
  gap: 16px;
}

.text-success { color: #52C41A !important; }
.text-danger { color: #FF4D4F !important; }

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
