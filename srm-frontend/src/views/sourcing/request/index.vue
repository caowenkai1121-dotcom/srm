<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="需求编号">
          <el-input v-model="queryParams.requestCode" placeholder="请输入需求编号" clearable />
        </el-form-item>
        <el-form-item label="需求名称">
          <el-input v-model="queryParams.requestName" placeholder="请输入需求名称" clearable />
        </el-form-item>
        <el-form-item label="需求类型">
          <el-select v-model="queryParams.requestType" placeholder="请选择类型" clearable>
            <el-option label="物资采购" :value="1" />
            <el-option label="工程采购" :value="2" />
            <el-option label="服务采购" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急程度">
          <el-select v-model="queryParams.urgency" placeholder="请选择" clearable>
            <el-option label="普通" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="特急" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="审批中" :value="1" />
            <el-option label="已审批" :value="2" />
            <el-option label="已转招标" :value="3" />
            <el-option label="已取消" :value="4" />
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
          <span>寻源需求列表</span>
          <el-button type="primary" @click="handleAdd">新增需求</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="requestCode" label="需求编号" width="130" />
        <el-table-column prop="requestName" label="需求名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="requestTypeName" label="需求类型" width="100" />
        <el-table-column prop="urgencyName" label="紧急程度" width="90">
          <template #default="{ row }">
            <el-tag :type="getUrgencyTagType(row.urgency)">{{ row.urgencyName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="budgetAmount" label="预算金额" width="120">
          <template #default="{ row }">
            ¥{{ row.budgetAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="deptName" label="申请部门" width="120" />
        <el-table-column prop="expectDate" label="期望日期" width="110" />
        <el-table-column prop="statusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 0" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0" type="success" link @click="handleSubmit(row)">提交审批</el-button>
            <el-button v-if="row.status === 1" type="success" link @click="handleApprove(row)">审批通过</el-button>
            <el-button v-if="row.status === 1" type="warning" link @click="handleReject(row)">驳回</el-button>
            <el-button v-if="row.status === 2" type="primary" link @click="handleConvert(row)">转招标</el-button>
            <el-button v-if="row.status >= 3" type="primary" link @click="handleViewProject(row)">查看招标</el-button>
            <el-button v-if="row.status === 0" type="danger" link @click="handleDelete(row)">删除</el-button>
            <el-button v-if="row.status < 3 && row.status !== 1" type="warning" link @click="handleCancel(row)">取消</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="1000px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="需求名称" prop="requestName">
              <el-input v-model="formData.requestName" placeholder="请输入需求名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="需求类型">
              <el-select v-model="formData.requestType" placeholder="请选择需求类型" style="width: 100%">
                <el-option label="物资采购" :value="1" />
                <el-option label="工程采购" :value="2" />
                <el-option label="服务采购" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="紧急程度">
              <el-select v-model="formData.urgency" placeholder="请选择紧急程度" style="width: 100%">
                <el-option label="普通" :value="1" />
                <el-option label="紧急" :value="2" />
                <el-option label="特急" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望完成日期">
              <el-date-picker
                v-model="formData.expectDate"
                type="date"
                placeholder="请选择期望完成日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预算金额">
              <el-input-number v-model="formData.budgetAmount" :min="0" :precision="2" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="币种">
              <el-select v-model="formData.currency" placeholder="请选择币种" style="width: 100%">
                <el-option label="人民币" value="CNY" />
                <el-option label="美元" value="USD" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="交货地址">
          <el-input v-model="formData.deliveryAddress" placeholder="请输入交货地址" />
        </el-form-item>
        <el-form-item label="付款条件">
          <el-input v-model="formData.paymentTerms" type="textarea" :rows="2" placeholder="请输入付款条件" />
        </el-form-item>
        <el-form-item label="需求描述">
          <el-input v-model="formData.requirementDesc" type="textarea" :rows="3" placeholder="请输入需求描述" />
        </el-form-item>
        <el-form-item label="技术要求">
          <el-input v-model="formData.technicalRequirement" type="textarea" :rows="3" placeholder="请输入技术要求" />
        </el-form-item>

        <!-- 物料明细 -->
        <el-divider content-position="left">物料明细</el-divider>
        <div class="item-toolbar">
          <el-button type="primary" size="small" @click="addItem">添加物料</el-button>
        </div>
        <el-table :data="formData.items" border size="small" max-height="300">
          <el-table-column prop="itemCode" label="物料编码" width="120">
            <template #default="{ row }">
              <el-input v-model="row.itemCode" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="itemName" label="物料名称" width="150">
            <template #default="{ row }">
              <el-input v-model="row.itemName" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="specification" label="规格型号" width="120">
            <template #default="{ row }">
              <el-input v-model="row.specification" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="unit" label="单位" width="80">
            <template #default="{ row }">
              <el-input v-model="row.unit" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" size="small" :min="0" :precision="2" controls-position="right" @change="calculateAmount(row)" />
            </template>
          </el-table-column>
          <el-table-column prop="estimatedPrice" label="预估单价" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.estimatedPrice" size="small" :min="0" :precision="2" controls-position="right" @change="calculateAmount(row)" />
            </template>
          </el-table-column>
          <el-table-column prop="estimatedAmount" label="预估金额" width="100">
            <template #default="{ row }">
              {{ (row.estimatedAmount || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="deliveryDate" label="交货日期" width="140">
            <template #default="{ row }">
              <el-date-picker v-model="row.deliveryDate" type="date" size="small" value-format="YYYY-MM-DD" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ $index }">
              <el-button type="danger" link size="small" @click="removeItem($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="需求详情" width="900px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="需求编号">{{ detailData.requestCode }}</el-descriptions-item>
        <el-descriptions-item label="需求名称">{{ detailData.requestName }}</el-descriptions-item>
        <el-descriptions-item label="需求类型">{{ detailData.requestTypeName }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">
          <el-tag :type="getUrgencyTagType(detailData.urgency)">{{ detailData.urgencyName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预算金额">¥{{ detailData.budgetAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(detailData.status)">{{ detailData.statusName }}</el-tag>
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
            ¥{{ row.estimatedPrice?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="estimatedAmount" label="预估金额" width="100">
          <template #default="{ row }">
            ¥{{ row.estimatedAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" width="110" />
      </el-table>

      <!-- 关联招标项目 -->
      <template v-if="detailData.projectId">
        <el-divider content-position="left">关联招标项目</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="招标项目编号">{{ detailData.projectCode }}</el-descriptions-item>
          <el-descriptions-item label="招标项目名称">{{ detailData.projectName }}</el-descriptions-item>
        </el-descriptions>
      </template>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  getSourcingRequestList, getSourcingRequestDetail, addSourcingRequest, updateSourcingRequest,
  deleteSourcingRequest, submitSourcingRequest, approveSourcingRequest, rejectSourcingRequest,
  cancelSourcingRequest, convertToProject
} from '@/api/sourcing'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  requestCode: '',
  requestName: '',
  requestType: null,
  urgency: null,
  status: null,
  page: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const formData = reactive({
  id: null,
  requestName: '',
  requestType: 1,
  urgency: 1,
  budgetAmount: 0,
  currency: 'CNY',
  expectDate: '',
  deliveryAddress: '',
  paymentTerms: '',
  requirementDesc: '',
  technicalRequirement: '',
  items: []
})

const rules = {
  requestName: [{ required: true, message: '请输入需求名称', trigger: 'blur' }]
}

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

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getSourcingRequestList(queryParams)
    tableData.value = res.data?.list || []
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
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增寻源需求'
  formData.id = null
  formData.requestName = ''
  formData.requestType = 1
  formData.urgency = 1
  formData.budgetAmount = 0
  formData.currency = 'CNY'
  formData.expectDate = ''
  formData.deliveryAddress = ''
  formData.paymentTerms = ''
  formData.requirementDesc = ''
  formData.technicalRequirement = ''
  formData.items = []
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑寻源需求'
  try {
    const res = await getSourcingRequestDetail(row.id)
    Object.assign(formData, res.data)
    formData.items = res.data.items || []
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
    router.push(`/bidding/project?projectId=${res.data}`)
  } catch (error) {
    console.error('转招标失败：', error)
  }
}

// 查看招标项目
const handleViewProject = (row) => {
  router.push(`/bidding/project?projectId=${row.projectId}`)
}

// 添加物料
const addItem = () => {
  formData.items.push({
    itemCode: '',
    itemName: '',
    specification: '',
    unit: '',
    quantity: 0,
    estimatedPrice: 0,
    estimatedAmount: 0,
    deliveryDate: ''
  })
}

// 删除物料
const removeItem = (index) => {
  formData.items.splice(index, 1)
}

// 计算金额
const calculateAmount = (row) => {
  row.estimatedAmount = (row.quantity || 0) * (row.estimatedPrice || 0)
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    if (formData.id) {
      await updateSourcingRequest(formData)
      ElMessage.success('修改成功')
    } else {
      await addSourcingRequest(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  }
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
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-toolbar {
  margin-bottom: 10px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
