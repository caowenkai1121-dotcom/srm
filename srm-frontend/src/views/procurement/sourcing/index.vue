<template>
  <div class="sourcing-container">
    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card primary">
        <div class="stat-icon">
          <el-icon :size="28"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statsData.total || 0 }}</div>
          <div class="stat-label">需求总数</div>
        </div>
      </div>
      <div class="stat-card warning">
        <div class="stat-icon">
          <el-icon :size="28"><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statsData.pending || 0 }}</div>
          <div class="stat-label">待审批</div>
        </div>
      </div>
      <div class="stat-card success">
        <div class="stat-icon">
          <el-icon :size="28"><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statsData.approved || 0 }}</div>
          <div class="stat-label">已审批</div>
        </div>
      </div>
      <div class="stat-card info">
        <div class="stat-icon">
          <el-icon :size="28"><TrendCharts /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ statsData.converted || 0 }}</div>
          <div class="stat-label">已转招标</div>
        </div>
      </div>
    </div>

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="需求列表" name="list">
        <!-- 搜索栏 -->
        <div class="search-section">
          <el-form :model="queryParams" inline>
            <el-form-item label="需求编号">
              <el-input v-model="queryParams.requestCode" placeholder="请输入需求编号" clearable style="width: 160px" />
            </el-form-item>
            <el-form-item label="需求名称">
              <el-input v-model="queryParams.requestName" placeholder="请输入需求名称" clearable style="width: 180px" />
            </el-form-item>
            <el-form-item label="需求类型">
              <el-select v-model="queryParams.requestType" placeholder="请选择类型" clearable style="width: 140px">
                <el-option label="物资采购" :value="1" />
                <el-option label="工程采购" :value="2" />
                <el-option label="服务采购" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item label="紧急程度">
              <el-select v-model="queryParams.urgency" placeholder="请选择" clearable style="width: 120px">
                <el-option label="普通" :value="1" />
                <el-option label="紧急" :value="2" />
                <el-option label="特急" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 120px">
                <el-option label="草稿" :value="0" />
                <el-option label="审批中" :value="1" />
                <el-option label="已审批" :value="2" />
                <el-option label="已转招标" :value="3" />
                <el-option label="已取消" :value="4" />
              </el-select>
            </el-form-item>
            <el-form-item label="申请日期">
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
              <div class="search-buttons">
                <el-button type="primary" @click="handleQuery">
                  <el-icon><Search /></el-icon>
                  查询
                </el-button>
                <el-button @click="resetQuery">
                  <el-icon><Refresh /></el-icon>
                  重置
                </el-button>
              </div>
            </el-form-item>
          </el-form>
        </div>

        <!-- 数据表格 -->
        <div class="content-card">
          <div class="card-header">
            <span class="card-title">
              <el-icon><List /></el-icon>
              寻源需求列表
            </span>
            <div class="card-actions">
              <el-button type="primary" @click="handleAdd">
                <el-icon><Plus /></el-icon>
                新增需求
              </el-button>
              <el-button @click="handleExport">
                <el-icon><Download /></el-icon>
                导出数据
              </el-button>
            </div>
          </div>

          <el-table v-loading="loading" :data="tableData" border stripe @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column prop="requestCode" label="需求编号" width="130" />
            <el-table-column prop="requestName" label="需求名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="requestTypeName" label="需求类型" width="100" />
            <el-table-column prop="urgencyName" label="紧急程度" width="90">
              <template #default="{ row }">
                <el-tag :type="getUrgencyTagType(row.urgency)" effect="light">{{ row.urgencyName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="budgetAmount" label="预算金额" width="120">
              <template #default="{ row }">
                <span class="amount-text">{{ formatMoney(row.budgetAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="applicantName" label="申请人" width="100" />
            <el-table-column prop="deptName" label="申请部门" width="120" />
            <el-table-column prop="expectDate" label="期望日期" width="110" />
            <el-table-column prop="statusName" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)" effect="light">{{ row.statusName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160" />
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button type="primary" link size="small" @click="handleView(row)">
                    <el-icon><View /></el-icon>
                    查看
                  </el-button>
                  <el-button v-if="row.status === 0" type="primary" link size="small" @click="handleEdit(row)">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-button>
                  <el-button v-if="row.status === 0" type="success" link size="small" @click="handleSubmit(row)">
                    <el-icon><Promotion /></el-icon>
                    提交审批
                  </el-button>
                  <el-button v-if="row.status === 1" type="success" link size="small" @click="handleApprove(row)">
                    <el-icon><CircleCheck /></el-icon>
                    审批通过
                  </el-button>
                  <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleReject(row)">
                    <el-icon><CircleClose /></el-icon>
                    驳回
                  </el-button>
                  <el-button v-if="row.status === 2" type="primary" link size="small" @click="handleConvert(row)">
                    <el-icon><Switch /></el-icon>
                    转招标
                  </el-button>
                  <el-button v-if="row.status >= 3" type="primary" link size="small" @click="handleViewProject(row)">
                    <el-icon><Link /></el-icon>
                    查看招标
                  </el-button>
                  <el-button v-if="row.status === 0" type="danger" link size="small" @click="handleDelete(row)">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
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
        </div>
      </el-tab-pane>

      <!-- 需求提报表单 -->
      <el-tab-pane label="需求提报" name="submit">
        <div class="content-card">
          <div class="card-header">
            <span class="card-title">
              <el-icon><EditPen /></el-icon>
              需求提报表单
            </span>
          </div>
          <RequestForm @success="handleFormSuccess" @cancel="activeTab = 'list'" />
        </div>
      </el-tab-pane>

      <!-- 审批流程 -->
      <el-tab-pane label="审批管理" name="approval">
        <div class="content-card">
          <div class="card-header">
            <span class="card-title">
              <el-icon><Finished /></el-icon>
              需求审批流程
            </span>
            <div class="card-actions">
              <el-button type="success" :disabled="selectedRows.length === 0" @click="handleBatchApprove">
                <el-icon><CircleCheck /></el-icon>
                批量审批通过
              </el-button>
              <el-button type="warning" :disabled="selectedRows.length === 0" @click="handleBatchReject">
                <el-icon><CircleClose /></el-icon>
                批量驳回
              </el-button>
            </div>
          </div>
          <ApprovalList ref="approvalListRef" @selection-change="handleSelectionChange" />
        </div>
      </el-tab-pane>

      <!-- 询价管理 -->
      <el-tab-pane label="询价管理" name="inquiry">
        <div class="content-card">
          <div class="card-header">
            <span class="card-title">
              <el-icon><ChatDotRound /></el-icon>
              询价管理
            </span>
            <div class="card-actions">
              <el-button type="primary" @click="handleCreateInquiry">
                <el-icon><Plus /></el-icon>
                新建询价
              </el-button>
            </div>
          </div>
          <InquiryList ref="inquiryListRef" />
        </div>
      </el-tab-pane>

      <!-- 报价对比 -->
      <el-tab-pane label="报价对比" name="compare">
        <div class="content-card">
          <div class="card-header">
            <span class="card-title">
              <el-icon><DataAnalysis /></el-icon>
              报价对比分析
            </span>
          </div>
          <QuoteCompare ref="quoteCompareRef" />
        </div>
      </el-tab-pane>

      <!-- 历史价格 -->
      <el-tab-pane label="历史价格" name="history">
        <div class="content-card">
          <div class="card-header">
            <span class="card-title">
              <el-icon><TrendCharts /></el-icon>
              历史价格参考
            </span>
          </div>
          <HistoryPrice ref="historyPriceRef" />
        </div>
      </el-tab-pane>

      <!-- 询价模板 -->
      <el-tab-pane label="询价模板" name="template">
        <div class="content-card">
          <div class="card-header">
            <span class="card-title">
              <el-icon><Document /></el-icon>
              询价模板管理
            </span>
            <div class="card-actions">
              <el-button type="primary" @click="handleAddTemplate">
                <el-icon><Plus /></el-icon>
                新建模板
              </el-button>
            </div>
          </div>
          <TemplateList ref="templateListRef" @edit="handleEditTemplate" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增/编辑需求对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="1100px" destroy-on-close>
      <RequestForm
        v-if="dialogVisible"
        :edit-data="editData"
        :is-edit="isEdit"
        @success="handleFormSuccess"
        @cancel="dialogVisible = false"
      />
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="需求详情" width="1000px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="需求编号">{{ detailData.requestCode }}</el-descriptions-item>
        <el-descriptions-item label="需求名称">{{ detailData.requestName }}</el-descriptions-item>
        <el-descriptions-item label="需求类型">{{ detailData.requestTypeName }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">
          <el-tag :type="getUrgencyTagType(detailData.urgency)" effect="light">{{ detailData.urgencyName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预算金额">
          <span class="amount-text">{{ formatMoney(detailData.budgetAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(detailData.status)" effect="light">{{ detailData.statusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailData.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="申请部门">{{ detailData.deptName }}</el-descriptions-item>
        <el-descriptions-item label="期望日期">{{ detailData.expectDate }}</el-descriptions-item>
        <el-descriptions-item label="交货地址" :span="3">{{ detailData.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款条件" :span="3">{{ detailData.paymentTerms || '-' }}</el-descriptions-item>
        <el-descriptions-item label="需求描述" :span="3">{{ detailData.requirementDesc || '-' }}</el-descriptions-item>
        <el-descriptions-item label="技术要求" :span="3">{{ detailData.technicalRequirement || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.approverName" label="审批人">{{ detailData.approverName }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.approvalTime" label="审批时间">{{ detailData.approvalTime }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.approvalOpinion" label="审批意见" :span="3">{{ detailData.approvalOpinion }}</el-descriptions-item>
      </el-descriptions>

      <!-- 物料明细 -->
      <el-divider content-position="left">物料明细</el-divider>
      <el-table :data="detailData.items" border size="small">
        <el-table-column prop="itemCode" label="物料编码" width="120" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="estimatedPrice" label="预估单价" width="100">
          <template #default="{ row }">
            {{ formatMoney(row.estimatedPrice) }}
          </template>
        </el-table-column>
        <el-table-column prop="estimatedAmount" label="预估金额" width="100">
          <template #default="{ row }">
            {{ formatMoney(row.estimatedAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" width="110" />
      </el-table>

      <!-- 审批流程 -->
      <el-divider content-position="left">审批流程</el-divider>
      <ApprovalTimeline :request-id="detailData.id" />
    </el-dialog>

    <!-- 审批意见对话框 -->
    <el-dialog v-model="approvalVisible" :title="approvalTitle" width="500px">
      <el-form :model="approvalForm" label-width="80px">
        <el-form-item label="审批意见">
          <el-input v-model="approvalForm.approvalOpinion" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approvalVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApproval">确定</el-button>
      </template>
    </el-dialog>

    <!-- 询价模板编辑对话框 -->
    <el-dialog v-model="templateDialogVisible" :title="templateDialogTitle" width="800px" destroy-on-close>
      <TemplateForm
        v-if="templateDialogVisible"
        :edit-data="templateEditData"
        :is-edit="isTemplateEdit"
        @success="handleTemplateSuccess"
        @cancel="templateDialogVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  getSourcingRequestList, getSourcingRequestDetail, addSourcingRequest, updateSourcingRequest,
  deleteSourcingRequest, submitSourcingRequest, approveSourcingRequest, rejectSourcingRequest,
  cancelSourcingRequest, convertToProject, exportSourcingRequest, getSourcingStats
} from '@/api/sourcing'
import RequestForm from './components/RequestForm.vue'
import ApprovalList from './components/ApprovalList.vue'
import ApprovalTimeline from './components/ApprovalTimeline.vue'
import InquiryList from './components/InquiryList.vue'
import QuoteCompare from './components/QuoteCompare.vue'
import HistoryPrice from './components/HistoryPrice.vue'
import TemplateList from './components/TemplateList.vue'
import TemplateForm from './components/TemplateForm.vue'

const router = useRouter()

// 状态
const activeTab = ref('list')
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedRows = ref([])

// 统计数据
const statsData = ref({
  total: 0,
  pending: 0,
  approved: 0,
  converted: 0
})

// 查询参数
const queryParams = reactive({
  requestCode: '',
  requestName: '',
  requestType: null,
  urgency: null,
  status: null,
  dateRange: [],
  page: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const editData = ref(null)

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 审批
const approvalVisible = ref(false)
const approvalTitle = ref('')
const approvalForm = reactive({
  id: null,
  approvalOpinion: '',
  isApprove: true
})

// 模板
const templateDialogVisible = ref(false)
const templateDialogTitle = ref('')
const isTemplateEdit = ref(false)
const templateEditData = ref(null)

// 子组件引用
const approvalListRef = ref(null)
const inquiryListRef = ref(null)
const quoteCompareRef = ref(null)
const historyPriceRef = ref(null)
const templateListRef = ref(null)

// 获取统计数据
const getStats = async () => {
  try {
    const res = await getSourcingStats()
    statsData.value = res.data || {}
  } catch (error) {
    console.error('获取统计数据失败：', error)
  }
}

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
    const res = await getSourcingRequestList(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.requestCode = ''
  queryParams.requestName = ''
  queryParams.requestType = null
  queryParams.urgency = null
  queryParams.status = null
  queryParams.dateRange = []
  handleQuery()
}

// Tab切换
const handleTabChange = (tab) => {
  if (tab === 'list') {
    getList()
    getStats()
  }
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增寻源需求'
  isEdit.value = false
  editData.value = null
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑寻源需求'
  isEdit.value = true
  try {
    const res = await getSourcingRequestDetail(row.id)
    editData.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getSourcingRequestDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除需求【${row.requestName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSourcingRequest(row.id)
    ElMessage.success('删除成功')
    getList()
    getStats()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 提交审批
const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm(`确定提交需求【${row.requestName}】进行审批吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await submitSourcingRequest(row.id)
    ElMessage.success('提交成功')
    getList()
    getStats()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 审批通过
const handleApprove = (row) => {
  approvalTitle.value = '审批通过'
  approvalForm.id = row.id
  approvalForm.approvalOpinion = ''
  approvalForm.isApprove = true
  approvalVisible.value = true
}

// 驳回
const handleReject = (row) => {
  approvalTitle.value = '审批驳回'
  approvalForm.id = row.id
  approvalForm.approvalOpinion = ''
  approvalForm.isApprove = false
  approvalVisible.value = true
}

// 确认审批
const confirmApproval = async () => {
  try {
    if (approvalForm.isApprove) {
      await approveSourcingRequest(approvalForm.id, approvalForm.approvalOpinion)
      ElMessage.success('审批通过')
    } else {
      await rejectSourcingRequest(approvalForm.id, approvalForm.approvalOpinion)
      ElMessage.success('已驳回')
    }
    approvalVisible.value = false
    getList()
    getStats()
  } catch (error) {
    console.error('审批失败：', error)
  }
}

// 取消
const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm(`确定取消需求【${row.requestName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelSourcingRequest(row.id)
    ElMessage.success('已取消')
    getList()
    getStats()
  } catch (error) {
    console.error('取消失败：', error)
  }
}

// 转招标
const handleConvert = async (row) => {
  try {
    await ElMessageBox.confirm(`确定将需求【${row.requestName}】转为招标项目吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await convertToProject(row.id)
    ElMessage.success('已转招标')
    router.push(`/procurement/bidding?projectId=${res.data}`)
  } catch (error) {
    console.error('转招标失败：', error)
  }
}

// 查看招标项目
const handleViewProject = (row) => {
  router.push(`/procurement/bidding?projectId=${row.projectId}`)
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 批量审批通过
const handleBatchApprove = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要审批的数据')
    return
  }
  try {
    await ElMessageBox.confirm(`确定批量审批通过选中的 ${selectedRows.value.length} 条数据吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const ids = selectedRows.value.map(row => row.id)
    await Promise.all(ids.map(id => approveSourcingRequest(id, '批量审批通过')))
    ElMessage.success('批量审批成功')
    getList()
    getStats()
    if (approvalListRef.value) {
      approvalListRef.value.refresh()
    }
  } catch (error) {
    console.error('批量审批失败：', error)
  }
}

// 批量驳回
const handleBatchReject = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要驳回的数据')
    return
  }
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '批量驳回', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入驳回原因'
    })
    const ids = selectedRows.value.map(row => row.id)
    await Promise.all(ids.map(id => rejectSourcingRequest(id, value)))
    ElMessage.success('批量驳回成功')
    getList()
    getStats()
    if (approvalListRef.value) {
      approvalListRef.value.refresh()
    }
  } catch (error) {
    console.error('批量驳回失败：', error)
  }
}

// 导出
const handleExport = async () => {
  try {
    ElMessage.info('正在导出，请稍候...')
    const params = { ...queryParams }
    if (params.dateRange && params.dateRange.length === 2) {
      params.startDate = params.dateRange[0]
      params.endDate = params.dateRange[1]
      delete params.dateRange
    }
    const response = await exportSourcingRequest(params)
    const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `寻源需求_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(link.href)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败')
  }
}

// 新建询价
const handleCreateInquiry = () => {
  activeTab.value = 'submit'
}

// 新建模板
const handleAddTemplate = () => {
  templateDialogTitle.value = '新建询价模板'
  isTemplateEdit.value = false
  templateEditData.value = null
  templateDialogVisible.value = true
}

// 编辑模板
const handleEditTemplate = (row) => {
  templateDialogTitle.value = '编辑询价模板'
  isTemplateEdit.value = true
  templateEditData.value = row
  templateDialogVisible.value = true
}

// 表单成功
const handleFormSuccess = () => {
  dialogVisible.value = false
  getList()
  getStats()
}

// 模板成功
const handleTemplateSuccess = () => {
  templateDialogVisible.value = false
  if (templateListRef.value) {
    templateListRef.value.refresh()
  }
}

// 格式化金额
const formatMoney = (value) => {
  if (value === null || value === undefined) return '¥0.00'
  return '¥' + Number(value).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'primary', 4: 'danger' }
  return types[status] || 'info'
}

// 获取紧急程度标签类型
const getUrgencyTagType = (urgency) => {
  const types = { 1: '', 2: 'warning', 3: 'danger' }
  return types[urgency] || ''
}

onMounted(() => {
  getList()
  getStats()
})
</script>

<style lang="scss" scoped>
.sourcing-container {
  padding: 24px;
  background: #F5F5F5;
  min-height: calc(100vh - 60px);
}

// 统计卡片
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
  transition: all 0.25s ease;
  position: relative;
  overflow: hidden;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.06);
  }

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 4px;
    height: 100%;
    background: var(--brand-color, #F0C041);
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    flex-shrink: 0;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }

  .stat-info {
    flex: 1;

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #1A1A1A;
      line-height: 1.25;
    }

    .stat-label {
      font-size: 13px;
      color: #7A7A7A;
      margin-top: 4px;
    }
  }

  &.primary {
    .stat-icon {
      background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%);
    }
    &::before { background: #F0C041; }
  }

  &.success {
    .stat-icon {
      background: linear-gradient(135deg, #52C41A 0%, #73D13D 100%);
    }
    &::before { background: #52C41A; }
  }

  &.warning {
    .stat-icon {
      background: linear-gradient(135deg, #FAAD14 0%, #FFC53D 100%);
    }
    &::before { background: #FAAD14; }
  }

  &.info {
    .stat-icon {
      background: linear-gradient(135deg, #1890FF 0%, #40A9FF 100%);
    }
    &::before { background: #1890FF; }
  }

  &.danger {
    .stat-icon {
      background: linear-gradient(135deg, #FF4D4F 0%, #FF7875 100%);
    }
    &::before { background: #FF4D4F; }
  }
}

// 主Tab
.main-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 20px;
    background: #fff;
    border-radius: 16px;
    padding: 0 24px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  }

  :deep(.el-tabs__nav-wrap::after) {
    display: none;
  }

  :deep(.el-tabs__item) {
    height: 56px;
    line-height: 56px;
    font-size: 15px;
    font-weight: 500;
    color: #7A7A7A;
    padding: 0 24px;
    transition: all 0.2s ease;

    &:hover {
      color: #F0C041;
    }

    &.is-active {
      color: #F0C041;
      font-weight: 600;
    }
  }

  :deep(.el-tabs__active-bar) {
    background: #F0C041;
    height: 3px;
    border-radius: 2px;
  }
}

// 搜索区域
.search-section {
  background: #fff;
  border-radius: 16px;
  padding: 20px 24px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 16px;
  }

  :deep(.el-form-item__label) {
    font-weight: 500;
    color: #4A4A4A;
    font-size: 13px;
  }

  .search-buttons {
    display: flex;
    gap: 8px;
  }
}

// 内容卡片
.content-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #F0F0F0;

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #1A1A1A;
    display: flex;
    align-items: center;
    gap: 8px;

    .el-icon {
      color: #F0C041;
      font-size: 18px;
    }
  }

  .card-actions {
    display: flex;
    gap: 8px;
  }
}

// 表格样式
:deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;

  th {
    background: #FFFCF5 !important;
    color: #1A1A1A;
    font-weight: 600;
    font-size: 13px;
    border-bottom: none;
  }

  td {
    border-bottom: 1px solid #F0F0F0;
  }

  tr:hover > td {
    background: #FFFCF5 !important;
  }
}

// 操作按钮
.action-buttons {
  display: inline-flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;

  .el-button {
    padding: 4px 8px;
    font-size: 13px;
  }
}

// 金额文本
.amount-text {
  color: #D4A830;
  font-weight: 600;
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 响应式
@media screen and (max-width: 1400px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 768px) {
  .sourcing-container {
    padding: 16px;
  }

  .stats-row {
    grid-template-columns: 1fr;
  }

  .search-section {
    :deep(.el-form-item) {
      margin-bottom: 12px;
      margin-right: 0;
    }
  }
}
</style>
