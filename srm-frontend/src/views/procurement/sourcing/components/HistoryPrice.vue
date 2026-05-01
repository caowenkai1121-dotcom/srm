<template>
  <div class="history-price">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.itemCode" placeholder="物料编码" clearable style="width: 160px" />
      <el-input v-model="queryParams.itemName" placeholder="物料名称" clearable style="width: 180px" />
      <el-select v-model="queryParams.categoryId" placeholder="物料分类" clearable style="width: 160px">
        <el-option label="办公用品" :value="1" />
        <el-option label="电子设备" :value="2" />
        <el-option label="工程材料" :value="3" />
      </el-select>
      <el-date-picker
        v-model="queryParams.dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        style="width: 240px"
      />
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        查询
      </el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-label">查询物料数</div>
        <div class="stat-value">{{ statsData.itemCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">平均降价幅度</div>
        <div class="stat-value trend-down">{{ statsData.avgDecrease }}%</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">最高涨幅</div>
        <div class="stat-value trend-up">{{ statsData.maxIncrease }}%</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">历史采购次数</div>
        <div class="stat-value">{{ statsData.purchaseCount }}</div>
      </div>
    </div>

    <!-- 价格趋势图 -->
    <div class="chart-card">
      <div class="chart-header">
        <span class="chart-title">价格趋势分析</span>
        <div class="chart-actions">
          <el-radio-group v-model="chartType" size="small">
            <el-radio-button label="line">折线图</el-radio-button>
            <el-radio-button label="bar">柱状图</el-radio-button>
          </el-radio-group>
        </div>
      </div>
      <div ref="trendChartRef" class="chart-container"></div>
    </div>

    <!-- 价格列表 -->
    <div class="price-table">
      <el-table v-loading="loading" :data="tableData" border stripe @row-click="handleRowClick">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="currentPrice" label="当前价格" width="110">
          <template #default="{ row }">
            <span class="price-text">{{ formatMoney(row.currentPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="avgPrice" label="平均价格" width="110">
          <template #default="{ row }">
            {{ formatMoney(row.avgPrice) }}
          </template>
        </el-table-column>
        <el-table-column prop="lowestPrice" label="历史最低" width="110">
          <template #default="{ row }">
            <span class="lowest-price">{{ formatMoney(row.lowestPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="highestPrice" label="历史最高" width="110">
          <template #default="{ row }">
            <span class="highest-price">{{ formatMoney(row.highestPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="priceTrend" label="价格趋势" width="100" align="center">
          <template #default="{ row }">
            <span :class="['trend', row.priceTrend > 0 ? 'trend-up' : row.priceTrend < 0 ? 'trend-down' : 'trend-flat']">
              <el-icon v-if="row.priceTrend > 0"><Top /></el-icon>
              <el-icon v-else-if="row.priceTrend < 0"><Bottom /></el-icon>
              <el-icon v-else><Minus /></el-icon>
              {{ Math.abs(row.priceTrend) }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="purchaseCount" label="采购次数" width="90" align="center" />
        <el-table-column prop="lastPurchaseTime" label="最近采购" width="120" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="handleViewTrend(row)">
              <el-icon><TrendCharts /></el-icon>
              查看趋势
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 价格趋势详情对话框 -->
    <el-dialog v-model="trendDialogVisible" :title="`${selectedItem?.itemName || ''} - 价格趋势`" width="900px" destroy-on-close>
      <div class="trend-detail">
        <div ref="detailChartRef" class="detail-chart"></div>
        <div class="price-history">
          <h4>历史价格记录</h4>
          <el-table :data="priceHistory" border size="small" max-height="300">
            <el-table-column prop="purchaseTime" label="采购日期" width="120" />
            <el-table-column prop="supplierName" label="供应商" min-width="150" />
            <el-table-column prop="price" label="采购单价" width="100">
              <template #default="{ row }">
                {{ formatMoney(row.price) }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="采购数量" width="100" align="center" />
            <el-table-column prop="totalAmount" label="采购金额" width="120">
              <template #default="{ row }">
                {{ formatMoney(row.totalAmount) }}
              </template>
            </el-table-column>
            <el-table-column prop="orderNo" label="采购单号" width="130" />
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { getHistoryPrice, getPriceTrend } from '@/api/sourcing'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const chartType = ref('line')
const trendDialogVisible = ref(false)
const selectedItem = ref(null)
const priceHistory = ref([])

const queryParams = reactive({
  itemCode: '',
  itemName: '',
  categoryId: null,
  dateRange: [],
  page: 1,
  pageSize: 10
})

const statsData = ref({
  itemCount: 0,
  avgDecrease: 0,
  maxIncrease: 0,
  purchaseCount: 0
})

const trendChartRef = ref(null)
const detailChartRef = ref(null)
let trendChart = null
let detailChart = null

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.dateRange && params.dateRange.length === 2) {
      params.startDate = params.dateRange[0]
      params.endDate = params.dateRange[1]
      delete params.dateRange
    }
    const res = await getHistoryPrice(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
    statsData.value = res.data?.stats || statsData.value
  } catch (error) {
    console.error('获取列表失败：', error)
    // 模拟数据
    tableData.value = [
      {
        itemCode: 'M001',
        itemName: '办公电脑',
        specification: 'i5/16G/512G',
        unit: '台',
        currentPrice: 4500,
        avgPrice: 4650,
        lowestPrice: 4200,
        highestPrice: 5200,
        priceTrend: -3.2,
        purchaseCount: 5,
        lastPurchaseTime: '2024-01-15'
      },
      {
        itemCode: 'M002',
        itemName: '显示器',
        specification: '24寸IPS',
        unit: '台',
        currentPrice: 1200,
        avgPrice: 1180,
        lowestPrice: 1050,
        highestPrice: 1350,
        priceTrend: 1.5,
        purchaseCount: 8,
        lastPurchaseTime: '2024-01-10'
      },
      {
        itemCode: 'M003',
        itemName: '打印机',
        specification: 'A4激光黑白',
        unit: '台',
        currentPrice: 2800,
        avgPrice: 2750,
        lowestPrice: 2500,
        highestPrice: 3200,
        priceTrend: 0,
        purchaseCount: 3,
        lastPurchaseTime: '2023-12-20'
      }
    ]
    statsData.value = {
      itemCount: 3,
      avgDecrease: 1.2,
      maxIncrease: 5.5,
      purchaseCount: 16
    }
    nextTick(() => {
      initTrendChart()
    })
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryParams.page = 1
  getList()
}

// 重置
const handleReset = () => {
  queryParams.itemCode = ''
  queryParams.itemName = ''
  queryParams.categoryId = null
  queryParams.dateRange = []
  handleSearch()
}

// 行点击
const handleRowClick = (row) => {
  handleViewTrend(row)
}

// 查看趋势
const handleViewTrend = async (row) => {
  selectedItem.value = row
  trendDialogVisible.value = true
  try {
    const res = await getPriceTrend(row.itemCode)
    priceHistory.value = res.data?.history || []
    nextTick(() => {
      initDetailChart(res.data?.trend || [])
    })
  } catch (error) {
    console.error('获取价格趋势失败：', error)
    // 模拟数据
    priceHistory.value = [
      { purchaseTime: '2023-07-15', supplierName: '供应商A', price: 4800, quantity: 10, totalAmount: 48000, orderNo: 'PO202307001' },
      { purchaseTime: '2023-09-20', supplierName: '供应商B', price: 4650, quantity: 5, totalAmount: 23250, orderNo: 'PO202309003' },
      { purchaseTime: '2023-11-10', supplierName: '供应商A', price: 4500, quantity: 8, totalAmount: 36000, orderNo: 'PO202311002' },
      { purchaseTime: '2024-01-15', supplierName: '供应商C', price: 4500, quantity: 10, totalAmount: 45000, orderNo: 'PO202401001' }
    ]
    nextTick(() => {
      initDetailChart([
        { month: '2023-07', price: 4800 },
        { month: '2023-08', price: 4750 },
        { month: '2023-09', price: 4650 },
        { month: '2023-10', price: 4600 },
        { month: '2023-11', price: 4500 },
        { month: '2023-12', price: 4500 },
        { month: '2024-01', price: 4500 }
      ])
    })
  }
}

// 初始化趋势图
const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: tableData.value.slice(0, 5).map(item => item.itemName),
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
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: tableData.value.slice(0, 5).map((item, index) => ({
      name: item.itemName,
      type: chartType.value,
      smooth: true,
      data: [
        item.avgPrice * (1 + (Math.random() - 0.5) * 0.1),
        item.avgPrice * (1 + (Math.random() - 0.5) * 0.1),
        item.avgPrice * (1 + (Math.random() - 0.5) * 0.1),
        item.avgPrice * (1 + (Math.random() - 0.5) * 0.1),
        item.avgPrice * (1 + (Math.random() - 0.5) * 0.1),
        item.currentPrice
      ],
      itemStyle: {
        color: ['#F0C041', '#52C41A', '#1890FF', '#FAAD14', '#FF4D4F'][index % 5]
      }
    }))
  }

  trendChart.setOption(option)
}

// 初始化详情图表
const initDetailChart = (trendData) => {
  if (!detailChartRef.value) return
  detailChart = echarts.init(detailChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>价格: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: trendData.map(item => item.month),
      axisLine: {
        lineStyle: {
          color: '#F0C041'
        }
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [
      {
        name: '价格',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: trendData.map(item => item.price),
        lineStyle: {
          color: '#F0C041',
          width: 3
        },
        itemStyle: {
          color: '#F0C041'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(240, 192, 65, 0.3)' },
            { offset: 1, color: 'rgba(240, 192, 65, 0.05)' }
          ])
        }
      }
    ]
  }

  detailChart.setOption(option)
}

// 格式化金额
const formatMoney = (value) => {
  if (value === null || value === undefined) return '¥0.00'
  return '¥' + Number(value).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 监听图表类型变化
watch(chartType, () => {
  initTrendChart()
})

// 窗口大小变化
const handleResize = () => {
  trendChart?.resize()
  detailChart?.resize()
}

onMounted(() => {
  getList()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  detailChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.history-price {
  .search-bar {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-bottom: 20px;
  }

  .stats-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    margin-bottom: 20px;

    .stat-card {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      text-align: center;
      border: 1px solid #F0F0F0;

      .stat-label {
        font-size: 13px;
        color: #7A7A7A;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 28px;
        font-weight: 700;
        color: #1A1A1A;

        &.trend-up {
          color: #FF4D4F;
        }

        &.trend-down {
          color: #52C41A;
        }
      }
    }
  }

  .chart-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 20px;
    border: 1px solid #F0F0F0;

    .chart-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      .chart-title {
        font-size: 15px;
        font-weight: 600;
        color: #1A1A1A;
      }
    }

    .chart-container {
      height: 300px;
    }
  }

  .price-table {
    .price-text {
      font-weight: 600;
      color: #1A1A1A;
    }

    .lowest-price {
      color: #52C41A;
      font-weight: 600;
    }

    .highest-price {
      color: #FF4D4F;
      font-weight: 600;
    }

    .trend {
      display: inline-flex;
      align-items: center;
      gap: 2px;
      font-size: 13px;
      font-weight: 600;

      &.trend-up {
        color: #FF4D4F;
      }

      &.trend-down {
        color: #52C41A;
      }

      &.trend-flat {
        color: #7A7A7A;
      }
    }
  }

  .pagination-wrapper {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }

  .trend-detail {
    .detail-chart {
      height: 300px;
      margin-bottom: 20px;
    }

    .price-history {
      h4 {
        font-size: 14px;
        font-weight: 600;
        color: #1A1A1A;
        margin-bottom: 12px;
      }
    }
  }
}

@media screen and (max-width: 1200px) {
  .history-price .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
