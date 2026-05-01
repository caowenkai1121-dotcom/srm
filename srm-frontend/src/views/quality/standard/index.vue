<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="标准名称">
          <el-input v-model="queryParams.standardName" placeholder="请输入标准名称" clearable />
        </el-form-item>
        <el-form-item label="标准类型">
          <el-select v-model="queryParams.standardType" placeholder="请选择类型" clearable>
            <el-option label="来料检验" :value="1" />
            <el-option label="过程检验" :value="2" />
            <el-option label="成品检验" :value="3" />
            <el-option label="出货检验" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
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

    <!-- 统计概览 -->
    <div class="overview-section">
      <div class="overview-card" v-for="item in overviewCards" :key="item.title">
        <div class="card-icon" :style="{ background: item.gradient }">
          <el-icon :size="24"><component :is="item.icon" /></el-icon>
        </div>
        <div class="card-content">
          <div class="card-title">{{ item.title }}</div>
          <div class="card-value">{{ item.value }}</div>
        </div>
      </div>
    </div>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>质检标准列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增标准
            </el-button>
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon>导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="standardCode" label="标准编号" width="120" />
        <el-table-column prop="standardName" label="标准名称" min-width="180" />
        <el-table-column prop="standardTypeName" label="标准类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.standardType)" size="small">{{ row.standardTypeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本号" width="80" />
        <el-table-column prop="materialCategory" label="适用品类" width="120" />
        <el-table-column prop="inspectionItems" label="检验项目数" width="100">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.inspectionItems || 0 }}项</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="keyItemCount" label="关键项" width="80">
          <template #default="{ row }">
            <span :class="{ 'key-item': row.keyItemCount > 0 }">{{ row.keyItemCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column prop="createByName" label="创建人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">查看</el-button>
              <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button type="warning" link @click="handleCopy(row)">复制</el-button>
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="标准编号" prop="standardCode">
              <el-input v-model="form.standardCode" placeholder="请输入标准编号" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="标准名称" prop="standardName">
              <el-input v-model="form.standardName" placeholder="请输入标准名称" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="版本号" prop="version">
              <el-input v-model="form.version" placeholder="如：V1.0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="标准类型" prop="standardType">
              <el-select v-model="form.standardType" placeholder="请选择标准类型" style="width: 100%">
                <el-option label="来料检验" :value="1" />
                <el-option label="过程检验" :value="2" />
                <el-option label="成品检验" :value="3" />
                <el-option label="出货检验" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="适用品类">
              <el-cascader v-model="form.categoryId" :options="categoryTree" :props="{ value: 'id', label: 'categoryName', checkStrictly: true }" placeholder="请选择品类" clearable style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="生效日期" prop="effectiveDate">
              <el-date-picker v-model="form.effectiveDate" type="date" placeholder="请选择生效日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="抽样方案">
              <el-select v-model="form.samplingScheme" placeholder="请选择" style="width: 100%">
                <el-option label="正常检验" value="normal" />
                <el-option label="加严检验" value="tightened" />
                <el-option label="放宽检验" value="reduced" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="AQL值">
              <el-select v-model="form.aql" placeholder="请选择" style="width: 100%">
                <el-option label="0.65" value="0.65" />
                <el-option label="1.0" value="1.0" />
                <el-option label="1.5" value="1.5" />
                <el-option label="2.5" value="2.5" />
                <el-option label="4.0" value="4.0" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">
          <el-icon><List /></el-icon> 检验项目
        </el-divider>

        <div class="inspection-items-header">
          <el-button type="primary" size="small" @click="addInspectionItem">
            <el-icon><Plus /></el-icon>添加项目
          </el-button>
          <el-button size="small" @click="importTemplate">导入模板</el-button>
        </div>

        <el-table :data="form.inspectionItemList" border size="small" class="inspection-table">
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="itemName" label="检验项目" min-width="140">
            <template #default="{ row }">
              <el-input v-model="row.itemName" placeholder="项目名称" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="standardValue" label="标准值" width="100">
            <template #default="{ row }">
              <el-input v-model="row.standardValue" placeholder="标准值" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="tolerance" label="允差范围" width="100">
            <template #default="{ row }">
              <el-input v-model="row.tolerance" placeholder="允差" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="inspectionMethod" label="检测方法" width="100">
            <template #default="{ row }">
              <el-select v-model="row.inspectionMethod" placeholder="方法" size="small" style="width: 100%">
                <el-option label="目测" value="目测" />
                <el-option label="测量" value="测量" />
                <el-option label="试验" value="试验" />
                <el-option label="化验" value="化验" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column prop="inspectionTool" label="检测工具" width="100">
            <template #default="{ row }">
              <el-input v-model="row.inspectionTool" placeholder="工具" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="sampleSize" label="样本量" width="80">
            <template #default="{ row }">
              <el-input-number v-model="row.sampleSize" :min="1" size="small" controls-position="right" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column prop="isKey" label="关键项" width="70" align="center">
            <template #default="{ row }">
              <el-checkbox v-model="row.isKey" />
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120">
            <template #default="{ row }">
              <el-input v-model="row.remark" placeholder="备注" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="60" align="center">
            <template #default="{ $index }">
              <el-button type="danger" link size="small" @click="form.inspectionItemList.splice($index, 1)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-form-item label="标准说明" style="margin-top: 20px">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入标准说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailVisible" title="质检标准详情" width="900px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="标准编号">{{ detailData.standardCode }}</el-descriptions-item>
        <el-descriptions-item label="标准名称">{{ detailData.standardName }}</el-descriptions-item>
        <el-descriptions-item label="版本号">{{ detailData.version }}</el-descriptions-item>
        <el-descriptions-item label="标准类型">
          <el-tag :type="getTypeTagType(detailData.standardType)" size="small">{{ detailData.standardTypeName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="适用品类">{{ detailData.materialCategory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="生效日期">{{ detailData.effectiveDate }}</el-descriptions-item>
        <el-descriptions-item label="抽样方案">{{ detailData.samplingSchemeName || '正常检验' }}</el-descriptions-item>
        <el-descriptions-item label="AQL值">{{ detailData.aql || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detailData.status === 1 ? 'success' : 'info'">{{ detailData.status === 1 ? '启用' : '停用' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.createByName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detailData.updateTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="标准说明" :span="3">{{ detailData.description || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">
        <el-icon><List /></el-icon> 检验项目明细
      </el-divider>

      <el-table :data="detailData.inspectionItemList || []" border size="small">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="itemName" label="检验项目" min-width="140" />
        <el-table-column prop="standardValue" label="标准值" width="100" />
        <el-table-column prop="tolerance" label="允差范围" width="100" />
        <el-table-column prop="inspectionMethod" label="检测方法" width="80" />
        <el-table-column prop="inspectionTool" label="检测工具" width="100" />
        <el-table-column prop="sampleSize" label="样本量" width="80" />
        <el-table-column prop="isKey" label="关键项" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isKey ? 'danger' : 'info'" size="small">{{ row.isKey ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
      </el-table>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleEdit(detailData)">编辑</el-button>
        <el-button type="warning" @click="handlePrint(detailData)">打印</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, List, Delete } from '@element-plus/icons-vue'
import { getStandardList, getStandardDetail, addStandard, updateStandard, deleteStandard } from '@/api/quality'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryTree = ref([])

const queryParams = reactive({
  standardName: '',
  standardType: null,
  status: null,
  page: 1,
  pageSize: 10
})

// 概览卡片
const overviewCards = ref([
  { title: '标准总数', value: '0', icon: 'Document', gradient: 'linear-gradient(135deg, #F0C041 0%, #D4A830 100%)' },
  { title: '来料检验', value: '0', icon: 'Box', gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)' },
  { title: '过程检验', value: '0', icon: 'Setting', gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)' },
  { title: '成品检验', value: '0', icon: 'Goods', gradient: 'linear-gradient(135deg, #722ED1 0%, #9254DE 100%)' }
])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = reactive({
  id: null,
  standardCode: '',
  standardName: '',
  standardType: null,
  version: 'V1.0',
  categoryId: null,
  effectiveDate: '',
  samplingScheme: 'normal',
  aql: '1.5',
  description: '',
  status: 1,
  inspectionItemList: []
})

const rules = {
  standardCode: [{ required: true, message: '请输入标准编号', trigger: 'blur' }],
  standardName: [{ required: true, message: '请输入标准名称', trigger: 'blur' }],
  standardType: [{ required: true, message: '请选择标准类型', trigger: 'change' }],
  version: [{ required: true, message: '请输入版本号', trigger: 'blur' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getStandardList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    // 更新概览数据
    updateOverview(res.data?.statistics)
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 更新概览数据
const updateOverview = (statistics) => {
  if (statistics) {
    overviewCards.value[0].value = statistics.total || 0
    overviewCards.value[1].value = statistics.incoming || 0
    overviewCards.value[2].value = statistics.process || 0
    overviewCards.value[3].value = statistics.product || 0
  }
}

// 获取品类树
const getCategoryTree = async () => {
  try {
    const res = await request({ url: '/supplier/category/tree', method: 'get' })
    categoryTree.value = res.data || []
  } catch (error) {
    console.error('获取品类树失败：', error)
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.standardName = ''
  queryParams.standardType = null
  queryParams.status = null
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增质检标准'
  form.id = null
  form.standardCode = ''
  form.standardName = ''
  form.standardType = null
  form.version = 'V1.0'
  form.categoryId = null
  form.effectiveDate = ''
  form.samplingScheme = 'normal'
  form.aql = '1.5'
  form.description = ''
  form.status = 1
  form.inspectionItemList = []
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑质检标准'
  try {
    const res = await getStandardDetail(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 复制
const handleCopy = async (row) => {
  try {
    const res = await getStandardDetail(row.id)
    const data = res.data
    dialogTitle.value = '复制质检标准'
    form.id = null
    form.standardCode = data.standardCode + '-COPY'
    form.standardName = data.standardName + '(复制)'
    form.standardType = data.standardType
    form.version = 'V1.0'
    form.categoryId = data.categoryId
    form.effectiveDate = ''
    form.samplingScheme = data.samplingScheme || 'normal'
    form.aql = data.aql || '1.5'
    form.description = data.description
    form.status = 1
    form.inspectionItemList = data.inspectionItemList?.map(item => ({ ...item, id: null })) || []
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除标准【${row.standardName}】吗？`, '提示', { type: 'warning' })
    await deleteStandard(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败：', error)
    }
  }
}

// 状态变更
const handleStatusChange = async (row) => {
  try {
    await updateStandard({ id: row.id, status: row.status })
    ElMessage.success('修改成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    console.error('修改状态失败：', error)
  }
}

// 添加检验项目
const addInspectionItem = () => {
  form.inspectionItemList.push({
    itemName: '',
    standardValue: '',
    tolerance: '',
    inspectionMethod: '',
    inspectionTool: '',
    sampleSize: 3,
    isKey: false,
    remark: ''
  })
}

// 导入模板
const importTemplate = () => {
  ElMessage.info('导入模板功能开发中')
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 打印
const handlePrint = (row) => {
  ElMessage.info('打印功能开发中')
}

// 提交表单
const submitForm = async () => {
  await formRef.value?.validate()
  try {
    if (form.id) {
      await updateStandard(form)
      ElMessage.success('修改成功')
    } else {
      await addStandard(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getStandardDetail(row.id)
    detailData.value = res.data || row
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailVisible.value = true
  }
}

// 获取类型标签类型
const getTypeTagType = (type) => {
  const types = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'danger' }
  return types[type] || 'info'
}

onMounted(() => {
  getList()
  getCategoryTree()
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

// 概览卡片
.overview-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;

  .overview-card {
    background: #fff;
    border-radius: 16px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    border: 1px solid #F0F0F0;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    transition: all 0.25s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    }

    .card-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
    }

    .card-content {
      flex: 1;

      .card-title {
        font-size: 13px;
        color: #7A7A7A;
        margin-bottom: 4px;
      }

      .card-value {
        font-size: 24px;
        font-weight: 700;
        color: #1A1A1A;
      }
    }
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

    .header-actions {
      display: flex;
      gap: 8px;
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
  }

  .key-item {
    color: #F56C6C;
    font-weight: 600;
  }
}

// 检验项目表格
.inspection-items-header {
  margin-bottom: 12px;
  display: flex;
  gap: 8px;
}

.inspection-table {
  :deep(.el-input__wrapper) {
    padding: 0 8px;
  }
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 响应式
@media screen and (max-width: 1200px) {
  .overview-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 768px) {
  .overview-section {
    grid-template-columns: 1fr;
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
