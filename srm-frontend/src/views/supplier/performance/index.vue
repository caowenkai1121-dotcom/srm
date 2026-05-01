<template>
  <div class="performance-container">
    <!-- 概览统计卡片 -->
    <div class="overview-section">
      <div class="overview-card" v-for="item in overviewCards" :key="item.title">
        <div class="card-icon" :style="{ background: item.gradient }">
          <el-icon :size="26"><component :is="item.icon" /></el-icon>
        </div>
        <div class="card-content">
          <div class="card-title">{{ item.title }}</div>
          <div class="card-value">{{ item.value }}</div>
          <div class="card-trend" :class="item.trend > 0 ? 'up' : 'down'">
            <el-icon><component :is="item.trend > 0 ? 'Top' : 'Bottom'" /></el-icon>
            <span>{{ Math.abs(item.trend) }}%</span>
            <span class="trend-text">较上期</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-section">
      <!-- 雷达图 - 多维度评分 -->
      <div class="chart-card">
        <div class="chart-header">
          <div class="chart-title">
            <el-icon><DataAnalysis /></el-icon>
            <span>多维度评分分析</span>
          </div>
          <div class="chart-actions">
            <el-select v-model="radarSupplierId" placeholder="选择供应商" filterable size="small" @change="loadRadarData">
              <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
            </el-select>
          </div>
        </div>
        <div ref="radarChartRef" class="chart-container"></div>
      </div>

      <!-- 趋势图 - 历史评估趋势 -->
      <div class="chart-card">
        <div class="chart-header">
          <div class="chart-title">
            <el-icon><TrendCharts /></el-icon>
            <span>评估历史趋势</span>
          </div>
          <div class="chart-actions">
            <el-radio-group v-model="trendPeriod" size="small" @change="loadTrendData">
              <el-radio-button label="6">近6期</el-radio-button>
              <el-radio-button label="12">近12期</el-radio-button>
            </el-radio-group>
          </div>
        </div>
        <div ref="trendChartRef" class="chart-container"></div>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="供应商名称">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="评估年度">
          <el-date-picker v-model="queryParams.year" type="year" placeholder="请选择年度" value-format="YYYY" />
        </el-form-item>
        <el-form-item label="供应商等级">
          <el-select v-model="queryParams.supplierLevel" placeholder="请选择等级" clearable>
            <el-option label="战略供应商" :value="1" />
            <el-option label="核心供应商" :value="2" />
            <el-option label="一般供应商" :value="3" />
            <el-option label="受限供应商" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><DocumentChecked /></el-icon>
            供应商绩效评估
          </span>
          <div class="header-actions">
            <el-button type="primary" @click="handleBatchEvaluate" :disabled="selectedRows.length === 0">
              <el-icon><Plus /></el-icon>
              批量发起评估
            </el-button>
            <el-button type="primary" @click="handleEvaluate">
              <el-icon><Plus /></el-icon>
              发起评估
            </el-button>
            <el-button @click="handleExport" :loading="exportLoading">
              <el-icon><Download /></el-icon>
              导出数据
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="supplierName" label="供应商名称" min-width="180">
          <template #default="{ row }">
            <div class="supplier-name">
              <span>{{ row.supplierName }}</span>
              <el-tag v-if="row.supplierLevel === 1" type="danger" size="small" effect="plain">战略</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="supplierCode" label="供应商编码" min-width="120" />
        <el-table-column prop="supplierLevelName" label="供应商等级" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.supplierLevel)">{{ row.supplierLevelName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="year" label="评估年度" min-width="100" />
        <el-table-column prop="totalScore" label="综合得分" min-width="120" sortable>
          <template #default="{ row }">
            <div class="score-cell" :class="getScoreClass(row.totalScore)">
              <el-progress
                :percentage="row.totalScore || 0"
                :stroke-width="8"
                :show-text="false"
                :color="getProgressColor(row.totalScore)"
              />
              <span class="score-value">{{ row.totalScore?.toFixed(1) || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="qualityScore" label="质量" min-width="80" />
        <el-table-column prop="costScore" label="成本" min-width="80" />
        <el-table-column prop="deliveryScore" label="交付" min-width="80" />
        <el-table-column prop="serviceScore" label="服务" min-width="80" />
        <el-table-column prop="techScore" label="技术" min-width="80" />
        <el-table-column prop="evaluateTime" label="评估时间" min-width="160" />
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">
                <el-icon><View /></el-icon>
                详情
              </el-button>
              <el-button type="primary" link @click="handleHistory(row)">
                <el-icon><Clock /></el-icon>
                历史
              </el-button>
              <el-button type="primary" link @click="handleRadar(row)">
                <el-icon><DataAnalysis /></el-icon>
                分析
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

    <!-- 绩效排名表格 -->
    <div class="ranking-section">
      <div class="ranking-card">
        <div class="ranking-header">
          <div class="ranking-title">
            <el-icon><TrophyBase /></el-icon>
            <span>供应商绩效排名 TOP 10</span>
          </div>
          <el-radio-group v-model="rankingType" size="small" @change="loadRankingData">
            <el-radio-button label="total">综合得分</el-radio-button>
            <el-radio-button label="quality">质量</el-radio-button>
            <el-radio-button label="delivery">交付</el-radio-button>
          </el-radio-group>
        </div>
        <el-table :data="rankingList" style="width: 100%" class="ranking-table">
          <el-table-column width="60" align="center">
            <template #default="{ $index }">
              <div class="rank-badge" :class="'rank-' + ($index + 1)">
                {{ $index + 1 }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="supplierName" label="供应商名称" min-width="160" />
          <el-table-column prop="totalScore" label="综合得分" width="120" align="center">
            <template #default="{ row }">
              <div class="score-display" :class="getScoreClass(row.totalScore)">
                {{ row.totalScore?.toFixed(1) || '-' }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="qualityScore" label="质量" width="80" align="center" />
          <el-table-column prop="costScore" label="成本" width="80" align="center" />
          <el-table-column prop="deliveryScore" label="交付" width="80" align="center" />
          <el-table-column prop="serviceScore" label="服务" width="80" align="center" />
          <el-table-column prop="techScore" label="技术" width="80" align="center" />
          <el-table-column prop="supplierLevelName" label="等级" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="getLevelTagType(row.supplierLevel)" size="small" effect="light">
                {{ row.supplierLevelName }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 评估对话框 -->
    <el-dialog v-model="evaluateVisible" :title="isBatchEvaluate ? '批量发起绩效评估' : '发起绩效评估'" width="700px" destroy-on-close>
      <el-form ref="evaluateFormRef" :model="evaluateForm" :rules="evaluateRules" label-width="100px">
        <el-form-item v-if="!isBatchEvaluate" label="选择供应商" prop="supplierId">
          <el-select v-model="evaluateForm.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
            <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-else label="已选供应商">
          <div class="selected-suppliers">
            <el-tag v-for="item in selectedRows" :key="item.id" class="supplier-tag">
              {{ item.supplierName }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="评估年度" prop="year">
          <el-date-picker v-model="evaluateForm.year" type="year" placeholder="请选择年度" value-format="YYYY" style="width: 100%" />
        </el-form-item>

        <!-- 权重配置显示 -->
        <el-divider content-position="left">
          <el-icon><Setting /></el-icon>
          评分项（含权重配置）
        </el-divider>

        <div class="score-weight-info">
          <el-alert type="info" :closable="false" show-icon>
            <template #title>
              评分采用加权平均计算，综合得分 = 各项得分 x 权重之和
            </template>
          </el-alert>
        </div>

        <div class="score-section">
          <div class="score-item">
            <div class="score-header">
              <span class="score-label">
                <el-icon><Medal /></el-icon>
                质量得分
              </span>
              <el-tag type="warning" size="small">权重: 30%</el-tag>
            </div>
            <el-slider v-model="evaluateForm.qualityScore" :min="0" :max="100" show-input />
            <div class="score-desc">产品/服务质量、合格率、质保能力</div>
          </div>

          <div class="score-item">
            <div class="score-header">
              <span class="score-label">
                <el-icon><Coin /></el-icon>
                成本得分
              </span>
              <el-tag type="primary" size="small">权重: 20%</el-tag>
            </div>
            <el-slider v-model="evaluateForm.costScore" :min="0" :max="100" show-input />
            <div class="score-desc">价格竞争力、成本控制能力</div>
          </div>

          <div class="score-item">
            <div class="score-header">
              <span class="score-label">
                <el-icon><Van /></el-icon>
                交付得分
              </span>
              <el-tag type="success" size="small">权重: 20%</el-tag>
            </div>
            <el-slider v-model="evaluateForm.deliveryScore" :min="0" :max="100" show-input />
            <div class="score-desc">交期准时率、响应速度、供应稳定性</div>
          </div>

          <div class="score-item">
            <div class="score-header">
              <span class="score-label">
                <el-icon><Service /></el-icon>
                服务得分
              </span>
              <el-tag type="info" size="small">权重: 15%</el-tag>
            </div>
            <el-slider v-model="evaluateForm.serviceScore" :min="0" :max="100" show-input />
            <div class="score-desc">服务态度、售后响应、问题处理能力</div>
          </div>

          <div class="score-item">
            <div class="score-header">
              <span class="score-label">
                <el-icon><Cpu /></el-icon>
                技术得分
              </span>
              <el-tag size="small">权重: 15%</el-tag>
            </div>
            <el-slider v-model="evaluateForm.techScore" :min="0" :max="100" show-input />
            <div class="score-desc">技术能力、创新能力、技术支持水平</div>
          </div>
        </div>

        <!-- 计算预览 -->
        <div class="calc-preview">
          <span class="calc-label">综合得分预览：</span>
          <span class="calc-value" :class="getScoreClass(calculatePreview)">
            {{ calculatePreview.toFixed(1) }}
          </span>
          <el-tag size="small" :type="getScoreTagType(calculatePreview)">
            {{ getScoreLevel(calculatePreview) }}
          </el-tag>
        </div>

        <el-form-item label="评估说明">
          <el-input v-model="evaluateForm.remark" type="textarea" :rows="3" placeholder="请输入评估说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluate" :loading="submitLoading">提交评估</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="绩效评估详情" width="900px" destroy-on-close>
      <div class="detail-content">
        <div class="detail-header">
          <div class="detail-info">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="供应商名称">{{ detailData.supplierName }}</el-descriptions-item>
              <el-descriptions-item label="供应商编码">{{ detailData.supplierCode }}</el-descriptions-item>
              <el-descriptions-item label="评估年度">{{ detailData.year }}</el-descriptions-item>
              <el-descriptions-item label="综合得分">
                <el-tag :type="getScoreTagType(detailData.totalScore)" size="large">
                  {{ detailData.totalScore?.toFixed(1) }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>
          <div class="detail-radar" ref="detailRadarRef"></div>
        </div>

        <el-divider content-position="left">多维度评分详情</el-divider>

        <div class="score-details">
          <div class="score-detail-item" v-for="item in scoreDimensions" :key="item.key">
            <div class="detail-score-header">
              <span class="detail-score-label">
                <el-icon><component :is="item.icon" /></el-icon>
                {{ item.label }}
              </span>
              <el-tag :type="item.tagType" size="small">{{ item.weight }}%</el-tag>
            </div>
            <el-progress
              :percentage="detailData[item.key] || 0"
              :color="getProgressColor(detailData[item.key])"
              :stroke-width="12"
            >
              <template #default="{ percentage }">
                <span class="progress-text">{{ percentage }}</span>
              </template>
            </el-progress>
          </div>
        </div>

        <el-divider content-position="left">评估说明</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="评估说明">{{ detailData.remark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="评估时间">{{ detailData.evaluateTime }}</el-descriptions-item>
          <el-descriptions-item label="评估人">{{ detailData.evaluatorName || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 历史记录对话框 -->
    <el-dialog v-model="historyVisible" title="评估历史记录" width="1000px" destroy-on-close>
      <div class="history-header">
        <span>供应商：{{ historySupplierName }}</span>
      </div>
      <div class="history-chart" ref="historyChartRef"></div>
      <el-table :data="historyData" border stripe style="margin-top: 20px;">
        <el-table-column prop="year" label="评估年度" width="100" />
        <el-table-column prop="totalScore" label="综合得分" width="100">
          <template #default="{ row }">
            <el-tag :type="getScoreTagType(row.totalScore)">{{ row.totalScore?.toFixed(1) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="qualityScore" label="质量" width="80" />
        <el-table-column prop="costScore" label="成本" width="80" />
        <el-table-column prop="deliveryScore" label="交付" width="80" />
        <el-table-column prop="serviceScore" label="服务" width="80" />
        <el-table-column prop="techScore" label="技术" width="80" />
        <el-table-column prop="evaluateTime" label="评估时间" width="160" />
        <el-table-column prop="evaluatorName" label="评估人" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  getSupplierList,
  getPerformanceList,
  submitPerformance,
  getPerformanceDetail,
  getPerformanceHistory,
  getPerformanceOverview,
  getPerformanceRadar,
  getPerformanceTrend,
  getPerformanceRanking,
  submitPerformanceBatch
} from '@/api/supplier'
import { exportPerformance } from '@/api/export'

// 品牌色
const BRAND_COLOR = '#F0C041'

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)
const exportLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])
const selectedRows = ref([])

// 概览统计
const overviewCards = reactive([
  {
    title: '评估供应商数',
    value: '0',
    icon: 'OfficeBuilding',
    gradient: `linear-gradient(135deg, ${BRAND_COLOR} 0%, #D4A830 100%)`,
    trend: 5.2
  },
  {
    title: '平均综合得分',
    value: '0',
    icon: 'TrendCharts',
    gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)',
    trend: 2.1
  },
  {
    title: '优秀供应商',
    value: '0',
    icon: 'TrophyBase',
    gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)',
    trend: 8.5
  },
  {
    title: '待评估数',
    value: '0',
    icon: 'Clock',
    gradient: 'linear-gradient(135deg, #FF4D4F 0%, #FF7875 100%)',
    trend: -3.2
  }
])

const queryParams = reactive({
  supplierName: '',
  year: null,
  supplierLevel: null,
  page: 1,
  pageSize: 10
})

// 雷达图
const radarChartRef = ref()
const radarSupplierId = ref(null)
let radarChartInstance = null

// 趋势图
const trendChartRef = ref()
const trendPeriod = ref('6')
let trendChartInstance = null

// 排名
const rankingType = ref('total')
const rankingList = ref([])

// 评估对话框
const evaluateVisible = ref(false)
const isBatchEvaluate = ref(false)
const evaluateFormRef = ref()
const evaluateForm = reactive({
  supplierId: null,
  year: null,
  qualityScore: 80,
  costScore: 80,
  deliveryScore: 80,
  serviceScore: 80,
  techScore: 80,
  remark: ''
})

const evaluateRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  year: [{ required: true, message: '请选择评估年度', trigger: 'change' }]
}

// 评分维度配置
const scoreDimensions = [
  { key: 'qualityScore', label: '质量得分', weight: 30, icon: 'Medal', tagType: 'warning' },
  { key: 'costScore', label: '成本得分', weight: 20, icon: 'Coin', tagType: 'primary' },
  { key: 'deliveryScore', label: '交付得分', weight: 20, icon: 'Van', tagType: 'success' },
  { key: 'serviceScore', label: '服务得分', weight: 15, icon: 'Service', tagType: 'info' },
  { key: 'techScore', label: '技术得分', weight: 15, icon: 'Cpu', tagType: '' }
]

// 计算综合得分预览
const calculatePreview = computed(() => {
  return (
    evaluateForm.qualityScore * 0.3 +
    evaluateForm.costScore * 0.2 +
    evaluateForm.deliveryScore * 0.2 +
    evaluateForm.serviceScore * 0.15 +
    evaluateForm.techScore * 0.15
  )
})

// 详情
const detailVisible = ref(false)
const detailData = ref({})
const detailRadarRef = ref()
let detailRadarInstance = null

// 历史记录
const historyVisible = ref(false)
const historyData = ref([])
const historySupplierName = ref('')
const historyChartRef = ref()
let historyChartInstance = null

// 获取概览数据
const fetchOverview = async () => {
  try {
    const res = await getPerformanceOverview()
    if (res.data) {
      overviewCards[0].value = res.data.evaluatedCount || '0'
      overviewCards[1].value = res.data.avgScore?.toFixed(1) || '0'
      overviewCards[2].value = res.data.excellentCount || '0'
      overviewCards[3].value = res.data.pendingCount || '0'
    }
  } catch (error) {
    console.error('获取概览数据失败：', error)
  }
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getPerformanceList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 获取供应商列表
const getSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageSize: 1000, supplierStatus: 4 })
    supplierList.value = res.data?.records || []
    if (supplierList.value.length > 0 && !radarSupplierId.value) {
      radarSupplierId.value = supplierList.value[0].id
      loadRadarData()
    }
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

// 加载雷达图数据
const loadRadarData = async () => {
  if (!radarSupplierId.value) return

  try {
    const res = await getPerformanceRadar(radarSupplierId.value)
    const data = res.data || {}
    initRadarChart(data)
  } catch (error) {
    console.error('获取雷达图数据失败：', error)
    initRadarChart(null)
  }
}

// 初始化雷达图
const initRadarChart = (data) => {
  if (!radarChartRef.value) return

  if (radarChartInstance) {
    radarChartInstance.dispose()
  }

  radarChartInstance = echarts.init(radarChartRef.value)

  const scores = data ? [
    data.qualityScore || 0,
    data.costScore || 0,
    data.deliveryScore || 0,
    data.serviceScore || 0,
    data.techScore || 0
  ] : [0, 0, 0, 0, 0]

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.96)',
      borderColor: '#EBEBEB',
      borderWidth: 1,
      padding: [12, 16],
      textStyle: { color: '#1A1A1A', fontSize: 13 }
    },
    legend: {
      data: ['当前得分', '行业均值'],
      bottom: 10,
      itemWidth: 16,
      itemHeight: 8,
      textStyle: { color: '#666' }
    },
    radar: {
      indicator: [
        { name: '质量', max: 100 },
        { name: '成本', max: 100 },
        { name: '交付', max: 100 },
        { name: '服务', max: 100 },
        { name: '技术', max: 100 }
      ],
      center: ['50%', '45%'],
      radius: '60%',
      axisName: {
        color: '#666',
        fontSize: 13
      },
      splitArea: {
        areaStyle: {
          color: ['rgba(240, 192, 65, 0.05)', 'rgba(240, 192, 65, 0.1)', 'rgba(240, 192, 65, 0.15)', 'rgba(240, 192, 65, 0.2)', 'rgba(240, 192, 65, 0.25)']
        }
      },
      axisLine: {
        lineStyle: { color: '#E5E5E5' }
      },
      splitLine: {
        lineStyle: { color: '#E5E5E5' }
      }
    },
    series: [{
      type: 'radar',
      data: [
        {
          value: scores,
          name: '当前得分',
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: {
            width: 3,
            color: BRAND_COLOR
          },
          itemStyle: {
            color: BRAND_COLOR,
            borderColor: '#fff',
            borderWidth: 2
          },
          areaStyle: {
            color: new echarts.graphic.RadialGradient(0.5, 0.5, 1, [
              { offset: 0, color: 'rgba(240, 192, 65, 0.4)' },
              { offset: 1, color: 'rgba(240, 192, 65, 0.1)' }
            ])
          }
        },
        {
          value: [75, 75, 75, 75, 75],
          name: '行业均值',
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: {
            width: 2,
            color: '#1890FF',
            type: 'dashed'
          },
          itemStyle: {
            color: '#1890FF'
          },
          areaStyle: {
            color: 'rgba(24, 144, 255, 0.1)'
          }
        }
      ]
    }]
  }

  radarChartInstance.setOption(option)
}

// 加载趋势图数据
const loadTrendData = async () => {
  try {
    const res = await getPerformanceTrend(trendPeriod.value)
    const data = res.data || []
    initTrendChart(data)
  } catch (error) {
    console.error('获取趋势图数据失败：', error)
    initTrendChart([])
  }
}

// 初始化趋势图
const initTrendChart = (data) => {
  if (!trendChartRef.value) return

  if (trendChartInstance) {
    trendChartInstance.dispose()
  }

  trendChartInstance = echarts.init(trendChartRef.value)

  const periods = data.length > 0 ? data.map(d => d.period) : ['2024-01', '2024-02', '2024-03', '2024-04', '2024-05', '2024-06']
  const totalScores = data.length > 0 ? data.map(d => d.totalScore) : [0, 0, 0, 0, 0, 0]
  const qualityScores = data.length > 0 ? data.map(d => d.qualityScore) : [0, 0, 0, 0, 0, 0]

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.96)',
      borderColor: '#EBEBEB',
      borderWidth: 1,
      padding: [12, 16],
      textStyle: { color: '#1A1A1A', fontSize: 13 }
    },
    legend: {
      data: ['综合得分', '质量得分'],
      bottom: 10,
      itemWidth: 16,
      itemHeight: 8,
      textStyle: { color: '#666' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: periods,
      axisLine: { lineStyle: { color: '#EBEBEB' } },
      axisLabel: { color: '#7A7A7A', fontSize: 12 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#7A7A7A', fontSize: 12 },
      splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
    },
    series: [
      {
        name: '综合得分',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: totalScores,
        lineStyle: { width: 3, color: BRAND_COLOR },
        itemStyle: { color: BRAND_COLOR, borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(240, 192, 65, 0.25)' },
            { offset: 1, color: 'rgba(240, 192, 65, 0.02)' }
          ])
        }
      },
      {
        name: '质量得分',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        data: qualityScores,
        lineStyle: { width: 2, color: '#1890FF', type: 'dashed' },
        itemStyle: { color: '#1890FF' }
      }
    ]
  }

  trendChartInstance.setOption(option)
}

// 加载排名数据
const loadRankingData = async () => {
  try {
    const res = await getPerformanceRanking(rankingType.value, 10)
    rankingList.value = res.data || []
  } catch (error) {
    console.error('获取排名数据失败：', error)
    rankingList.value = []
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.supplierName = ''
  queryParams.year = null
  queryParams.supplierLevel = null
  handleQuery()
}

// 选择变更
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 发起评估
const handleEvaluate = () => {
  isBatchEvaluate.value = false
  evaluateForm.supplierId = null
  evaluateForm.year = new Date().getFullYear().toString()
  evaluateForm.qualityScore = 80
  evaluateForm.costScore = 80
  evaluateForm.deliveryScore = 80
  evaluateForm.serviceScore = 80
  evaluateForm.techScore = 80
  evaluateForm.remark = ''
  evaluateVisible.value = true
}

// 批量发起评估
const handleBatchEvaluate = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要评估的供应商')
    return
  }
  isBatchEvaluate.value = true
  evaluateForm.year = new Date().getFullYear().toString()
  evaluateForm.qualityScore = 80
  evaluateForm.costScore = 80
  evaluateForm.deliveryScore = 80
  evaluateForm.serviceScore = 80
  evaluateForm.techScore = 80
  evaluateForm.remark = ''
  evaluateVisible.value = true
}

// 提交评估
const submitEvaluate = async () => {
  if (!isBatchEvaluate.value) {
    await evaluateFormRef.value?.validate()
  }

  submitLoading.value = true
  try {
    if (isBatchEvaluate.value) {
      const supplierIds = selectedRows.value.map(row => row.supplierId)
      await submitPerformanceBatch({
        supplierIds,
        ...evaluateForm
      })
      ElMessage.success(`成功为 ${selectedRows.value.length} 个供应商发起评估`)
    } else {
      await submitPerformance(evaluateForm)
      ElMessage.success('评估成功')
    }
    evaluateVisible.value = false
    getList()
    fetchOverview()
    loadRankingData()
  } catch (error) {
    console.error('评估失败：', error)
  } finally {
    submitLoading.value = false
  }
}

// 导出数据
const handleExport = async () => {
  exportLoading.value = true
  try {
    const res = await exportPerformance(queryParams)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `绩效评估数据_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(link.href)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getPerformanceDetail(row.id)
    detailData.value = res.data || row
    detailVisible.value = true
    nextTick(() => {
      initDetailRadarChart()
    })
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailVisible.value = true
    nextTick(() => {
      initDetailRadarChart()
    })
  }
}

// 初始化详情雷达图
const initDetailRadarChart = () => {
  if (!detailRadarRef.value) return

  if (detailRadarInstance) {
    detailRadarInstance.dispose()
  }

  detailRadarInstance = echarts.init(detailRadarRef.value)

  const data = detailData.value
  const scores = [
    data.qualityScore || 0,
    data.costScore || 0,
    data.deliveryScore || 0,
    data.serviceScore || 0,
    data.techScore || 0
  ]

  const option = {
    radar: {
      indicator: [
        { name: '质量', max: 100 },
        { name: '成本', max: 100 },
        { name: '交付', max: 100 },
        { name: '服务', max: 100 },
        { name: '技术', max: 100 }
      ],
      center: ['50%', '50%'],
      radius: '70%',
      axisName: { color: '#666', fontSize: 12 },
      splitArea: {
        areaStyle: {
          color: ['rgba(240, 192, 65, 0.05)', 'rgba(240, 192, 65, 0.1)', 'rgba(240, 192, 65, 0.15)', 'rgba(240, 192, 65, 0.2)', 'rgba(240, 192, 65, 0.25)']
        }
      }
    },
    series: [{
      type: 'radar',
      data: [{
        value: scores,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: BRAND_COLOR },
        itemStyle: { color: BRAND_COLOR },
        areaStyle: { color: 'rgba(240, 192, 65, 0.3)' }
      }]
    }]
  }

  detailRadarInstance.setOption(option)
}

// 查看历史
const handleHistory = async (row) => {
  historySupplierName.value = row.supplierName
  try {
    const res = await getPerformanceHistory(row.supplierId)
    historyData.value = res.data || []
    historyVisible.value = true
    nextTick(() => {
      initHistoryChart()
    })
  } catch (error) {
    console.error('获取历史记录失败：', error)
    historyData.value = []
    historyVisible.value = true
  }
}

// 初始化历史图表
const initHistoryChart = () => {
  if (!historyChartRef.value || historyData.value.length === 0) return

  if (historyChartInstance) {
    historyChartInstance.dispose()
  }

  historyChartInstance = echarts.init(historyChartRef.value)

  const periods = historyData.value.map(d => d.year)
  const totalScores = historyData.value.map(d => d.totalScore)
  const qualityScores = historyData.value.map(d => d.qualityScore)
  const deliveryScores = historyData.value.map(d => d.deliveryScore)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.96)',
      borderColor: '#EBEBEB',
      borderWidth: 1
    },
    legend: {
      data: ['综合得分', '质量得分', '交付得分'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: periods,
      axisLine: { lineStyle: { color: '#EBEBEB' } },
      axisLabel: { color: '#7A7A7A' }
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100,
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
    },
    series: [
      {
        name: '综合得分',
        type: 'line',
        data: totalScores,
        smooth: true,
        lineStyle: { width: 3, color: BRAND_COLOR },
        itemStyle: { color: BRAND_COLOR }
      },
      {
        name: '质量得分',
        type: 'line',
        data: qualityScores,
        smooth: true,
        lineStyle: { width: 2, color: '#1890FF' },
        itemStyle: { color: '#1890FF' }
      },
      {
        name: '交付得分',
        type: 'line',
        data: deliveryScores,
        smooth: true,
        lineStyle: { width: 2, color: '#52C41A' },
        itemStyle: { color: '#52C41A' }
      }
    ]
  }

  historyChartInstance.setOption(option)
}

// 查看雷达分析
const handleRadar = (row) => {
  radarSupplierId.value = row.supplierId
  loadRadarData()
}

// 获取等级标签类型
const getLevelTagType = (level) => {
  const types = { 1: 'danger', 2: 'warning', 3: '', 4: 'info' }
  return types[level] || 'info'
}

// 获取分数标签类型
const getScoreTagType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 80) return ''
  if (score >= 60) return 'warning'
  return 'danger'
}

// 获取分数样式类
const getScoreClass = (score) => {
  if (score >= 90) return 'excellent'
  if (score >= 80) return 'good'
  if (score >= 60) return 'normal'
  return 'poor'
}

// 获取分数等级
const getScoreLevel = (score) => {
  if (score >= 90) return '优秀'
  if (score >= 80) return '良好'
  if (score >= 60) return '合格'
  return '待改进'
}

// 获取进度条颜色
const getProgressColor = (score) => {
  if (score >= 90) return BRAND_COLOR
  if (score >= 80) return '#409EFF'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}

// 窗口resize处理
const handleResize = () => {
  radarChartInstance?.resize()
  trendChartInstance?.resize()
  detailRadarInstance?.resize()
  historyChartInstance?.resize()
}

onMounted(() => {
  getList()
  getSuppliers()
  fetchOverview()
  loadTrendData()
  loadRankingData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  radarChartInstance?.dispose()
  trendChartInstance?.dispose()
  detailRadarInstance?.dispose()
  historyChartInstance?.dispose()
})
</script>

<style lang="scss" scoped>
$brand-color: #F0C041;

.performance-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

// 概览卡片
.overview-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;

  .overview-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    display: flex;
    align-items: flex-start;
    gap: 16px;
    position: relative;
    overflow: hidden;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
    border: 1px solid #F0F0F0;
    cursor: pointer;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
      border-color: transparent;
    }

    .card-icon {
      width: 56px;
      height: 56px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .card-content {
      flex: 1;

      .card-title {
        font-size: 14px;
        color: #7A7A7A;
        margin-bottom: 8px;
      }

      .card-value {
        font-size: 28px;
        font-weight: 700;
        color: #1A1A1A;
        margin-bottom: 8px;
      }

      .card-trend {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 13px;

        &.up { color: #52C41A; }
        &.down { color: #FF4D4F; }

        .trend-text {
          color: #A0A0A0;
          margin-left: 4px;
        }
      }
    }
  }
}

// 图表区域
.chart-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;

  .chart-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid #F0F0F0;
    transition: all 0.25s ease;
    position: relative;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3px;
      background: linear-gradient(90deg, $brand-color, #D4A830, $brand-color);
      opacity: 0;
      transition: opacity 0.3s ease;
    }

    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
      border-color: transparent;
    }

    &:hover::before {
      opacity: 1;
    }

    .chart-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      gap: 16px;

      .chart-title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 16px;
        font-weight: 600;
        color: #1A1A1A;

        .el-icon {
          color: $brand-color;
          font-size: 20px;
        }
      }
    }

    .chart-container {
      height: 280px;
    }
  }
}

// 搜索栏
.search-bar {
  background: #fff;
  border-radius: 16px;
  padding: 20px 24px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 16px;
  }
}

// 内容卡片
.content-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  margin-bottom: 24px;

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    > span {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;

      .el-icon {
        color: $brand-color;
      }
    }

    .header-actions {
      display: flex;
      gap: 12px;

      .el-button {
        .el-icon {
          margin-right: 4px;
        }
      }
    }
  }

  .supplier-name {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .score-cell {
    display: flex;
    align-items: center;
    gap: 12px;

    .el-progress {
      flex: 1;
    }

    .score-value {
      font-weight: 600;
      min-width: 40px;
      text-align: right;
    }

    &.excellent .score-value { color: $brand-color; }
    &.good .score-value { color: #1890FF; }
    &.normal .score-value { color: #E6A23C; }
    &.poor .score-value { color: #F56C6C; }
  }

  :deep(.el-table) {
    --el-table-border-color: #F0F0F0;
    --el-table-header-bg-color: #FAFAFA;
    --el-table-header-text-color: #666;
    --el-table-row-hover-bg-color: #FFF8E6;

    th.el-table__cell {
      font-weight: 500;
      font-size: 13px;
    }

    td.el-table__cell {
      font-size: 13px;
      color: #4A4A4A;
    }
  }

  .action-buttons {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;

    .el-button {
      .el-icon {
        margin-right: 4px;
      }
    }
  }
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 排名区域
.ranking-section {
  .ranking-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid #F0F0F0;

    .ranking-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding-bottom: 16px;
      border-bottom: 1px solid #F0F0F0;

      .ranking-title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 16px;
        font-weight: 600;
        color: #1A1A1A;

        .el-icon {
          color: $brand-color;
          font-size: 20px;
        }
      }
    }

    .ranking-table {
      .rank-badge {
        width: 28px;
        height: 28px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 600;
        font-size: 14px;
        background: #F5F5F5;
        color: #7A7A7A;

        &.rank-1 {
          background: linear-gradient(135deg, $brand-color 0%, #D4A830 100%);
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

      .score-display {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        min-width: 52px;
        padding: 6px 14px;
        border-radius: 12px;
        font-weight: 600;
        font-size: 14px;

        &.excellent {
          background: rgba(240, 192, 65, 0.15);
          color: #D4A830;
        }

        &.good {
          background: rgba(24, 144, 255, 0.12);
          color: #1890FF;
        }

        &.normal {
          background: rgba(250, 173, 20, 0.12);
          color: #FAAD14;
        }

        &.poor {
          background: rgba(255, 77, 79, 0.12);
          color: #FF4D4F;
        }
      }
    }
  }
}

// 评估表单
.score-weight-info {
  margin-bottom: 20px;

  :deep(.el-alert) {
    padding: 12px 16px;
    border-radius: 8px;
  }
}

.score-section {
  .score-item {
    margin-bottom: 20px;
    padding: 16px;
    background: #FAFAFA;
    border-radius: 12px;
    transition: all 0.2s ease;

    &:hover {
      background: #FFF8E6;
    }

    .score-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      .score-label {
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 500;
        color: #1A1A1A;

        .el-icon {
          color: $brand-color;
        }
      }
    }

    .score-desc {
      font-size: 12px;
      color: #A0A0A0;
      margin-top: 8px;
    }

    :deep(.el-slider) {
      .el-slider__runway {
        height: 8px;
        background-color: #E5E5E5;
        border-radius: 4px;
      }

      .el-slider__bar {
        background: linear-gradient(90deg, $brand-color, #D4A830);
        border-radius: 4px;
      }

      .el-slider__button {
        width: 18px;
        height: 18px;
        border: 3px solid $brand-color;
        background: #fff;
      }
    }
  }
}

.calc-preview {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: linear-gradient(135deg, rgba(240, 192, 65, 0.1) 0%, rgba(212, 168, 48, 0.1) 100%);
  border-radius: 12px;
  margin-bottom: 20px;

  .calc-label {
    font-size: 14px;
    color: #4A4A4A;
  }

  .calc-value {
    font-size: 28px;
    font-weight: 700;

    &.excellent { color: $brand-color; }
    &.good { color: #1890FF; }
    &.normal { color: #E6A23C; }
    &.poor { color: #F56C6C; }
  }
}

.selected-suppliers {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  .supplier-tag {
    background: rgba(240, 192, 65, 0.1);
    color: #D4A830;
    border: 1px solid rgba(240, 192, 65, 0.3);
  }
}

// 详情对话框
.detail-content {
  .detail-header {
    display: flex;
    gap: 24px;

    .detail-info {
      flex: 1;
    }

    .detail-radar {
      width: 240px;
      height: 240px;
    }
  }

  .score-details {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
    margin-bottom: 20px;

    .score-detail-item {
      padding: 16px;
      background: #FAFAFA;
      border-radius: 12px;

      .detail-score-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .detail-score-label {
          display: flex;
          align-items: center;
          gap: 6px;
          font-weight: 500;

          .el-icon {
            color: $brand-color;
          }
        }
      }

      .progress-text {
        font-weight: 600;
      }
    }
  }
}

// 历史图表
.history-header {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #F0F0F0;
  font-weight: 500;
  color: #1A1A1A;
}

.history-chart {
  height: 250px;
}

// 响应式
@media screen and (max-width: 1400px) {
  .overview-section {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-section {
    grid-template-columns: 1fr;
  }
}

@media screen and (max-width: 768px) {
  .overview-section {
    grid-template-columns: 1fr;
  }

  .header-actions {
    flex-direction: column;
    align-items: flex-end;
  }

  .score-details {
    grid-template-columns: 1fr;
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
</style>
