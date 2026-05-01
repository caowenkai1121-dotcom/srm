<template>
  <div class="opening-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="项目编号">
          <el-input v-model="queryParams.projectCode" placeholder="请输入项目编号" clearable />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="开标状态">
          <el-select v-model="queryParams.openingStatus" placeholder="请选择状态" clearable style="width: 140px">
            <el-option label="待开标" :value="1" />
            <el-option label="已开标" :value="2" />
          </el-select>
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

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>开标管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleBatchOpen" :disabled="!selectedRows.length">
              <el-icon><Unlock /></el-icon>批量开标
            </el-button>
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon>导出
            </el-button>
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
        <el-table-column prop="projectCode" label="项目编号" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleDetail(row)">{{ row.projectCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="bidTypeName" label="招标类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getBidTypeTagType(row.bidType)" effect="light">{{ row.bidTypeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="budgetAmount" label="预算金额" min-width="130" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ formatAmount(row.budgetAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="submittedSupplierCount" label="投标数" min-width="90" align="center">
          <template #default="{ row }">
            <el-badge :value="row.submittedSupplierCount || 0" :type="row.submittedSupplierCount > 0 ? 'primary' : 'info'" />
          </template>
        </el-table-column>
        <el-table-column prop="lowestBidAmount" label="最低报价" min-width="130" align="right">
          <template #default="{ row }">
            <span v-if="row.lowestBidAmount" class="text-success">¥{{ formatAmount(row.lowestBidAmount) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="highestBidAmount" label="最高报价" min-width="130" align="right">
          <template #default="{ row }">
            <span v-if="row.highestBidAmount" class="text-danger">¥{{ formatAmount(row.highestBidAmount) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="openBidTime" label="开标时间" min-width="160">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isExpired(row.openBidTime) && row.projectStatus === 2 }">
              {{ formatDateTime(row.openBidTime) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="projectStatusName" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.projectStatus)" effect="dark">
              {{ row.projectStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="240" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button v-if="row.projectStatus === 2" type="success" link @click="handleOpen(row)">
                <el-icon><Unlock /></el-icon>开标
              </el-button>
              <el-button v-if="row.projectStatus >= 3" type="primary" link @click="handleDetail(row)">
                <el-icon><View /></el-icon>开标详情
              </el-button>
              <el-button v-if="row.projectStatus >= 3" type="warning" link @click="handleInvalid(row)">
                <el-icon><Warning /></el-icon>废标处理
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
    </el-card>

    <!-- 开标详情对话框 -->
    <el-dialog v-model="detailVisible" title="开标详情" width="1100px" destroy-on-close>
      <div class="detail-header">
        <el-descriptions :column="4" border>
          <el-descriptions-item label="项目编号">{{ currentProject.projectCode }}</el-descriptions-item>
          <el-descriptions-item label="项目名称">{{ currentProject.projectName }}</el-descriptions-item>
          <el-descriptions-item label="预算金额">
            <span class="amount">¥{{ formatAmount(currentProject.budgetAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="投标数量">
            <el-tag type="primary">{{ currentProject.submittedSupplierCount || 0 }}家</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="最低报价">
            <span v-if="currentProject.lowestBidAmount" class="text-success">
              ¥{{ formatAmount(currentProject.lowestBidAmount) }}
            </span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="最高报价">
            <span v-if="currentProject.highestBidAmount" class="text-danger">
              ¥{{ formatAmount(currentProject.highestBidAmount) }}
            </span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="开标时间">{{ formatDateTime(currentProject.openBidTime) }}</el-descriptions-item>
          <el-descriptions-item label="开标人">{{ currentProject.openUser || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="chart-section" ref="chartRef"></div>

      <el-divider content-position="left">投标记录</el-divider>

      <el-table :data="openingRecords" border stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="tenderAmount" label="投标金额" min-width="130" align="right">
          <template #default="{ row }">
            <span :class="getAmountClass(row.tenderAmount, currentProject.budgetAmount)">
              ¥{{ formatAmount(row.tenderAmount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="bidTime" label="投标时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.bidTime) }}</template>
        </el-table-column>
        <el-table-column prop="openTime" label="开标时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.openTime) }}</template>
        </el-table-column>
        <el-table-column prop="openUser" label="开标人" min-width="100" />
        <el-table-column prop="isValid" label="状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isValid ? 'success' : 'danger'" effect="dark">
              {{ row.isValid ? '有效' : '废标' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="invalidReason" label="废标原因" min-width="150">
          <template #default="{ row }">{{ row.invalidReason || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button v-if="row.isValid" type="danger" link size="small" @click="markInvalid(row)">
                标记废标
              </el-button>
              <el-button v-else type="success" link size="small" @click="markValid(row)">
                恢复有效
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 废标处理对话框 -->
    <el-dialog v-model="invalidVisible" title="废标处理" width="700px" destroy-on-close>
      <el-alert type="warning" :closable="false" style="margin-bottom: 20px">
        <template #title>废标处理将影响评标结果，请谨慎操作</template>
      </el-alert>
      <el-form :model="invalidForm" label-width="100px">
        <el-form-item label="项目">
          <span>{{ currentProject.projectName }}</span>
        </el-form-item>
        <el-form-item label="选择投标" required>
          <el-select v-model="invalidForm.tenderId" placeholder="请选择要废标的投标" style="width: 100%" filterable>
            <el-option
              v-for="item in validTenders"
              :key="item.id"
              :label="`${item.supplierName} - ¥${formatAmount(item.tenderAmount)}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="废标原因" required>
          <el-select v-model="invalidForm.invalidReason" placeholder="请选择废标原因" style="width: 100%" allow-create filterable>
            <el-option label="投标文件未按要求密封" value="投标文件未按要求密封" />
            <el-option label="投标文件未按要求盖章" value="投标文件未按要求盖章" />
            <el-option label="投标报价超过预算" value="投标报价超过预算" />
            <el-option label="投标单位资格不符合要求" value="投标单位资格不符合要求" />
            <el-option label="投标文件内容不完整" value="投标文件内容不完整" />
            <el-option label="其他原因" value="其他原因" />
          </el-select>
        </el-form-item>
        <el-form-item label="详细说明">
          <el-input v-model="invalidForm.invalidDetail" type="textarea" :rows="3" placeholder="请输入详细说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="invalidVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmInvalid">确认废标</el-button>
      </template>
    </el-dialog>

    <!-- 开标确认对话框 -->
    <el-dialog v-model="openConfirmVisible" title="开标确认" width="600px" destroy-on-close>
      <el-alert type="info" :closable="false" style="margin-bottom: 20px">
        <template #title>开标后将公开所有投标信息，此操作不可撤销</template>
      </el-alert>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="项目名称">{{ openProject.projectName }}</el-descriptions-item>
        <el-descriptions-item label="投标数量">{{ openProject.submittedSupplierCount || 0 }}家</el-descriptions-item>
        <el-descriptions-item label="开标时间">{{ formatDateTime(openProject.openBidTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-form :model="openForm" label-width="100px" style="margin-top: 20px">
        <el-form-item label="备注">
          <el-input v-model="openForm.remark" type="textarea" :rows="2" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="openConfirmVisible = false">取消</el-button>
        <el-button type="success" @click="confirmOpen" :loading="openLoading">确认开标</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  getBidProjectList,
  openBidProject,
  getOpeningRecords,
  invalidBid
} from '@/api/bidding'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedRows = ref([])

const queryParams = reactive({
  projectCode: '',
  projectName: '',
  openingStatus: null,
  page: 1,
  pageSize: 10
})

// 当前项目
const currentProject = ref({})

// 开标详情
const detailVisible = ref(false)
const openingRecords = ref([])
const chartRef = ref(null)

// 废标处理
const invalidVisible = ref(false)
const invalidForm = reactive({
  tenderId: null,
  invalidReason: '',
  invalidDetail: ''
})
const validTenders = ref([])

// 开标确认
const openConfirmVisible = ref(false)
const openProject = ref({})
const openForm = reactive({ remark: '' })
const openLoading = ref(false)

// 格式化金额
const formatAmount = (amount) => {
  if (!amount && amount !== 0) return '0.00'
  return Number(amount).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 判断是否过期
const isExpired = (datetime) => {
  if (!datetime) return false
  return new Date(datetime) < new Date()
}

// 获取金额样式类
const getAmountClass = (amount, budget) => {
  if (!budget) return ''
  return amount <= budget ? 'text-success' : 'text-danger'
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getBidProjectList(queryParams)
    // 过滤出已发布及之后状态的项目
    tableData.value = (res.data?.records || []).filter(item => item.projectStatus >= 2)
    total.value = tableData.value.length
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
  queryParams.projectCode = ''
  queryParams.projectName = ''
  queryParams.openingStatus = null
  handleQuery()
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 批量开标
const handleBatchOpen = async () => {
  const unOpenItems = selectedRows.value.filter(item => item.projectStatus === 2)
  if (unOpenItems.length === 0) {
    ElMessage.warning('没有待开标的项目')
    return
  }
  try {
    await ElMessageBox.confirm(`确定批量开标 ${unOpenItems.length} 个项目吗？`, '批量开标确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    for (const item of unOpenItems) {
      await openBidProject(item.id)
    }
    ElMessage.success('批量开标成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 开标
const handleOpen = (row) => {
  openProject.value = row
  openForm.remark = ''
  openConfirmVisible.value = true
}

// 确认开标
const confirmOpen = async () => {
  openLoading.value = true
  try {
    await openBidProject(openProject.value.id)
    ElMessage.success('开标成功')
    openConfirmVisible.value = false
    getList()
  } catch (error) {
    console.error('开标失败：', error)
  } finally {
    openLoading.value = false
  }
}

// 查看开标详情
const handleDetail = async (row) => {
  currentProject.value = row
  try {
    const res = await getOpeningRecords(row.id)
    openingRecords.value = res.data || []
    detailVisible.value = true

    await nextTick()
    drawChart()
  } catch (error) {
    openingRecords.value = []
  }
}

// 绘制图表
const drawChart = () => {
  if (!chartRef.value || openingRecords.value.length === 0) return

  const chart = echarts.init(chartRef.value)
  const sortedRecords = [...openingRecords.value]
    .filter(r => r.isValid)
    .sort((a, b) => a.tenderAmount - b.tenderAmount)

  const option = {
    title: {
      text: '投标报价分布',
      left: 'center',
      textStyle: { fontSize: 14 }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        const data = params[0]
        return `${data.name}<br/>投标金额：¥${formatAmount(data.value)}`
      }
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
      data: sortedRecords.map(r => r.supplierName),
      axisLabel: { interval: 0, rotate: 20, fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      name: '金额(元)',
      axisLabel: {
        formatter: (value) => (value / 10000).toFixed(0) + '万'
      }
    },
    series: [{
      type: 'bar',
      data: sortedRecords.map(r => r.tenderAmount),
      itemStyle: {
        color: (params) => {
          const budget = currentProject.value.budgetAmount
          return params.value <= budget ? '#52C41A' : '#FF4D4F'
        }
      },
      label: {
        show: true,
        position: 'top',
        formatter: (params) => '¥' + formatAmount(params.value),
        fontSize: 10
      }
    }, {
      type: 'line',
      data: sortedRecords.map(() => currentProject.value.budgetAmount),
      lineStyle: { color: '#F0C041', type: 'dashed', width: 2 },
      symbol: 'none',
      name: '预算金额'
    }]
  }
  chart.setOption(option)
  window.addEventListener('resize', () => chart.resize())
}

// 标记废标
const markInvalid = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入废标原因', '废标确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入废标原因'
    })
    await invalidBid(row.tenderId, value)
    ElMessage.success('已标记为废标')
    // 刷新开标记录
    const res = await getOpeningRecords(currentProject.value.id)
    openingRecords.value = res.data || []
    await nextTick()
    drawChart()
  } catch (error) {
    // 取消不处理
  }
}

// 恢复有效
const markValid = async (row) => {
  try {
    await ElMessageBox.confirm('确定恢复该投标为有效吗？', '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await invalidBid(row.tenderId, '')
    ElMessage.success('已恢复为有效')
    const res = await getOpeningRecords(currentProject.value.id)
    openingRecords.value = res.data || []
    await nextTick()
    drawChart()
  } catch (error) {
    // 取消不处理
  }
}

// 废标处理
const handleInvalid = async (row) => {
  currentProject.value = row
  try {
    const res = await getOpeningRecords(row.id)
    validTenders.value = (res.data || []).filter(item => item.isValid)
  } catch (error) {
    validTenders.value = []
  }
  invalidForm.tenderId = null
  invalidForm.invalidReason = ''
  invalidForm.invalidDetail = ''
  invalidVisible.value = true
}

// 确认废标
const confirmInvalid = async () => {
  if (!invalidForm.tenderId) {
    ElMessage.warning('请选择要废标的投标')
    return
  }
  if (!invalidForm.invalidReason) {
    ElMessage.warning('请选择废标原因')
    return
  }
  try {
    await invalidBid(invalidForm.tenderId, invalidForm.invalidReason + (invalidForm.invalidDetail ? '：' + invalidForm.invalidDetail : ''))
    ElMessage.success('废标处理成功')
    invalidVisible.value = false
    getList()
  } catch (error) {
    console.error('废标处理失败：', error)
  }
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'primary', 4: '', 5: 'success', 6: 'danger' }
  return types[status] || 'info'
}

// 获取招标类型标签类型
const getBidTypeTagType = (type) => {
  const types = { 1: 'primary', 2: 'warning', 3: 'success' }
  return types[type] || 'info'
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.opening-container {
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

.amount {
  font-weight: 600;
  color: #D4A830;
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: nowrap;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-header {
  margin-bottom: 20px;
}

.chart-section {
  height: 300px;
  margin-bottom: 20px;
}

.text-success { color: #52C41A !important; }
.text-danger { color: #FF4D4F !important; }

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
