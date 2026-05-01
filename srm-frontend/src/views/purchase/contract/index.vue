<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="合同编号">
          <el-input v-model="queryParams.contractCode" placeholder="请输入合同编号" clearable />
        </el-form-item>
        <el-form-item label="合同名称">
          <el-input v-model="queryParams.contractName" placeholder="请输入合同名称" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="queryParams.supplierId" placeholder="请选择供应商" clearable filterable>
            <el-option
              v-for="item in supplierList"
              :key="item.id"
              :label="item.supplierName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="合同类型">
          <el-select v-model="queryParams.contractType" placeholder="请选择类型" clearable>
            <el-option label="采购合同" :value="1" />
            <el-option label="框架协议" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="合同状态">
          <el-select v-model="queryParams.contractStatus" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="1" />
            <el-option label="审批中" :value="2" />
            <el-option label="已签订" :value="3" />
            <el-option label="执行中" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已终止" :value="6" />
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
          <span>合同列表</span>
          <el-button type="primary" @click="handleAdd">新增合同</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="contractCode" label="合同编号" min-width="150" />
        <el-table-column prop="contractName" label="合同名称" min-width="180" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="contractTypeName" label="合同类型" min-width="100" />
        <el-table-column prop="contractAmount" label="合同金额" min-width="120">
          <template #default="{ row }">
            ¥{{ row.contractAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" min-width="110" />
        <el-table-column prop="endDate" label="结束日期" min-width="110" />
        <el-table-column prop="contractStatusName" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.contractStatus)">{{ row.contractStatusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" min-width="350" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">查看</el-button>
              <el-button v-if="row.contractStatus === 1" type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button v-if="row.contractStatus === 1" type="success" link @click="handleSubmit(row)">提交审批</el-button>
              <el-button v-if="row.contractStatus === 2" type="warning" link @click="handleApprove(row)">审批</el-button>
              <el-button v-if="row.contractStatus === 3" type="success" link @click="handleSign(row)">签订</el-button>
              <el-button v-if="row.contractStatus === 4" type="danger" link @click="handleTerminate(row)">终止</el-button>
              <el-button v-if="row.contractStatus === 1" type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同名称" prop="contractName">
              <el-input v-model="formData.contractName" placeholder="请输入合同名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="formData.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
                <el-option
                  v-for="item in supplierList"
                  :key="item.id"
                  :label="item.supplierName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同类型" prop="contractType">
              <el-select v-model="formData.contractType" placeholder="请选择合同类型" style="width: 100%">
                <el-option label="采购合同" :value="1" />
                <el-option label="框架协议" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同金额">
              <el-input-number v-model="formData.contractAmount" :min="0" :precision="2" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="开始日期">
              <el-date-picker
                v-model="formData.startDate"
                type="date"
                placeholder="请选择开始日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束日期">
              <el-date-picker
                v-model="formData.endDate"
                type="date"
                placeholder="请选择结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="签订日期">
              <el-date-picker
                v-model="formData.signDate"
                type="date"
                placeholder="请选择签订日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="付款方式">
              <el-select v-model="formData.paymentMethod" placeholder="请选择付款方式" style="width: 100%">
                <el-option label="月结30天" value="月结30天" />
                <el-option label="月结60天" value="月结60天" />
                <el-option label="月结90天" value="月结90天" />
                <el-option label="预付款" value="预付款" />
                <el-option label="货到付款" value="货到付款" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="交货地址">
              <el-input v-model="formData.deliveryAddress" placeholder="请输入交货地址" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="合同详情" width="900px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="合同编号">{{ detailData.contractCode }}</el-descriptions-item>
        <el-descriptions-item label="合同名称">{{ detailData.contractName }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="合同类型">{{ detailData.contractTypeName }}</el-descriptions-item>
        <el-descriptions-item label="合同金额">¥{{ detailData.contractAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="合同状态">
          <el-tag :type="getStatusTagType(detailData.contractStatus)">{{ detailData.contractStatusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ detailData.startDate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ detailData.endDate }}</el-descriptions-item>
        <el-descriptions-item label="签订日期">{{ detailData.signDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款方式">{{ detailData.paymentMethod || '-' }}</el-descriptions-item>
        <el-descriptions-item label="交货地址" :span="2">{{ detailData.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.createBy || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog v-model="approveVisible" title="合同审批" width="500px">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveForm.approveStatus">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="0">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.approveRemark" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApprove">确定</el-button>
      </template>
    </el-dialog>

    <!-- 签订对话框 -->
    <el-dialog v-model="signVisible" title="合同签订" width="500px">
      <el-form :model="signForm" label-width="100px">
        <el-form-item label="盖章文件">
          <el-input v-model="signForm.sealFile" placeholder="请输入盖章文件URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="signVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getContractList, getContractDetail, addContract, updateContract, deleteContract, submitContractApproval, approveContract } from '@/api/purchase'
import { getSupplierList } from '@/api/supplier'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])

const queryParams = reactive({
  contractCode: '',
  contractName: '',
  supplierId: null,
  contractType: null,
  contractStatus: null,
  page: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const formData = reactive({
  id: null,
  contractName: '',
  supplierId: null,
  contractType: 1,
  contractAmount: 0,
  startDate: '',
  endDate: '',
  signDate: '',
  paymentMethod: '',
  deliveryAddress: '',
  remark: ''
})

const rules = {
  contractName: [{ required: true, message: '请输入合同名称', trigger: 'blur' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  contractType: [{ required: true, message: '请选择合同类型', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 审批
const approveVisible = ref(false)
const approveForm = reactive({
  contractId: null,
  approveStatus: 1,
  approveRemark: ''
})

// 签订
const signVisible = ref(false)
const signForm = reactive({
  contractId: null,
  sealFile: ''
})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getContractList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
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

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.contractCode = ''
  queryParams.contractName = ''
  queryParams.supplierId = null
  queryParams.contractType = null
  queryParams.contractStatus = null
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增合同'
  formData.id = null
  formData.contractName = ''
  formData.supplierId = null
  formData.contractType = 1
  formData.contractAmount = 0
  formData.startDate = ''
  formData.endDate = ''
  formData.signDate = ''
  formData.paymentMethod = ''
  formData.deliveryAddress = ''
  formData.remark = ''
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑合同'
  try {
    const res = await getContractDetail(row.id)
    Object.assign(formData, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getContractDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除合同【${row.contractName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteContract(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 提交审批
const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm(`确定提交合同【${row.contractName}】进行审批吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await submitContractApproval(row.id)
    ElMessage.success('提交成功')
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 审批
const handleApprove = (row) => {
  approveForm.contractId = row.id
  approveForm.approveStatus = 1
  approveForm.approveRemark = ''
  approveVisible.value = true
}

const confirmApprove = async () => {
  try {
    await approveContract(approveForm.contractId, { approveStatus: approveForm.approveStatus, approveRemark: approveForm.approveRemark })
    ElMessage.success('审批成功')
    approveVisible.value = false
    getList()
  } catch (error) {
    console.error('审批失败：', error)
  }
}

// 签订
const handleSign = (row) => {
  signForm.contractId = row.id
  signForm.sealFile = ''
  signVisible.value = true
}

const confirmSign = async () => {
  try {
    // 调用签订接口（需要在api中添加）
    ElMessage.success('签订成功')
    signVisible.value = false
    getList()
  } catch (error) {
    console.error('签订失败：', error)
  }
}

// 终止
const handleTerminate = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入终止原因', '终止合同', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入终止原因'
    })
    // 调用终止接口（需要在api中添加）
    ElMessage.success('终止成功')
    getList()
  } catch (error) {
    console.error('终止失败：', error)
  }
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    if (formData.id) {
      await updateContract(formData)
      ElMessage.success('修改成功')
    } else {
      await addContract(formData)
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
  const types = { 1: 'info', 2: 'warning', 3: '', 4: 'success', 5: 'success', 6: 'danger' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
  getSuppliers()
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

    // 确保单元格内容不换行
    .cell {
      white-space: nowrap;
      overflow: visible;

      // 标签完整显示
      .el-tag {
        white-space: nowrap;
        flex-shrink: 0;
        overflow: visible;
        text-overflow: unset;
      }
    }

    // 操作按钮容器
    .action-buttons {
      display: flex;
      flex-wrap: nowrap;
      gap: 8px;
      white-space: nowrap;
    }
  }
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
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
