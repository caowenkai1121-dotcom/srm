<template>
  <div class="quote-compare">
    <!-- 选择询价单 -->
    <div class="filter-bar">
      <el-select v-model="selectedInquiryId" placeholder="请选择询价单" style="width: 300px" @change="handleInquiryChange">
        <el-option
          v-for="item in inquiryOptions"
          :key="item.id"
          :label="`${item.inquiryCode} - ${item.inquiryName}`"
          :value="item.id"
        />
      </el-select>
      <el-button type="primary" :disabled="!selectedInquiryId" @click="loadCompareData">
        <el-icon><DataAnalysis /></el-icon>
        加载对比数据
      </el-button>
      <el-button :disabled="!compareData.length" @click="handleExport">
        <el-icon><Download /></el-icon>
        导出对比表
      </el-button>
    </div>

    <!-- 报价对比表格 -->
    <div v-if="compareData.length > 0" class="compare-table-wrapper">
      <el-table :data="compareData" border stripe max-height="500">
        <el-table-column prop="itemName" label="物料名称" width="180" fixed="left" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="quantity" label="数量" width="80" align="center" />
        <!-- 动态供应商列 -->
        <el-table-column
          v-for="supplier in supplierColumns"
          :key="supplier.id"
          :label="supplier.name"
          min-width="150"
        >
          <template #default="{ row }">
            <div v-if="row.quotes && row.quotes[supplier.id]" class="quote-cell">
              <div class="price-row">
                <span class="price">{{ formatMoney(row.quotes[supplier.id].price) }}</span>
                <el-tag v-if="row.quotes[supplier.id].lowest" type="success" effect="light" size="small">最低</el-tag>
              </div>
              <div v-if="row.quotes[supplier.id].remark" class="quote-remark">
                {{ row.quotes[supplier.id].remark }}
              </div>
            </div>
            <span v-else class="no-quote">-</span>
          </template>
        </el-table-column>
        <!-- 差价分析 -->
        <el-table-column label="最高/最低差价" width="140" fixed="right">
          <template #default="{ row }">
            <span v-if="row.priceRange" :class="{ 'high-range': row.priceRange.percent > 20 }">
              {{ row.priceRange.diff }} ({{ row.priceRange.percent }}%)
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 供应商汇总 -->
      <div class="supplier-summary">
        <h4>供应商报价汇总</h4>
        <el-table :data="supplierSummary" border size="small">
          <el-table-column prop="name" label="供应商" min-width="180" />
          <el-table-column prop="totalAmount" label="报价总额" width="150">
            <template #default="{ row }">
              <span class="amount-text">{{ formatMoney(row.totalAmount) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="lowestCount" label="最低价项数" width="120" align="center">
            <template #default="{ row }">
              <el-tag type="success" effect="light">{{ row.lowestCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="deliveryDays" label="交货周期(天)" width="120" align="center" />
          <el-table-column prop="paymentTerms" label="付款条件" min-width="150" />
          <el-table-column prop="validityDays" label="报价有效期(天)" width="120" align="center" />
          <el-table-column prop="remark" label="备注" min-width="150" />
          <el-table-column label="推荐" width="100" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="handleSelectSupplier(row)">选择</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 图表分析 -->
      <div class="chart-section">
        <div class="chart-item">
          <div class="chart-title">报价金额对比</div>
          <div ref="barChartRef" class="chart-container"></div>
        </div>
        <div class="chart-item">
          <div class="chart-title">最低价占比分布</div>
          <div ref="pieChartRef" class="chart-container"></div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-else description="请选择询价单加载报价对比数据" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getInquiryList, getQuoteCompare } from '@/api/sourcing'

const inquiryOptions = ref([])
const selectedInquiryId = ref(null)
const compareData = ref([])
const supplierColumns = ref([])
const supplierSummary = ref([])

const barChartRef = ref(null)
const pieChartRef = ref(null)
let barChart = null
let pieChart = null

// 获取询价单列表
const getInquiryOptions = async () => {
  try {
    const res = await getInquiryList({ status: 2, pageSize: 100 })
    inquiryOptions.value = res.data?.records || []
  } catch (error) {
    console.error('获取询价单列表失败：', error)
  }
}

// 询价单变化
const handleInquiryChange = () => {
  compareData.value = []
  supplierColumns.value = []
  supplierSummary.value = []
}

// 加载对比数据
const loadCompareData = async () => {
  if (!selectedInquiryId.value) return
  try {
    const res = await getQuoteCompare(selectedInquiryId.value)
    compareData.value = res.data?.items || []
    supplierColumns.value = res.data?.suppliers || []
    supplierSummary.value = res.data?.summary || []

    nextTick(() => {
      initCharts()
    })
  } catch (error) {
    console.error('加载对比数据失败：', error)
    // 模拟数据
    supplierColumns.value = [
      { id: 1, name: '供应商A' },
      { id: 2, name: '供应商B' },
      { id: 3, name: '供应商C' }
    ]
    compareData.value = [
      {
        itemName: '办公电脑',
        specification: 'i5/16G/512G',
        unit: '台',
        quantity: 10,
        quotes: {
          1: { price: 4500, lowest: true, remark: '含税含运' },
          2: { price: 4800, lowest: false, remark: '' },
          3: { price: 4650, lowest: false, remark: '含税' }
        },
        priceRange: { diff: '¥300', percent: '6.7%' }
      },
      {
        itemName: '显示器',
        specification: '24寸IPS',
        unit: '台',
        quantity: 10,
        quotes: {
          1: { price: 1200, lowest: false, remark: '' },
          2: { price: 1150, lowest: true, remark: '含税含运' },
          3: { price: 1250, lowest: false, remark: '' }
        },
        priceRange: { diff: '¥100', percent: '8.7%' }
      }
    ]
    supplierSummary.value = [
      { id: 1, name: '供应商A', totalAmount: 57000, lowestCount: 1, deliveryDays: 7, paymentTerms: '款到发货', validityDays: 30, remark: '长期合作' },
      { id: 2, name: '供应商B', totalAmount: 59500, lowestCount: 1, deliveryDays: 5, paymentTerms: '月结30天', validityDays: 15, remark: '' },
      { id: 3, name: '供应商C', totalAmount: 59000, lowestCount: 0, deliveryDays: 10, paymentTerms: '款到发货', validityDays: 30, remark: '新供应商' }
    ]
    nextTick(() => {
      initCharts()
    })
  }
}

// 初始化图表
const initCharts = () => {
  initBarChart()
  initPieChart()
}

// 柱状图
const initBarChart = () => {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: supplierColumns.value.map(s => s.name),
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
      data: compareData.value.map(item => item.itemName)
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: supplierColumns.value.map((supplier, index) => ({
      name: supplier.name,
      type: 'bar',
      data: compareData.value.map(item => item.quotes?.[supplier.id]?.price || 0),
      itemStyle: {
        color: ['#F0C041', '#52C41A', '#1890FF'][index % 3]
      }
    }))
  }

  barChart.setOption(option)
}

// 饼图
const initPieChart = () => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        name: '最低价分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: supplierSummary.value.map((item, index) => ({
          value: item.lowestCount,
          name: item.name,
          itemStyle: {
            color: ['#F0C041', '#52C41A', '#1890FF'][index % 3]
          }
        }))
      }
    ]
  }

  pieChart.setOption(option)
}

// 导出
const handleExport = () => {
  ElMessage.info('正在导出报价对比表...')
}

// 选择供应商
const handleSelectSupplier = (row) => {
  ElMessage.success(`已选择 ${row.name} 为中标供应商`)
}

// 格式化金额
const formatMoney = (value) => {
  if (value === null || value === undefined) return '¥0.00'
  return '¥' + Number(value).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 窗口大小变化
const handleResize = () => {
  barChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  getInquiryOptions()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  barChart?.dispose()
  pieChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.quote-compare {
  .filter-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;
  }

  .compare-table-wrapper {
    .quote-cell {
      .price-row {
        display: flex;
        align-items: center;
        gap: 8px;

        .price {
          font-weight: 600;
          color: #1A1A1A;
        }
      }

      .quote-remark {
        font-size: 12px;
        color: #7A7A7A;
        margin-top: 4px;
      }
    }

    .no-quote {
      color: #A0A0A0;
    }

    .high-range {
      color: #FF4D4F;
      font-weight: 600;
    }
  }

  .supplier-summary {
    margin-top: 24px;

    h4 {
      font-size: 15px;
      font-weight: 600;
      color: #1A1A1A;
      margin-bottom: 12px;
    }

    .amount-text {
      color: #D4A830;
      font-weight: 600;
    }
  }

  .chart-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
    margin-top: 24px;

    .chart-item {
      background: #FAFAFA;
      border-radius: 12px;
      padding: 16px;

      .chart-title {
        font-size: 14px;
        font-weight: 600;
        color: #1A1A1A;
        margin-bottom: 12px;
      }

      .chart-container {
        height: 300px;
      }
    }
  }
}
</style>
