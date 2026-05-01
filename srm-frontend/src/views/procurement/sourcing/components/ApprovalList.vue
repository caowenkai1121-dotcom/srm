<template>
  <div class="approval-list">
    <!-- 搜索 -->
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索需求名称/编号" clearable style="width: 240px" @keyup.enter="handleSearch">
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-select v-model="filterStatus" placeholder="审批状态" clearable style="width: 140px" @change="handleSearch">
        <el-option label="待我审批" :value="1" />
        <el-option label="我已审批" :value="2" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        查询
      </el-button>
    </div>

    <!-- 列表 -->
    <el-table v-loading="loading" :data="tableData" border @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column prop="requestCode" label="需求编号" width="130" />
      <el-table-column prop="requestName" label="需求名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="deptName" label="申请部门" width="120" />
      <el-table-column prop="budgetAmount" label="预算金额" width="120">
        <template #default="{ row }">
          <span class="amount-text">{{ formatMoney(row.budgetAmount) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="urgencyName" label="紧急程度" width="90">
        <template #default="{ row }">
          <el-tag :type="getUrgencyTagType(row.urgency)" effect="light" size="small">{{ row.urgencyName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="currentNode" label="当前节点" width="120">
        <template #default="{ row }">
          <el-tag type="warning" effect="light" size="small">{{ row.currentNode || '待审批' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="160" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleView(row)">
            <el-icon><View /></el-icon>
            查看
          </el-button>
          <el-button v-if="row.status === 1" type="success" link size="small" @click="handleApprove(row)">
            <el-icon><CircleCheck /></el-icon>
            通过
          </el-button>
          <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleReject(row)">
            <el-icon><CircleClose /></el-icon>
            驳回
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
        @size-change="refresh"
        @current-change="refresh"
      />
    </div>

    <!-- 审批对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="approvalForm" label-width="80px">
        <el-form-item label="审批意见">
          <el-input v-model="approvalForm.approvalOpinion" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApproval">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingRequests, approveSourcingRequest, rejectSourcingRequest } from '@/api/sourcing'

const emit = defineEmits(['selection-change'])

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const keyword = ref('')
const filterStatus = ref(1)

const queryParams = reactive({
  page: 1,
  pageSize: 10
})

// 审批对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const approvalForm = reactive({
  id: null,
  approvalOpinion: '',
  isApprove: true
})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getPendingRequests({ ...queryParams, keyword: keyword.value, status: filterStatus.value })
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

// 查看
const handleView = (row) => {
  // 触发父组件查看详情
  console.log('查看详情', row)
}

// 审批通过
const handleApprove = (row) => {
  dialogTitle.value = '审批通过'
  approvalForm.id = row.id
  approvalForm.approvalOpinion = ''
  approvalForm.isApprove = true
  dialogVisible.value = true
}

// 驳回
const handleReject = (row) => {
  dialogTitle.value = '审批驳回'
  approvalForm.id = row.id
  approvalForm.approvalOpinion = ''
  approvalForm.isApprove = false
  dialogVisible.value = true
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
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('审批失败：', error)
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  emit('selection-change', selection)
}

// 刷新
const refresh = () => {
  getList()
}

// 格式化金额
const formatMoney = (value) => {
  if (value === null || value === undefined) return '¥0.00'
  return '¥' + Number(value).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 获取紧急程度标签类型
const getUrgencyTagType = (urgency) => {
  const types = { 1: '', 2: 'warning', 3: 'danger' }
  return types[urgency] || ''
}

onMounted(() => {
  getList()
})

defineExpose({ refresh })
</script>

<style lang="scss" scoped>
.approval-list {
  .search-bar {
    display: flex;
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
