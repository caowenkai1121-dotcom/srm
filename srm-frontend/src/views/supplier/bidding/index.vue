<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="招标类型">
          <el-select v-model="queryParams.bidType" placeholder="请选择类型" clearable>
            <el-option label="公开招标" :value="1" />
            <el-option label="邀请招标" :value="2" />
            <el-option label="线上定价" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>可投标项目</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待投标" name="pending" />
        <el-tab-pane label="已投标" name="submitted" />
      </el-tabs>

      <!-- 待投标列表 -->
      <el-table v-if="activeTab === 'pending'" v-loading="loading" :data="pendingList" border stripe>
        <el-table-column prop="projectCode" label="项目编号" width="150" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="bidTypeName" label="招标类型" width="100" />
        <el-table-column prop="budgetAmount" label="预算金额" width="120">
          <template #default="{ row }">
            ¥{{ row.budgetAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="bidEndTime" label="截止时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.bidEndTime) }}
          </template>
        </el-table-column>
        <el-table-column label="剩余时间" width="120">
          <template #default="{ row }">
            <span :class="getTimeClass(row.bidEndTime)">
              {{ getRemainingTime(row.bidEndTime) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看详情</el-button>
            <el-button type="success" @click="handleBid(row)">投标</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 已投标列表 -->
      <el-table v-if="activeTab === 'submitted'" v-loading="loading" :data="submittedList" border stripe>
        <el-table-column prop="projectCode" label="项目编号" width="150" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="bidAmount" label="投标金额" width="120">
          <template #default="{ row }">
            ¥{{ row.bidAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="bidTime" label="投标时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.bidTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="bidStatusName" label="投标状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getBidStatusTagType(row.bidStatus)">{{ row.bidStatusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="综合得分" width="100">
          <template #default="{ row }">
            {{ row.totalScore || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="ranking" label="排名" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.ranking === 1" type="danger">{{ row.ranking }}</el-tag>
            <el-tag v-else-if="row.ranking && row.ranking <= 3" type="warning">{{ row.ranking }}</el-tag>
            <span v-else>{{ row.ranking || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewBid(row)">查看投标</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 项目详情对话框 -->
    <el-dialog v-model="detailVisible" title="招标项目详情" width="900px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="项目编号">{{ currentProject.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentProject.projectName }}</el-descriptions-item>
        <el-descriptions-item label="招标类型">{{ currentProject.bidTypeName }}</el-descriptions-item>
        <el-descriptions-item label="预算金额">¥{{ currentProject.budgetAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="评标方法">{{ currentProject.evaluationMethodName }}</el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ formatDateTime(currentProject.bidEndTime) }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentProject.contactPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentProject.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="交货地址">{{ currentProject.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="3">{{ currentProject.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="技术要求" :span="3">{{ currentProject.requirements || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 物料明细 -->
      <el-divider content-position="left">招标物料明细</el-divider>
      <el-table :data="currentProject.items" border size="small">
        <el-table-column prop="itemCode" label="物料编码" width="120" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="estimatedPrice" label="预估单价" width="100">
          <template #default="{ row }">
            ¥{{ row.estimatedPrice?.toFixed(2) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" width="110" />
      </el-table>

      <!-- 招标文件 -->
      <el-divider content-position="left">招标文件</el-divider>
      <el-table :data="currentProject.files" border size="small">
        <el-table-column prop="fileName" label="文件名称" min-width="200" />
        <el-table-column prop="fileTypeName" label="文件类型" width="100" />
        <el-table-column prop="fileSize" label="文件大小" width="100">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="downloadFile(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 投标对话框 -->
    <el-dialog v-model="bidVisible" title="提交投标" width="900px" destroy-on-close>
      <el-alert type="warning" :closable="false" style="margin-bottom: 15px">
        <template #title>
          请仔细核对投标信息，提交后不可修改
        </template>
      </el-alert>

      <el-form ref="bidFormRef" :model="bidForm" :rules="bidRules" label-width="100px">
        <el-form-item label="投标总金额">
          <el-input-number
            v-model="bidForm.totalAmount"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 200px"
          />
          <span style="margin-left: 10px">元</span>
        </el-form-item>

        <el-divider content-position="left">物料报价明细</el-divider>

        <el-table :data="bidForm.items" border size="small">
          <el-table-column prop="itemCode" label="物料编码" width="100" />
          <el-table-column prop="itemName" label="物料名称" width="120" />
          <el-table-column prop="specification" label="规格" width="100" />
          <el-table-column prop="unit" label="单位" width="60" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="报价单价" width="120">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quotePrice"
                size="small"
                :min="0"
                :precision="2"
                controls-position="right"
                @change="calculateAmount(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="报价金额" width="100">
            <template #default="{ row }">
              ¥{{ (row.quantity * row.quotePrice || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="交货天数" width="100">
            <template #default="{ row }">
              <el-input-number
                v-model="row.deliveryDays"
                size="small"
                :min="1"
                controls-position="right"
              />
            </template>
          </el-table-column>
        </el-table>

        <div class="bid-summary">
          <span>报价合计：<b>¥{{ calculateTotal().toFixed(2) }}</b></span>
        </div>

        <el-form-item label="投标说明">
          <el-input
            v-model="bidForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入投标说明"
          />
        </el-form-item>

        <el-form-item label="联系人">
          <el-input v-model="bidForm.contactPerson" placeholder="请输入联系人" style="width: 200px" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="bidForm.contactPhone" placeholder="请输入联系电话" style="width: 200px" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="bidVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBid">提交投标</el-button>
      </template>
    </el-dialog>

    <!-- 投标详情对话框 -->
    <el-dialog v-model="viewBidVisible" title="投标详情" width="800px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目名称">{{ viewBidData.projectName }}</el-descriptions-item>
        <el-descriptions-item label="投标金额">¥{{ viewBidData.bidAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="投标时间">{{ formatDateTime(viewBidData.bidTime) }}</el-descriptions-item>
        <el-descriptions-item label="投标状态">
          <el-tag :type="getBidStatusTagType(viewBidData.bidStatus)">{{ viewBidData.bidStatusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="综合得分">{{ viewBidData.totalScore || '-' }}</el-descriptions-item>
        <el-descriptions-item label="排名">{{ viewBidData.ranking || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">报价明细</el-divider>
      <el-table :data="viewBidData.items" border size="small">
        <el-table-column prop="itemCode" label="物料编码" width="100" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="unitPrice" label="报价单价" width="100">
          <template #default="{ row }">
            ¥{{ row.unitPrice?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="报价金额" width="100">
          <template #default="{ row }">
            ¥{{ row.amount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getSupplierBidProjects,
  submitBid,
  getSupplierBidRecords,
  getTenderDetail
} from '@/api/bidding'
import { getBidProjectDetail } from '@/api/bidding'

const loading = ref(false)
const activeTab = ref('pending')
const pendingList = ref([])
const submittedList = ref([])

const queryParams = reactive({
  projectName: '',
  bidType: null
})

// 项目详情
const detailVisible = ref(false)
const currentProject = ref({})

// 投标
const bidVisible = ref(false)
const bidFormRef = ref(null)
const bidForm = reactive({
  projectId: null,
  totalAmount: 0,
  remark: '',
  contactPerson: '',
  contactPhone: '',
  items: []
})

const bidRules = {
  totalAmount: [{ required: true, message: '请输入投标金额', trigger: 'blur' }]
}

// 查看投标
const viewBidVisible = ref(false)
const viewBidData = ref({})

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (!size) return '-'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / 1024 / 1024).toFixed(2) + ' MB'
}

// 获取剩余时间
const getRemainingTime = (endTime) => {
  if (!endTime) return '-'
  const end = new Date(endTime)
  const now = new Date()
  const diff = end - now

  if (diff < 0) return '已截止'

  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))

  if (days > 0) return `${days}天${hours}小时`
  return `${hours}小时`
}

// 获取时间样式
const getTimeClass = (endTime) => {
  if (!endTime) return ''
  const end = new Date(endTime)
  const now = new Date()
  const diff = end - now

  if (diff < 0) return 'time-expired'
  if (diff < 24 * 60 * 60 * 1000) return 'time-urgent'
  return 'time-normal'
}

// 获取待投标列表
const getPendingList = async () => {
  loading.value = true
  try {
    const res = await getSupplierBidProjects()
    pendingList.value = res.data || []
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 获取已投标列表
const getSubmittedList = async () => {
  loading.value = true
  try {
    const res = await getSupplierBidRecords()
    submittedList.value = res.data || []
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  if (activeTab.value === 'pending') {
    getPendingList()
  } else {
    getSubmittedList()
  }
}

// 重置
const resetQuery = () => {
  queryParams.projectName = ''
  queryParams.bidType = null
  handleQuery()
}

// 切换Tab
const handleTabChange = (tab) => {
  if (tab === 'pending') {
    getPendingList()
  } else {
    getSubmittedList()
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getBidProjectDetail(row.id)
    currentProject.value = res.data || {}
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 投标
const handleBid = async (row) => {
  try {
    const res = await getBidProjectDetail(row.id)
    const project = res.data || {}

    bidForm.projectId = row.id
    bidForm.totalAmount = 0
    bidForm.remark = ''
    bidForm.contactPerson = ''
    bidForm.contactPhone = ''
    bidForm.items = (project.items || []).map(item => ({
      bidItemId: item.id,
      itemCode: item.itemCode,
      itemName: item.itemName,
      specification: item.specification,
      unit: item.unit,
      quantity: item.quantity,
      quotePrice: item.estimatedPrice || 0,
      deliveryDays: 30
    }))

    bidVisible.value = true
  } catch (error) {
    console.error('获取项目详情失败：', error)
  }
}

// 计算金额
const calculateAmount = (row) => {
  // 触发响应式更新
}

// 计算总价
const calculateTotal = () => {
  return bidForm.items.reduce((sum, item) => sum + (item.quantity * item.quotePrice || 0), 0)
}

// 提交投标
const submitBidForm = async () => {
  try {
    await bidFormRef.value.validate()

    await ElMessageBox.confirm('确定提交投标吗？提交后不可修改。', '确认投标', {
      confirmButtonText: '确定提交',
      cancelButtonText: '取消',
      type: 'info'
    })

    const data = {
      totalAmount: calculateTotal(),
      remark: bidForm.remark,
      items: bidForm.items.map(item => ({
        bidItemId: item.bidItemId,
        quotePrice: item.quotePrice,
        deliveryDays: item.deliveryDays
      }))
    }

    await submitBid(bidForm.projectId, data)
    ElMessage.success('投标提交成功')
    bidVisible.value = false
    getPendingList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败：', error)
    }
  }
}

// 查看投标详情
const handleViewBid = async (row) => {
  try {
    const res = await getTenderDetail(row.id)
    viewBidData.value = {
      ...row,
      ...(res.data || {})
    }
    viewBidVisible.value = true
  } catch (error) {
    console.error('获取投标详情失败：', error)
  }
}

// 下载文件
const downloadFile = (row) => {
  ElMessage.info('文件下载功能开发中')
}

// 获取投标状态标签类型
const getBidStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'success', 4: 'danger' }
  return types[status] || 'info'
}

onMounted(() => {
  getPendingList()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time-expired {
  color: #f56c6c;
}

.time-urgent {
  color: #e6a23c;
  font-weight: bold;
}

.time-normal {
  color: #67c23a;
}

.bid-summary {
  margin: 15px 0;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  text-align: right;

  b {
    font-size: 18px;
    color: #f56c6c;
  }
}
</style>
