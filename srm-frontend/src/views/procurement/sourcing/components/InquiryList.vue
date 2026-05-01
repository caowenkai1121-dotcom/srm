<template>
  <div class="inquiry-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.inquiryCode" placeholder="询价单号" clearable style="width: 160px" />
      <el-input v-model="queryParams.inquiryName" placeholder="询价名称" clearable style="width: 180px" />
      <el-select v-model="queryParams.status" placeholder="询价状态" clearable style="width: 140px">
        <el-option label="草稿" :value="0" />
        <el-option label="进行中" :value="1" />
        <el-option label="已截止" :value="2" />
        <el-option label="已完成" :value="3" />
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

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="inquiryCode" label="询价单号" width="130" />
      <el-table-column prop="inquiryName" label="询价名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="requestCode" label="关联需求" width="130" />
      <el-table-column prop="supplierCount" label="供应商数" width="90" align="center">
        <template #default="{ row }">
          <el-tag type="info" effect="light">{{ row.supplierCount || 0 }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="quotedCount" label="已报价" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.quotedCount > 0 ? 'success' : 'info'" effect="light">{{ row.quotedCount || 0 }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="budgetAmount" label="预算金额" width="120">
        <template #default="{ row }">
          <span class="amount-text">{{ formatMoney(row.budgetAmount) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="deadline" label="截止时间" width="160" />
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" effect="light">{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleView(row)">
            <el-icon><View /></el-icon>
            查看
          </el-button>
          <el-button v-if="row.status === 0" type="primary" link size="small" @click="handleEdit(row)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button v-if="row.status === 0" type="success" link size="small" @click="handlePublish(row)">
            <el-icon><Promotion /></el-icon>
            发布
          </el-button>
          <el-button v-if="row.status === 1 && row.quotedCount > 0" type="primary" link size="small" @click="handleCompare(row)">
            <el-icon><DataAnalysis /></el-icon>
            报价对比
          </el-button>
          <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleClose(row)">
            <el-icon><CircleClose /></el-icon>
            关闭
          </el-button>
          <el-button v-if="row.status === 0" type="danger" link size="small" @click="handleDelete(row)">
            <el-icon><Delete /></el-icon>
            删除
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

    <!-- 询价详情对话框 -->
    <el-dialog v-model="detailVisible" title="询价详情" width="1000px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="询价单号">{{ detailData.inquiryCode }}</el-descriptions-item>
        <el-descriptions-item label="询价名称">{{ detailData.inquiryName }}</el-descriptions-item>
        <el-descriptions-item label="关联需求">{{ detailData.requestCode }}</el-descriptions-item>
        <el-descriptions-item label="预算金额">
          <span class="amount-text">{{ formatMoney(detailData.budgetAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ detailData.deadline }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detailData.status)" effect="light">{{ detailData.statusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="询价说明" :span="3">{{ detailData.description || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 询价物料 -->
      <el-divider content-position="left">询价物料</el-divider>
      <el-table :data="detailData.items" border size="small">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="itemCode" label="物料编码" width="120" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="quantity" label="数量" width="100" />
      </el-table>

      <!-- 供应商列表 -->
      <el-divider content-position="left">受邀供应商</el-divider>
      <el-table :data="detailData.suppliers" border size="small">
        <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="quoted" label="报价状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.quoted ? 'success' : 'info'" effect="light">
              {{ row.quoted ? '已报价' : '未报价' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quoteTime" label="报价时间" width="160" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getInquiryList, getInquiryDetail, publishInquiry, closeInquiry, deleteInquiry } from '@/api/sourcing'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailData = ref({})

const queryParams = reactive({
  inquiryCode: '',
  inquiryName: '',
  status: null,
  dateRange: [],
  page: 1,
  pageSize: 10
})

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
    const res = await getInquiryList(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败：', error)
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
  queryParams.inquiryCode = ''
  queryParams.inquiryName = ''
  queryParams.status = null
  queryParams.dateRange = []
  handleSearch()
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getInquiryDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 编辑
const handleEdit = (row) => {
  ElMessage.info('跳转编辑页面')
}

// 发布
const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(`确定发布询价单【${row.inquiryName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await publishInquiry(row.id)
    ElMessage.success('发布成功')
    getList()
  } catch (error) {
    console.error('发布失败：', error)
  }
}

// 报价对比
const handleCompare = (row) => {
  ElMessage.info('跳转报价对比页面')
}

// 关闭
const handleClose = async (row) => {
  try {
    await ElMessageBox.confirm(`确定关闭询价单【${row.inquiryName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await closeInquiry(row.id)
    ElMessage.success('已关闭')
    getList()
  } catch (error) {
    console.error('关闭失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除询价单【${row.inquiryName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteInquiry(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 格式化金额
const formatMoney = (value) => {
  if (value === null || value === undefined) return '¥0.00'
  return '¥' + Number(value).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 获取状态类型
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'danger', 3: 'success' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.inquiry-list {
  .search-bar {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-bottom: 16px;
  }

  .amount-text {
    color: #D4A830;
    font-weight: 600;
  }

  .pagination-wrapper {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
