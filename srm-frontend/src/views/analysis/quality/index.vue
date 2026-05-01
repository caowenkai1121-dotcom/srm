<template>
  <div class="app-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="统计周期">
          <el-date-picker v-model="queryParams.dateRange" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="queryParams.supplierId" placeholder="请选择供应商" filterable clearable style="width: 200px;">
            <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleExport" :loading="exportLoading">
            <el-icon><Download /></el-icon>导出报表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 概览卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card success">
          <div class="overview-content">
            <div class="overview-value">{{ overview.passRate || 0 }}%</div>
            <div class="overview-label">质检合格率</div>
            <div class="overview-trend">
              <span :class="overview.passRateTrend >= 0 ? 'up' : 'down'">
                <el-icon v-if="overview.passRateTrend >= 0"><Top /></el-icon>
                <el-icon v-else><Bottom /></el-icon>
                {{ Math.abs(overview.passRateTrend || 0) }}%
              </span> 较上期
            </div>
          </div>
          <div class="overview-chart" ref="passRateMiniChartRef"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card primary">
          <div class="overview-content">
            <div class="overview-value">{{ overview.inspectionCount || 0 }}</div>
            <div class="overview-label">检验批次</div>
            <div class="overview-trend up">
              <el-icon><Top /></el-icon> {{ overview.inspectionGrowth || 0 }}% 较上期
            </div>
          </div>
          <div class="overview-chart" ref="inspectionMiniChartRef"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card danger">
          <div class="overview-content">
            <div class="overview-value">{{ overview.failCount || 0 }}</div>
            <div class="overview-label">不合格批次</div>
            <div class="overview-trend down">
              <el-icon><Bottom /></el-icon> {{ overview.failDecline || 0 }}% 较上期
            </div>
          </div>
          <div class="overview-chart" ref="failMiniChartRef"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card warning">
          <div class="overview-content">
            <div class="overview-value">{{ overview.complaintCount || 0 }}</div>
            <div class="overview-label">客诉次数</div>
            <div class="overview-trend down">
              <el-icon><Bottom /></el-icon> {{ overview.complaintDecline || 0 }}% 较上期
            </div>
          </div>
          <div class="overview-chart" ref="complaintMiniChartRef"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第一行 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><TrendCharts /></el-icon> 质量合格率趋势</span>
              <el-radio-group v-model="passRateTimeType" size="small" @change="renderPassRateTrendChart">
                <el-radio-button label="month">按月</el-radio-button>
                <el-radio-button label="week">按周</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="passRateTrendChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><PieChart /></el-icon> 不合格原因分布</span>
          </template>
          <div ref="failReasonChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第二行 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="14">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><DataAnalysis /></el-icon> 供应商质量对比分析</span>
              <el-tag size="small" type="info">TOP10供应商</el-tag>
            </div>
          </template>
          <div ref="supplierCompareChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card>
          <template #header>
            <span><el-icon><Histogram /></el-icon> 异常品类统计</span>
          </template>
          <div ref="abnormalChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第三行 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><DataLine /></el-icon> 不合格批次趋势</span>
              <el-button-group size="small">
                <el-button :type="failTrendType === 'count' ? 'primary' : ''" @click="failTrendType = 'count'; renderFailTrendChart()">批次数</el-button>
                <el-button :type="failTrendType === 'amount' ? 'primary' : ''" @click="failTrendType = 'amount'; renderFailTrendChart()">金额</el-button>
              </el-button-group>
            </div>
          </template>
          <div ref="failTrendChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><Grid /></el-icon> 质量问题处理统计</span>
          </template>
          <div ref="handleMethodChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 供应商质量排名表格 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span><el-icon><Trophy /></el-icon> 供应商质量排名</span>
          <el-input v-model="supplierSearch" placeholder="搜索供应商" style="width: 180px;" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
      </template>
      <el-table :data="filteredSupplierRank" border stripe max-height="400" :row-class-name="getRowClassName">
        <el-table-column type="index" label="排名" width="60" fixed />
        <el-table-column prop="supplierName" label="供应商名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="inspectionCount" label="检验批次" width="100" sortable>
          <template #default="{ row }">
            <el-tag effect="plain" size="small">{{ row.inspectionCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="passRate" label="合格率" width="150" sortable>
          <template #default="{ row }">
            <div class="rate-cell">
              <el-progress
                :percentage="row.passRate"
                :color="getProgressColor(row.passRate)"
                :stroke-width="14"
                :show-text="false"
              />
              <span class="rate-text" :style="{ color: getProgressColor(row.passRate) }">
                {{ row.passRate }}%
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="failCount" label="不合格批次" width="100" sortable>
          <template #default="{ row }">
            <el-tag :type="row.failCount > 5 ? 'danger' : 'info'" effect="plain" size="small">
              {{ row.failCount }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="trend" label="趋势" width="100">
          <template #default="{ row }">
            <div class="trend-cell" :class="row.trend >= 0 ? 'up' : 'down'">
              <el-icon v-if="row.trend >= 0"><Top /></el-icon>
              <el-icon v-else><Bottom /></el-icon>
              {{ Math.abs(row.trend) }}%
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="评级" width="80">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)" size="small" effect="dark">
              {{ row.level }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 质量异常明细表格 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span><el-icon><Document /></el-icon> 质量异常明细</span>
          <el-tag size="small" type="danger">共 {{ abnormalList.length }} 条</el-tag>
        </div>
      </template>
      <el-table :data="abnormalList" border stripe>
        <el-table-column prop="supplierName" label="供应商" min-width="150" show-overflow-tooltip />
        <el-table-column prop="materialName" label="物料名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="batchNo" label="批次号" width="120" />
        <el-table-column prop="inspectionTime" label="检验日期" width="110" />
        <el-table-column prop="failReason" label="不合格原因" min-width="150">
          <template #default="{ row }">
            <el-tooltip :content="row.failReason" placement="top">
              <el-tag type="danger" effect="plain" size="small">{{ row.failReason }}</el-tag>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="failCount" label="不合格数量" width="100">
          <template #default="{ row }">
            <span class="fail-count">{{ row.failCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="failAmount" label="不合格金额" width="120">
          <template #default="{ row }">
            <span class="fail-amount">¥{{ row.failAmount?.toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="handleMethodName" label="处理方式" width="90">
          <template #default="{ row }">
            <el-tag :type="getHandleMethodType(row.handleMethod)" size="small">
              {{ row.handleMethodName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small" effect="dark">
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Search, Download, Top, Bottom, TrendCharts, PieChart,
  DataAnalysis, Histogram, DataLine, Grid, Trophy, Document
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getQualityPassRate, getAbnormalCategoryStats,
  getQualityPassRateTrend, getSupplierQualityCompare,
  exportQualityAnalysis
} from '@/api/analysis'
import { getSupplierList } from '@/api/supplier'
import { downloadFile } from '@/api/export'
import * as echarts from 'echarts'

// 品牌色
const BRAND_COLOR = '#F0C041'

const queryParams = reactive({
  dateRange: null,
  supplierId: null
})

const supplierList = ref([])
const overview = ref({})
const supplierRank = ref([])
const abnormalList = ref([])
const supplierSearch = ref('')
const passRateTimeType = ref('month')
const failTrendType = ref('count')
const exportLoading = ref(false)

// 迷你图表引用
const passRateMiniChartRef = ref()
const inspectionMiniChartRef = ref()
const failMiniChartRef = ref()
const complaintMiniChartRef = ref()

// 主图表引用
const passRateTrendChartRef = ref()
const failReasonChartRef = ref()
const supplierCompareChartRef = ref()
const abnormalChartRef = ref()
const failTrendChartRef = ref()
const handleMethodChartRef = ref()

let passRateMiniChart = null
let inspectionMiniChart = null
let failMiniChart = null
let complaintMiniChart = null
let passRateTrendChart = null
let failReasonChart = null
let supplierCompareChart = null
let abnormalChart = null
let failTrendChart = null
let handleMethodChart = null

// 过滤后的供应商排名
const filteredSupplierRank = computed(() => {
  if (!supplierSearch.value) return supplierRank.value
  return supplierRank.value.filter(item =>
    item.supplierName?.toLowerCase().includes(supplierSearch.value.toLowerCase())
  )
})

// 获取供应商列表
const getSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageSize: 1000, supplierStatus: 4 })
    supplierList.value = res.data?.list || []
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

// 获取数据
const getData = async () => {
  try {
    const [passRateRes, abnormalRes] = await Promise.all([
      getQualityPassRate(queryParams),
      getAbnormalCategoryStats(queryParams)
    ])
    overview.value = { ...passRateRes.data, ...abnormalRes.data }
    renderCharts()
  } catch (error) {
    console.error('获取数据失败：', error)
    // 模拟数据
    overview.value = {
      passRate: 96.5,
      inspectionCount: 1256,
      failCount: 44,
      complaintCount: 12,
      passRateTrend: 2.3,
      inspectionGrowth: 15.2,
      failDecline: 8.5,
      complaintDecline: 15.0
    }
    supplierRank.value = [
      { supplierName: '优质肉类供应商', inspectionCount: 150, passRate: 99.2, failCount: 1, trend: 1.5, level: 'A' },
      { supplierName: '新鲜蔬菜批发', inspectionCount: 132, passRate: 98.5, failCount: 2, trend: 2.1, level: 'A' },
      { supplierName: '调味品精品公司', inspectionCount: 128, passRate: 97.8, failCount: 3, trend: 0.8, level: 'A' },
      { supplierName: '包装材料厂', inspectionCount: 115, passRate: 96.5, failCount: 4, trend: -1.2, level: 'B' },
      { supplierName: '辅料供应商A', inspectionCount: 105, passRate: 95.2, failCount: 5, trend: 3.5, level: 'B' },
      { supplierName: '食材配送公司', inspectionCount: 98, passRate: 94.8, failCount: 5, trend: 1.2, level: 'B' },
      { supplierName: '冷冻食品商', inspectionCount: 92, passRate: 93.5, failCount: 6, trend: -2.5, level: 'B' },
      { supplierName: '调料批发商B', inspectionCount: 85, passRate: 92.1, failCount: 7, trend: -3.8, level: 'C' },
      { supplierName: '农产品基地', inspectionCount: 78, passRate: 91.5, failCount: 7, trend: 0.5, level: 'C' },
      { supplierName: '水产供应商', inspectionCount: 73, passRate: 90.2, failCount: 8, trend: -1.8, level: 'C' }
    ]
    abnormalList.value = [
      { supplierName: '供应商X', materialName: '猪肉', batchNo: 'B20240115001', inspectionTime: '2024-01-15', failReason: '水分超标', failCount: 50, failAmount: 4500, handleMethod: 1, handleMethodName: '退货', status: 2, statusName: '已处理' },
      { supplierName: '供应商Y', materialName: '调味料', batchNo: 'B20240114002', inspectionTime: '2024-01-14', failReason: '包装破损', failCount: 20, failAmount: 1200, handleMethod: 2, handleMethodName: '换货', status: 2, statusName: '已处理' },
      { supplierName: '供应商Z', materialName: '蔬菜', batchNo: 'B20240113003', inspectionTime: '2024-01-13', failReason: '农药残留超标', failCount: 100, failAmount: 2500, handleMethod: 3, handleMethodName: '销毁', status: 1, statusName: '处理中' },
      { supplierName: '供应商W', materialName: '包装袋', batchNo: 'B20240112004', inspectionTime: '2024-01-12', failReason: '印刷错误', failCount: 500, failAmount: 1500, handleMethod: 1, handleMethodName: '退货', status: 1, statusName: '处理中' }
    ]
    renderCharts()
  }
}

// 渲染迷你图表
const renderMiniCharts = () => {
  // 合格率迷你图
  if (passRateMiniChartRef.value) {
    passRateMiniChart = echarts.init(passRateMiniChartRef.value)
    passRateMiniChart.setOption({
      grid: { top: 0, left: 0, right: 0, bottom: 0 },
      xAxis: { show: false, type: 'category', data: Array.from({ length: 12 }, (_, i) => i + 1) },
      yAxis: { show: false, type: 'value', min: 90, max: 100 },
      series: [{
        type: 'line',
        data: [94.5, 95.2, 95.8, 96.1, 95.9, 96.5, 96.8, 97.1, 96.9, 97.3, 96.8, 96.5],
        smooth: true,
        symbol: 'none',
        lineStyle: { width: 2, color: '#67C23A' },
        areaStyle: { color: 'rgba(103, 194, 58, 0.15)' }
      }]
    })
  }

  // 检验批次迷你图
  if (inspectionMiniChartRef.value) {
    inspectionMiniChart = echarts.init(inspectionMiniChartRef.value)
    inspectionMiniChart.setOption({
      grid: { top: 0, left: 0, right: 0, bottom: 0 },
      xAxis: { show: false, type: 'category', data: Array.from({ length: 12 }, (_, i) => i + 1) },
      yAxis: { show: false, type: 'value' },
      series: [{
        type: 'line',
        data: [95, 102, 108, 115, 120, 118, 128, 135, 140, 148, 155, 162],
        smooth: true,
        symbol: 'none',
        lineStyle: { width: 2, color: BRAND_COLOR },
        areaStyle: { color: 'rgba(240, 192, 65, 0.15)' }
      }]
    })
  }

  // 不合格批次迷你图
  if (failMiniChartRef.value) {
    failMiniChart = echarts.init(failMiniChartRef.value)
    failMiniChart.setOption({
      grid: { top: 0, left: 0, right: 0, bottom: 0 },
      xAxis: { show: false, type: 'category', data: Array.from({ length: 12 }, (_, i) => i + 1) },
      yAxis: { show: false, type: 'value' },
      series: [{
        type: 'bar',
        data: [5, 6, 4, 5, 3, 4, 3, 2, 4, 3, 2, 3],
        barWidth: 4,
        itemStyle: { color: '#F56C6C', borderRadius: 2 }
      }]
    })
  }

  // 客诉迷你图
  if (complaintMiniChartRef.value) {
    complaintMiniChart = echarts.init(complaintMiniChartRef.value)
    complaintMiniChart.setOption({
      grid: { top: 0, left: 0, right: 0, bottom: 0 },
      xAxis: { show: false, type: 'category', data: Array.from({ length: 12 }, (_, i) => i + 1) },
      yAxis: { show: false, type: 'value' },
      series: [{
        type: 'bar',
        data: [2, 1, 3, 2, 1, 2, 1, 0, 1, 0, 1, 0],
        barWidth: 4,
        itemStyle: { color: '#E6A23C', borderRadius: 2 }
      }]
    })
  }
}

// 渲染所有图表
const renderCharts = () => {
  renderMiniCharts()
  renderPassRateTrendChart()
  renderFailReasonChart()
  renderSupplierCompareChart()
  renderAbnormalChart()
  renderFailTrendChart()
  renderHandleMethodChart()
}

// 渲染合格率趋势图
const renderPassRateTrendChart = () => {
  if (!passRateTrendChartRef.value) return
  passRateTrendChart = echarts.init(passRateTrendChartRef.value)

  const xData = passRateTimeType.value === 'month'
    ? ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    : ['W1', 'W2', 'W3', 'W4', 'W5', 'W6', 'W7', 'W8', 'W9', 'W10', 'W11', 'W12']

  const passData = passRateTimeType.value === 'month'
    ? [94.5, 95.2, 95.8, 96.1, 95.9, 96.5, 96.8, 97.1, 96.9, 97.3, 96.8, 96.5]
    : [94.2, 94.8, 95.1, 95.6, 95.8, 96.1, 96.3, 96.5, 96.7, 96.9, 96.6, 96.5]

  passRateTrendChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        let result = `<strong>${params[0].name}</strong><br/>`
        params.forEach(item => {
          result += `${item.marker} ${item.seriesName}: ${item.value}%<br/>`
        })
        return result
      }
    },
    legend: { data: ['合格率', '目标线', '行业平均'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: xData,
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: {
      type: 'value',
      min: 90,
      max: 100,
      axisLabel: { formatter: '{value}%' },
      splitLine: { lineStyle: { type: 'dashed' } }
    },
    series: [
      {
        name: '合格率',
        type: 'line',
        data: passData,
        smooth: true,
        lineStyle: { color: BRAND_COLOR, width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(240, 192, 65, 0.4)' },
            { offset: 1, color: 'rgba(240, 192, 65, 0.02)' }
          ])
        },
        symbol: 'circle',
        symbolSize: 8,
        itemStyle: { color: BRAND_COLOR }
      },
      {
        name: '目标线',
        type: 'line',
        data: Array(12).fill(95),
        lineStyle: { type: 'dashed', color: '#F56C6C', width: 2 },
        symbol: 'none'
      },
      {
        name: '行业平均',
        type: 'line',
        data: Array(12).fill(93),
        lineStyle: { type: 'dotted', color: '#909399', width: 2 },
        symbol: 'none'
      }
    ]
  })
}

// 渲染不合格原因分布图
const renderFailReasonChart = () => {
  if (!failReasonChartRef.value) return
  failReasonChart = echarts.init(failReasonChartRef.value)

  failReasonChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (params) => `<strong>${params.name}</strong><br/>次数: ${params.value}次<br/>占比: ${params.percent}%`
    },
    legend: { orient: 'horizontal', bottom: 0 },
    series: [{
      name: '不合格原因',
      type: 'pie',
      radius: ['35%', '65%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 3 },
      label: {
        show: true,
        formatter: (params) => params.name.length > 4 ? params.name.slice(0, 4) + '\n' + params.percent + '%' : params.name + '\n' + params.percent + '%',
        fontSize: 11
      },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' }
      },
      data: [
        { value: 15, name: '水分超标', itemStyle: { color: '#F56C6C' } },
        { value: 12, name: '包装破损', itemStyle: { color: BRAND_COLOR } },
        { value: 8, name: '农药残留', itemStyle: { color: '#409EFF' } },
        { value: 5, name: '规格不符', itemStyle: { color: '#67C23A' } },
        { value: 4, name: '其他原因', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

// 渲染供应商质量对比图
const renderSupplierCompareChart = () => {
  if (!supplierCompareChartRef.value) return
  supplierCompareChart = echarts.init(supplierCompareChartRef.value)

  supplierCompareChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: { data: ['合格率', '目标值'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: supplierRank.value.slice(0, 10).map(s => s.supplierName.length > 6 ? s.supplierName.slice(0, 6) + '...' : s.supplierName),
      axisLabel: { interval: 0, rotate: 30, fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      min: 85,
      max: 100,
      axisLabel: { formatter: '{value}%' }
    },
    series: [
      {
        name: '合格率',
        type: 'bar',
        data: supplierRank.value.slice(0, 10).map((item, index) => ({
          value: item.passRate,
          itemStyle: {
            color: item.passRate >= 95 ? '#67C23A' : item.passRate >= 90 ? BRAND_COLOR : '#F56C6C',
            borderRadius: [4, 4, 0, 0]
          }
        })),
        label: {
          show: true,
          position: 'top',
          formatter: '{c}%',
          fontSize: 10
        },
        barWidth: '50%'
      },
      {
        name: '目标值',
        type: 'line',
        data: Array(10).fill(95),
        lineStyle: { type: 'dashed', color: '#E6A23C', width: 2 },
        symbol: 'none'
      }
    ]
  })
}

// 渲染异常品类统计图
const renderAbnormalChart = () => {
  if (!abnormalChartRef.value) return
  abnormalChart = echarts.init(abnormalChartRef.value)

  abnormalChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        const data = [
          { name: '肉类', fail: 18, amount: 12500 },
          { name: '蔬菜', fail: 12, amount: 4200 },
          { name: '调味料', fail: 8, amount: 3800 },
          { name: '包装材料', fail: 4, amount: 2200 },
          { name: '辅料', fail: 2, amount: 980 }
        ]
        const item = data.find(d => d.name === params[0].name)
        return `<strong>${params[0].name}</strong><br/>
                不合格批次: ${item.fail}次<br/>
                涉及金额: ¥${item.amount.toLocaleString()}`
      }
    },
    grid: { left: '3%', right: '10%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['肉类', '蔬菜', '调味料', '包装材料', '辅料'],
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: { type: 'value' },
    series: [{
      name: '不合格批次数',
      type: 'bar',
      data: [
        { value: 18, itemStyle: { color: '#F56C6C' } },
        { value: 12, itemStyle: { color: BRAND_COLOR } },
        { value: 8, itemStyle: { color: '#E6A23C' } },
        { value: 4, itemStyle: { color: '#409EFF' } },
        { value: 2, itemStyle: { color: '#67C23A' } }
      ],
      barWidth: '50%',
      label: {
        show: true,
        position: 'top',
        formatter: '{c}次'
      }
    }]
  })
}

// 渲染不合格批次趋势图
const renderFailTrendChart = () => {
  if (!failTrendChartRef.value) return
  failTrendChart = echarts.init(failTrendChartRef.value)

  const yData = failTrendType.value === 'count'
    ? [5, 6, 4, 5, 3, 4, 3, 2, 4, 3, 2, 3]
    : [4500, 5200, 3800, 4100, 2800, 3600, 2500, 1800, 3200, 2400, 1600, 2700]

  const yConfig = failTrendType.value === 'count'
    ? { name: '批次数', axisLabel: { formatter: '{value}次' } }
    : { name: '金额(元)', axisLabel: { formatter: '¥{value}' } }

  failTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['不合格', '目标'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: { type: 'value', ...yConfig },
    series: [
      {
        name: '不合格',
        type: 'bar',
        data: yData,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#F56C6C' },
            { offset: 1, color: '#F56C6C80' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '40%'
      },
      {
        name: '目标',
        type: 'line',
        data: failTrendType.value === 'count' ? Array(12).fill(3) : Array(12).fill(2000),
        lineStyle: { type: 'dashed', color: '#67C23A', width: 2 },
        symbol: 'none'
      }
    ]
  })
}

// 渲染处理方式统计图
const renderHandleMethodChart = () => {
  if (!handleMethodChartRef.value) return
  handleMethodChart = echarts.init(handleMethodChartRef.value)

  handleMethodChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}次 ({d}%)' },
    legend: { orient: 'horizontal', bottom: 0 },
    series: [{
      name: '处理方式',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 3 },
      label: {
        show: true,
        formatter: (params) => params.name + '\n' + params.value + '次',
        fontSize: 11
      },
      data: [
        { value: 22, name: '退货', itemStyle: { color: '#F56C6C' } },
        { value: 12, name: '换货', itemStyle: { color: BRAND_COLOR } },
        { value: 6, name: '销毁', itemStyle: { color: '#E6A23C' } },
        { value: 4, name: '降价', itemStyle: { color: '#409EFF' } }
      ]
    }]
  })
}

// 查询
const handleQuery = () => {
  getData()
}

// 导出
const handleExport = async () => {
  exportLoading.value = true
  try {
    const response = await exportQualityAnalysis(queryParams)
    downloadFile(response, `质量分析_${new Date().toISOString().split('T')[0]}.xlsx`)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    exportLoading.value = false
  }
}

// 查看详情
const handleViewDetail = (row) => {
  ElMessage.info(`查看 ${row.supplierName} 质量详情`)
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage >= 98) return '#67C23A'
  if (percentage >= 95) return BRAND_COLOR
  if (percentage >= 90) return '#E6A23C'
  return '#F56C6C'
}

// 获取等级标签类型
const getLevelTagType = (level) => {
  const types = { A: 'success', B: 'warning', C: 'danger' }
  return types[level] || 'info'
}

// 获取处理方式类型
const getHandleMethodType = (method) => {
  const types = { 1: 'danger', 2: 'warning', 3: 'info', 4: 'success' }
  return types[method] || 'info'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'warning', 2: 'success' }
  return types[status] || 'info'
}

// 获取行样式
const getRowClassName = ({ row }) => {
  if (row.passRate < 90) return 'warning-row'
  return ''
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  passRateMiniChart?.resize()
  inspectionMiniChart?.resize()
  failMiniChart?.resize()
  complaintMiniChart?.resize()
  passRateTrendChart?.resize()
  failReasonChart?.resize()
  supplierCompareChart?.resize()
  abnormalChart?.resize()
  failTrendChart?.resize()
  handleMethodChart?.resize()
}

onMounted(() => {
  getSuppliers()
  getData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  passRateMiniChart?.dispose()
  inspectionMiniChart?.dispose()
  failMiniChart?.dispose()
  complaintMiniChart?.dispose()
  passRateTrendChart?.dispose()
  failReasonChart?.dispose()
  supplierCompareChart?.dispose()
  abnormalChart?.dispose()
  failTrendChart?.dispose()
  handleMethodChart?.dispose()
})
</script>

<style lang="scss" scoped>
.app-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

// 筛选卡片
.filter-card {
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

// 概览卡片
.overview-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }

  :deep(.el-card__body) {
    padding: 20px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &.success {
    border-left: 4px solid #67C23A;
    .overview-value { color: #67C23A; }
  }

  &.primary {
    border-left: 4px solid #F0C041;
    .overview-value { color: #F0C041; }
  }

  &.danger {
    border-left: 4px solid #F56C6C;
    .overview-value { color: #F56C6C; }
  }

  &.warning {
    border-left: 4px solid #E6A23C;
    .overview-value { color: #E6A23C; }
  }

  .overview-content {
    flex: 1;

    .overview-value {
      font-size: 32px;
      font-weight: 700;
      line-height: 1.2;
    }

    .overview-label {
      color: #666;
      margin-top: 4px;
      font-size: 14px;
    }

    .overview-trend {
      font-size: 12px;
      margin-top: 8px;
      display: flex;
      align-items: center;
      gap: 2px;

      .up { color: #67C23A; }
      .down { color: #F56C6C; }
    }
  }

  .overview-chart {
    width: 80px;
    height: 50px;
    flex-shrink: 0;
  }
}

// 卡片头部
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  span {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 600;
  }
}

// 图表卡片
:deep(.el-card) {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  }

  .el-card__header {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
    font-size: 15px;
    font-weight: 600;
    color: #1A1A1A;
  }

  .el-card__body {
    padding: 20px 24px;
  }
}

// 表格样式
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

  .warning-row {
    background-color: #FEF0F0 !important;
  }
}

// 合格率单元格
.rate-cell {
  display: flex;
  align-items: center;
  gap: 8px;

  .el-progress {
    flex: 1;
  }

  .rate-text {
    font-weight: 600;
    font-size: 13px;
    min-width: 40px;
  }
}

// 趋势单元格
.trend-cell {
  display: flex;
  align-items: center;
  gap: 2px;
  font-weight: 500;

  &.up { color: #67C23A; }
  &.down { color: #F56C6C; }
}

// 不合格数量
.fail-count {
  font-weight: 600;
  color: #F56C6C;
}

// 不合格金额
.fail-amount {
  font-weight: 500;
  color: #E6A23C;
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
  .overview-card {
    :deep(.el-col) {
      width: 50%;
      margin-bottom: 16px;
    }
  }
}

@media screen and (max-width: 768px) {
  .overview-card {
    :deep(.el-col) {
      width: 100%;
    }
  }
}
</style>
