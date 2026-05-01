<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="对账单号">
          <el-input v-model="queryParams.reconciliationNo" placeholder="请输入对账单号" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="对账月份">
          <el-date-picker v-model="queryParams.reconciliationMonth" type="month" placeholder="请选择月份" value-format="YYYY-MM" />
        </el-form-item>
        <el-form-item label="对账状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="有异议" :value="3" />
            <el-option label="已结算" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card total">
          <div class="stat-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(statistics.totalAmount) }}</div>
            <div class="stat-label">对账总金额</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card confirmed">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(statistics.confirmedAmount) }}</div>
            <div class="stat-label">已确认金额</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card pending">
          <div class="stat-icon">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.pendingCount || 0 }}</div>
            <div class="stat-label">待确认对账单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card dispute">
          <div class="stat-icon">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.disputeCount || 0 }}</div>
            <div class="stat-label">有异议对账单</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>对账趋势分析</span>
              <el-radio-group v-model="trendPeriod" size="small" @change="loadTrendChart">
                <el-radio-button label="month">近6月</el-radio-button>
                <el-radio-button label="quarter">近4季度</el-radio-button>
                <el-radio-button label="year">近3年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>状态分布</span>
            </div>
          </template>
          <div ref="statusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>对账单列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleCreate">生成对账单</el-button>
            <el-button @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe show-summary :summary-method="getSummary">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="reconciliationNo" label="对账单号" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.reconciliationNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="reconciliationMonth" label="对账月份" min-width="100" />
        <el-table-column prop="totalAmount" label="对账金额" min-width="120">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.totalAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已付金额" min-width="120">
          <template #default="{ row }">
            <span class="amount-paid">¥{{ row.paidAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="unpaidAmount" label="未付金额" min-width="120">
          <template #default="{ row }">
            <span :class="row.unpaidAmount > 0 ? 'amount-unpaid' : ''">¥{{ row.unpaidAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="differenceAmount" label="差异金额" min-width="110">
          <template #default="{ row }">
            <span v-if="row.differenceAmount && row.differenceAmount !== 0" class="amount-diff">
              ¥{{ row.differenceAmount?.toFixed(2) }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="80" align="center" />
        <el-table-column prop="statusName" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" effect="light">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">详情</el-button>
              <el-button v-if="row.status === 1" type="success" link @click="handleConfirm(row)">确认</el-button>
              <el-button v-if="row.status === 1" type="warning" link @click="handleDispute(row)">异议</el-button>
              <el-button v-if="row.differenceAmount && row.differenceAmount !== 0" type="info" link @click="handleDifference(row)">差异处理</el-button>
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

    <!-- 生成对账单对话框 -->
    <el-dialog v-model="createVisible" title="生成对账单" width="600px" destroy-on-close>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="createForm.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
            <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="对账月份" prop="reconciliationMonth">
          <el-date-picker v-model="createForm.reconciliationMonth" type="month" placeholder="请选择月份" value-format="YYYY-MM" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="createLoading" @click="submitCreate">生成</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="对账单详情" width="1100px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="对账单号">{{ detailData.reconciliationNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="对账月份">{{ detailData.reconciliationMonth }}</el-descriptions-item>
        <el-descriptions-item label="对账金额">
          <span class="amount-text">¥{{ detailData.totalAmount?.toFixed(2) || '0.00' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="已付金额">
          <span class="amount-paid">¥{{ detailData.paidAmount?.toFixed(2) || '0.00' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="未付金额">
          <span class="amount-unpaid">¥{{ detailData.unpaidAmount?.toFixed(2) || '0.00' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="差异金额">
          <span v-if="detailData.differenceAmount && detailData.differenceAmount !== 0" class="amount-diff">
            ¥{{ detailData.differenceAmount?.toFixed(2) }}
          </span>
          <span v-else>无差异</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(detailData.status)" effect="light">{{ detailData.statusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单数">{{ detailData.orderCount || 0 }} 笔</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="确认时间">{{ detailData.confirmTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="确认人">{{ detailData.confirmPerson || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">
        <el-icon><Document /></el-icon>
        订单明细
      </el-divider>
      <el-table :data="detailData.orderList || []" border size="small" max-height="300">
        <el-table-column prop="orderCode" label="订单号" width="150" />
        <el-table-column prop="materialName" label="物料名称" min-width="150" />
        <el-table-column prop="quantity" label="数量" width="100" align="right" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="unitPrice" label="单价" width="120" align="right">
          <template #default="{ row }">¥{{ row.unitPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.amount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="deliveryTime" label="交货日期" width="120" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>

      <!-- 关联发票 -->
      <el-divider content-position="left">
        <el-icon><Tickets /></el-icon>
        关联发票
      </el-divider>
      <el-table :data="detailData.invoiceList || []" border size="small" max-height="200">
        <el-table-column prop="invoiceNo" label="发票号码" width="180" />
        <el-table-column prop="invoiceTypeName" label="发票类型" width="130" />
        <el-table-column prop="invoiceAmount" label="发票金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.invoiceAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="taxAmount" label="税额" width="100" align="right">
          <template #default="{ row }">¥{{ row.taxAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="invoiceDate" label="开票日期" width="120" />
        <el-table-column prop="auditStatusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getInvoiceTagType(row.auditStatus)" size="small" effect="light">
              {{ row.auditStatusName }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 异议对话框 -->
    <el-dialog v-model="disputeVisible" title="提出异议" width="550px" destroy-on-close>
      <el-form ref="disputeFormRef" :model="disputeForm" :rules="disputeRules" label-width="100px">
        <el-form-item label="异议类型" prop="disputeType">
          <el-select v-model="disputeForm.disputeType" placeholder="请选择异议类型" style="width: 100%">
            <el-option label="金额不符" :value="1" />
            <el-option label="订单遗漏" :value="2" />
            <el-option label="价格异议" :value="3" />
            <el-option label="其他问题" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="异议金额" v-if="disputeForm.disputeType === 1 || disputeForm.disputeType === 3">
          <el-input-number v-model="disputeForm.disputeAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="异议内容" prop="disputeContent">
          <el-input v-model="disputeForm.disputeContent" type="textarea" :rows="4" placeholder="请详细描述异议内容" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            action="#"
            :auto-upload="false"
            :limit="3"
            accept=".pdf,.jpg,.jpeg,.png"
          >
            <el-button type="primary">上传附件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持PDF、JPG、PNG格式，最多3个文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="disputeVisible = false">取消</el-button>
        <el-button type="primary" :loading="disputeLoading" @click="submitDispute">提交异议</el-button>
      </template>
    </el-dialog>

    <!-- 差异处理对话框 -->
    <el-dialog v-model="differenceVisible" title="对账差异处理" width="700px" destroy-on-close>
      <el-alert type="warning" :closable="false" style="margin-bottom: 20px;">
        <template #title>
          <span>检测到差异金额：<strong>¥{{ differenceData.differenceAmount?.toFixed(2) || '0.00' }}</strong></span>
        </template>
      </el-alert>
      <el-form ref="differenceFormRef" :model="differenceForm" :rules="differenceRules" label-width="100px">
        <el-form-item label="处理方式" prop="handleType">
          <el-radio-group v-model="differenceForm.handleType">
            <el-radio :label="1">调整对账金额</el-radio>
            <el-radio :label="2">标记为争议项</el-radio>
            <el-radio :label="3">挂账处理</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="调整金额" v-if="differenceForm.handleType === 1" prop="adjustAmount">
          <el-input-number v-model="differenceForm.adjustAmount" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="处理说明" prop="handleRemark">
          <el-input v-model="differenceForm.handleRemark" type="textarea" :rows="4" placeholder="请输入处理说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="differenceVisible = false">取消</el-button>
        <el-button type="primary" :loading="differenceLoading" @click="submitDifference">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  getReconciliationList,
  getReconciliationDetail,
  confirmReconciliation,
  createReconciliation,
  submitDispute as submitDisputeApi,
  handleDifference as handleDifferenceApi,
  getReconciliationStatistics
} from '@/api/finance'
import { getSupplierList } from '@/api/supplier'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])
const statistics = ref({})
const trendPeriod = ref('month')

const queryParams = reactive({
  reconciliationNo: '',
  supplierName: '',
  reconciliationMonth: null,
  status: null,
  page: 1,
  pageSize: 10
})

// 图表
const trendChartRef = ref()
const statusChartRef = ref()
let trendChart = null
let statusChart = null

// 生成对账单
const createVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref()
const createForm = reactive({
  supplierId: null,
  reconciliationMonth: null,
  remark: ''
})

const createRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  reconciliationMonth: [{ required: true, message: '请选择对账月份', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 异议
const disputeVisible = ref(false)
const disputeLoading = ref(false)
const disputeFormRef = ref()
const disputeForm = reactive({
  id: null,
  disputeType: null,
  disputeAmount: 0,
  disputeContent: ''
})

const disputeRules = {
  disputeType: [{ required: true, message: '请选择异议类型', trigger: 'change' }],
  disputeContent: [{ required: true, message: '请输入异议内容', trigger: 'blur' }]
}

// 差异处理
const differenceVisible = ref(false)
const differenceLoading = ref(false)
const differenceData = ref({})
const differenceFormRef = ref()
const differenceForm = reactive({
  id: null,
  handleType: 1,
  adjustAmount: 0,
  handleRemark: ''
})

const differenceRules = {
  handleType: [{ required: true, message: '请选择处理方式', trigger: 'change' }],
  adjustAmount: [{ required: true, message: '请输入调整金额', trigger: 'blur' }],
  handleRemark: [{ required: true, message: '请输入处理说明', trigger: 'blur' }]
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getReconciliationList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    statistics.value = res.data?.statistics || {}
    // 更新图表
    nextTick(() => {
      initStatusChart()
    })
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
    supplierList.value = res.data?.list || []
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

// 格式化金额
const formatMoney = (value) => {
  if (!value) return '0.00'
  return value.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 初始化趋势图表
const initTrendChart = () => {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    const months = []
    const now = new Date()
    for (let i = 5; i >= 0; i--) {
      const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
      months.push(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`)
    }

    const option = {
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.96)',
        borderColor: '#EBEBEB',
        borderWidth: 1,
        padding: [12, 16],
        textStyle: { color: '#1A1A1A', fontSize: 13 },
        formatter: (params) => {
          let result = `<div style="font-weight:600;margin-bottom:8px;">${params[0].axisValue}</div>`
          params.forEach(item => {
            result += `<div style="display:flex;align-items:center;gap:8px;margin:4px 0;">
              <span style="display:inline-block;width:10px;height:10px;border-radius:50%;background:${item.color};"></span>
              <span>${item.seriesName}: ¥${item.value?.toLocaleString() || 0}</span>
            </div>`
          })
          return result
        }
      },
      legend: {
        data: ['对账金额', '已确认金额'],
        top: 0,
        right: 0,
        textStyle: { color: '#666' }
      },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: months.map(m => m.substring(5) + '月'),
        axisLine: { lineStyle: { color: '#EBEBEB' } },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        name: '金额(元)',
        nameTextStyle: { color: '#7A7A7A', fontSize: 12 },
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
      },
      series: [
        {
          name: '对账金额',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 3, color: '#F0C041' },
          itemStyle: { color: '#F0C041', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(240, 192, 65, 0.2)' },
              { offset: 1, color: 'rgba(240, 192, 65, 0.02)' }
            ])
          },
          data: [0, 0, 0, 0, 0, 0]
        },
        {
          name: '已确认金额',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 3, color: '#67C23A' },
          itemStyle: { color: '#67C23A', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.2)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.02)' }
            ])
          },
          data: [0, 0, 0, 0, 0, 0]
        }
      ]
    }
    trendChart.setOption(option)
  }
}

// 加载趋势图表数据
const loadTrendChart = () => {
  // 模拟数据，实际应从API获取
  if (trendChart) {
    const data1 = [125000, 138000, 142000, 156000, 168000, 175000]
    const data2 = [120000, 135000, 140000, 155000, 165000, 170000]
    trendChart.setOption({
      series: [
        { data: data1 },
        { data: data2 }
      ]
    })
  }
}

// 初始化状态分布图表
const initStatusChart = () => {
  if (statusChartRef.value) {
    statusChart = echarts.init(statusChartRef.value)
    const statusData = [
      { value: statistics.value.pendingCount || 0, name: '待确认', itemStyle: { color: '#E6A23C' } },
      { value: statistics.value.confirmedCount || 0, name: '已确认', itemStyle: { color: '#67C23A' } },
      { value: statistics.value.disputeCount || 0, name: '有异议', itemStyle: { color: '#F56C6C' } },
      { value: statistics.value.settledCount || 0, name: '已结算', itemStyle: { color: '#909399' } }
    ]

    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}笔 ({d}%)',
        backgroundColor: 'rgba(255, 255, 255, 0.96)',
        borderColor: '#EBEBEB',
        borderWidth: 1,
        padding: [12, 16],
        textStyle: { color: '#1A1A1A', fontSize: 13 }
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        itemWidth: 10,
        itemHeight: 10,
        itemGap: 16,
        textStyle: { color: '#4A4A4A', fontSize: 13 }
      },
      series: [{
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 3
        },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: '600' }
        },
        labelLine: { show: false },
        data: statusData
      }]
    }
    statusChart.setOption(option)
  }
}

// 窗口大小变化
const handleResize = () => {
  trendChart?.resize()
  statusChart?.resize()
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.reconciliationNo = ''
  queryParams.supplierName = ''
  queryParams.reconciliationMonth = null
  queryParams.status = null
  handleQuery()
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 生成对账单
const handleCreate = () => {
  createForm.supplierId = null
  createForm.reconciliationMonth = null
  createForm.remark = ''
  createVisible.value = true
}

const submitCreate = async () => {
  await createFormRef.value?.validate()
  createLoading.value = true
  try {
    await createReconciliation(createForm)
    ElMessage.success('对账单生成成功')
    createVisible.value = false
    getList()
  } catch (error) {
    console.error('生成失败：', error)
  } finally {
    createLoading.value = false
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getReconciliationDetail(row.id)
    detailData.value = res.data || row
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailVisible.value = true
  }
}

// 确认
const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确认该对账单信息无误？确认后将不可修改。', '确认提示', {
      type: 'info',
      confirmButtonText: '确认',
      cancelButtonText: '取消'
    })
    await confirmReconciliation(row.id, {})
    ElMessage.success('确认成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认失败：', error)
    }
  }
}

// 异议
const handleDispute = (row) => {
  disputeForm.id = row.id
  disputeForm.disputeType = null
  disputeForm.disputeAmount = 0
  disputeForm.disputeContent = ''
  disputeVisible.value = true
}

const submitDispute = async () => {
  await disputeFormRef.value?.validate()
  disputeLoading.value = true
  try {
    await submitDisputeApi(disputeForm.id, disputeForm)
    ElMessage.success('异议已提交')
    disputeVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  } finally {
    disputeLoading.value = false
  }
}

// 差异处理
const handleDifference = (row) => {
  differenceData.value = row
  differenceForm.id = row.id
  differenceForm.handleType = 1
  differenceForm.adjustAmount = Math.abs(row.differenceAmount || 0)
  differenceForm.handleRemark = ''
  differenceVisible.value = true
}

const submitDifference = async () => {
  await differenceFormRef.value?.validate()
  differenceLoading.value = true
  try {
    await handleDifferenceApi(differenceForm.id, differenceForm)
    ElMessage.success('差异处理成功')
    differenceVisible.value = false
    getList()
  } catch (error) {
    console.error('处理失败：', error)
  } finally {
    differenceLoading.value = false
  }
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
  return types[status] || 'info'
}

// 获取发票状态标签类型
const getInvoiceTagType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

// 合计行
const getSummary = ({ columns, data }) => {
  const sums = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    if (['totalAmount', 'paidAmount', 'unpaidAmount'].includes(column.property)) {
      const values = data.map(item => Number(item[column.property]) || 0)
      sums[index] = `¥${values.reduce((prev, curr) => prev + curr, 0).toFixed(2)}`
    } else {
      sums[index] = ''
    }
  })
  return sums
}

onMounted(() => {
  getList()
  getSuppliers()
  nextTick(() => {
    initTrendChart()
    loadTrendChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  statusChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.app-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

// 搜索栏
.search-bar {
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

// 统计卡片
.stat-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.25s ease;
  overflow: hidden;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  }

  :deep(.el-card__body) {
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24px;
    flex-shrink: 0;
  }

  .stat-content {
    flex: 1;
    min-width: 0;
  }

  .stat-value {
    font-size: 24px;
    font-weight: 700;
    color: #1A1A1A;
    line-height: 1.2;
    margin-bottom: 4px;
  }

  .stat-label {
    color: #7A7A7A;
    font-size: 13px;
  }

  &.total .stat-icon {
    background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
  }

  &.confirmed .stat-icon {
    background: linear-gradient(135deg, #67C23A 0%, #52C41A 100%);
  }

  &.pending .stat-icon {
    background: linear-gradient(135deg, #E6A23C 0%, #D4940A 100%);
  }

  &.dispute .stat-icon {
    background: linear-gradient(135deg, #F56C6C 0%, #F5222D 100%);
  }
}

// 图表卡片
.chart-card {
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

  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;
    }
  }

  .chart-container {
    height: 300px;
  }
}

// 内容卡片
.content-card {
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

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;
    }

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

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

    .cell {
      white-space: nowrap;
      overflow: visible;
    }
  }
}

// 金额样式
.amount-text {
  color: #1A1A1A;
  font-weight: 600;
}

.amount-paid {
  color: #67C23A;
  font-weight: 500;
}

.amount-unpaid {
  color: #F56C6C;
  font-weight: 600;
}

.amount-diff {
  color: #E6A23C;
  font-weight: 600;
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 操作按钮
.action-buttons {
  display: flex;
  flex-wrap: nowrap;
  gap: 8px;
  white-space: nowrap;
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
