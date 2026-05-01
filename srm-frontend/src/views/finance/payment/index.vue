<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="付款单号">
          <el-input v-model="queryParams.paymentNo" placeholder="请输入付款单号" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="付款状态">
          <el-select v-model="queryParams.paymentStatus" placeholder="请选择状态" clearable>
            <el-option label="待审批" :value="1" />
            <el-option label="已审批" :value="2" />
            <el-option label="已付款" :value="3" />
            <el-option label="已驳回" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请日期">
          <el-date-picker
            v-model="queryParams.applyDate"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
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
        <el-card shadow="hover" class="stat-card pending">
          <div class="stat-icon">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(statistics.pendingAmount) }}</div>
            <div class="stat-label">待审批金额</div>
            <div class="stat-footer">
              <span>{{ statistics.pendingCount || 0 }} 笔</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card approved">
          <div class="stat-icon">
            <el-icon><DocumentChecked /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(statistics.approvedAmount) }}</div>
            <div class="stat-label">已审批金额</div>
            <div class="stat-footer">
              <span>{{ statistics.approvedCount || 0 }} 笔</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card paid">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(statistics.paidAmount) }}</div>
            <div class="stat-label">已付款金额</div>
            <div class="stat-footer">
              <span>{{ statistics.paidCount || 0 }} 笔</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card total">
          <div class="stat-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(statistics.totalAmount) }}</div>
            <div class="stat-label">本月付款总额</div>
            <div class="stat-footer trend" :class="statistics.trend >= 0 ? 'up' : 'down'">
              <el-icon><component :is="statistics.trend >= 0 ? 'Top' : 'Bottom'" /></el-icon>
              <span>{{ Math.abs(statistics.trend || 0) }}%</span>
            </div>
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
              <span>付款趋势分析</span>
              <el-radio-group v-model="chartPeriod" size="small" @change="loadTrendChart">
                <el-radio-button label="month">近6月</el-radio-button>
                <el-radio-button label="quarter">近4季度</el-radio-button>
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
              <span>付款方式分布</span>
            </div>
          </template>
          <div ref="methodChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 进度跟踪 -->
    <el-card class="progress-card" style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>付款进度跟踪</span>
          <el-button type="primary" link @click="refreshProgress">刷新</el-button>
        </div>
      </template>
      <div class="progress-steps">
        <div class="progress-step" v-for="(step, index) in progressSteps" :key="index" :class="{ active: step.active, completed: step.completed }">
          <div class="step-icon">
            <el-icon v-if="step.completed"><Check /></el-icon>
            <span v-else>{{ index + 1 }}</span>
          </div>
          <div class="step-content">
            <div class="step-title">{{ step.title }}</div>
            <div class="step-count">{{ step.count }} 笔</div>
          </div>
          <div class="step-amount">¥{{ formatMoney(step.amount) }}</div>
        </div>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>付款管理列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleApply">申请付款</el-button>
            <el-button @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="paymentNo" label="付款单号" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.paymentNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="reconciliationNo" label="关联对账单" min-width="150" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="paymentAmount" label="付款金额" min-width="120" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.paymentAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethodName" label="付款方式" min-width="100" />
        <el-table-column prop="bankName" label="收款银行" min-width="120" show-overflow-tooltip />
        <el-table-column prop="bankAccount" label="收款账号" min-width="150">
          <template #default="{ row }">
            <span class="bank-account">{{ maskBankAccount(row.bankAccount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentStatusName" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.paymentStatus)" effect="light">
              {{ row.paymentStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" min-width="160" />
        <el-table-column prop="applicantName" label="申请人" min-width="100" />
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">详情</el-button>
              <el-button v-if="row.paymentStatus === 1" type="success" link @click="handleApprove(row)">审批</el-button>
              <el-button v-if="row.paymentStatus === 2" type="primary" link @click="handlePay(row)">付款</el-button>
              <el-button type="info" link @click="handleTrack(row)">跟踪</el-button>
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

    <!-- 申请付款对话框 -->
    <el-dialog v-model="applyVisible" title="申请付款" width="750px" destroy-on-close>
      <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="applyForm.supplierId" placeholder="请选择供应商" filterable style="width: 100%" @change="handleSupplierChange">
                <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联对账单" prop="reconciliationId">
              <el-select v-model="applyForm.reconciliationId" placeholder="请选择对账单" style="width: 100%" @change="handleReconciliationChange">
                <el-option v-for="item in reconciliationList" :key="item.id" :label="item.reconciliationNo" :value="item.id">
                  <span>{{ item.reconciliationNo }}</span>
                  <span style="color: #999; margin-left: 10px;">未付: ¥{{ item.unpaidAmount?.toFixed(2) }}</span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="付款金额" prop="paymentAmount">
              <el-input-number v-model="applyForm.paymentAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="付款方式" prop="paymentMethod">
              <el-select v-model="applyForm.paymentMethod" placeholder="请选择付款方式" style="width: 100%">
                <el-option label="银行转账" :value="1" />
                <el-option label="承兑汇票" :value="2" />
                <el-option label="现金" :value="3" />
                <el-option label="电子支付" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收款银行">
              <el-input v-model="applyForm.bankName" placeholder="自动获取" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收款账号">
              <el-input v-model="applyForm.bankAccount" placeholder="自动获取" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="期望付款日">
              <el-date-picker v-model="applyForm.expectedDate" type="date" placeholder="请选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急程度">
              <el-select v-model="applyForm.urgencyLevel" placeholder="请选择紧急程度" style="width: 100%">
                <el-option label="普通" :value="1" />
                <el-option label="紧急" :value="2" />
                <el-option label="特急" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="付款说明" prop="remark">
          <el-input v-model="applyForm.remark" type="textarea" :rows="3" placeholder="请输入付款说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyVisible = false">取消</el-button>
        <el-button type="primary" :loading="applyLoading" @click="submitApply">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="付款单详情" width="900px" destroy-on-close>
      <el-tabs v-model="detailTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="付款单号">{{ detailData.paymentNo }}</el-descriptions-item>
            <el-descriptions-item label="关联对账单">{{ detailData.reconciliationNo }}</el-descriptions-item>
            <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
            <el-descriptions-item label="付款金额">
              <span class="amount-text">¥{{ detailData.paymentAmount?.toFixed(2) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="付款方式">{{ detailData.paymentMethodName }}</el-descriptions-item>
            <el-descriptions-item label="紧急程度">
              <el-tag :type="getUrgencyTagType(detailData.urgencyLevel)" effect="light" size="small">
                {{ getUrgencyName(detailData.urgencyLevel) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusTagType(detailData.paymentStatus)" effect="light">
                {{ detailData.paymentStatusName }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="收款银行">{{ detailData.bankName }}</el-descriptions-item>
            <el-descriptions-item label="收款账号">{{ detailData.bankAccount }}</el-descriptions-item>
            <el-descriptions-item label="期望付款日">{{ detailData.expectedDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="申请人">{{ detailData.applicantName }}</el-descriptions-item>
            <el-descriptions-item label="申请时间">{{ detailData.applyTime }}</el-descriptions-item>
            <el-descriptions-item label="审批人">{{ detailData.approverName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="审批时间">{{ detailData.approveTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="付款时间">{{ detailData.paymentTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="付款凭证">{{ detailData.paymentVoucher || '-' }}</el-descriptions-item>
            <el-descriptions-item label="付款说明" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="审批流程" name="workflow">
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in detailData.workflowList || []"
              :key="index"
              :timestamp="item.operateTime"
              :type="getWorkflowTagType(item.status)"
              placement="top"
            >
              <el-card>
                <template #header>
                  <div style="display: flex; justify-content: space-between; align-items: center;">
                    <span>{{ item.nodeName }}</span>
                    <el-tag :type="getWorkflowTagType(item.status)" effect="light" size="small">
                      {{ item.statusName }}
                    </el-tag>
                  </div>
                </template>
                <p>操作人: {{ item.operatorName }}</p>
                <p v-if="item.opinion">审批意见: {{ item.opinion }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog v-model="approveVisible" title="付款审批" width="550px" destroy-on-close>
      <el-alert type="info" :closable="false" style="margin-bottom: 20px;">
        <template #title>
          <div style="display: flex; gap: 20px;">
            <span>付款金额：<strong>¥{{ approveData.paymentAmount?.toFixed(2) || '0.00' }}</strong></span>
            <span>供应商：<strong>{{ approveData.supplierName }}</strong></span>
          </div>
        </template>
      </el-alert>
      <el-form ref="approveFormRef" :model="approveForm" :rules="approveRules" label-width="100px">
        <el-form-item label="审批结果" prop="approveResult">
          <el-radio-group v-model="approveForm.approveResult">
            <el-radio :label="2">通过</el-radio>
            <el-radio :label="4">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="approveForm.approveResult === 4" label="驳回原因" prop="rejectReason">
          <el-input v-model="approveForm.rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.approveOpinion" type="textarea" :rows="2" placeholder="请输入审批意见（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" :loading="approveLoading" @click="submitApprove">提交</el-button>
      </template>
    </el-dialog>

    <!-- 付款确认对话框 -->
    <el-dialog v-model="payVisible" title="付款确认" width="550px" destroy-on-close>
      <el-alert type="warning" :closable="false" style="margin-bottom: 20px;">
        <template #title>
          <span>请确认付款信息无误后再进行付款操作</span>
        </template>
      </el-alert>
      <el-descriptions :column="1" border style="margin-bottom: 20px;">
        <el-descriptions-item label="付款金额">
          <span class="amount-text">¥{{ payData.paymentAmount?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="收款银行">{{ payData.bankName }}</el-descriptions-item>
        <el-descriptions-item label="收款账号">{{ payData.bankAccount }}</el-descriptions-item>
        <el-descriptions-item label="收款单位">{{ payData.supplierName }}</el-descriptions-item>
      </el-descriptions>
      <el-form ref="payFormRef" :model="payForm" :rules="payRules" label-width="110px">
        <el-form-item label="实际付款金额" prop="actualAmount">
          <el-input-number v-model="payForm.actualAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="付款凭证号" prop="paymentVoucher">
          <el-input v-model="payForm.paymentVoucher" placeholder="请输入付款凭证号" />
        </el-form-item>
        <el-form-item label="付款日期" prop="paymentDate">
          <el-date-picker v-model="payForm.paymentDate" type="date" placeholder="请选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="付款备注">
          <el-input v-model="payForm.remark" type="textarea" :rows="2" placeholder="请输入付款备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" @click="submitPay">确认付款</el-button>
      </template>
    </el-dialog>

    <!-- 跟踪对话框 -->
    <el-dialog v-model="trackVisible" title="付款跟踪" width="700px" destroy-on-close>
      <el-steps :active="trackActive" finish-status="success" align-center>
        <el-step title="提交申请" :description="trackData.applyTime" />
        <el-step title="审批通过" :description="trackData.approveTime || '-'" />
        <el-step title="付款完成" :description="trackData.paymentTime || '-'" />
      </el-steps>
      <el-divider />
      <el-timeline style="margin-top: 20px;">
        <el-timeline-item
          v-for="(item, index) in trackData.trackList || []"
          :key="index"
          :timestamp="item.operateTime"
          placement="top"
        >
          <el-card>
            <template #header>
              <span>{{ item.operateName }}</span>
            </template>
            <p>操作人: {{ item.operatorName }}</p>
            <p v-if="item.remark">备注: {{ item.remark }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  getPaymentList,
  getPaymentDetail,
  applyPayment,
  approvePayment,
  confirmPayment,
  getPaymentStatistics
} from '@/api/finance'
import { getSupplierList } from '@/api/supplier'
import { getReconciliationList } from '@/api/finance'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])
const reconciliationList = ref([])
const statistics = ref({})
const selectedRows = ref([])
const chartPeriod = ref('month')

const queryParams = reactive({
  paymentNo: '',
  supplierName: '',
  paymentStatus: null,
  applyDate: null,
  page: 1,
  pageSize: 10
})

// 图表
const trendChartRef = ref()
const methodChartRef = ref()
let trendChart = null
let methodChart = null

// 进度数据
const progressSteps = ref([
  { title: '待审批', count: 0, amount: 0, active: false, completed: false },
  { title: '已审批', count: 0, amount: 0, active: false, completed: false },
  { title: '已付款', count: 0, amount: 0, active: false, completed: false },
  { title: '已驳回', count: 0, amount: 0, active: false, completed: false }
])

// 申请付款
const applyVisible = ref(false)
const applyLoading = ref(false)
const applyFormRef = ref()
const applyForm = reactive({
  supplierId: null,
  reconciliationId: null,
  paymentAmount: 0,
  paymentMethod: 1,
  bankName: '',
  bankAccount: '',
  expectedDate: '',
  urgencyLevel: 1,
  remark: ''
})

const applyRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  reconciliationId: [{ required: true, message: '请选择对账单', trigger: 'change' }],
  paymentAmount: [{ required: true, message: '请输入付款金额', trigger: 'blur' }],
  paymentMethod: [{ required: true, message: '请选择付款方式', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})
const detailTab = ref('basic')

// 审批
const approveVisible = ref(false)
const approveLoading = ref(false)
const approveData = ref({})
const approveFormRef = ref()
const approveForm = reactive({
  id: null,
  approveResult: 2,
  rejectReason: '',
  approveOpinion: ''
})

const approveRules = {
  approveResult: [{ required: true, message: '请选择审批结果', trigger: 'change' }],
  rejectReason: [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
}

// 付款
const payVisible = ref(false)
const payLoading = ref(false)
const payData = ref({})
const payFormRef = ref()
const payForm = reactive({
  id: null,
  actualAmount: 0,
  paymentVoucher: '',
  paymentDate: '',
  remark: ''
})

const payRules = {
  actualAmount: [{ required: true, message: '请输入实际付款金额', trigger: 'blur' }],
  paymentVoucher: [{ required: true, message: '请输入付款凭证号', trigger: 'blur' }],
  paymentDate: [{ required: true, message: '请选择付款日期', trigger: 'change' }]
}

// 跟踪
const trackVisible = ref(false)
const trackData = ref({})
const trackActive = computed(() => {
  if (trackData.value.paymentStatus === 3) return 3
  if (trackData.value.paymentStatus === 2) return 2
  if (trackData.value.paymentStatus === 4) return 1
  return 1
})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getPaymentList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    statistics.value = res.data?.statistics || {}
    updateProgressSteps()
    nextTick(() => {
      initTrendChart()
      initMethodChart()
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

// 隐藏银行账号中间部分
const maskBankAccount = (account) => {
  if (!account || account.length < 8) return account || ''
  return account.substring(0, 4) + ' **** **** ' + account.substring(account.length - 4)
}

// 更新进度步骤
const updateProgressSteps = () => {
  progressSteps.value = [
    {
      title: '待审批',
      count: statistics.value.pendingCount || 0,
      amount: statistics.value.pendingAmount || 0,
      active: statistics.value.pendingCount > 0,
      completed: false
    },
    {
      title: '已审批',
      count: statistics.value.approvedCount || 0,
      amount: statistics.value.approvedAmount || 0,
      active: statistics.value.approvedCount > 0,
      completed: statistics.value.paidCount > 0
    },
    {
      title: '已付款',
      count: statistics.value.paidCount || 0,
      amount: statistics.value.paidAmount || 0,
      active: statistics.value.paidCount > 0,
      completed: false
    },
    {
      title: '已驳回',
      count: statistics.value.rejectedCount || 0,
      amount: statistics.value.rejectedAmount || 0,
      active: statistics.value.rejectedCount > 0,
      completed: false
    }
  ]
}

// 初始化趋势图表
const initTrendChart = () => {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    const months = []
    const now = new Date()
    for (let i = 5; i >= 0; i--) {
      const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
      months.push(`${d.getMonth() + 1}月`)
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
        data: ['申请金额', '付款金额'],
        top: 0,
        right: 0,
        textStyle: { color: '#666' }
      },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: months,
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
          name: '申请金额',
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
          name: '付款金额',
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
    loadTrendChart()
  }
}

// 加载趋势图表数据
const loadTrendChart = () => {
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

// 初始化付款方式图表
const initMethodChart = () => {
  if (methodChartRef.value) {
    methodChart = echarts.init(methodChartRef.value)
    const data = [
      { value: statistics.value.method1Count || 0, name: '银行转账', itemStyle: { color: '#F0C041' } },
      { value: statistics.value.method2Count || 0, name: '承兑汇票', itemStyle: { color: '#67C23A' } },
      { value: statistics.value.method3Count || 0, name: '现金', itemStyle: { color: '#409EFF' } },
      { value: statistics.value.method4Count || 0, name: '电子支付', itemStyle: { color: '#E6A23C' } }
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
        data: data
      }]
    }
    methodChart.setOption(option)
  }
}

// 窗口大小变化
const handleResize = () => {
  trendChart?.resize()
  methodChart?.resize()
}

// 多选
const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.paymentNo = ''
  queryParams.supplierName = ''
  queryParams.paymentStatus = null
  queryParams.applyDate = null
  handleQuery()
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 刷新进度
const refreshProgress = () => {
  getList()
  ElMessage.success('进度已刷新')
}

// 申请付款
const handleApply = () => {
  applyForm.supplierId = null
  applyForm.reconciliationId = null
  applyForm.paymentAmount = 0
  applyForm.paymentMethod = 1
  applyForm.bankName = ''
  applyForm.bankAccount = ''
  applyForm.expectedDate = ''
  applyForm.urgencyLevel = 1
  applyForm.remark = ''
  reconciliationList.value = []
  applyVisible.value = true
}

// 供应商变化
const handleSupplierChange = async (supplierId) => {
  const supplier = supplierList.value.find(s => s.id === supplierId)
  if (supplier) {
    applyForm.bankName = supplier.bankName || ''
    applyForm.bankAccount = supplier.bankAccount || ''
  }
  // 获取该供应商的对账单
  try {
    const res = await getReconciliationList({ supplierId, status: 2, pageSize: 100 })
    reconciliationList.value = res.data?.list || []
  } catch (error) {
    console.error('获取对账单列表失败：', error)
  }
}

// 对账单变化
const handleReconciliationChange = (reconciliationId) => {
  const reconciliation = reconciliationList.value.find(r => r.id === reconciliationId)
  if (reconciliation) {
    applyForm.paymentAmount = reconciliation.unpaidAmount || 0
  }
}

const submitApply = async () => {
  await applyFormRef.value?.validate()
  applyLoading.value = true
  try {
    await applyPayment(applyForm)
    ElMessage.success('付款申请提交成功')
    applyVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  } finally {
    applyLoading.value = false
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getPaymentDetail(row.id)
    detailData.value = res.data || row
    detailTab.value = 'basic'
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailTab.value = 'basic'
    detailVisible.value = true
  }
}

// 审批
const handleApprove = (row) => {
  approveData.value = row
  approveForm.id = row.id
  approveForm.approveResult = 2
  approveForm.rejectReason = ''
  approveForm.approveOpinion = ''
  approveVisible.value = true
}

const submitApprove = async () => {
  await approveFormRef.value?.validate()
  approveLoading.value = true
  try {
    await approvePayment(approveForm.id, approveForm)
    ElMessage.success('审批成功')
    approveVisible.value = false
    getList()
  } catch (error) {
    console.error('审批失败：', error)
  } finally {
    approveLoading.value = false
  }
}

// 付款
const handlePay = (row) => {
  payData.value = row
  payForm.id = row.id
  payForm.actualAmount = row.paymentAmount
  payForm.paymentVoucher = ''
  payForm.paymentDate = new Date().toISOString().substring(0, 10)
  payForm.remark = ''
  payVisible.value = true
}

const submitPay = async () => {
  await payFormRef.value?.validate()
  payLoading.value = true
  try {
    await confirmPayment(payForm.id, payForm)
    ElMessage.success('付款成功')
    payVisible.value = false
    getList()
  } catch (error) {
    console.error('付款失败：', error)
  } finally {
    payLoading.value = false
  }
}

// 跟踪
const handleTrack = async (row) => {
  try {
    const res = await getPaymentDetail(row.id)
    trackData.value = res.data || row
  } catch (error) {
    console.error('获取跟踪信息失败：', error)
    trackData.value = row
  }
  trackVisible.value = true
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'success', 4: 'danger' }
  return types[status] || 'info'
}

// 获取紧急程度标签类型
const getUrgencyTagType = (level) => {
  const types = { 1: 'info', 2: 'warning', 3: 'danger' }
  return types[level] || 'info'
}

// 获取紧急程度名称
const getUrgencyName = (level) => {
  const names = { 1: '普通', 2: '紧急', 3: '特急' }
  return names[level] || '普通'
}

// 获取流程状态标签类型
const getWorkflowTagType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
  getSuppliers()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  methodChart?.dispose()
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
    font-size: 22px;
    font-weight: 700;
    color: #1A1A1A;
    line-height: 1.2;
    margin-bottom: 4px;
  }

  .stat-label {
    color: #7A7A7A;
    font-size: 13px;
    margin-bottom: 4px;
  }

  .stat-footer {
    font-size: 12px;
    color: #A0A0A0;

    &.trend {
      display: flex;
      align-items: center;
      gap: 4px;

      &.up {
        color: #67C23A;
      }

      &.down {
        color: #F56C6C;
      }
    }
  }

  &.pending .stat-icon {
    background: linear-gradient(135deg, #E6A23C 0%, #D4940A 100%);
  }

  &.approved .stat-icon {
    background: linear-gradient(135deg, #409EFF 0%, #1890FF 100%);
  }

  &.paid .stat-icon {
    background: linear-gradient(135deg, #67C23A 0%, #52C41A 100%);
  }

  &.total .stat-icon {
    background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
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
    height: 280px;
  }
}

// 进度卡片
.progress-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 24px;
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
  }

  .progress-steps {
    display: flex;
    justify-content: space-between;
    gap: 20px;
  }

  .progress-step {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    background: #FAFAFA;
    border-radius: 12px;
    transition: all 0.25s ease;

    &.active {
      background: #FFF8E6;
      border: 1px solid #F0C041;
    }

    &.completed {
      background: #F0F9EB;
    }

    .step-icon {
      width: 36px;
      height: 36px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #E0E0E0;
      color: #7A7A7A;
      font-weight: 600;
      flex-shrink: 0;
    }

    &.active .step-icon {
      background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
      color: #fff;
    }

    &.completed .step-icon {
      background: linear-gradient(135deg, #67C23A 0%, #52C41A 100%);
      color: #fff;
    }

    .step-content {
      flex: 1;

      .step-title {
        font-size: 14px;
        font-weight: 500;
        color: #1A1A1A;
      }

      .step-count {
        font-size: 12px;
        color: #7A7A7A;
        margin-top: 2px;
      }
    }

    .step-amount {
      font-size: 14px;
      font-weight: 600;
      color: #F0C041;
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

// 银行账号样式
.bank-account {
  font-family: monospace;
  color: #7A7A7A;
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
