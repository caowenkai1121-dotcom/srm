<template>
  <div class="dashboard-container" v-loading="pageLoading">
    <!-- KPI 概览卡片 -->
    <div class="kpi-section">
      <div
        class="kpi-card"
        v-for="item in kpiCards"
        :key="item.title"
        @click="handleCardClick(item)"
      >
        <div class="kpi-card-inner">
          <div class="kpi-icon" :style="{ background: item.gradient }">
            <el-icon :size="24"><component :is="item.icon" /></el-icon>
          </div>
          <div class="kpi-content">
            <div class="kpi-label">{{ item.title }}</div>
            <div class="kpi-value">
              <template v-if="!loadingStates.overview">
                <span class="kpi-number" :class="{ 'shimmer-text': item.loading }">{{ item.value }}</span>
              </template>
              <div v-else class="kpi-skeleton"></div>
            </div>
            <div class="kpi-trend" :class="item.trend > 0 ? 'up' : 'down'">
              <el-icon :size="14"><component :is="item.trend > 0 ? 'Top' : 'Bottom'" /></el-icon>
              <span class="trend-value">{{ Math.abs(item.trend) }}%</span>
              <span class="trend-label">较上月</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-section">
      <div class="chart-card">
        <div class="chart-card-header">
          <div class="chart-title">
            <el-icon><PieChart /></el-icon>
            <span>供应商状态分布</span>
          </div>
          <el-button type="primary" link size="small" @click="refreshSupplierChart" :loading="loadingStates.supplierLevel">
            <el-icon><Refresh /></el-icon>刷新
          </el-button>
        </div>
        <div ref="supplierChartRef" class="chart-container" v-loading="loadingStates.supplierLevel"></div>
      </div>

      <div class="chart-card">
        <div class="chart-card-header">
          <div class="chart-title">
            <el-icon><TrendCharts /></el-icon>
            <span>采购趋势</span>
          </div>
          <el-radio-group v-model="chartPeriod" size="small" @change="handlePeriodChange">
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
            <el-radio-button label="year">本年</el-radio-button>
          </el-radio-group>
        </div>
        <div ref="purchaseChartRef" class="chart-container" v-loading="loadingStates.purchaseTrend"></div>
      </div>
    </div>

    <!-- 底部双栏 -->
    <div class="bottom-section">
      <!-- 供应商动态时间线 -->
      <div class="bottom-card">
        <div class="bottom-card-header">
          <div class="card-title">
            <el-icon><Clock /></el-icon>
            <span>最近供应商动态</span>
          </div>
          <el-button type="primary" link size="small">查看全部</el-button>
        </div>
        <div class="timeline-wrapper">
          <div class="timeline-item" v-for="(item, idx) in timelineItems" :key="idx">
            <div class="timeline-dot" :class="item.level"></div>
            <div class="timeline-content">
              <div class="timeline-title">{{ item.title }}</div>
              <div class="timeline-desc">{{ item.description }}</div>
              <div class="timeline-time">{{ item.time }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 待办事项列表 -->
      <div class="bottom-card">
        <div class="bottom-card-header">
          <div class="card-title">
            <el-icon><Bell /></el-icon>
            <span>待办事项</span>
          </div>
          <el-badge :value="todoList.length" type="danger" />
        </div>
        <el-scrollbar height="300px">
          <div class="todo-list">
            <div
              class="todo-item"
              v-for="(item, idx) in todoList"
              :key="idx"
              @click="handleTodo(item)"
            >
              <div class="todo-left">
                <el-tag :type="getTodoTagType(item.type)" size="small" effect="light">{{ item.type }}</el-tag>
                <span class="todo-text">{{ item.content }}</span>
              </div>
              <span class="todo-time">{{ item.time }}</span>
            </div>
            <div v-if="todoList.length === 0" class="todo-empty">暂无待办事项</div>
          </div>
        </el-scrollbar>
      </div>
    </div>

    <!-- 全局刷新 -->
    <el-button
      class="refresh-fab"
      type="primary"
      circle
      :loading="isRefreshing"
      @click="refreshAllData"
    >
      <el-icon v-if="!isRefreshing" :size="20"><Refresh /></el-icon>
    </el-button>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getOverview, getSupplierRanking, getTodoList, getSupplierLevelDistribution } from '@/api/dashboard'
import { getPurchaseTrend } from '@/api/analysis'

const router = useRouter()

const pageLoading = ref(true)
const isRefreshing = ref(false)
const loadingStates = reactive({
  overview: false,
  purchaseTrend: false,
  supplierLevel: false
})

const purchaseChartRef = ref()
const supplierChartRef = ref()
let purchaseChart = null
let supplierChart = null

const chartPeriod = ref('month')

const kpiCards = reactive([
  {
    title: '供应商总数',
    value: '0',
    icon: 'OfficeBuilding',
    gradient: 'linear-gradient(135deg, #2563EB 0%, #3B82F6 100%)',
    trend: 5.2,
    path: '/supplier/archive'
  },
  {
    title: '活跃招标',
    value: '0',
    icon: 'Tickets',
    gradient: 'linear-gradient(135deg, #10B981 0%, #34D399 100%)',
    trend: 8.1,
    path: '/bidding/announcement'
  },
  {
    title: '待审批合同',
    value: '0',
    icon: 'DocumentChecked',
    gradient: 'linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%)',
    trend: -3.5,
    path: '/purchase/contract'
  },
  {
    title: '本月采购额',
    value: '¥0',
    icon: 'Money',
    gradient: 'linear-gradient(135deg, #6366F1 0%, #818CF8 100%)',
    trend: 12.5,
    path: '/analysis/purchase'
  }
])

const todoList = ref([])
const timelineItems = ref([
  { title: '华鑫科技', description: '完成供应商资质年审', time: '10分钟前', level: 'success' },
  { title: '明达电子', description: '提交了新的报价方案', time: '30分钟前', level: 'info' },
  { title: '永固五金', description: '合同即将到期，需要续签', time: '1小时前', level: 'warning' },
  { title: '中联物流', description: '物流绩效评分更新', time: '2小时前', level: 'info' },
  { title: '耀华塑胶', description: '产品质检报告已生成', time: '3小时前', level: 'success' }
])

const formatMoney = (val) => {
  if (!val) return '¥0'
  const num = Number(val)
  if (num >= 100000000) return '¥' + (num / 100000000).toFixed(2) + '亿'
  if (num >= 10000) return '¥' + (num / 10000).toFixed(2) + '万'
  return '¥' + num.toLocaleString()
}

const getTodoTagType = (type) => {
  const map = { '审批': 'warning', '订单': '', '客诉': 'danger', '合同': 'success' }
  return map[type] || 'info'
}

// KPI 数据
const fetchOverview = async () => {
  loadingStates.overview = true
  try {
    const res = await getOverview()
    if (res.data) {
      kpiCards[0].value = res.data.totalSuppliers || '0'
      kpiCards[1].value = res.data.activeBiddings || res.data.pendingOrders || '0'
      kpiCards[2].value = res.data.pendingContracts || res.data.pendingComplaints || '0'
      kpiCards[3].value = formatMoney(res.data.monthlyAmount || 0)
    }
  } catch (e) {
    console.error('获取概览数据失败：', e)
  } finally {
    loadingStates.overview = false
  }
}

// 待办事项
const fetchTodoList = async () => {
  try {
    const res = await getTodoList()
    todoList.value = res.data || []
  } catch (e) {
    console.error('获取待办事项失败：', e)
  }
}

// 供应商等级图表
const fetchSupplierLevel = async () => {
  loadingStates.supplierLevel = true
  try {
    const res = await getSupplierLevelDistribution()
    if (!supplierChartRef.value) return
    if (!supplierChart) supplierChart = echarts.init(supplierChartRef.value)

    const colors = ['#2563EB', '#10B981', '#F59E0B', '#EF4444']
    let data = [
      { value: 0, name: '战略供应商' },
      { value: 0, name: '核心供应商' },
      { value: 0, name: '一般供应商' },
      { value: 0, name: '受限供应商' }
    ]

    if (res.data?.length) {
      data = res.data.map((item, i) => ({
        value: item.count || 0,
        name: item.level_name || item.name || '',
        itemStyle: { color: colors[i] }
      }))
    }

    supplierChart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}家 ({d}%)',
        backgroundColor: 'var(--bg-card)',
        borderColor: 'var(--border-color)',
        textStyle: { color: 'var(--color-text-primary)', fontSize: 13 }
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        itemWidth: 10,
        itemHeight: 10,
        itemGap: 16,
        textStyle: { color: 'var(--color-text-secondary)', fontSize: 12 }
      },
      series: [{
        type: 'pie',
        radius: ['50%', '75%'],
        center: ['38%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 6, borderColor: 'var(--bg-card)', borderWidth: 3 },
        label: { show: false },
        emphasis: {
          scaleSize: 8,
          label: { show: true, fontSize: 14, fontWeight: 600 },
          itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0,0,0,0.15)' }
        },
        data,
        animationType: 'scale',
        animationEasing: 'elasticOut'
      }]
    })
  } catch (e) {
    console.error('获取供应商等级分布失败：', e)
  } finally {
    loadingStates.supplierLevel = false
  }
}

// 采购趋势图表
const fetchPurchaseTrend = async () => {
  loadingStates.purchaseTrend = true
  try {
    const periodMap = { week: 1, month: 1, year: 3 }
    const res = await getPurchaseTrend({ periodType: periodMap[chartPeriod.value] || 1, periods: 12 })
    if (!purchaseChartRef.value) return
    if (!purchaseChart) purchaseChart = echarts.init(purchaseChartRef.value)

    const trendData = Array.isArray(res.data) ? res.data : (res.data?.trendData || res.data?.list || [])
    const months = trendData.map(d => (d.period || d.month || '').length > 5 ? (d.period || d.month || '').substring(5) + '月' : (d.period || d.month || ''))
    const amounts = trendData.map(d => d.total_amount || d.totalAmount || 0)
    const hasData = amounts.length > 0

    purchaseChart.setOption({
      tooltip: {
        trigger: 'axis',
        formatter: (params) => `${params[0].name}<br/>采购金额: ${formatMoney(params[0].value)}`
      },
      grid: { left: '3%', right: '4%', bottom: '0%', top: '8%', containLabel: true },
      xAxis: {
        type: 'category',
        data: hasData ? months : ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月'],
        axisLine: { lineStyle: { color: 'var(--border-color)' } },
        axisLabel: { color: 'var(--color-text-secondary)', fontSize: 11 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: 'var(--border-color-light)', type: 'dashed' } },
        axisLabel: {
          color: 'var(--color-text-secondary)', fontSize: 11,
          formatter: (v) => v >= 10000 ? (v / 10000).toFixed(1) + 'w' : v
        }
      },
      series: [{
        data: hasData ? amounts : new Array(12).fill(0),
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 3, color: '#2563EB' },
        itemStyle: { color: '#2563EB', borderColor: '#fff', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(37, 99, 235, 0.2)' },
            { offset: 1, color: 'rgba(37, 99, 235, 0.02)' }
          ])
        }
      }]
    })
  } catch (e) {
    console.error('获取采购趋势失败：', e)
  } finally {
    loadingStates.purchaseTrend = false
  }
}

const handlePeriodChange = () => fetchPurchaseTrend()
const refreshSupplierChart = () => fetchSupplierLevel()

const handleCardClick = (item) => {
  if (item.path) router.push(item.path)
}

const handleTodo = (row) => {
  if (row.action) router.push(row.action)
}

const refreshAllData = async () => {
  isRefreshing.value = true
  try {
    await Promise.all([fetchOverview(), fetchPurchaseTrend(), fetchSupplierLevel(), fetchTodoList()])
    ElMessage.success('数据刷新成功')
  } catch {
    ElMessage.error('部分数据刷新失败')
  } finally {
    isRefreshing.value = false
  }
}

const handleResize = () => {
  purchaseChart?.resize()
  supplierChart?.resize()
}

onMounted(async () => {
  try {
    await Promise.all([fetchOverview(), fetchPurchaseTrend(), fetchSupplierLevel(), fetchTodoList()])
  } finally {
    pageLoading.value = false
  }
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  purchaseChart?.dispose()
  supplierChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 24px;
  min-height: 100%;
  position: relative;
  animation: fadeIn 0.4s ease;
}

// ========================================
// KPI 卡片
// ========================================
.kpi-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;

  .kpi-card {
    background: var(--bg-card);
    border-radius: var(--border-radius-lg);
    padding: 24px;
    cursor: pointer;
    border: 1px solid var(--border-color-light);
    box-shadow: var(--shadow-card);
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

    &:hover {
      transform: translateY(-4px);
      box-shadow: var(--shadow-card-hover);
    }

    .kpi-card-inner {
      display: flex;
      align-items: flex-start;
      gap: 16px;
    }

    .kpi-icon {
      width: 52px;
      height: 52px;
      border-radius: var(--border-radius-md);
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
      transition: transform 0.3s ease;
    }

    &:hover .kpi-icon {
      transform: scale(1.08) rotate(-3deg);
    }

    .kpi-content {
      flex: 1;
      min-width: 0;

      .kpi-label {
        font-size: var(--font-size-sm);
        color: var(--color-text-secondary);
        margin-bottom: 8px;
        font-weight: 500;
      }

      .kpi-value {
        margin-bottom: 8px;
      }

      .kpi-number {
        font-size: var(--font-size-3xl);
        font-weight: 700;
        color: var(--color-text-primary);
        line-height: 1.2;
      }

      .kpi-skeleton {
        height: 32px;
        border-radius: 6px;
        background: linear-gradient(90deg, var(--bg-hover) 25%, var(--border-color-light) 50%, var(--bg-hover) 75%);
        background-size: 200% 100%;
        animation: shimmer 1.5s infinite;
        width: 80%;
      }

      .kpi-trend {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: var(--font-size-sm);

        &.up { color: var(--color-success); }
        &.down { color: var(--color-danger); }

        .trend-label {
          color: var(--color-text-placeholder);
          margin-left: 4px;
        }
      }
    }
  }
}

// ========================================
// 图表区域
// ========================================
.chart-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;

  .chart-card {
    background: var(--bg-card);
    border-radius: var(--border-radius-lg);
    padding: 24px;
    box-shadow: var(--shadow-card);
    border: 1px solid var(--border-color-light);
    transition: all 0.3s ease;

    &:hover { box-shadow: var(--shadow-card-hover); }

    .chart-card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      .chart-title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: var(--font-size-lg);
        font-weight: 600;
        color: var(--color-text-primary);

        .el-icon { color: var(--color-primary); font-size: 20px; }
      }
    }

    .chart-container {
      height: 300px;
    }
  }
}

// ========================================
// 底部双栏
// ========================================
.bottom-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;

  .bottom-card {
    background: var(--bg-card);
    border-radius: var(--border-radius-lg);
    padding: 24px;
    box-shadow: var(--shadow-card);
    border: 1px solid var(--border-color-light);

    .bottom-card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding-bottom: 16px;
      border-bottom: 1px solid var(--border-color-light);

      .card-title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: var(--font-size-lg);
        font-weight: 600;
        color: var(--color-text-primary);

        .el-icon { color: var(--color-primary); font-size: 18px; }
      }
    }
  }
}

// 时间线
.timeline-wrapper {
  padding-left: 8px;

  .timeline-item {
    display: flex;
    gap: 14px;
    padding-bottom: 16px;
    position: relative;

    &:not(:last-child)::after {
      content: '';
      position: absolute;
      left: 5px;
      top: 14px;
      bottom: 0;
      width: 2px;
      background: var(--border-color-light);
    }

    .timeline-dot {
      width: 12px;
      height: 12px;
      border-radius: 50%;
      margin-top: 4px;
      flex-shrink: 0;

      &.success { background: var(--color-success); }
      &.info { background: var(--color-primary); }
      &.warning { background: var(--color-warning); }
    }

    .timeline-content {
      flex: 1;
      min-width: 0;

      .timeline-title {
        font-size: var(--font-size-base);
        font-weight: 600;
        color: var(--color-text-primary);
        margin-bottom: 2px;
      }

      .timeline-desc {
        font-size: var(--font-size-sm);
        color: var(--color-text-secondary);
        margin-bottom: 4px;
      }

      .timeline-time {
        font-size: var(--font-size-xs);
        color: var(--color-text-placeholder);
      }
    }
  }
}

// 待办列表
.todo-list {
  .todo-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid var(--border-color-light);
    cursor: pointer;
    transition: background 0.2s ease;

    &:hover { background: var(--bg-hover); margin: 0 -16px; padding: 12px 16px; border-radius: 6px; }

    .todo-left {
      display: flex;
      align-items: center;
      gap: 10px;
      flex: 1;
      min-width: 0;

      .todo-text {
        font-size: var(--font-size-base);
        color: var(--color-text-primary);
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }

    .todo-time {
      font-size: var(--font-size-xs);
      color: var(--color-text-placeholder);
      flex-shrink: 0;
      margin-left: 12px;
    }
  }

  .todo-empty {
    text-align: center;
    padding: 40px 0;
    color: var(--color-text-placeholder);
    font-size: var(--font-size-sm);
  }
}

// FAB
.refresh-fab {
  position: fixed;
  right: 24px;
  bottom: 24px;
  width: 48px;
  height: 48px;
  background: var(--primary-gradient);
  border: none;
  box-shadow: var(--shadow-primary);
  transition: all 0.3s ease;
  z-index: 1000;

  &:hover {
    transform: scale(1.1);
    box-shadow: 0 6px 24px rgba(37, 99, 235, 0.5);
  }
}

// 骨架屏动画
@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

// 响应式
@media screen and (max-width: 1400px) {
  .kpi-section { grid-template-columns: repeat(2, 1fr); }
}

@media screen and (max-width: 992px) {
  .chart-section { grid-template-columns: 1fr; }
  .bottom-section { grid-template-columns: 1fr; }
}

@media screen and (max-width: 768px) {
  .dashboard-container { padding: 16px; }
  .kpi-section { grid-template-columns: 1fr; }
  .refresh-fab { right: 16px; bottom: 16px; }
}
</style>
