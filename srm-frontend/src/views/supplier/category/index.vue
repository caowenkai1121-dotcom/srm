<template>
  <div class="app-container">
    <!-- 操作按钮 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>品类列表</span>
          <el-button type="primary" @click="handleAdd(null)">
            <el-icon><Plus /></el-icon>新增
          </el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe row-key="id" :tree-props="{ children: 'children' }">
        <el-table-column prop="categoryName" label="品类名称" min-width="200" />
        <el-table-column prop="categoryCode" label="品类编码" min-width="150" />
        <el-table-column prop="categoryType" label="品类类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.categoryType === 1 ? 'primary' : 'success'">
              {{ row.categoryType === 1 ? '物料' : '服务' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" min-width="80" />
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleAdd(row)">新增</el-button>
              <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @close="handleDialogClose">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级品类" prop="parentId">
          <el-tree-select v-model="form.parentId" :data="categoryTree" :props="{ label: 'categoryName', value: 'id' }"
            check-strictly placeholder="请选择上级品类" clearable style="width: 100%" />
        </el-form-item>
        <el-form-item label="品类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入品类名称" />
        </el-form-item>
        <el-form-item label="品类编码" prop="categoryCode">
          <el-input v-model="form.categoryCode" placeholder="请输入品类编码" />
        </el-form-item>
        <el-form-item label="品类类型" prop="categoryType">
          <el-select v-model="form.categoryType" placeholder="请选择品类类型" style="width: 100%">
            <el-option label="物料" :value="1" />
            <el-option label="服务" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryTree, getCategoryDetail, addCategory, updateCategory, deleteCategory } from '@/api/supplier'
import { useTable } from '@/composables/useTable'

const {
  loading,
  tableData,
  getList: _getList
} = useTable(
  () => getCategoryTree().then(res => ({ data: { records: res.data || [], total: (res.data || []).length } }))
)

const categoryTree = ref([])

const getList = async () => {
  await _getList()
  categoryTree.value = [{ id: 0, categoryName: '根目录', children: tableData.value }]
}

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const submitLoading = ref(false)

const form = reactive({
  id: undefined,
  parentId: null,
  categoryName: '',
  categoryCode: '',
  categoryType: 1,
  sort: 0,
  status: 1,
  remark: ''
})

const rules = {
  categoryName: [{ required: true, message: '请输入品类名称', trigger: 'blur' }],
  categoryCode: [{ required: true, message: '请输入品类编码', trigger: 'blur' }],
  categoryType: [{ required: true, message: '请选择品类类型', trigger: 'change' }]
}

const handleAdd = (row) => {
  dialogTitle.value = '新增品类'
  form.parentId = row ? row.id : 0
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑品类'
  try {
    const res = await getCategoryDetail(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取品类详情失败：', error)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除品类【${row.categoryName}】吗？`, '提示', { type: 'warning' })
    .then(async () => {
      try {
        await deleteCategory(row.id)
        ElMessage.success('删除成功')
        getList()
      } catch (error) {
        console.error('删除失败：', error)
      }
    })
}

const handleStatusChange = async (row) => {
  try {
    await updateCategory({ id: row.id, status: row.status })
    ElMessage.success('修改成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    console.error('修改状态失败：', error)
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, { id: undefined, parentId: null, categoryName: '', categoryCode: '', categoryType: 1, sort: 0, status: 1, remark: '' })
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateCategory(form)
      ElMessage.success('修改成功')
    } else {
      await addCategory(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存失败：', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => getList())
</script>

<style lang="scss" scoped>
.app-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

// 内容卡片
.table-card {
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
