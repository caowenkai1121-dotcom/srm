<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="订单编号">
          <el-input v-model="queryParams.orderCode" placeholder="请输入订单编号" clearable />
        </el-form-item>
        <el-form-item label="供应商名称">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.orderStatus" placeholder="请选择状态" clearable>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="发货中" :value="3" />
            <el-option label="已收货" :value="4" />
            <el-option label="已完结" :value="5" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="交货日期">
          <el-date-picker
            v-model="queryParams.deliveryDateRange"
            type="daterange"
            range-separator="至"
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

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>采购订单列表</span>
          <div>
            <el-button type="primary" @click="handleAdd">新增订单</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="orderCode" label="订单编号" min-width="150" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="orderTypeName" label="订单类型" min-width="100">
          <template #default="{ row }">
            {{ row.orderType === 1 ? '普通订单' : '合同订单' }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" min-width="120">
          <template #default="{ row }">
            ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" min-width="120" />
        <el-table-column prop="orderStatusName" label="订单状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.orderStatus)">{{ row.orderStatusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
        <el-table-column label="操作" min-width="320" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">查看</el-button>
              <el-button v-if="row.orderStatus === 1" type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button v-if="row.orderStatus === 1" type="success" link @click="handleConfirm(row)">确认</el-button>
              <el-button v-if="row.orderStatus <= 2" type="warning" link @click="handleCancel(row)">取消</el-button>
              <el-button v-if="row.orderStatus === 4" type="success" link @click="handleComplete(row)">完结</el-button>
              <el-button v-if="row.orderStatus === 1" type="danger" link @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-row :gutter="20">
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
          <el-col :span="12">
            <el-form-item label="订单类型" prop="orderType">
              <el-select v-model="formData.orderType" placeholder="请选择订单类型" style="width: 100%">
                <el-option label="普通订单" :value="1" />
                <el-option label="合同订单" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="交货日期" prop="deliveryDate">
              <el-date-picker
                v-model="formData.deliveryDate"
                type="date"
                placeholder="请选择交货日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="交货地址">
              <el-input v-model="formData.deliveryAddress" placeholder="请输入交货地址" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ERP订单号">
              <el-input v-model="formData.erpOrderCode" placeholder="请输入ERP订单号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>

        <!-- 订单明细 -->
        <el-divider content-position="left">订单明细</el-divider>
        <div class="item-toolbar">
          <el-button type="primary" size="small" @click="addItem">添加明细</el-button>
        </div>
        <el-table :data="formData.items" border size="small">
          <el-table-column label="物料编码" width="130">
            <template #default="{ row }">
              <el-input v-model="row.materialCode" placeholder="物料编码" />
            </template>
          </el-table-column>
          <el-table-column label="物料名称" min-width="150">
            <template #default="{ row }">
              <el-input v-model="row.materialName" placeholder="物料名称" />
            </template>
          </el-table-column>
          <el-table-column label="规格型号" width="120">
            <template #default="{ row }">
              <el-input v-model="row.specification" placeholder="规格" />
            </template>
          </el-table-column>
          <el-table-column label="单位" width="80">
            <template #default="{ row }">
              <el-input v-model="row.unit" placeholder="单位" />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="0" :precision="2" controls-position="right" />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.unitPrice" :min="0" :precision="2" controls-position="right" />
            </template>
          </el-table-column>
          <el-table-column label="金额" width="100">
            <template #default="{ row }">
              {{ ((row.quantity || 0) * (row.unitPrice || 0)).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="交货日期" width="140">
            <template #default="{ row }">
              <el-date-picker
                v-model="row.deliveryDate"
                type="date"
                placeholder="交货日期"
                value-format="YYYY-MM-DD"
                style="width: 120px"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="60">
            <template #default="{ $index }">
              <el-button type="danger" link @click="removeItem($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="total-amount">
          <span>订单总金额：</span>
          <span class="amount">¥{{ calculateTotal }}</span>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="900px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="订单编号">{{ detailData.orderCode }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">{{ detailData.orderType === 1 ? '普通订单' : '合同订单' }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ detailData.totalAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="交货日期">{{ detailData.deliveryDate }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTagType(detailData.orderStatus)">{{ detailData.orderStatusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="交货地址" :span="2">{{ detailData.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="ERP订单号">{{ detailData.erpOrderCode }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">订单明细</el-divider>
      <el-table :data="detailData.items" border size="small">
        <el-table-column prop="materialCode" label="物料编码" width="130" />
        <el-table-column prop="materialName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="100" />
        <el-table-column prop="unit" label="单位" width="60" />
        <el-table-column prop="quantity" label="订购数量" width="100" />
        <el-table-column prop="receivedQuantity" label="已收数量" width="100" />
        <el-table-column prop="unitPrice" label="单价" width="100">
          <template #default="{ row }">¥{{ row.unitPrice?.toFixed(2) || '0.00' }}</template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="总价" width="100">
          <template #default="{ row }">¥{{ row.totalPrice?.toFixed(2) || '0.00' }}</template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" width="120" />
      </el-table>
    </el-dialog>

    <!-- 取消原因对话框 -->
    <el-dialog v-model="cancelVisible" title="取消订单" width="400px">
      <el-form>
        <el-form-item label="取消原因">
          <el-input v-model="cancelReason" type="textarea" :rows="3" placeholder="请输入取消原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCancel">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getOrderDetail, addOrder, updateOrder, deleteOrder, confirmOrder, cancelOrder, completeOrder } from '@/api/purchase'
import { getSupplierList } from '@/api/supplier'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])

const queryParams = reactive({
  orderCode: '',
  supplierName: '',
  orderStatus: null,
  deliveryDateRange: [],
  page: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const formData = reactive({
  id: null,
  supplierId: null,
  orderType: 1,
  deliveryDate: '',
  deliveryAddress: '',
  erpOrderCode: '',
  remark: '',
  items: []
})

const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  orderType: [{ required: true, message: '请选择订单类型', trigger: 'change' }],
  deliveryDate: [{ required: true, message: '请选择交货日期', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 取消
const cancelVisible = ref(false)
const cancelReason = ref('')
const currentRow = ref(null)

// 计算总金额
const calculateTotal = computed(() => {
  return formData.items.reduce((sum, item) => {
    return sum + (item.quantity || 0) * (item.unitPrice || 0)
  }, 0).toFixed(2)
})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getOrderList(queryParams)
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
    const res = await getSupplierList({ pageSize: 1000, status: 1 })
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
  queryParams.orderCode = ''
  queryParams.supplierName = ''
  queryParams.orderStatus = null
  queryParams.deliveryDateRange = []
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增采购订单'
  formData.id = null
  formData.supplierId = null
  formData.orderType = 1
  formData.deliveryDate = ''
  formData.deliveryAddress = ''
  formData.erpOrderCode = ''
  formData.remark = ''
  formData.items = []
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑采购订单'
  try {
    const res = await getOrderDetail(row.id)
    Object.assign(formData, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除订单【${row.orderCode}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteOrder(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 确认订单
const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm(`确定确认订单【${row.orderCode}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await confirmOrder(row.id)
    ElMessage.success('确认成功')
    getList()
  } catch (error) {
    console.error('确认失败：', error)
  }
}

// 取消订单
const handleCancel = (row) => {
  currentRow.value = row
  cancelReason.value = ''
  cancelVisible.value = true
}

const confirmCancel = async () => {
  try {
    await cancelOrder(currentRow.value.id, cancelReason.value)
    ElMessage.success('取消成功')
    cancelVisible.value = false
    getList()
  } catch (error) {
    console.error('取消失败：', error)
  }
}

// 完结订单
const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定完结订单【${row.orderCode}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await completeOrder(row.id)
    ElMessage.success('完结成功')
    getList()
  } catch (error) {
    console.error('完结失败：', error)
  }
}

// 添加明细
const addItem = () => {
  formData.items.push({
    materialCode: '',
    materialName: '',
    specification: '',
    unit: '',
    quantity: 0,
    unitPrice: 0,
    deliveryDate: ''
  })
}

// 删除明细
const removeItem = (index) => {
  formData.items.splice(index, 1)
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    if (formData.items.length === 0) {
      ElMessage.warning('请添加订单明细')
      return
    }
    if (formData.id) {
      await updateOrder(formData)
      ElMessage.success('修改成功')
    } else {
      await addOrder(formData)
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
  const types = { 1: 'warning', 2: '', 3: 'primary', 4: 'success', 5: 'info', 6: 'danger' }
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

  }
}

.item-toolbar {
  margin-bottom: 12px;
}

.total-amount {
  margin-top: 16px;
  text-align: right;
  font-size: 16px;
  color: #666;

  .amount {
    font-weight: 700;
    font-size: 20px;
    color: #FF4D4F;
    margin-left: 8px;
  }
}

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
