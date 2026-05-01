<template>
  <div class="app-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="统计年度">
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
        <el-card shadow="hover" class="overview-card">
          <div class="overview-icon" style="background: linear-gradient(135deg, #F0C041 0%, #E0A030 100%);"><el-icon><OfficeBuilding /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">{{ overview.totalCount || 0 }}</div>
            <div class="overview-label">供应商总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-icon" style="background: linear-gradient(135deg, #67C23A 0%, #529B2E 100%);"><el-icon><CircleCheckFilled /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">{{ overview.qualifiedCount || 0 }}</div>
            <div class="overview-label">合格供应商</div>
            <div class="overview-trend up" v-if="overview.qualifiedGrowth">
              <el-icon><Top /></el-icon> {{ overview.qualifiedGrowth }}% 较上期
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-icon" style="background: linear-gradient(135deg, #E6A23C 0%, #CF9236 100%);"><el-icon><WarningFilled /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">{{ overview.riskCount || 0 }}</div>
            <div class="overview-label">风险供应商</div>
            <div class="overview-trend down" v-if="overview.riskDecline">
              <el-icon><Bottom /></el-icon> {{ overview.riskDecline }}% 较上期
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-icon" style="background: linear-gradient(135deg, #409EFF 0%, #337ECC 100%);"><el-icon><TrendCharts /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">{{ overview.avgScore || '0.0' }}</div>
            <div class="overview-label">平均绩效分</div>
            <div class="overview-trend up" v-if="overview.scoreGrowth">
              <el-icon><Top /></el-icon> {{ overview.scoreGrowth }}% 较上期
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第一行 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><Trophy /></el-icon> 供应商绩效排名 TOP10</span>
              <el-button-group size="small">
                <el-button :type="rankType === 'total' ? 'primary' : ''" @click="rankType = 'total'; renderPerformanceChart()">综合</el-button>
                <el-button :type="rankType === 'quality' ? 'primary' : ''" @click="rankType = 'quality'; renderPerformanceChart()">质量</el-button>
                <el-button :type="rankType === 'delivery' ? 'primary' : ''" @click="rankType = 'delivery'; renderPerformanceChart()">交付</el-button>
              </el-button-group>
            </div>
          </template>
          <div ref="performanceRankChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><PieChart /></el-icon> 供应商等级分布</span>
          </template>
          <div ref="levelChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第二行 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><DataAnalysis /></el-icon> 供应商集中度分析</span>
          </template>
          <div ref="concentrationChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><Warning /></el-icon> 风险分布分析</span>
          </template>
          <div ref="riskChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第三行 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><Histogram /></el-icon> 品类供应商分布</span>
          </template>
          <div ref="categoryChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><TrendCharts /></el-icon> 绩效趋势分析</span>
          </template>
          <div ref="trendChartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 绩效明细表格 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span><el-icon><Document /></el-icon> 绩效明细</span>
          <el-input v-model="tableSearch" placeholder="搜索供应商名称" style="width: 200px;" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
      </template>
      <el-table :data="filteredPerformanceRank" border stripe max-height="400" :row-class-name="tableRowClassName">
        <el-table-column type="index" label="排名" width="60" fixed />
        <el-table-column prop="supplierName" label="供应商名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="levelName" label="等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.supplierLevel)" size="small">{{ row.levelName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="综合得分" width="100" sortable>
          <template #default="{ row }">
            <div class="score-cell">
              <el-progress :percentage="row.totalScore" :color="getScoreColor(row.totalScore)" :stroke-width="8" :show-text="false" />
              <span class="score-text" :style="{ color: getScoreColor(row.totalScore) }">{{ row.totalScore?.toFixed(1) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="qualityScore" label="质量" width="90" sortable>
          <template #default="{ row }">
            <el-tag :type="getScoreTagType(row.qualityScore)" size="small" effect="plain">{{ row.qualityScore }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryScore" label="交付" width="90" sortable>
          <template #default="{ row }">
            <el-tag :type="getScoreTagType(row.deliveryScore)" size="small" effect="plain">{{ row.deliveryScore }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="serviceScore" label="服务" width="90" sortable>
          <template #default="{ row }">
            <el-tag :type="getScoreTagType(row.serviceScore)" size="small" effect="plain">{{ row.serviceScore }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)" size="small">
              <el-icon v-if="row.riskLevel === 'high'"><WarningFilled /></el-icon>
              {{ row.riskLevelName }}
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  OfficeBuilding, CircleCheckFilled, WarningFilled, TrendCharts,
  Search, Download, Trophy, PieChart, DataAnalysis, Warning,
  Histogram, Document, Top, Bottom
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getSupplierPerformanceRank, getSupplierRiskDistribution,
  getSupplierConcentration, exportSupplierAnalysis
} from '@/api/analysis'
import { downloadFile } from '@/api/export'
import * as echarts from 'echarts'

// 品牌色
const BRAND_COLOR = '#F0C041'

const queryParams = reactive({
  year: new Date().getFullYear().toString(),
  supplierLevel: null
})

const overview = ref({})
const performanceRank = ref([])
const tableSearch = ref('')
const rankType = ref('total')
const exportLoading = ref(false)

// 图表引用
const performanceRankChartRef = ref()
const levelChartRef = ref()
const concentrationChartRef = ref()
const riskChartRef = ref()
const categoryChartRef = ref()
const trendChartRef = ref()

let performanceRankChart = null
let levelChart = null
let concentrationChart = null
let riskChart = null
let categoryChart = null
let trendChart = null

// 过滤后的绩效排名
const filteredPerformanceRank = computed(() => {
  if (!tableSearch.value) return performanceRank.value
  return performanceRank.value.filter(item =>
    item.supplierName?.toLowerCase().includes(tableSearch.value.toLowerCase())
  )
})

// 获取数据
const getData = async () => {
  try {
    const res = await getSupplierPerformanceRank(queryParams)
    overview.value = res.data?.overview || {}
    performanceRank.value = res.data?.rankList || []
    renderCharts(res.data)
  } catch (error) {
    console.error('获取数据失败：', error)
    // 模拟数据
    overview.value = {
      totalCount: 156,
      qualifiedCount: 142,
      riskCount: 14,
      avgScore: 82.5,
      qualifiedGrowth: 5.2,
      riskDecline: 12.3,
      scoreGrowth: 3.8
    }
    performanceRank.value = [
      { supplierName: '优质肉类供应商', totalScore: 95.2, qualityScore: 96, deliveryScore: 94, serviceScore: 95, supplierLevel: 1, levelName: '战略供应商', riskLevel: 'low', riskLevelName: '低风险' },
      { supplierName: '新鲜蔬菜批发', totalScore: 93.8, qualityScore: 95, deliveryScore: 92, serviceScore: 94, supplierLevel: 2, levelName: '核心供应商', riskLevel: 'low', riskLevelName: '低风险' },
      { supplierName: '调味品精品公司', totalScore: 91.5, qualityScore: 92, deliveryScore: 91, serviceScore: 92, supplierLevel: 2, levelName: '核心供应商', riskLevel: 'low', riskLevelName: '低风险' },
      { supplierName: '包装材料厂', totalScore: 89.3, qualityScore: 90, deliveryScore: 88, serviceScore: 90, supplierLevel: 3, levelName: '一般供应商', riskLevel: 'medium', riskLevelName: '中风险' },
      { supplierName: '辅料供应商A', totalScore: 87.6, qualityScore: 88, deliveryScore: 87, serviceScore: 88, supplierLevel: 3, levelName: '一般供应商', riskLevel: 'medium', riskLevelName: '中风险' },
      { supplierName: '食材配送公司', totalScore: 85.2, qualityScore: 86, deliveryScore: 84, serviceScore: 86, supplierLevel: 2, levelName: '核心供应商', riskLevel: 'low', riskLevelName: '低风险' },
      { supplierName: '冷冻食品商', totalScore: 82.8, qualityScore: 84, deliveryScore: 81, serviceScore: 83, supplierLevel: 3, levelName: '一般供应商', riskLevel: 'medium', riskLevelName: '中风险' },
      { supplierName: '调料批发商B', totalScore: 78.5, qualityScore: 80, deliveryScore: 76, serviceScore: 79, supplierLevel: 4, levelName: '受限供应商', riskLevel: 'high', riskLevelName: '高风险' },
      { supplierName: '农产品基地', totalScore: 76.2, qualityScore: 78, deliveryScore: 74, serviceScore: 77, supplierLevel: 3, levelName: '一般供应商', riskLevel: 'medium', riskLevelName: '中风险' },
      { supplierName: '水产供应商', totalScore: 72.8, qualityScore: 75, deliveryScore: 70, serviceScore: 73, supplierLevel: 4, levelName: '受限供应商', riskLevel: 'high', riskLevelName: '高风险' }
    ]
    renderCharts()
  }
}

// 渲染所有图表
const renderCharts = (data) => {
  renderPerformanceChart()
  renderLevelChart()
  renderConcentrationChart()
  renderRiskChart()
  renderCategoryChart()
  renderTrendChart()
}

// 渲染绩效排名图表
const renderPerformanceChart = () => {
  if (!performanceRankChartRef.value) return
  performanceRankChart = echarts.init(performanceRankChartRef.value)

  const sortedData = [...performanceRank.value].sort((a, b) => {
    const scoreKey = rankType.value === 'quality' ? 'qualityScore' :
                     rankType.value === 'delivery' ? 'deliveryScore' : 'totalScore'
    return b[scoreKey] - a[scoreKey]
  }).slice(0, 10).reverse()

  const scoreKey = rankType.value === 'quality' ? 'qualityScore' :
                   rankType.value === 'delivery' ? 'deliveryScore' : 'totalScore'
  const scoreLabel = rankType.value === 'quality' ? '质量得分' :
                     rankType.value === 'delivery' ? '交付得分' : '综合得分'

  performanceRankChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        const item = sortedData[params[0].dataIndex]
        return `<strong>${item.supplierName}</strong><br/>
                综合得分: ${item.totalScore}<br/>
                质量得分: ${item.qualityScore}<br/>
                交付得分: ${item.deliveryScore}<br/>
                服务得分: ${item.serviceScore}`
      }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', min: 60, max: 100 },
    yAxis: { type: 'category', data: sortedData.map(d => d.supplierName.length > 8 ? d.supplierName.slice(0, 8) + '...' : d.supplierName) },
    series: [{
      name: scoreLabel,
      type: 'bar',
      data: sortedData.map((item, index) => ({
        value: item[scoreKey],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: index < 3 ? BRAND_COLOR : '#409EFF' },
            { offset: 1, color: index < 3 ? '#E0A030' : '#337ECC' }
          ])
        }
      })),
      label: { show: true, position: 'right', formatter: '{c}' },
      barWidth: '60%'
    }]
  })
}

// 渲染供应商等级分布图
const renderLevelChart = () => {
  if (!levelChartRef.value) return
  levelChart = echarts.init(levelChartRef.value)

  levelChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}家 ({d}%)' },
    legend: { orient: 'vertical', left: 'left', top: 'center' },
    series: [{
      name: '供应商等级',
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['60%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 3 },
      label: { show: true, formatter: '{b}\n{c}家', fontSize: 12 },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.3)' }
      },
      data: [
        { value: 20, name: '战略供应商', itemStyle: { color: BRAND_COLOR } },
        { value: 45, name: '核心供应商', itemStyle: { color: '#409EFF' } },
        { value: 80, name: '一般供应商', itemStyle: { color: '#67C23A' } },
        { value: 11, name: '受限供应商', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

// 渲染集中度分析图
const renderConcentrationChart = () => {
  if (!concentrationChartRef.value) return
  concentrationChart = echarts.init(concentrationChartRef.value)

  concentrationChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const index = params[0].dataIndex
        const data = [
          { name: '前5名', suppliers: '5家', amount: '45%' },
          { name: '前10名', suppliers: '10家', amount: '68%' },
          { name: '前20名', suppliers: '20家', amount: '85%' },
          { name: '前30名', suppliers: '30家', amount: '92%' },
          { name: '其余', suppliers: '126家', amount: '8%' }
        ]
        return `<strong>${data[index].name}</strong><br/>
                供应商数: ${data[index].suppliers}<br/>
                采购占比: ${data[index].amount}`
      }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['前5名', '前10名', '前20名', '前30名', '其余'],
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: {
      type: 'value',
      max: 100,
      axisLabel: { formatter: '{value}%' }
    },
    series: [{
      name: '累计采购占比',
      type: 'bar',
      data: [45, 68, 85, 92, 100],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: BRAND_COLOR },
          { offset: 1, color: '#F5D98E' }
        ])
      },
      markLine: {
        silent: true,
        data: [
          { yAxis: 80, lineStyle: { type: 'dashed', color: '#E6A23C' }, label: { formatter: '预警线80%' } }
        ]
      }
    }, {
      name: '趋势线',
      type: 'line',
      data: [45, 68, 85, 92, 100],
      smooth: true,
      lineStyle: { color: '#409EFF', width: 2 },
      symbol: 'circle',
      symbolSize: 8
    }]
  })
}

// 渲染风险分布图
const renderRiskChart = () => {
  if (!riskChartRef.value) return
  riskChart = echarts.init(riskChartRef.value)

  riskChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}家 ({d}%)' },
    legend: { orient: 'vertical', left: 'left', top: 'center' },
    series: [{
      name: '风险分布',
      type: 'pie',
      radius: ['30%', '70%'],
      center: ['60%', '50%'],
      roseType: 'area',
      itemStyle: { borderRadius: 8 },
      label: { show: true, formatter: '{b}\n{c}家' },
      data: [
        { value: 120, name: '低风险', itemStyle: { color: '#67C23A' } },
        { value: 22, name: '中风险', itemStyle: { color: '#E6A23C' } },
        { value: 11, name: '高风险', itemStyle: { color: '#F56C6C' } },
        { value: 3, name: '极高风险', itemStyle: { color: '#C45656' } }
      ]
    }]
  })
}

// 渲染品类供应商分布图
const renderCategoryChart = () => {
  if (!categoryChartRef.value) return
  categoryChart = echarts.init(categoryChartRef.value)

  categoryChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => `${params[0].name}: ${params[0].value}家供应商`
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['肉类', '蔬菜', '调味料', '包装材料', '辅料', '设备'],
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: { type: 'value' },
    series: [{
      name: '供应商数量',
      type: 'bar',
      barWidth: '50%',
      data: [
        { value: 32, itemStyle: { color: BRAND_COLOR } },
        { value: 28, itemStyle: { color: '#409EFF' } },
        { value: 25, itemStyle: { color: '#67C23A' } },
        { value: 35, itemStyle: { color: '#E6A23C' } },
        { value: 20, itemStyle: { color: '#909399' } },
        { value: 16, itemStyle: { color: '#F56C6C' } }
      ],
      label: { show: true, position: 'top', formatter: '{c}家' }
    }]
  })
}

// 渲染绩效趋势图
const renderTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)

  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['质量得分', '交付得分', '服务得分', '综合得分'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: {
      type: 'value',
      min: 60,
      max: 100,
      splitLine: { lineStyle: { type: 'dashed' } }
    },
    series: [
      {
        name: '质量得分',
        type: 'line',
        data: [82, 83, 84, 85, 84, 86, 87, 88, 87, 89, 90, 91],
        smooth: true,
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
          { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
        ])},
        lineStyle: { color: '#67C23A', width: 2 }
      },
      {
        name: '交付得分',
        type: 'line',
        data: [80, 81, 82, 83, 84, 83, 85, 86, 85, 87, 88, 89],
        smooth: true,
        lineStyle: { color: '#409EFF', width: 2 }
      },
      {
        name: '服务得分',
        type: 'line',
        data: [78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89],
        smooth: true,
        lineStyle: { color: '#E6A23C', width: 2 }
      },
      {
        name: '综合得分',
        type: 'line',
        data: [80, 81, 82, 83, 83, 84, 85, 86, 86, 88, 89, 90],
        smooth: true,
        lineStyle: { width: 3, color: BRAND_COLOR },
        symbol: 'circle',
        symbolSize: 8
      }
    ]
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
    const response = await exportSupplierAnalysis(queryParams)
    downloadFile(response, `供应商绩效分析_${queryParams.year}.xlsx`)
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
  ElMessage.info(`查看 ${row.supplierName} 详情`)
}

// 获取分数颜色
const getScoreColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return BRAND_COLOR
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}

// 获取分数标签类型
const getScoreTagType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 80) return 'warning'
  if (score >= 60) return ''
  return 'danger'
}

// 获取等级标签类型
const getLevelTagType = (level) => {
  const types = { 1: 'danger', 2: 'warning', 3: 'success', 4: 'info' }
  return types[level] || 'info'
}

// 获取风险标签类型
const getRiskTagType = (level) => {
  const types = { low: 'success', medium: 'warning', high: 'danger' }
  return types[level] || 'info'
}

// 表格行样式
const tableRowClassName = ({ row }) => {
  if (row.riskLevel === 'high') return 'risk-row'
  return ''
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  performanceRankChart?.resize()
  levelChart?.resize()
  concentrationChart?.resize()
  riskChart?.resize()
  categoryChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  getData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  performanceRankChart?.dispose()
  levelChart?.dispose()
  concentrationChart?.dispose()
  riskChart?.dispose()
  categoryChart?.dispose()
  trendChart?.dispose()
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
  display: flex;
  align-items: center;
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }

  :deep(.el-card__body) {
    padding: 24px;
    display: flex;
    align-items: center;
    width: 100%;
  }

  .overview-icon {
    width: 64px;
    height: 64px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    color: #fff;
    margin-right: 16px;
    flex-shrink: 0;
  }

  .overview-info {
    flex: 1;

    .overview-value {
      font-size: 32px;
      font-weight: 700;
      color: #1A1A1A;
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
      gap: 4px;

      &.up { color: #67C23A; }
      &.down { color: #F56C6C; }
    }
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

  .risk-row {
    background-color: #FEF0F0 !important;
  }
}

// 分数单元格
.score-cell {
  display: flex;
  align-items: center;
  gap: 8px;

  .el-progress {
    flex: 1;
  }

  .score-text {
    font-weight: 600;
    font-size: 13px;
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
