<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="发票号码">
          <el-input v-model="queryParams.invoiceNo" placeholder="请输入发票号码" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="发票类型">
          <el-select v-model="queryParams.invoiceType" placeholder="请选择类型" clearable>
            <el-option label="增值税专用发票" :value="1" />
            <el-option label="增值税普通发票" :value="2" />
            <el-option label="电子发票" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="验真状态">
          <el-select v-model="queryParams.verifyStatus" placeholder="请选择状态" clearable>
            <el-option label="待验真" :value="0" />
            <el-option label="验真通过" :value="1" />
            <el-option label="验真失败" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.auditStatus" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已驳回" :value="3" />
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
            <el-icon><Tickets /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
            <div class="stat-label">发票总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card amount">
          <div class="stat-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(statistics.totalAmount) }}</div>
            <div class="stat-label">发票总金额</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card verified">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.verifiedCount || 0 }}</div>
            <div class="stat-label">已验真发票</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card linked">
          <div class="stat-icon">
            <el-icon><Link /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.linkedCount || 0 }}</div>
            <div class="stat-label">已勾稽发票</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>发票类型分布</span>
            </div>
          </template>
          <div ref="typeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>月度发票统计</span>
            </div>
          </template>
          <div ref="monthlyChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>发票管理列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleUpload">登记发票</el-button>
            <el-button @click="handleBatchVerify" :disabled="selectedRows.length === 0">批量验真</el-button>
            <el-button @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="invoiceNo" label="发票号码" min-width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.invoiceNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="invoiceTypeName" label="发票类型" min-width="130" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="invoiceAmount" label="发票金额" min-width="120" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ row.invoiceAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="taxAmount" label="税额" min-width="100" align="right">
          <template #default="{ row }">
            ¥{{ row.taxAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="价税合计" min-width="120" align="right">
          <template #default="{ row }">
            <span class="amount-total">¥{{ ((row.invoiceAmount || 0) + (row.taxAmount || 0)).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="invoiceDate" label="开票日期" min-width="110" />
        <el-table-column prop="verifyStatusName" label="验真状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getVerifyTagType(row.verifyStatus)" effect="light" size="small">
              {{ row.verifyStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="linkStatus" label="勾稽状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.linkStatus ? 'success' : 'info'" effect="light" size="small">
              {{ row.linkStatus ? '已勾稽' : '未勾稽' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reconciliationNo" label="关联对账单" min-width="150">
          <template #default="{ row }">
            <span v-if="row.reconciliationNo">{{ row.reconciliationNo }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="auditStatusName" label="审核状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getAuditTagType(row.auditStatus)" effect="light" size="small">
              {{ row.auditStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="登记时间" min-width="160" />
        <el-table-column label="操作" min-width="240" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">详情</el-button>
              <el-button v-if="row.verifyStatus === 0" type="warning" link @click="handleVerify(row)">验真</el-button>
              <el-button v-if="!row.linkStatus && row.auditStatus === 2" type="success" link @click="handleLink(row)">勾稽</el-button>
              <el-button v-if="row.auditStatus === 1" type="success" link @click="handleAudit(row)">审核</el-button>
              <el-button type="primary" link @click="handleDownload(row)">下载</el-button>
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

    <!-- 登记发票对话框 -->
    <el-dialog v-model="uploadVisible" title="登记发票" width="700px" destroy-on-close>
      <el-form ref="uploadFormRef" :model="uploadForm" :rules="uploadRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发票号码" prop="invoiceNo">
              <el-input v-model="uploadForm.invoiceNo" placeholder="请输入发票号码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发票类型" prop="invoiceType">
              <el-select v-model="uploadForm.invoiceType" placeholder="请选择类型" style="width: 100%">
                <el-option label="增值税专用发票" :value="1" />
                <el-option label="增值税普通发票" :value="2" />
                <el-option label="电子发票" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="uploadForm.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
                <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开票日期" prop="invoiceDate">
              <el-date-picker v-model="uploadForm.invoiceDate" type="date" placeholder="请选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发票金额" prop="invoiceAmount">
              <el-input-number v-model="uploadForm.invoiceAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="税额" prop="taxAmount">
              <el-input-number v-model="uploadForm.taxAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="税号">
              <el-input v-model="uploadForm.taxCode" placeholder="请输入纳税人识别号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开票单位">
              <el-input v-model="uploadForm.invoiceCompany" placeholder="请输入开票单位名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="关联对账单">
          <el-select v-model="uploadForm.reconciliationId" placeholder="请选择对账单（可选）" clearable style="width: 100%">
            <el-option v-for="item in reconciliationList" :key="item.id" :label="item.reconciliationNo" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发票文件" prop="fileUrl">
          <el-upload
            ref="uploadRef"
            class="upload-area"
            action="#"
            :auto-upload="false"
            :limit="1"
            accept=".pdf,.jpg,.jpeg,.png"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            list-type="picture-card"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">支持 PDF、JPG、PNG 格式，大小不超过10MB</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="uploadForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploadLoading" @click="submitUpload">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="发票详情" width="900px" destroy-on-close>
      <el-tabs v-model="detailTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="发票号码">{{ detailData.invoiceNo }}</el-descriptions-item>
            <el-descriptions-item label="发票类型">{{ detailData.invoiceTypeName }}</el-descriptions-item>
            <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
            <el-descriptions-item label="开票日期">{{ detailData.invoiceDate }}</el-descriptions-item>
            <el-descriptions-item label="发票金额">
              <span class="amount-text">¥{{ detailData.invoiceAmount?.toFixed(2) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="税额">¥{{ detailData.taxAmount?.toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="价税合计">
              <span class="amount-total">¥{{ ((detailData.invoiceAmount || 0) + (detailData.taxAmount || 0)).toFixed(2) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="验真状态">
              <el-tag :type="getVerifyTagType(detailData.verifyStatus)" effect="light">
                {{ detailData.verifyStatusName }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="勾稽状态">
              <el-tag :type="detailData.linkStatus ? 'success' : 'info'" effect="light">
                {{ detailData.linkStatus ? '已勾稽' : '未勾稽' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="审核状态">
              <el-tag :type="getAuditTagType(detailData.auditStatus)" effect="light">
                {{ detailData.auditStatusName }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="关联对账单">{{ detailData.reconciliationNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="登记时间">{{ detailData.createTime }}</el-descriptions-item>
            <el-descriptions-item label="税号">{{ detailData.taxCode || '-' }}</el-descriptions-item>
            <el-descriptions-item label="开票单位">{{ detailData.invoiceCompany || '-' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="验真记录" name="verify">
          <el-timeline v-if="detailData.verifyRecords?.length">
            <el-timeline-item
              v-for="record in detailData.verifyRecords"
              :key="record.id"
              :timestamp="record.verifyTime"
              :type="record.verifyResult ? 'success' : 'danger'"
              placement="top"
            >
              <el-card>
                <template #header>
                  <span>{{ record.verifyResult ? '验真通过' : '验真失败' }}</span>
                </template>
                <p>验真渠道: {{ record.verifyChannel }}</p>
                <p v-if="record.verifyMessage">验真结果: {{ record.verifyMessage }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无验真记录" />
        </el-tab-pane>
        <el-tab-pane label="勾稽关联" name="link">
          <el-table :data="detailData.linkRecords || []" border size="small" v-if="detailData.linkRecords?.length">
            <el-table-column prop="orderCode" label="订单号" width="150" />
            <el-table-column prop="reconciliationNo" label="对账单号" width="150" />
            <el-table-column prop="linkAmount" label="关联金额" width="120" align="right">
              <template #default="{ row }">¥{{ row.linkAmount?.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="linkTime" label="关联时间" width="160" />
            <el-table-column prop="linkPerson" label="关联人" width="100" />
          </el-table>
          <el-empty v-else description="暂无勾稽关联记录" />
        </el-tab-pane>
        <el-tab-pane label="发票预览" name="preview">
          <div class="invoice-preview">
            <el-image
              v-if="detailData.fileUrl"
              :src="detailData.fileUrl"
              :preview-src-list="[detailData.fileUrl]"
              fit="contain"
              style="max-height: 500px;"
            />
            <el-empty v-else description="暂无发票文件" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog v-model="auditVisible" title="发票审核" width="500px" destroy-on-close>
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditRules" label-width="100px">
        <el-form-item label="审核结果" prop="auditResult">
          <el-radio-group v-model="auditForm.auditResult">
            <el-radio :label="2">通过</el-radio>
            <el-radio :label="3">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="auditForm.auditResult === 3" label="驳回原因" prop="rejectReason">
          <el-input v-model="auditForm.rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="auditForm.auditOpinion" type="textarea" :rows="2" placeholder="请输入审核意见（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditLoading" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 勾稽关联对话框 -->
    <el-dialog v-model="linkVisible" title="发票勾稽关联" width="800px" destroy-on-close>
      <el-alert type="info" :closable="false" style="margin-bottom: 20px;">
        <template #title>
          <span>发票金额：<strong>¥{{ linkData.invoiceAmount?.toFixed(2) || '0.00' }}</strong></span>
        </template>
      </el-alert>
      <el-form ref="linkFormRef" :model="linkForm" :rules="linkRules" label-width="100px">
        <el-form-item label="关联对账单" prop="reconciliationId">
          <el-select v-model="linkForm.reconciliationId" placeholder="请选择对账单" style="width: 100%" @change="handleReconciliationSelect">
            <el-option v-for="item in linkableReconciliations" :key="item.id" :label="item.reconciliationNo" :value="item.id">
              <span>{{ item.reconciliationNo }}</span>
              <span style="color: #999; margin-left: 10px;">{{ item.supplierName }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="关联订单">
          <el-transfer
            v-model="linkForm.orderIds"
            :data="linkableOrders"
            :titles="['可选订单', '已选订单']"
            :props="{ key: 'id', label: 'orderCode' }"
          />
        </el-form-item>
        <el-form-item label="关联说明">
          <el-input v-model="linkForm.linkRemark" type="textarea" :rows="2" placeholder="请输入关联说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="linkVisible = false">取消</el-button>
        <el-button type="primary" :loading="linkLoading" @click="submitLink">确认关联</el-button>
      </template>
    </el-dialog>

    <!-- 验真结果对话框 -->
    <el-dialog v-model="verifyVisible" title="发票验真" width="500px" destroy-on-close>
      <el-result
        v-if="verifyResult"
        :icon="verifyResult.success ? 'success' : 'error'"
        :title="verifyResult.success ? '验真通过' : '验真失败'"
        :sub-title="verifyResult.message"
      >
        <template #extra>
          <el-button type="primary" @click="verifyVisible = false">确定</el-button>
        </template>
      </el-result>
      <div v-else class="verify-loading">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <p>正在验真中，请稍候...</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  getInvoiceList,
  getInvoiceDetail,
  uploadInvoice,
  auditInvoice,
  verifyInvoice,
  linkInvoice,
  getLinkableOrders
} from '@/api/finance'
import { getSupplierList } from '@/api/supplier'
import { getReconciliationList } from '@/api/finance'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])
const reconciliationList = ref([])
const statistics = ref({})
const selectedRows = ref([])

const queryParams = reactive({
  invoiceNo: '',
  supplierName: '',
  invoiceType: null,
  verifyStatus: null,
  auditStatus: null,
  page: 1,
  pageSize: 10
})

// 图表
const typeChartRef = ref()
const monthlyChartRef = ref()
let typeChart = null
let monthlyChart = null

// 上传
const uploadVisible = ref(false)
const uploadLoading = ref(false)
const uploadFormRef = ref()
const uploadRef = ref()
const uploadForm = reactive({
  invoiceNo: '',
  invoiceType: null,
  supplierId: null,
  invoiceDate: '',
  invoiceAmount: 0,
  taxAmount: 0,
  taxCode: '',
  invoiceCompany: '',
  reconciliationId: null,
  fileUrl: '',
  fileName: '',
  remark: ''
})

const uploadRules = {
  invoiceNo: [{ required: true, message: '请输入发票号码', trigger: 'blur' }],
  invoiceType: [{ required: true, message: '请选择发票类型', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  invoiceDate: [{ required: true, message: '请选择开票日期', trigger: 'change' }],
  invoiceAmount: [{ required: true, message: '请输入发票金额', trigger: 'blur' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})
const detailTab = ref('basic')

// 审核
const auditVisible = ref(false)
const auditLoading = ref(false)
const auditFormRef = ref()
const auditForm = reactive({
  id: null,
  auditResult: 2,
  rejectReason: '',
  auditOpinion: ''
})

const auditRules = {
  auditResult: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
  rejectReason: [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
}

// 勾稽
const linkVisible = ref(false)
const linkLoading = ref(false)
const linkData = ref({})
const linkableReconciliations = ref([])
const linkableOrders = ref([])
const linkFormRef = ref()
const linkForm = reactive({
  invoiceId: null,
  reconciliationId: null,
  orderIds: [],
  linkRemark: ''
})

const linkRules = {
  reconciliationId: [{ required: true, message: '请选择关联对账单', trigger: 'change' }]
}

// 验真
const verifyVisible = ref(false)
const verifyResult = ref(null)

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getInvoiceList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    statistics.value = res.data?.statistics || {}
    nextTick(() => {
      initTypeChart()
      initMonthlyChart()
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

// 获取对账单列表
const getReconciliations = async () => {
  try {
    const res = await getReconciliationList({ pageSize: 100, status: 2 })
    reconciliationList.value = res.data?.list || []
  } catch (error) {
    console.error('获取对账单列表失败：', error)
  }
}

// 格式化金额
const formatMoney = (value) => {
  if (!value) return '0.00'
  return value.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 初始化发票类型图表
const initTypeChart = () => {
  if (typeChartRef.value) {
    typeChart = echarts.init(typeChartRef.value)
    const data = [
      { value: statistics.value.type1Count || 0, name: '增值税专用发票', itemStyle: { color: '#F0C041' } },
      { value: statistics.value.type2Count || 0, name: '增值税普通发票', itemStyle: { color: '#67C23A' } },
      { value: statistics.value.type3Count || 0, name: '电子发票', itemStyle: { color: '#409EFF' } }
    ]

    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}张 ({d}%)',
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
    typeChart.setOption(option)
  }
}

// 初始化月度统计图表
const initMonthlyChart = () => {
  if (monthlyChartRef.value) {
    monthlyChart = echarts.init(monthlyChartRef.value)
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
        textStyle: { color: '#1A1A1A', fontSize: 13 }
      },
      legend: {
        data: ['发票数量', '发票金额'],
        top: 0,
        right: 0,
        textStyle: { color: '#666' }
      },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: {
        type: 'category',
        data: months,
        axisLine: { lineStyle: { color: '#EBEBEB' } },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        axisTick: { show: false }
      },
      yAxis: [
        {
          type: 'value',
          name: '数量(张)',
          nameTextStyle: { color: '#7A7A7A', fontSize: 12 },
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#7A7A7A', fontSize: 12 },
          splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
        },
        {
          type: 'value',
          name: '金额(元)',
          nameTextStyle: { color: '#7A7A7A', fontSize: 12 },
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#7A7A7A', fontSize: 12 },
          splitLine: { show: false }
        }
      ],
      series: [
        {
          name: '发票数量',
          type: 'bar',
          barWidth: '40%',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#F0C041' },
              { offset: 1, color: '#D4A830' }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          data: [0, 0, 0, 0, 0, 0]
        },
        {
          name: '发票金额',
          type: 'line',
          yAxisIndex: 1,
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 3, color: '#67C23A' },
          itemStyle: { color: '#67C23A', borderWidth: 2 },
          data: [0, 0, 0, 0, 0, 0]
        }
      ]
    }
    monthlyChart.setOption(option)
  }
}

// 窗口大小变化
const handleResize = () => {
  typeChart?.resize()
  monthlyChart?.resize()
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
  queryParams.invoiceNo = ''
  queryParams.supplierName = ''
  queryParams.invoiceType = null
  queryParams.verifyStatus = null
  queryParams.auditStatus = null
  handleQuery()
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 批量验真
const handleBatchVerify = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择需要验真的发票')
    return
  }
  ElMessage.info('批量验真功能开发中')
}

// 上传发票
const handleUpload = () => {
  uploadForm.invoiceNo = ''
  uploadForm.invoiceType = null
  uploadForm.supplierId = null
  uploadForm.invoiceDate = ''
  uploadForm.invoiceAmount = 0
  uploadForm.taxAmount = 0
  uploadForm.taxCode = ''
  uploadForm.invoiceCompany = ''
  uploadForm.reconciliationId = null
  uploadForm.fileUrl = ''
  uploadForm.fileName = ''
  uploadForm.remark = ''
  uploadVisible.value = true
}

const handleFileChange = (file) => {
  uploadForm.fileName = file.name
}

const handleFileRemove = () => {
  uploadForm.fileName = ''
}

const submitUpload = async () => {
  await uploadFormRef.value?.validate()
  uploadLoading.value = true
  try {
    await uploadInvoice(uploadForm)
    ElMessage.success('发票登记成功')
    uploadVisible.value = false
    getList()
  } catch (error) {
    console.error('上传失败：', error)
  } finally {
    uploadLoading.value = false
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getInvoiceDetail(row.id)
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

// 审核
const handleAudit = (row) => {
  auditForm.id = row.id
  auditForm.auditResult = 2
  auditForm.rejectReason = ''
  auditForm.auditOpinion = ''
  auditVisible.value = true
}

const submitAudit = async () => {
  await auditFormRef.value?.validate()
  auditLoading.value = true
  try {
    await auditInvoice(auditForm.id, auditForm)
    ElMessage.success('审核成功')
    auditVisible.value = false
    getList()
  } catch (error) {
    console.error('审核失败：', error)
  } finally {
    auditLoading.value = false
  }
}

// 验真
const handleVerify = async (row) => {
  verifyVisible.value = true
  verifyResult.value = null
  try {
    const res = await verifyInvoice(row.id)
    verifyResult.value = {
      success: res.data?.verified || false,
      message: res.data?.message || '验真完成'
    }
    getList()
  } catch (error) {
    console.error('验真失败：', error)
    verifyResult.value = {
      success: false,
      message: '验真请求失败，请稍后重试'
    }
  }
}

// 勾稽
const handleLink = async (row) => {
  linkData.value = row
  linkForm.invoiceId = row.id
  linkForm.reconciliationId = null
  linkForm.orderIds = []
  linkForm.linkRemark = ''

  // 获取可关联对账单
  try {
    const res = await getReconciliationList({ supplierId: row.supplierId, status: 2, pageSize: 100 })
    linkableReconciliations.value = res.data?.list || []
  } catch (error) {
    console.error('获取对账单失败：', error)
  }

  linkVisible.value = true
}

const handleReconciliationSelect = async (reconciliationId) => {
  if (reconciliationId) {
    try {
      const res = await getLinkableOrders(linkForm.invoiceId)
      linkableOrders.value = (res.data || []).map(item => ({
        id: item.id,
        orderCode: item.orderCode,
        disabled: false
      }))
    } catch (error) {
      console.error('获取订单失败：', error)
    }
  }
}

const submitLink = async () => {
  await linkFormRef.value?.validate()
  linkLoading.value = true
  try {
    await linkInvoice(linkForm)
    ElMessage.success('勾稽关联成功')
    linkVisible.value = false
    getList()
  } catch (error) {
    console.error('关联失败：', error)
  } finally {
    linkLoading.value = false
  }
}

// 下载
const handleDownload = (row) => {
  if (row.fileUrl) {
    window.open(row.fileUrl, '_blank')
  } else {
    ElMessage.warning('暂无可下载文件')
  }
}

// 获取验真状态标签类型
const getVerifyTagType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

// 获取审核标签类型
const getAuditTagType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
  getSuppliers()
  getReconciliations()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  typeChart?.dispose()
  monthlyChart?.dispose()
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

  &.amount .stat-icon {
    background: linear-gradient(135deg, #409EFF 0%, #1890FF 100%);
  }

  &.verified .stat-icon {
    background: linear-gradient(135deg, #67C23A 0%, #52C41A 100%);
  }

  &.linked .stat-icon {
    background: linear-gradient(135deg, #E6A23C 0%, #D4940A 100%);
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

.amount-total {
  color: #F0C041;
  font-weight: 600;
}

.text-muted {
  color: #A0A0A0;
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

// 发票预览
.invoice-preview {
  display: flex;
  justify-content: center;
  min-height: 200px;
  background: #FAFAFA;
  border-radius: 12px;
  padding: 20px;
}

// 上传区域
.upload-area {
  :deep(.el-upload--picture-card) {
    width: 100px;
    height: 100px;
    border-radius: 12px;
  }
}

// 验真加载
.verify-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #7A7A7A;

  .el-icon {
    color: #F0C041;
    margin-bottom: 16px;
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
