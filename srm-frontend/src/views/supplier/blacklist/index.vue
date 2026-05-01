<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="供应商名称">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="生效中" :value="1" />
            <el-option label="已解除" :value="0" />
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
          <span>供应商黑名单</span>
          <el-button type="primary" @click="handleAdd">添加到黑名单</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
        <el-table-column prop="reason" label="拉黑原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="startDate" label="开始日期" min-width="120" />
        <el-table-column prop="endDate" label="结束日期" min-width="120">
          <template #default="{ row }">
            {{ row.endDate || '永久' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'danger' : 'info'">
              {{ row.status === 1 ? '生效中' : '已解除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createBy" label="操作人" min-width="100" />
        <el-table-column prop="createTime" label="操作时间" min-width="160" />
        <el-table-column label="操作" min-width="130" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button v-if="row.status === 1" type="success" link @click="handleRemove(row)">解除</el-button>
              <el-button type="primary" link @click="handleView(row)">详情</el-button>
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

    <!-- 添加黑名单对话框 -->
    <el-dialog v-model="addVisible" title="添加到黑名单" width="500px">
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="100px">
        <el-form-item label="选择供应商" prop="supplierId">
          <el-select v-model="addForm.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
            <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="拉黑原因" prop="reason">
          <el-input v-model="addForm.reason" type="textarea" :rows="3" placeholder="请输入拉黑原因" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="addForm.startDate" type="date" placeholder="请选择开始日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="addForm.endDate" type="date" placeholder="留空表示永久" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="addForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="黑名单详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="拉黑原因">{{ detailData.reason }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ detailData.startDate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ detailData.endDate || '永久' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detailData.status === 1 ? 'danger' : 'info'">
            {{ detailData.status === 1 ? '生效中' : '已解除' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detailData.createBy }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailData.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBlacklistList, addToBlacklist, removeFromBlacklist, getSupplierList } from '@/api/supplier'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])

const queryParams = reactive({
  supplierName: '',
  status: null,
  page: 1,
  pageSize: 10
})

// 添加对话框
const addVisible = ref(false)
const addFormRef = ref()
const addForm = reactive({
  supplierId: null,
  reason: '',
  startDate: null,
  endDate: null,
  remark: ''
})

const addRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  reason: [{ required: true, message: '请输入拉黑原因', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getBlacklistList(queryParams)
    tableData.value = res.data?.records || []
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
    const res = await getSupplierList({ pageSize: 1000 })
    supplierList.value = res.data?.records || []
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
  queryParams.supplierName = ''
  queryParams.status = null
  handleQuery()
}

// 添加
const handleAdd = () => {
  addForm.supplierId = null
  addForm.reason = ''
  addForm.startDate = null
  addForm.endDate = null
  addForm.remark = ''
  addVisible.value = true
}

const submitAdd = async () => {
  await addFormRef.value?.validate()
  try {
    await addToBlacklist(addForm)
    ElMessage.success('添加成功')
    addVisible.value = false
    getList()
  } catch (error) {
    console.error('添加失败：', error)
  }
}

// 解除
const handleRemove = async (row) => {
  try {
    await ElMessageBox.confirm('确定解除该供应商的黑名单吗？', '提示', { type: 'warning' })
    await removeFromBlacklist(row.id)
    ElMessage.success('解除成功')
    getList()
  } catch (error) {
    console.error('解除失败：', error)
  }
}

// 查看详情
const handleView = (row) => {
  detailData.value = row
  detailVisible.value = true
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
