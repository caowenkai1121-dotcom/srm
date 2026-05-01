<template>
  <div class="history-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="物料编码">
          <el-input v-model="queryParams.itemCode" placeholder="请输入物料编码" clearable />
        </el-form-item>
        <el-form-item label="物料名称">
          <el-input v-model="queryParams.itemName" placeholder="请输入物料名称" clearable />
        </el-form-item>
        <el-form-item label="品类分类">
          <el-cascader
            v-model="queryParams.categoryId"
            :options="categoryTree"
            :props="{ value: 'id', label: 'categoryName', checkStrictly: true }"
            placeholder="请选择品类"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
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

    <!-- 统计概览 -->
    <div class="overview-section" v-if="tableData.length > 0">
      <div class="overview-card">
        <el-statistic title="历史记录数" :value="tableData.length" suffix="条">
          <template #prefix>
            <el-icon style="color: #F0C041"><Document /></el-icon>
          </template>
        </el-statistic>
      </div>
      <div class="overview-card">
        <el-statistic title="平均中标价" :value="averagePrice" :precision="2" prefix="¥">
          <template #suffix>
            <el-tag type="success" size="small" v-if="priceTrend < 0">
              <el-icon><Bottom /></el-icon>{{ Math.abs(priceTrend) }}%
            </el-tag>
            <el-tag type="danger" size="small" v-else-if="priceTrend > 0">
              <el-icon><Top /></el-icon>{{ priceTrend }}%
            </el-tag>
          </template>
        </el-statistic>
      </div>
      <div class="overview-card">
        <el-statistic title="最低中标价" :value="minPrice" :precision="2" prefix="¥" />
      </div>
      <div class="overview-card">
        <el-statistic title="最高中标价" :value="maxPrice" :precision="2" prefix="¥" />
      </div>
    </div>

    <!-- 图表区域 -->
    <el-card class="chart-card" v-if="tableData.length > 0">
      <template #header>
        <div class="card-header">
          <span>价格走势分析</span>
          <div class="header-actions">
            <el-radio-group v-model="chartType" size="small">
              <el-radio-button value="line">折线图</el-radio-button>
              <el-radio-button value="bar">柱状图</el-radio-button>
            </el-radio-group>
            <el-button type="primary" link @click="downloadChart">
              <el-icon><Download /></el-icon>下载图表
            </el-button>
          </div>
        </div>
      </template>
      <div ref="trendChartRef" style="height: 350px"></div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>历史价格查询</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleExport">
              <el-icon><Download /></el-icon>导出数据
            </el-button>
          </div>
        </div>
      </template>

      <el-alert type="info" :closable="false" style="margin-bottom: 16px">
        <template #title>
          <el-icon><InfoFilled /></el-icon>
          查询历史招标中标价格，为采购决策提供参考依据。点击物料可查看详细价格走势。
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="itemCode" label="物料编码" min-width="120">
          <template #default="{ row }">
            <el-link type="primary" @click="showPriceTrend(row)">{{ row.itemCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" min-width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="quantity" label="数量" min-width="100" align="right">
          <template #default="{ row }">{{ row.quantity || '-' }}</template>
        </el-table-column>
        <el-table-column prop="winningPrice" label="中标单价" min-width="120" align="right">
          <template #default="{ row }">
            <span class="price">¥{{ formatAmount(row.winningPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="winningAmount" label="中标总额" min-width="130" align="right">
          <template #default="{ row }">
            <span>¥{{ formatAmount(row.winningPrice * row.quantity) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="winningDate" label="中标日期" min-width="110">
          <template #default="{ row }">
            <el-tag effect="plain">{{ row.winningDate }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="招标项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="中标供应商" min-width="150" />
        <el-table-column label="价格趋势" width="100" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="showPriceTrend(row)">
              <el-icon><TrendCharts /></el-icon>走势
            </el-button>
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

    <!-- 价格走势对话框 -->
    <el-dialog v-model="trendVisible" title="价格走势分析" width="1000px" destroy-on-close>
      <div class="trend-header">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="物料编码">{{ currentItem.itemCode }}</el-descriptions-item>
          <el-descriptions-item label="物料名称">{{ currentItem.itemName }}</el-descriptions-item>
          <el-descriptions-item label="规格型号">{{ currentItem.specification }}</el-descriptions-item>
          <el-descriptions-item label="单位">{{ currentItem.unit }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="trend-stats">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-statistic title="历史记录数" :value="priceHistory.length" suffix="次" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="平均中标价" :value="currentItemAvgPrice" :precision="2" prefix="¥" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="最低价" :value="currentItemMinPrice" :precision="2" prefix="¥" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="最高价" :value="currentItemMaxPrice" :precision="2" prefix="¥" />
          </el-col>
        </el-row>
      </div>

      <div ref="detailChartRef" style="height: 350px; margin: 20px 0"></div>

      <el-divider content-position="left">历史中标记录</el-divider>

      <el-table :data="priceHistory" border size="small" max-height="300">
        <el-table-column prop="winningDate" label="中标日期" min-width="110" />
        <el-table-column prop="projectName" label="招标项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="中标供应商" min-width="150" />
        <el-table-column prop="quantity" label="采购数量" min-width="100" align="right" />
        <el-table-column prop="winningPrice" label="中标单价" min-width="120" align="right">
          <template #default="{ row }">
            <span :class="getPriceClass(row.winningPrice)">
              ¥{{ formatAmount(row.winningPrice) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="价格变化" width="100" align="center">
          <template #default="{ $index }">
            <template v-if="$index > 0">
              <el-tag v-if="priceHistory[$index - 1].winningPrice > row.winningPrice" type="success" size="small">
                <el-icon><Bottom /></el-icon>
                {{ calculateChange(priceHistory[$index - 1].winningPrice, row.winningPrice) }}%
              </el-tag>
              <el-tag v-else-if="priceHistory[$index - 1].winningPrice < row.winningPrice" type="danger" size="small">
                <el-icon><Top /></el-icon>
                {{ calculateChange(row.winningPrice, priceHistory[$index - 1].winningPrice) }}%
              </el-tag>
              <el-tag v-else type="info" size="small">持平</el-tag>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getHistoryPrices } from '@/api/bidding'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryTree = ref([])

const queryParams = reactive({
  itemCode: '',
  itemName: '',
  categoryId: null,
  dateRange: null,
  page: 1,
  pageSize: 10
})

// 图表
const trendChartRef = ref(null)
const detailChartRef = ref(null)
const chartType = ref('line')
let trendChart = null

// 价格走势
const trendVisible = ref(false)
const currentItem = ref({})
const priceHistory = ref([])

// 计算平均价格
const averagePrice = computed(() => {
  if (tableData.value.length === 0) return 0
  const sum = tableData.value.reduce((s, item) => s + (item.winningPrice || 0), 0)
  return (sum / tableData.value.length).toFixed(2)
})

// 计算最低价
const minPrice = computed(() => {
  if (tableData.value.length === 0) return 0
  const prices = tableData.value.map(item => item.winningPrice || 0).filter(p => p > 0)
  return Math.min(...prices).toFixed(2)
})

// 计算最高价
const maxPrice = computed(() => {
  if (tableData.value.length === 0) return 0
  const prices = tableData.value.map(item => item.winningPrice || 0)
  return Math.max(...prices).toFixed(2)
})

// 价格趋势（简单计算前10后10对比）
const priceTrend = computed(() => {
  if (tableData.value.length < 2) return 0
  const len = tableData.value.length
  const firstArr = tableData.value.slice(0, Math.min(5, Math.floor(len / 2)))
  const lastArr = tableData.value.slice(-Math.min(5, Math.floor(len / 2)))
  const firstAvg = firstArr.reduce((s, item) => s + (item.winningPrice || 0), 0) / firstArr.length
  const lastAvg = lastArr.reduce((s, item) => s + (item.winningPrice || 0), 0) / lastArr.length
  if (firstAvg === 0) return 0
  return Math.round(((firstAvg - lastAvg) / firstAvg) * 100)
})

// 当前物品价格统计
const currentItemAvgPrice = computed(() => {
  if (priceHistory.value.length === 0) return 0
  const sum = priceHistory.value.reduce((s, item) => s + (item.winningPrice || 0), 0)
  return (sum / priceHistory.value.length).toFixed(2)
})

const currentItemMinPrice = computed(() => {
  if (priceHistory.value.length === 0) return 0
  return Math.min(...priceHistory.value.map(item => item.winningPrice || 0)).toFixed(2)
})

const currentItemMaxPrice = computed(() => {
  if (priceHistory.value.length === 0) return 0
  return Math.max(...priceHistory.value.map(item => item.winningPrice || 0)).toFixed(2)
})

// 格式化金额
const formatAmount = (amount) => {
  if (!amount && amount !== 0) return '0.00'
  return Number(amount).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 计算变化百分比
const calculateChange = (higher, lower) => {
  if (higher === 0) return 0
  return Math.round(((higher - lower) / higher) * 100)
}

// 获取价格样式类
const getPriceClass = (price) => {
  const avg = parseFloat(currentItemAvgPrice.value)
  if (price < avg * 0.95) return 'price-low'
  if (price > avg * 1.05) return 'price-high'
  return ''
}

// 获取列表
const getList = async () => {
  if (!queryParams.itemCode && !queryParams.itemName && !queryParams.categoryId) {
    tableData.value = []
    total.value = 0
    return
  }

  loading.value = true
  try {
    const res = await getHistoryPrices({
      itemCode: queryParams.itemCode,
      itemName: queryParams.itemName,
      categoryId: queryParams.categoryId,
      startDate: queryParams.dateRange ? queryParams.dateRange[0] : undefined,
      endDate: queryParams.dateRange ? queryParams.dateRange[1] : undefined
    })
    tableData.value = res.data || []
    total.value = tableData.value.length

    await nextTick()
    if (tableData.value.length > 0) {
      drawTrendChart()
    }
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 绘制价格趋势图
const drawTrendChart = () => {
  if (!trendChartRef.value || tableData.value.length === 0) return

  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }

  // 按日期排序并聚合数据
  const sortedData = [...tableData.value].sort((a, b) =>
    new Date(a.winningDate) - new Date(b.winningDate)
  )
  const dates = sortedData.map(d => d.winningDate)
  const prices = sortedData.map(d => d.winningPrice)

  const avg = parseFloat(averagePrice.value)
  const avgLine = prices.map(() => avg)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.96)',
      borderColor: '#EBEBEB',
      borderWidth: 1,
      padding: [12, 16],
      textStyle: { color: '#1A1A1A' },
      formatter: (params) => {
        let html = `<div style="font-weight: 600; margin-bottom: 8px;">${params[0].axisValue}</div>`
        params.forEach(param => {
          if (param.seriesName !== '平均价格') {
            html += `<div>${param.marker} ${param.seriesName}：<b style="color: #D4A830">¥${formatAmount(param.value)}</b></div>`
          }
        })
        return html
      }
    },
    legend: {
      data: ['中标价格', '平均价格'],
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
      data: dates,
      axisLine: { lineStyle: { color: '#EBEBEB' } },
      axisLabel: { color: '#7A7A7A', fontSize: 11, rotate: 30 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      name: '金额(元)',
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: {
        color: '#7A7A7A',
        fontSize: 11,
        formatter: (value) => (value / 1000).toFixed(0) + 'k'
      },
      splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
    },
    series: [
      {
        name: '中标价格',
        type: chartType.value,
        data: prices,
        smooth: chartType.value === 'line',
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 3, color: '#F0C041' },
        itemStyle: { color: '#F0C041', borderWidth: 2 },
        areaStyle: chartType.value === 'line' ? {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(240, 192, 65, 0.2)' },
            { offset: 1, color: 'rgba(240, 192, 65, 0.02)' }
          ])
        } : null,
        barMaxWidth: 40
      },
      {
        name: '平均价格',
        type: 'line',
        data: avgLine,
        lineStyle: { color: '#1890FF', type: 'dashed', width: 2 },
        symbol: 'none',
        tooltip: { show: false }
      }
    ]
  }
  trendChart.setOption(option)
}

// 监听图表类型变化
watch(chartType, () => {
  if (tableData.value.length > 0) {
    drawTrendChart()
  }
})

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.itemCode = ''
  queryParams.itemName = ''
  queryParams.categoryId = null
  queryParams.dateRange = null
  tableData.value = []
  total.value = 0
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 下载图表
const downloadChart = () => {
  if (!trendChart) return
  const url = trendChart.getDataURL({
    type: 'png',
    pixelRatio: 2,
    backgroundColor: '#fff'
  })
  const link = document.createElement('a')
  link.download = '价格走势图.png'
  link.href = url
  link.click()
  ElMessage.success('图表下载成功')
}

// 显示价格走势
const showPriceTrend = async (row) => {
  currentItem.value = row
  try {
    const res = await getHistoryPrices({ itemCode: row.itemCode })
    priceHistory.value = (res.data || []).sort((a, b) =>
      new Date(a.winningDate) - new Date(b.winningDate)
    )
    trendVisible.value = true

    await nextTick()
    drawDetailChart()
  } catch (error) {
    console.error('获取价格历史失败：', error)
  }
}

// 绘制详细图表
const drawDetailChart = () => {
  if (!detailChartRef.value || priceHistory.value.length === 0) return

  const chart = echarts.init(detailChartRef.value)
  const dates = priceHistory.value.map(d => d.winningDate)
  const prices = priceHistory.value.map(d => d.winningPrice)
  const suppliers = priceHistory.value.map(d => d.supplierName)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const idx = params[0].dataIndex
        const item = priceHistory.value[idx]
        return `
          <div style="font-weight: 600;">${item.winningDate}</div>
          <div>中标价格：<b style="color: #D4A830">¥${formatAmount(item.winningPrice)}</b></div>
          <div>供应商：${item.supplierName}</div>
          <div>项目：${item.projectName}</div>
          <div>数量：${item.quantity}</div>
        `
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: 40,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#EBEBEB' } },
      axisLabel: { color: '#7A7A7A', fontSize: 11, rotate: 30 }
    },
    yAxis: {
      type: 'value',
      name: '金额(元)',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
    },
    series: [{
      type: 'line',
      data: prices,
      smooth: true,
      symbol: 'circle',
      symbolSize: 10,
      lineStyle: { width: 3, color: '#F0C041' },
      itemStyle: { color: '#F0C041', borderWidth: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(240, 192, 65, 0.3)' },
          { offset: 1, color: 'rgba(240, 192, 65, 0.02)' }
        ])
      },
      label: {
        show: true,
        position: 'top',
        formatter: (params) => '¥' + formatAmount(params.value),
        fontSize: 10,
        color: '#D4A830'
      }
    }]
  }
  chart.setOption(option)
  window.addEventListener('resize', () => chart.resize())
}

onMounted(() => {
  // 不自动加载数据，需要用户输入搜索条件
})
</script>

<style lang="scss" scoped>
.history-container {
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

.overview-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;

  .overview-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    border: 1px solid #F0F0F0;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  }
}

.chart-card {
  margin-bottom: 20px;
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

  .header-actions {
    display: flex;
    align-items: center;
    gap: 16px;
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

.price {
  color: #D4A830;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.trend-header {
  margin-bottom: 20px;
}

.trend-stats {
  margin-bottom: 20px;
  padding: 16px;
  background: #FAFAFA;
  border-radius: 8px;
}

.price-low {
  color: #52C41A;
  font-weight: 600;
}

.price-high {
  color: #FF4D4F;
  font-weight: 600;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media screen and (max-width: 1200px) {
  .overview-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 768px) {
  .overview-section {
    grid-template-columns: 1fr;
  }
}
</style>
