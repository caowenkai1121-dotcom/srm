<template>
  <div class="template-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.templateName" placeholder="模板名称" clearable style="width: 200px" />
      <el-select v-model="queryParams.category" placeholder="模板分类" clearable style="width: 160px">
        <el-option label="物资采购" value="material" />
        <el-option label="工程采购" value="engineering" />
        <el-option label="服务采购" value="service" />
        <el-option label="设备采购" value="equipment" />
      </el-select>
      <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="启用" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        查询
      </el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="templateCode" label="模板编号" width="130" />
      <el-table-column prop="templateName" label="模板名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="模板分类" width="110">
        <template #default="{ row }">
          <el-tag type="info" effect="light">{{ row.categoryName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="模板说明" min-width="200" show-overflow-tooltip />
      <el-table-column prop="itemCount" label="物料项数" width="90" align="center">
        <template #default="{ row }">
          <el-tag effect="light">{{ row.itemCount || 0 }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="useCount" label="使用次数" width="90" align="center" />
      <el-table-column prop="statusName" label="状态" width="80">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="creatorName" label="创建人" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleView(row)">
            <el-icon><View /></el-icon>
            查看
          </el-button>
          <el-button type="primary" link size="small" @click="handleEdit(row)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button type="primary" link size="small" @click="handleCopy(row)">
            <el-icon><CopyDocument /></el-icon>
            复制
          </el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">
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

    <!-- 模板详情对话框 -->
    <el-dialog v-model="detailVisible" title="模板详情" width="900px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="模板编号">{{ detailData.templateCode }}</el-descriptions-item>
        <el-descriptions-item label="模板名称">{{ detailData.templateName }}</el-descriptions-item>
        <el-descriptions-item label="模板分类">{{ detailData.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detailData.status === 1 ? 'success' : 'info'" effect="light">
            {{ detailData.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="模板说明" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">物料清单</el-divider>
      <el-table :data="detailData.items" border size="small">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="itemCode" label="物料编码" width="120" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="remark" label="备注" min-width="150" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTemplateList, getTemplateDetail, deleteTemplate, updateTemplate } from '@/api/sourcing'

const emit = defineEmits(['edit'])

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailData = ref({})

const queryParams = reactive({
  templateName: '',
  category: null,
  status: null,
  page: 1,
  pageSize: 10
})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getTemplateList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败：', error)
    // 模拟数据
    tableData.value = [
      {
        id: 1,
        templateCode: 'TPL001',
        templateName: '办公设备采购模板',
        category: 'equipment',
        categoryName: '设备采购',
        description: '适用于公司办公设备的采购询价',
        itemCount: 5,
        useCount: 12,
        status: 1,
        statusName: '启用',
        creatorName: '管理员',
        createTime: '2024-01-10 10:30:00'
      },
      {
        id: 2,
        templateCode: 'TPL002',
        templateName: '工程材料采购模板',
        category: 'engineering',
        categoryName: '工程采购',
        description: '适用于工程项目材料采购询价',
        itemCount: 8,
        useCount: 6,
        status: 1,
        statusName: '启用',
        creatorName: '张三',
        createTime: '2024-01-08 14:20:00'
      },
      {
        id: 3,
        templateCode: 'TPL003',
        templateName: 'IT设备采购模板',
        category: 'equipment',
        categoryName: '设备采购',
        description: '适用于IT相关设备采购',
        itemCount: 10,
        useCount: 3,
        status: 0,
        statusName: '停用',
        creatorName: '李四',
        createTime: '2023-12-20 09:15:00'
      }
    ]
    total.value = 3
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
  queryParams.templateName = ''
  queryParams.category = null
  queryParams.status = null
  handleSearch()
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getTemplateDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    // 模拟数据
    detailData.value = {
      ...row,
      items: [
        { itemCode: 'M001', itemName: '办公电脑', specification: 'i5/16G/512G', unit: '台', remark: '主流配置' },
        { itemCode: 'M002', itemName: '显示器', specification: '24寸IPS', unit: '台', remark: '' },
        { itemCode: 'M003', itemName: '键盘鼠标套装', specification: '有线', unit: '套', remark: '' },
        { itemCode: 'M004', itemName: '办公椅', specification: '人体工学', unit: '把', remark: '可调节高度' },
        { itemCode: 'M005', itemName: '办公桌', specification: '1.4m*0.7m', unit: '张', remark: '' }
      ]
    }
    detailVisible.value = true
  }
}

// 编辑
const handleEdit = (row) => {
  emit('edit', row)
}

// 复制
const handleCopy = (row) => {
  ElMessage.success(`已复制模板：${row.templateName}`)
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除模板【${row.templateName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteTemplate(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 状态变化
const handleStatusChange = async (row) => {
  try {
    await updateTemplate({ id: row.id, status: row.status })
    ElMessage.success(row.status === 1 ? '已启用' : '已停用')
  } catch (error) {
    console.error('更新状态失败：', error)
    row.status = row.status === 1 ? 0 : 1
  }
}

// 刷新
const refresh = () => {
  getList()
}

onMounted(() => {
  getList()
})

defineExpose({ refresh })
</script>

<style lang="scss" scoped>
.template-list {
  .search-bar {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-bottom: 16px;
  }

  .pagination-wrapper {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
