<template>
  <div class="app-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="统计周期">
          <el-date-picker v-model="queryParams.dateRange" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="品类">
          <el-cascader v-model="queryParams.categoryId" :options="categoryTree" :props="{ value: 'id', label: 'categoryName', checkStrictly: true }" placeholder="请选择品类" clearable style="width: 200px;" />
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
          <div class="overview-icon" style="background: linear-gradient(135deg, #F0C041 0%, #E0A030 100%);"><el-icon><Money /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">¥{{ overview.totalAmount || '0.00' }}</div>
            <div class="overview-label">采购总金额</div>
            <div class="overview-trend up" v-if="overview.amountGrowth">
              <el-icon><Top /></el-icon> 较上期增长 {{ overview.amountGrowth }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-icon" style="background: linear-gradient(135deg, #409EFF 0%, #337ECC 100%);"><el-icon><Document /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">{{ overview.orderCount || 0 }}</div>
            <div class="overview-label">采购订单数</div>
            <div class="overview-trend up" v-if="overview.orderGrowth">
              <el-icon><Top /></el-icon> 较上期增长 {{ overview.orderGrowth }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-icon" style="background: linear-gradient(135deg, #67C23A 0%, #529B2E 100%);"><el-icon><CircleCheck /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">{{ overview.fulfillmentRate || 0 }}%</div>
            <div class="overview-label">订单满足率</div>
            <div class="overview-trend" :class="overview.fulfillmentDecline >= 0 ? 'up' : 'down'" v-if="overview.fulfillmentDecline">
              <el-icon v-if="overview.fulfillmentDecline >= 0"><Top /></el-icon>
              <el-icon v-else><Bottom /></el-icon>
              较上期{{ overview.fulfillmentDecline >= 0 ? '增长' : '下降' }} {{ Math.abs(overview.fulfillmentDecline) }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-icon" style="background: linear-gradient(135deg, #E6A23C 0%, #CF9236 100%);"><el-icon><Clock /></el-icon></div>
          <div class="overview-info">
            <div class="overview-value">{{ overview.onTimeRate || 0 }}%</div>
            <div class="overview-label">准时交付率</div>
            <div class="overview-trend up" v-if="overview.onTimeGrowth">
              <el-icon><Top /></el-icon> 较上期增长 {{ overview.onTimeGrowth }}%
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第一行 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><TrendCharts /></el-icon> 采购趋势分析</span>
              <el-radio-group v-model="trendType" size="small" @change="renderTrendChart">
                <el-radio-button label="month">按月</el-radio-button>
                <el-radio-button label="quarter">按季</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" style="height: 380px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span><el-icon><PieChart /></el-icon> 品类采购占比</span>
          </template>
          <div ref="categoryPieChartRef" style="height: 380px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第二行 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><DataAnalysis /></el-icon> 成本分析</span>
              <el-tag size="small" type="warning">同比环比对比</el-tag>
            </div>
          </template>
          <div ref="costChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><Histogram /></el-icon> 供应商采购金额排名 TOP10</span>
          </template>
          <div ref="supplierRankChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第三行 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><DataLine /></el-icon> 订单满足率趋势</span>
          </template>
          <div ref="fulfillmentChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span><el-icon><Odometer /></el-icon> 品类价格波动</span>
          </template>
          <div ref="priceChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span><el-icon><Document /></el-icon> 采购明细统计</span>
          <el-button-group size="small">
            <el-button @click="detailDataSort = 'amount'" :type="detailDataSort === 'amount' ? 'primary' : ''">按金额排序</el-button>
            <el-button @click="detailDataSort = 'rate'" :type="detailDataSort === 'rate' ? 'primary' : ''">按满足率排序</el-button>
          </el-button-group>
        </div>
      </template>
      <el-table :data="sortedDetailData" border stripe>
        <el-table-column prop="categoryName" label="品类" min-width="120" fixed />
        <el-table-column prop="orderCount" label="订单数" width="100" sortable>
          <template #default="{ row }">
            <el-tag effect="plain">{{ row.orderCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="采购金额" width="140" sortable>
          <template #default="{ row }">
            <span class="amount-cell">¥{{ formatAmount(row.totalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="avgPrice" label="平均单价" width="110">
          <template #default="{ row }">
            <span>¥{{ row.avgPrice?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="priceChange" label="价格变动" width="100">
          <template #default="{ row }">
            <span :class="row.priceChange >= 0 ? 'price-up' : 'price-down'">
              {{ row.priceChange >= 0 ? '+' : '' }}{{ row.priceChange || 0 }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="fulfillmentRate" label="满足率" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.fulfillmentRate" :color="getProgressColor(row.fulfillmentRate)" :stroke-width="12">
              <span class="progress-text">{{ row.fulfillmentRate }}%</span>
            </el-progress>
          </template>
        </el-table-column>
        <el-table-column prop="onTimeRate" label="准时率" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.onTimeRate" :color="getProgressColor(row.onTimeRate)" :stroke-width="12">
              <span class="progress-text">{{ row.onTimeRate }}%</span>
            </el-progress>
          </template>
        </el-table-column>
        <el-table-column prop="supplierCount" label="供应商数" width="100">
          <template #default="{ row }">
            <el-tag type="info" effect="plain">{{ row.supplierCount }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Search, Download, Money, Document, CircleCheck, Clock,
  TrendCharts, PieChart, DataAnalysis, Histogram, DataLine, Odometer,
  Top, Bottom
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getPurchaseAmountStats, getOrderFulfillmentRate, getOnTimeDeliveryRate,
  getPurchaseTrend, getCategoryPurchaseAnalysis, getCostAnalysis,
  exportPurchaseAnalysis
} from '@/api/analysis'
import { downloadFile } from '@/api/export'
import request from '@/utils/request'
import * as echarts from 'echarts'

// 品牌色
const BRAND_COLOR = '#F0C041'

const queryParams = reactive({
  dateRange: null,
  categoryId: null
})

const categoryTree = ref([])
const overview = ref({})
const detailData = ref([])
const detailDataSort = ref('amount')
const trendType = ref('month')
const exportLoading = ref(false)

// 图表引用
const trendChartRef = ref()
const categoryPieChartRef = ref()
const supplierRankChartRef = ref()
const fulfillmentChartRef = ref()
const costChartRef = ref()
const priceChartRef = ref()

let trendChart = null
let categoryPieChart = null
let supplierRankChart = null
let fulfillmentChart = null
let costChart = null
let priceChart = null

// 排序后的明细数据
const sortedDetailData = computed(() => {
  if (detailDataSort.value === 'amount') {
    return [...detailData.value].sort((a, b) => b.totalAmount - a.totalAmount)
  }
  return [...detailData.value].sort((a, b) => b.fulfillmentRate - a.fulfillmentRate)
})

// 格式化金额
const formatAmount = (amount) => {
  if (!amount) return '0.00'
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 获取品类树
const getCategoryTree = async () => {
  try {
    const res = await request({ url: '/supplier/category/tree', method: 'get' })
    categoryTree.value = res.data || []
  } catch (error) {
    console.error('获取品类树失败：', error)
  }
}

// 获取数据
const getData = async () => {
  try {
    const [amountRes, fulfillmentRes, onTimeRes] = await Promise.all([
      getPurchaseAmountStats(queryParams),
      getOrderFulfillmentRate(queryParams),
      getOnTimeDeliveryRate(queryParams)
    ])
    overview.value = { ...amountRes.data, ...fulfillmentRes.data, ...onTimeRes.data }
    renderCharts()
  } catch (error) {
    console.error('获取数据失败：', error)
    // 模拟数据
    overview.value = {
      totalAmount: '12,568,900.00',
      orderCount: 1256,
      fulfillmentRate: 92.5,
      onTimeRate: 88.3,
      amountGrowth: 15.2,
      orderGrowth: 8.5,
      fulfillmentDecline: -2.1,
      onTimeGrowth: 3.5
    }
    detailData.value = [
      { categoryName: '肉类', orderCount: 320, totalAmount: 5200000, avgPrice: 85.5, priceChange: 5.2, fulfillmentRate: 95, onTimeRate: 92, supplierCount: 12 },
      { categoryName: '蔬菜', orderCount: 280, totalAmount: 1800000, avgPrice: 12.8, priceChange: -3.5, fulfillmentRate: 88, onTimeRate: 85, supplierCount: 8 },
      { categoryName: '调味料', orderCount: 250, totalAmount: 1500000, avgPrice: 45.2, priceChange: 2.1, fulfillmentRate: 92, onTimeRate: 90, supplierCount: 6 },
      { categoryName: '包装材料', orderCount: 220, totalAmount: 2800000, avgPrice: 125.0, priceChange: 8.3, fulfillmentRate: 96, onTimeRate: 94, supplierCount: 5 },
      { categoryName: '辅料', orderCount: 186, totalAmount: 1268900, avgPrice: 35.6, priceChange: -1.2, fulfillmentRate: 90, onTimeRate: 88, supplierCount: 10 }
    ]
    renderCharts()
  }
}

// 渲染所有图表
const renderCharts = () => {
  renderTrendChart()
  renderCategoryPieChart()
  renderSupplierRankChart()
  renderFulfillmentChart()
  renderCostChart()
  renderPriceChart()
}

// 渲染采购趋势图
const renderTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)

  const xData = trendType.value === 'month'
    ? ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    : ['Q1', 'Q2', 'Q3', 'Q4']

  const amountData = trendType.value === 'month'
    ? [85, 92, 98, 105, 112, 108, 118, 125, 132, 138, 145, 152]
    : [275, 325, 375, 435]

  const orderData = trendType.value === 'month'
    ? [95, 102, 108, 115, 120, 118, 128, 135, 140, 148, 155, 162]
    : [305, 353, 403, 465]

  trendChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' },
      formatter: (params) => {
        let result = `<strong>${params[0].name}</strong><br/>`
        params.forEach(item => {
          const unit = item.seriesName.includes('金额') ? '万元' : '单'
          result += `${item.marker} ${item.seriesName}: ${item.value}${unit}<br/>`
        })
        return result
      }
    },
    legend: { data: ['采购金额', '订单数量', '目标金额'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      data: xData,
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: [
      {
        type: 'value',
        name: '金额(万元)',
        axisLabel: { formatter: '{value}' },
        splitLine: { lineStyle: { type: 'dashed' } }
      },
      {
        type: 'value',
        name: '订单数',
        axisLabel: { formatter: '{value}' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '采购金额',
        type: 'bar',
        data: amountData,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: BRAND_COLOR },
            { offset: 1, color: '#F5D98E' }
          ])
        },
        barWidth: '40%'
      },
      {
        name: '目标金额',
        type: 'line',
        data: trendType.value === 'month'
          ? [100, 100, 100, 110, 110, 110, 120, 120, 120, 130, 130, 130]
          : [310, 330, 360, 390],
        lineStyle: { type: 'dashed', color: '#909399', width: 2 },
        symbol: 'none'
      },
      {
        name: '订单数量',
        type: 'line',
        yAxisIndex: 1,
        data: orderData,
        smooth: true,
        lineStyle: { color: '#409EFF', width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.2)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.02)' }
          ])
        },
        symbol: 'circle',
        symbolSize: 8
      }
    ]
  })
}

// 渲染品类采购饼图
const renderCategoryPieChart = () => {
  if (!categoryPieChartRef.value) return
  categoryPieChart = echarts.init(categoryPieChartRef.value)

  categoryPieChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (params) => `${params.name}<br/>金额: ¥${params.value?.toLocaleString()}<br/>占比: ${params.percent}%`
    },
    legend: { orient: 'horizontal', bottom: 0 },
    series: [{
      name: '采购金额',
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 3 },
      label: {
        show: true,
        formatter: (params) => params.name.length > 4 ? params.name.slice(0, 4) + '\n' + params.percent + '%' : params.name + '\n' + params.percent + '%',
        fontSize: 11
      },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' }
      },
      data: [
        { value: 5200000, name: '肉类', itemStyle: { color: BRAND_COLOR } },
        { value: 2800000, name: '包装材料', itemStyle: { color: '#409EFF' } },
        { value: 1800000, name: '蔬菜', itemStyle: { color: '#67C23A' } },
        { value: 1500000, name: '调味料', itemStyle: { color: '#E6A23C' } },
        { value: 1268900, name: '辅料', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

// 渲染供应商排名图
const renderSupplierRankChart = () => {
  if (!supplierRankChartRef.value) return
  supplierRankChart = echarts.init(supplierRankChartRef.value)

  const supplierData = [
    { name: '优质肉类供应商', amount: 1800000 },
    { name: '包装材料公司', amount: 1650000 },
    { name: '蔬菜批发基地', amount: 1520000 },
    { name: '调味品精品', amount: 1380000 },
    { name: '辅料供应商A', amount: 1250000 },
    { name: '食材配送公司', amount: 1120000 },
    { name: '冷冻食品商', amount: 980000 },
    { name: '调料批发商B', amount: 850000 },
    { name: '农产品基地', amount: 720000 },
    { name: '水产供应商', amount: 650000 }
  ].reverse()

  supplierRankChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => `${params[0].name}<br/>采购金额: ¥${params[0].value?.toLocaleString()}`
    },
    grid: { left: '3%', right: '10%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'value',
      axisLabel: { formatter: (val) => (val / 10000).toFixed(0) + '万' }
    },
    yAxis: {
      type: 'category',
      data: supplierData.map(d => d.name.length > 8 ? d.name.slice(0, 8) + '...' : d.name),
      axisLabel: { fontSize: 11 }
    },
    series: [{
      name: '采购金额',
      type: 'bar',
      data: supplierData.map((item, index) => ({
        value: item.amount,
        itemStyle: {
          color: index >= supplierData.length - 3
            ? new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: BRAND_COLOR },
                { offset: 1, color: '#F5D98E' }
              ])
            : new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#83bff6' },
                { offset: 1, color: '#188df0' }
              ])
        }
      })),
      label: {
        show: true,
        position: 'right',
        formatter: (params) => (params.value / 10000).toFixed(0) + '万',
        fontSize: 10
      }
    }]
  })
}

// 渲染订单满足率趋势图
const renderFulfillmentChart = () => {
  if (!fulfillmentChartRef.value) return
  fulfillmentChart = echarts.init(fulfillmentChartRef.value)

  fulfillmentChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单满足率', '准时交付率', '目标线'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: {
      type: 'value',
      min: 70,
      max: 100,
      axisLabel: { formatter: '{value}%' },
      splitLine: { lineStyle: { type: 'dashed' } }
    },
    series: [
      {
        name: '订单满足率',
        type: 'line',
        data: [88, 89, 90, 91, 90, 92, 91, 93, 92, 94, 93, 92.5],
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.02)' }
          ])
        },
        lineStyle: { color: '#67C23A', width: 2 },
        symbol: 'circle',
        symbolSize: 6
      },
      {
        name: '准时交付率',
        type: 'line',
        data: [82, 83, 84, 85, 86, 85, 87, 88, 87, 89, 88, 88.3],
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.02)' }
          ])
        },
        lineStyle: { color: '#409EFF', width: 2 },
        symbol: 'circle',
        symbolSize: 6
      },
      {
        name: '目标线',
        type: 'line',
        data: [90, 90, 90, 90, 90, 90, 90, 90, 90, 90, 90, 90],
        lineStyle: { type: 'dashed', color: '#E6A23C', width: 2 },
        symbol: 'none'
      }
    ]
  })
}

// 渲染成本分析图
const renderCostChart = () => {
  if (!costChartRef.value) return
  costChart = echarts.init(costChartRef.value)

  costChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: { data: ['本期成本', '上期成本', '同比变化率'], bottom: 0 },
    grid: { left: '3%', right: '8%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['肉类', '蔬菜', '调味料', '包装材料', '辅料'],
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: [
      {
        type: 'value',
        name: '成本(万元)',
        axisLabel: { formatter: '{value}' },
        splitLine: { lineStyle: { type: 'dashed' } }
      },
      {
        type: 'value',
        name: '变化率',
        axisLabel: { formatter: '{value}%' },
        splitLine: { show: false },
        min: -20,
        max: 20
      }
    ],
    series: [
      {
        name: '本期成本',
        type: 'bar',
        data: [520, 180, 150, 280, 127],
        itemStyle: { color: BRAND_COLOR },
        barWidth: '25%'
      },
      {
        name: '上期成本',
        type: 'bar',
        data: [480, 190, 145, 260, 130],
        itemStyle: { color: '#C0C4CC' },
        barWidth: '25%'
      },
      {
        name: '同比变化率',
        type: 'line',
        yAxisIndex: 1,
        data: [8.3, -5.3, 3.4, 7.7, -2.3],
        lineStyle: { color: '#F56C6C', width: 2 },
        symbol: 'circle',
        symbolSize: 8,
        label: {
          show: true,
          formatter: (params) => (params.value >= 0 ? '+' : '') + params.value + '%',
          position: 'top',
          fontSize: 10,
          color: (params) => params.value >= 0 ? '#F56C6C' : '#67C23A'
        }
      }
    ]
  })
}

// 渲染价格波动图
const renderPriceChart = () => {
  if (!priceChartRef.value) return
  priceChart = echarts.init(priceChartRef.value)

  priceChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['肉类', '蔬菜', '调味料'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: {
      type: 'value',
      name: '价格指数',
      min: 80,
      max: 120,
      splitLine: { lineStyle: { type: 'dashed' } }
    },
    series: [
      {
        name: '肉类',
        type: 'line',
        data: [100, 102, 105, 103, 108, 112, 115, 118, 116, 114, 112, 110],
        smooth: true,
        lineStyle: { color: BRAND_COLOR, width: 2 },
        symbol: 'circle',
        symbolSize: 4
      },
      {
        name: '蔬菜',
        type: 'line',
        data: [95, 88, 92, 98, 105, 110, 108, 95, 90, 88, 92, 98],
        smooth: true,
        lineStyle: { color: '#67C23A', width: 2 },
        symbol: 'circle',
        symbolSize: 4
      },
      {
        name: '调味料',
        type: 'line',
        data: [100, 101, 100, 102, 101, 103, 102, 104, 103, 105, 104, 106],
        smooth: true,
        lineStyle: { color: '#409EFF', width: 2 },
        symbol: 'circle',
        symbolSize: 4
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
    const response = await exportPurchaseAnalysis(queryParams)
    downloadFile(response, `采购分析_${new Date().toISOString().split('T')[0]}.xlsx`)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    exportLoading.value = false
  }
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage >= 95) return '#67C23A'
  if (percentage >= 85) return BRAND_COLOR
  if (percentage >= 70) return '#E6A23C'
  return '#F56C6C'
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  trendChart?.resize()
  categoryPieChart?.resize()
  supplierRankChart?.resize()
  fulfillmentChart?.resize()
  costChart?.resize()
  priceChart?.resize()
}

onMounted(() => {
  getCategoryTree()
  getData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  categoryPieChart?.dispose()
  supplierRankChart?.dispose()
  fulfillmentChart?.dispose()
  costChart?.dispose()
  priceChart?.dispose()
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
      font-size: 28px;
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
}

// 金额单元格
.amount-cell {
  font-weight: 600;
  color: #1A1A1A;
}

// 价格变动
.price-up {
  color: #F56C6C;
  font-weight: 500;
}

.price-down {
  color: #67C23A;
  font-weight: 500;
}

// 进度条文字
.progress-text {
  font-size: 11px;
  font-weight: 600;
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
