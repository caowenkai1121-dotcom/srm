<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="供应商名称">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="审批状态">
          <el-select v-model="queryParams.approveStatus" placeholder="请选择状态" clearable>
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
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
          <span>供应商准入列表</span>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="supplierCode" label="供应商编码" min-width="150" />
        <el-table-column prop="supplierName" label="供应商名称" min-width="150" />
        <el-table-column prop="contactPerson" label="联系人" min-width="100" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="130" />
        <el-table-column prop="supplierStatus" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.supplierStatus === 1 ? 'warning' : row.supplierStatus === 2 ? 'success' : 'danger'">
              {{ row.supplierStatus === 1 ? '待审批' : row.supplierStatus === 2 ? '已通过' : '已拒绝' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" min-width="170" />
        <el-table-column label="操作" min-width="180" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">查看</el-button>
              <el-button type="success" link @click="handleApprove(row, true)" v-if="row.supplierStatus === 1">通过</el-button>
              <el-button type="danger" link @click="handleApprove(row, false)" v-if="row.supplierStatus === 1">拒绝</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.pageSize"
          :total="total" :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange" @current-change="handlePageChange" />
      </div>
    </el-card>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="供应商详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="供应商编码">{{ viewData.supplierCode }}</el-descriptions-item>
        <el-descriptions-item label="供应商名称">{{ viewData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ viewData.contactPerson }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ viewData.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="电子邮箱">{{ viewData.email }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ viewData.address }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ viewData.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSupplierList, getSupplierDetail, approveSupplierEntry } from '@/api/supplier'
import { useTable } from '@/composables/useTable'

const {
  queryParams,
  loading,
  tableData,
  total,
  getList,
  handleQuery,
  resetQuery,
  handleSizeChange,
  handlePageChange
} = useTable(getSupplierList, {
  supplierName: '',
  approveStatus: null,
  supplierStatus: 1
})

const viewDialogVisible = ref(false)
const viewData = ref({})

const handleView = async (row) => {
  try {
    const res = await getSupplierDetail(row.id)
    viewData.value = res.data || {}
    viewDialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

const handleApprove = async (row, approved) => {
  const action = approved ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定要${action}供应商【${row.supplierName}】的准入申请吗？`, '提示', { type: 'warning' })
    await approveSupplierEntry(row.id, approved, '')
    ElMessage.success(`${action}成功`)
    getList()
  } catch (error) {
    if (error !== 'cancel') console.error('审批失败：', error)
  }
}

onMounted(() => getList())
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
