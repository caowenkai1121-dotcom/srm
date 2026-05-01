<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="检验单号">
          <el-input v-model="queryParams.inspectionNo" placeholder="请输入检验单号" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="检验结果">
          <el-select v-model="queryParams.inspectionResult" placeholder="请选择结果" clearable>
            <el-option label="合格" :value="1" />
            <el-option label="不合格" :value="2" />
            <el-option label="让步接收" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="检验日期">
          <el-date-picker v-model="queryParams.inspectionDate" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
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
    <div class="overview-section">
      <div class="overview-card" v-for="item in overviewCards" :key="item.title">
        <div class="card-icon" :style="{ background: item.gradient }">
          <el-icon :size="24"><component :is="item.icon" /></el-icon>
        </div>
        <div class="card-content">
          <div class="card-title">{{ item.title }}</div>
          <div class="card-value">{{ item.value }}</div>
          <div class="card-sub" v-if="item.sub">{{ item.sub }}</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-section">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><TrendCharts /></el-icon>
              <span>检验结果统计</span>
            </div>
            <div class="chart-actions">
              <el-radio-group v-model="chartPeriod" size="small" @change="fetchChartData">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="quarter">本季度</el-radio-button>
              </el-radio-group>
            </div>
          </div>
        </template>
        <div ref="resultChartRef" class="chart-container"></div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <div class="chart-title">
            <el-icon><PieChart /></el-icon>
            <span>合格率分布</span>
          </div>
        </template>
        <div ref="passRateChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 质量趋势图 -->
    <el-card class="trend-card">
      <template #header>
        <div class="chart-header">
          <div class="chart-title">
            <el-icon><DataLine /></el-icon>
            <span>质量趋势分析</span>
          </div>
        </div>
      </template>
      <div ref="trendChartRef" style="height: 300px;"></div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>质检记录列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新建检验
            </el-button>
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon>导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="inspectionNo" label="检验单号" min-width="150" />
        <el-table-column prop="orderCode" label="采购订单号" min-width="150" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="materialName" label="物料名称" min-width="120" />
        <el-table-column prop="batchNo" label="批次号" min-width="120" />
        <el-table-column prop="inspectionCount" label="检验数量" min-width="100" align="center" />
        <el-table-column prop="passCount" label="合格数量" min-width="100" align="center">
          <template #default="{ row }">
            <span class="pass-count">{{ row.passCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="failCount" label="不合格数量" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.failCount > 0" type="danger" size="small">{{ row.failCount }}</el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="passRate" label="合格率" min-width="100" align="center">
          <template #default="{ row }">
            <div class="pass-rate" :class="getPassRateClass(row.passRate)">
              {{ row.passRate ? row.passRate.toFixed(1) + '%' : '-' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="inspectionResultName" label="检验结果" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getResultTagType(row.inspectionResult)" size="small">{{ row.inspectionResultName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectorName" label="检验员" min-width="100" />
        <el-table-column prop="inspectionTime" label="检验时间" min-width="160" />
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">详情</el-button>
              <el-button type="primary" link @click="handlePrint(row)">打印</el-button>
              <el-button v-if="row.inspectionResult === 2" type="warning" link @click="handleException(row)">异常处理</el-button>
              <el-button v-if="row.inspectionResult === 2 && !row.reportId" type="danger" link @click="handleCreate8D(row)">生成8D报告</el-button>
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

    <!-- 新建检验对话框 -->
    <el-dialog v-model="dialogVisible" title="新建质检记录" width="900px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="采购订单" prop="orderId">
              <el-select v-model="form.orderId" placeholder="请选择采购订单" filterable style="width: 100%" @change="handleOrderChange">
                <el-option v-for="item in orderList" :key="item.id" :label="item.orderCode" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="批次号" prop="batchNo">
              <el-input v-model="form.batchNo" placeholder="请输入批次号" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="检验日期" prop="inspectionDate">
              <el-date-picker v-model="form.inspectionDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="检验数量" prop="inspectionCount">
              <el-input-number v-model="form.inspectionCount" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="抽检数量">
              <el-input-number v-model="form.sampleCount" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="检验标准">
              <el-select v-model="form.standardId" placeholder="请选择检验标准" style="width: 100%" @change="handleStandardChange">
                <el-option v-for="item in standardList" :key="item.id" :label="item.standardName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">
          <el-icon><List /></el-icon> 检验项目
        </el-divider>

        <el-table :data="form.inspectionItems" border size="small" class="inspection-table">
          <el-table-column prop="itemName" label="检验项目" width="150">
            <template #default="{ row }">
              <span :class="{ 'key-item': row.isKey }">{{ row.itemName }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="standardValue" label="标准值" width="100" />
          <el-table-column prop="tolerance" label="允差" width="100" />
          <el-table-column prop="actualValue" label="实测值" width="120">
            <template #default="{ row }">
              <el-input v-model="row.actualValue" placeholder="实测值" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="result" label="结果" width="100">
            <template #default="{ row }">
              <el-select v-model="row.result" placeholder="结果" size="small" style="width: 100%">
                <el-option label="合格" :value="1" />
                <el-option label="不合格" :value="2" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column prop="defectCount" label="不良数" width="80">
            <template #default="{ row }">
              <el-input-number v-model="row.defectCount" :min="0" size="small" controls-position="right" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="150">
            <template #default="{ row }">
              <el-input v-model="row.remark" placeholder="备注" size="small" />
            </template>
          </el-table-column>
        </el-table>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="8">
            <el-form-item label="检验结果" prop="inspectionResult">
              <el-radio-group v-model="form.inspectionResult">
                <el-radio :label="1">合格</el-radio>
                <el-radio :label="2">不合格</el-radio>
                <el-radio :label="3">让步接收</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="合格数量">
              <el-input-number v-model="form.passCount" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="不合格数量">
              <el-input-number v-model="form.failCount" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="检验说明">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入检验说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">提交检验</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="质检记录详情" width="1000px" destroy-on-close>
      <el-descriptions :column="4" border>
        <el-descriptions-item label="检验单号">{{ detailData.inspectionNo }}</el-descriptions-item>
        <el-descriptions-item label="采购订单号">{{ detailData.orderCode }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="物料名称">{{ detailData.materialName }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detailData.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="检验数量">{{ detailData.inspectionCount }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">
          <span class="pass-count">{{ detailData.passCount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="不合格数量">
          <span :class="{ 'fail-count': detailData.failCount > 0 }">{{ detailData.failCount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="合格率">
          <span :class="getPassRateClass(detailData.passRate)">{{ detailData.passRate ? detailData.passRate.toFixed(1) + '%' : '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="检验结果">
          <el-tag :type="getResultTagType(detailData.inspectionResult)">{{ detailData.inspectionResultName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="检验员">{{ detailData.inspectorName }}</el-descriptions-item>
        <el-descriptions-item label="检验时间">{{ detailData.inspectionTime }}</el-descriptions-item>
        <el-descriptions-item label="检验标准">{{ detailData.standardName }}</el-descriptions-item>
        <el-descriptions-item label="检验说明" :span="3">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">检验项目明细</el-divider>

      <el-table :data="detailData.inspectionItems || []" border size="small">
        <el-table-column prop="itemName" label="检验项目" width="150">
          <template #default="{ row }">
            <span :class="{ 'key-item': row.isKey }">{{ row.itemName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="standardValue" label="标准值" width="100" />
        <el-table-column prop="tolerance" label="允差" width="100" />
        <el-table-column prop="actualValue" label="实测值" width="100" />
        <el-table-column prop="resultName" label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.result === 1 ? 'success' : 'danger'" size="small">{{ row.resultName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="defectCount" label="不良数" width="80" align="center" />
        <el-table-column prop="remark" label="备注" />
      </el-table>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handlePrint(detailData)">打印报告</el-button>
      </template>
    </el-dialog>

    <!-- 异常处理对话框 -->
    <el-dialog v-model="exceptionVisible" title="质检异常处理" width="700px" destroy-on-close>
      <el-alert type="warning" :closable="false" style="margin-bottom: 20px">
        <template #title>
          <span>发现不合格品，请选择处理方式。不合格数量：<strong>{{ exceptionForm.failCount }}</strong></span>
        </template>
      </el-alert>

      <el-form ref="exceptionFormRef" :model="exceptionForm" :rules="exceptionRules" label-width="100px">
        <el-form-item label="处理方式" prop="handleType">
          <el-radio-group v-model="exceptionForm.handleType">
            <el-radio-button label="return">退货</el-radio-button>
            <el-radio-button label="exchange">换货</el-radio-button>
            <el-radio-button label="concession">让步接收</el-radio-button>
            <el-radio-button label="scrap">报废</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理数量" prop="handleCount">
          <el-input-number v-model="exceptionForm.handleCount" :min="1" :max="exceptionForm.failCount" style="width: 200px" />
          <span class="form-tip">（最大 {{ exceptionForm.failCount }} 件）</span>
        </el-form-item>
        <el-form-item label="责任归属">
          <el-select v-model="exceptionForm.responsibility" placeholder="请选择" style="width: 200px">
            <el-option label="供应商责任" value="supplier" />
            <el-option label="运输问题" value="transport" />
            <el-option label="我方责任" value="self" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="预计损失">
          <el-input-number v-model="exceptionForm.lossAmount" :min="0" :precision="2" style="width: 200px" />
          <span class="form-tip">元</span>
        </el-form-item>
        <el-form-item label="处理说明" prop="handleRemark">
          <el-input v-model="exceptionForm.handleRemark" type="textarea" :rows="4" placeholder="请输入处理说明" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="exceptionVisible = false">取消</el-button>
        <el-button type="primary" @click="submitException">确定处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus, Download, TrendCharts, PieChart, DataLine, List } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const orderList = ref([])
const standardList = ref([])

const queryParams = reactive({
  inspectionNo: '',
  supplierName: '',
  inspectionResult: null,
  inspectionDate: null,
  page: 1,
  pageSize: 10
})

const chartPeriod = ref('month')

// 概览卡片
const overviewCards = ref([
  { title: '今日检验', value: '0', sub: '批', icon: 'Document', gradient: 'linear-gradient(135deg, #F0C041 0%, #D4A830 100%)' },
  { title: '合格批数', value: '0', sub: '批', icon: 'CircleCheck', gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)' },
  { title: '不合格批数', value: '0', sub: '批', icon: 'CircleClose', gradient: 'linear-gradient(135deg, #FF4D4F 0%, #FF7875 100%)' },
  { title: '综合合格率', value: '0%', sub: '', icon: 'TrendCharts', gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)' }
])

// 图表引用
const resultChartRef = ref()
const passRateChartRef = ref()
const trendChartRef = ref()
let resultChart = null
let passRateChart = null
let trendChart = null

// 对话框
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  orderId: null,
  batchNo: '',
  inspectionDate: '',
  inspectionCount: 1,
  sampleCount: 3,
  standardId: null,
  inspectionResult: 1,
  passCount: 0,
  failCount: 0,
  remark: '',
  inspectionItems: []
})

const rules = {
  orderId: [{ required: true, message: '请选择采购订单', trigger: 'change' }],
  batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  inspectionCount: [{ required: true, message: '请输入检验数量', trigger: 'blur' }],
  inspectionResult: [{ required: true, message: '请选择检验结果', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 异常处理
const exceptionVisible = ref(false)
const exceptionFormRef = ref()
const exceptionForm = reactive({
  id: null,
  failCount: 0,
  handleType: 'return',
  handleCount: 0,
  responsibility: 'supplier',
  lossAmount: 0,
  handleRemark: ''
})

const exceptionRules = {
  handleType: [{ required: true, message: '请选择处理方式', trigger: 'change' }],
  handleCount: [{ required: true, message: '请输入处理数量', trigger: 'blur' }],
  handleRemark: [{ required: true, message: '请输入处理说明', trigger: 'blur' }]
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/quality/inspection/list', method: 'get', params: queryParams })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    updateOverview(res.data?.statistics)
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 更新概览
const updateOverview = (statistics) => {
  if (statistics) {
    overviewCards.value[0].value = statistics.todayCount || 0
    overviewCards.value[1].value = statistics.passCount || 0
    overviewCards.value[2].value = statistics.failCount || 0
    overviewCards.value[3].value = (statistics.passRate || 0) + '%'
  }
}

// 获取图表数据
const fetchChartData = async () => {
  try {
    const res = await request({
      url: '/quality/inspection/statistics',
      method: 'get',
      params: { period: chartPeriod.value }
    })
    initCharts(res.data)
  } catch (error) {
    console.error('获取统计数据失败：', error)
    initCharts()
  }
}

// 初始化图表
const initCharts = (data) => {
  // 检验结果统计
  if (resultChartRef.value) {
    resultChart = echarts.init(resultChartRef.value)
    resultChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.96)',
        borderColor: '#EBEBEB',
        borderWidth: 1,
        padding: [12, 16],
        textStyle: { color: '#1A1A1A', fontSize: 13 }
      },
      legend: {
        data: ['检验批数', '合格批数', '不合格批数'],
        bottom: 0
      },
      grid: { left: '3%', right: '4%', bottom: '15%', top: '8%', containLabel: true },
      xAxis: {
        type: 'category',
        data: data?.categories || ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        axisLine: { lineStyle: { color: '#EBEBEB' } },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
      },
      series: [
        {
          name: '检验批数',
          type: 'bar',
          barWidth: '20%',
          data: data?.totalList || [12, 15, 18, 14, 16, 10, 8],
          itemStyle: { color: '#F0C041', borderRadius: [4, 4, 0, 0] }
        },
        {
          name: '合格批数',
          type: 'bar',
          barWidth: '20%',
          data: data?.passList || [11, 14, 17, 12, 15, 9, 8],
          itemStyle: { color: '#52C41A', borderRadius: [4, 4, 0, 0] }
        },
        {
          name: '不合格批数',
          type: 'bar',
          barWidth: '20%',
          data: data?.failList || [1, 1, 1, 2, 1, 1, 0],
          itemStyle: { color: '#FF4D4F', borderRadius: [4, 4, 0, 0] }
        }
      ]
    })
  }

  // 合格率分布
  if (passRateChartRef.value) {
    passRateChart = echarts.init(passRateChartRef.value)
    passRateChart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}批 ({d}%)',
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
        data: [
          { value: data?.passRate?.excellent || 45, name: '优秀(≥95%)', itemStyle: { color: '#52C41A' } },
          { value: data?.passRate?.good || 35, name: '良好(90-95%)', itemStyle: { color: '#1890FF' } },
          { value: data?.passRate?.normal || 15, name: '一般(80-90%)', itemStyle: { color: '#FAAD14' } },
          { value: data?.passRate?.poor || 5, name: '较差(<80%)', itemStyle: { color: '#FF4D4F' } }
        ]
      }]
    })
  }

  // 质量趋势
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.96)',
        borderColor: '#EBEBEB',
        borderWidth: 1,
        padding: [12, 16],
        textStyle: { color: '#1A1A1A', fontSize: 13 }
      },
      legend: {
        data: ['合格率', '目标线'],
        bottom: 0
      },
      grid: { left: '3%', right: '4%', bottom: '15%', top: '8%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: data?.trend?.months || ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
        axisLine: { lineStyle: { color: '#EBEBEB' } },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        min: 70,
        max: 100,
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#7A7A7A', fontSize: 12, formatter: '{value}%' },
        splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
      },
      series: [
        {
          name: '合格率',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          data: data?.trend?.rates || [92, 94, 93, 95, 94, 96, 95, 97, 96, 95, 97, 98],
          lineStyle: { width: 3, color: '#F0C041' },
          itemStyle: { color: '#F0C041', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(240, 192, 65, 0.2)' },
              { offset: 1, color: 'rgba(240, 192, 65, 0.02)' }
            ])
          }
        },
        {
          name: '目标线',
          type: 'line',
          lineStyle: { type: 'dashed', color: '#52C41A', width: 2 },
          data: Array(12).fill(95),
          symbol: 'none'
        }
      ]
    })
  }
}

// 获取订单列表
const getOrders = async () => {
  try {
    const res = await request({ url: '/purchase/order/list', method: 'get', params: { orderStatus: 3, pageSize: 100 } })
    orderList.value = res.data?.list || []
  } catch (error) {
    console.error('获取订单列表失败：', error)
  }
}

// 获取检验标准列表
const getStandards = async () => {
  try {
    const res = await request({ url: '/quality/standard/list', method: 'get', params: { status: 1, pageSize: 100 } })
    standardList.value = res.data?.list || []
  } catch (error) {
    console.error('获取检验标准失败：', error)
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.inspectionNo = ''
  queryParams.supplierName = ''
  queryParams.inspectionResult = null
  queryParams.inspectionDate = null
  handleQuery()
}

// 新建检验
const handleAdd = () => {
  form.orderId = null
  form.batchNo = ''
  form.inspectionDate = new Date().toISOString().split('T')[0]
  form.inspectionCount = 1
  form.sampleCount = 3
  form.standardId = null
  form.inspectionResult = 1
  form.passCount = 0
  form.failCount = 0
  form.remark = ''
  form.inspectionItems = []
  dialogVisible.value = true
}

// 订单选择变化
const handleOrderChange = (orderId) => {
  const order = orderList.value.find(o => o.id === orderId)
  if (order) {
    form.inspectionCount = order.orderCount || 1
  }
}

// 标准选择变化
const handleStandardChange = async (standardId) => {
  if (standardId) {
    try {
      const res = await request({ url: `/quality/standard/${standardId}`, method: 'get' })
      form.inspectionItems = res.data?.inspectionItemList?.map(item => ({
        ...item,
        actualValue: '',
        result: null,
        defectCount: 0,
        remark: ''
      })) || []
    } catch (error) {
      console.error('获取标准详情失败：', error)
    }
  }
}

// 提交表单
const submitForm = async () => {
  await formRef.value?.validate()
  try {
    await request({ url: '/quality/inspection', method: 'post', data: form })
    ElMessage.success('检验记录创建成功')
    dialogVisible.value = false
    getList()
    fetchChartData()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await request({ url: `/quality/inspection/${row.id}`, method: 'get' })
    detailData.value = res.data || row
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailVisible.value = true
  }
}

// 打印
const handlePrint = (row) => {
  ElMessage.info('打印功能开发中')
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 异常处理
const handleException = (row) => {
  exceptionForm.id = row.id
  exceptionForm.failCount = row.failCount
  exceptionForm.handleType = 'return'
  exceptionForm.handleCount = row.failCount
  exceptionForm.responsibility = 'supplier'
  exceptionForm.lossAmount = 0
  exceptionForm.handleRemark = ''
  exceptionVisible.value = true
}

const submitException = async () => {
  await exceptionFormRef.value?.validate()
  try {
    await request({ url: `/quality/inspection/exception/${exceptionForm.id}`, method: 'post', data: exceptionForm })
    ElMessage.success('异常处理成功')
    exceptionVisible.value = false
    getList()
  } catch (error) {
    console.error('处理失败：', error)
  }
}

// 生成8D报告
const handleCreate8D = (row) => {
  ElMessage.info('8D报告生成功能开发中')
}

// 获取结果标签类型
const getResultTagType = (result) => {
  const types = { 1: 'success', 2: 'danger', 3: 'warning' }
  return types[result] || 'info'
}

// 获取合格率样式类
const getPassRateClass = (rate) => {
  if (!rate) return ''
  if (rate >= 95) return 'excellent'
  if (rate >= 90) return 'good'
  if (rate >= 80) return 'normal'
  return 'poor'
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  resultChart?.resize()
  passRateChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  getList()
  getOrders()
  getStandards()
  fetchChartData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  resultChart?.dispose()
  passRateChart?.dispose()
  trendChart?.dispose()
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

// 概览卡片
.overview-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;

  .overview-card {
    background: #fff;
    border-radius: 16px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    border: 1px solid #F0F0F0;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    transition: all 0.25s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    }

    .card-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
    }

    .card-content {
      flex: 1;

      .card-title {
        font-size: 13px;
        color: #7A7A7A;
        margin-bottom: 4px;
      }

      .card-value {
        font-size: 24px;
        font-weight: 700;
        color: #1A1A1A;
      }

      .card-sub {
        font-size: 12px;
        color: #A0A0A0;
      }
    }
  }
}

// 图表区域
.chart-section {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 16px;
  margin-bottom: 16px;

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
    }

    .chart-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 15px;
      font-weight: 600;
      color: #1A1A1A;

      .el-icon {
        color: #F0C041;
        font-size: 18px;
      }
    }

    .chart-container {
      height: 280px;
    }
  }
}

.trend-card {
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  .chart-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 15px;
    font-weight: 600;
    color: #1A1A1A;

    .el-icon {
      color: #F0C041;
      font-size: 18px;
    }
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
      gap: 8px;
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
  }
}

// 合格率样式
.pass-rate {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 60px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;

  &.excellent {
    background: rgba(82, 196, 26, 0.1);
    color: #52C41A;
  }

  &.good {
    background: rgba(24, 144, 255, 0.1);
    color: #1890FF;
  }

  &.normal {
    background: rgba(250, 173, 20, 0.1);
    color: #FAAD14;
  }

  &.poor {
    background: rgba(255, 77, 79, 0.1);
    color: #FF4D4F;
  }
}

.pass-count {
  color: #52C41A;
  font-weight: 600;
}

.fail-count {
  color: #FF4D4F;
  font-weight: 600;
}

.key-item {
  color: #FF4D4F;
  font-weight: 600;

  &::before {
    content: '*';
    margin-right: 2px;
  }
}

// 检验表格
.inspection-table {
  :deep(.el-input__wrapper) {
    padding: 0 8px;
  }
}

.form-tip {
  color: #A0A0A0;
  font-size: 13px;
  margin-left: 8px;
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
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
