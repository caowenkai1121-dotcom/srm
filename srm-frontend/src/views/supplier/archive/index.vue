<template>
  <div class="page-container">
    <!-- 高级搜索区域 -->
    <AdvancedSearch
      v-model="keyword"
      placeholder="搜索供应商名称、编码、联系人..."
      :tags="selectedTags"
      @search="handleSearch"
      @reset="handleReset"
      @remove-tag="handleRemoveTag"
      @clear="handleClearAll"
    >
      <el-form :model="queryParams" inline class="advanced-form">
        <el-form-item label="供应商状态">
          <el-select v-model="queryParams.supplierStatus" placeholder="请选择状态" clearable class="form-input">
            <el-option label="注册" :value="1" />
            <el-option label="准入" :value="2" />
            <el-option label="潜在" :value="3" />
            <el-option label="合格" :value="4" />
            <el-option label="淘汰" :value="5" />
            <el-option label="黑名单" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商等级">
          <el-select v-model="queryParams.supplierLevel" placeholder="请选择等级" clearable class="form-input">
            <el-option label="战略供应商" :value="1" />
            <el-option label="核心供应商" :value="2" />
            <el-option label="一般供应商" :value="3" />
            <el-option label="受限供应商" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="企业性质">
          <el-select v-model="queryParams.companyNature" placeholder="请选择" clearable class="form-input">
            <el-option label="国企" value="国企" />
            <el-option label="民企" value="民企" />
            <el-option label="外企" value="外企" />
            <el-option label="合资" value="合资" />
          </el-select>
        </el-form-item>
        <el-form-item label="信用评级">
          <el-select v-model="queryParams.creditRating" placeholder="请选择" clearable class="form-input">
            <el-option label="AAA" value="AAA" />
            <el-option label="AA" value="AA" />
            <el-option label="A" value="A" />
            <el-option label="BBB" value="BBB" />
            <el-option label="BB" value="BB" />
            <el-option label="B" value="B" />
          </el-select>
        </el-form-item>
        <el-form-item label="VIP状态">
          <el-select v-model="queryParams.isVip" placeholder="请选择" clearable class="form-input">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="queryParams.createTimeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            class="form-input date-range"
          />
        </el-form-item>
        <el-form-item label="供应品类">
          <el-cascader
            v-model="queryParams.categoryIds"
            :options="categoryOptions"
            :props="{ multiple: true, checkStrictly: true, value: 'id', label: 'categoryName', children: 'children' }"
            clearable
            collapse-tags
            collapse-tags-tooltip
            placeholder="请选择品类"
            class="form-input"
          />
        </el-form-item>
      </el-form>
    </AdvancedSearch>

    <!-- 数据表格区域 -->
    <div class="table-section">
      <div class="table-header">
        <div class="header-left">
          <span class="table-title">供应商列表</span>
          <el-tag type="info" size="small" effect="light">共 {{ total }} 条</el-tag>
          <el-tag v-if="selectedRows.length > 0" type="warning" size="small" effect="light">
            已选 {{ selectedRows.length }} 条
          </el-tag>
        </div>
        <div class="header-right">
          <!-- 批量操作按钮 -->
          <template v-if="selectedRows.length > 0">
            <el-dropdown @command="handleBatchCommand">
              <el-button>
                批量操作
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="export">
                    <el-icon><Download /></el-icon>导出选中
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <el-icon><Delete /></el-icon>批量删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button @click="clearSelection">取消选择</el-button>
          </template>
          <!-- 常规操作按钮 -->
          <template v-else>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              <span>新增供应商</span>
            </el-button>
            <el-dropdown @command="handleExportCommand">
              <el-button>
                <el-icon><Download /></el-icon>
                <span>导出</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="current">导出当前页</el-dropdown-item>
                  <el-dropdown-item command="all">导出全部</el-dropdown-item>
                  <el-dropdown-item command="selected" v-if="selectedRows.length > 0">导出选中</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button @click="showColumnConfig = true">
              <el-icon><Setting /></el-icon>
              <span>列配置</span>
            </el-button>
          </template>
        </div>
      </div>

      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="tableData"
        class="data-table"
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="supplierCode" label="供应商编码" min-width="150" sortable="custom" show-overflow-tooltip v-if="columnVisible.supplierCode">
          <template #default="{ row }">
            <span class="code-text" @click="handleView(row)">{{ row.supplierCode }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商名称" min-width="200" show-overflow-tooltip v-if="columnVisible.supplierName">
          <template #default="{ row }">
            <div class="supplier-name">
              <span class="name-text" @click="handleView(row)">{{ row.supplierName }}</span>
              <el-tag v-if="row.isVip" type="danger" size="small" class="vip-tag" effect="dark">VIP</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="companyNature" label="企业性质" min-width="90" align="center" show-overflow-tooltip v-if="columnVisible.companyNature">
          <template #default="{ row }">
            <span>{{ row.companyNature || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="creditRating" label="信用评级" min-width="100" align="center" v-if="columnVisible.creditRating">
          <template #default="{ row }">
            <el-tag v-if="row.creditRating" :type="getCreditTagType(row.creditRating)" size="small" effect="light">
              {{ row.creditRating }}
            </el-tag>
            <span v-else class="empty-text">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" min-width="90" show-overflow-tooltip v-if="columnVisible.contactPerson" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="130" v-if="columnVisible.contactPhone" />
        <el-table-column prop="supplierLevelName" label="等级" min-width="100" align="center" v-if="columnVisible.supplierLevel">
          <template #default="{ row }">
            <div class="level-badge" :class="'level-' + row.supplierLevel">
              {{ row.supplierLevelName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="supplierStatusName" label="状态" min-width="100" align="center" v-if="columnVisible.supplierStatus">
          <template #default="{ row }">
            <div class="status-badge" :class="'status-' + row.supplierStatus">
              <span class="status-dot"></span>
              {{ row.supplierStatusName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="industry" label="所属行业" min-width="120" show-overflow-tooltip v-if="columnVisible.industry">
          <template #default="{ row }">
            <span>{{ row.industry || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="province" label="省份" min-width="100" v-if="columnVisible.province">
          <template #default="{ row }">
            <span>{{ row.province || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170" sortable="custom" v-if="columnVisible.createTime">
          <template #default="{ row }">
            <span class="time-text">{{ row.createTime }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="approveStatus" label="审批状态" min-width="100" align="center" v-if="columnVisible.approveStatus">
          <template #default="{ row }">
            <el-tag :type="getApproveStatusTagType(row.approveStatus)" size="small" effect="light">
              {{ getApproveStatusName(row.approveStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link size="small" @click="handleView(row)">
                <el-icon><View /></el-icon>
                查看
              </el-button>
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button v-if="row.approveStatus === 0" type="success" link size="small" @click="handleSubmitApprove(row)">
                <el-icon><Check /></el-icon>
                提交
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 列配置对话框 -->
    <el-dialog v-model="showColumnConfig" title="列配置" width="400px" class="column-config-dialog">
      <div class="column-config-content">
        <div class="config-header">
          <el-checkbox v-model="selectAllColumns" @change="handleSelectAllColumns">全选</el-checkbox>
          <el-button type="primary" link @click="resetColumnConfig">恢复默认</el-button>
        </div>
        <el-divider />
        <div class="column-list">
          <el-checkbox v-for="col in columnOptions" :key="col.prop" v-model="columnVisible[col.prop]">
            {{ col.label }}
          </el-checkbox>
        </div>
      </div>
      <template #footer>
        <el-button @click="showColumnConfig = false">关闭</el-button>
        <el-button type="primary" @click="saveColumnConfig">保存配置</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" class="form-dialog" @close="handleDialogClose">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="form-content">
        <el-divider content-position="left">
          <el-icon><OfficeBuilding /></el-icon>
          <span>基本信息</span>
        </el-divider>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="供应商名称" prop="supplierName">
              <el-input v-model="form.supplierName" placeholder="请输入供应商名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="简称" prop="shortName">
              <el-input v-model="form.shortName" placeholder="请输入简称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="统一社会信用代码" prop="creditCode">
              <el-input v-model="form.creditCode" placeholder="请输入统一社会信用代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="法人代表" prop="legalPerson">
              <el-input v-model="form.legalPerson" placeholder="请输入法人代表" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="企业性质" prop="companyNature">
              <el-select v-model="form.companyNature" placeholder="请选择企业性质" style="width: 100%">
                <el-option label="国企" value="国企" />
                <el-option label="民企" value="民企" />
                <el-option label="外企" value="外企" />
                <el-option label="合资" value="合资" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属行业" prop="industry">
              <el-input v-model="form.industry" placeholder="请输入所属行业" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="注册资本(万元)" prop="registeredCapital">
              <el-input-number v-model="form.registeredCapital" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成立日期" prop="establishDate">
              <el-date-picker v-model="form.establishDate" type="date" placeholder="请选择成立日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="员工人数" prop="employeeCount">
              <el-input-number v-model="form.employeeCount" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年营业额(万元)" prop="annualRevenue">
              <el-input-number v-model="form.annualRevenue" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="公司网址" prop="website">
              <el-input v-model="form.website" placeholder="请输入公司网址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="信用评级" prop="creditRating">
              <el-select v-model="form.creditRating" placeholder="请选择信用评级" style="width: 100%">
                <el-option label="AAA" value="AAA" />
                <el-option label="AA" value="AA" />
                <el-option label="A" value="A" />
                <el-option label="BBB" value="BBB" />
                <el-option label="BB" value="BB" />
                <el-option label="B" value="B" />
                <el-option label="CCC" value="CCC" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="是否VIP" prop="isVip">
              <el-switch v-model="form.isVip" :active-value="1" :inactive-value="0" active-text="是" inactive-text="否" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="经营范围" prop="businessScope">
          <el-input v-model="form.businessScope" type="textarea" :rows="2" placeholder="请输入经营范围" />
        </el-form-item>

        <el-divider content-position="left">
          <el-icon><Phone /></el-icon>
          <span>联系信息</span>
        </el-divider>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="电子邮箱" prop="contactEmail">
              <el-input v-model="form.contactEmail" placeholder="请输入电子邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公司地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入公司地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">
          <el-icon><Wallet /></el-icon>
          <span>财务信息</span>
        </el-divider>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="开户银行" prop="bankName">
              <el-input v-model="form.bankName" placeholder="请输入开户银行" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="银行账号" prop="bankAccount">
              <el-input v-model="form.bankAccount" placeholder="请输入银行账号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="税号" prop="taxNumber">
              <el-input v-model="form.taxNumber" placeholder="请输入税号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">
          <el-icon><Goods /></el-icon>
          <span>供应信息</span>
        </el-divider>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="供应商等级" prop="supplierLevel">
              <el-select v-model="form.supplierLevel" placeholder="请选择供应商等级" style="width: 100%">
                <el-option label="战略供应商" :value="1" />
                <el-option label="核心供应商" :value="2" />
                <el-option label="一般供应商" :value="3" />
                <el-option label="受限供应商" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商品类" prop="categoryIds">
              <el-select v-model="form.categoryIds" multiple placeholder="请选择供应商品类" style="width: 100%">
                <el-option v-for="item in categoryOptions" :key="item.id" :label="item.categoryName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="合作开始日期" prop="cooperationStartDate">
              <el-date-picker v-model="form.cooperationStartDate" type="date" placeholder="请选择合作开始日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="公司简介" prop="companyIntro">
          <el-input v-model="form.companyIntro" type="textarea" :rows="3" placeholder="请输入公司简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import AdvancedSearch from '@/components/common/AdvancedSearch.vue'
import { getSupplierList, getSupplierDetail, addSupplier, updateSupplier, deleteSupplier, getCategoryTree, submitEntryApprove } from '@/api/supplier'
import { exportSupplier } from '@/api/export'
import { useTable } from '@/composables/useTable'

const router = useRouter()
const tableRef = ref()

const keyword = ref('')

const {
  queryParams,
  loading,
  tableData,
  total,
  getList: _getList,
  handleQuery,
  resetQuery
} = useTable(
  (params) => getSupplierList({ ...params, supplierName: keyword.value || params.supplierName }),
  {
    supplierName: '',
    supplierStatus: null,
    supplierLevel: null,
    companyNature: null,
    creditRating: null,
    isVip: null,
    categoryIds: [],
    createTimeRange: null,
    sortField: null,
    sortOrder: null
  }
)

// 已选标签
const selectedTags = computed(() => {
  const tags = []
  if (queryParams.supplierStatus !== null) {
    const statusNames = { 1: '注册', 2: '准入', 3: '潜在', 4: '合格', 5: '淘汰', 6: '黑名单' }
    tags.push({ key: 'supplierStatus', label: '状态', value: statusNames[queryParams.supplierStatus] })
  }
  if (queryParams.supplierLevel !== null) {
    const levelNames = { 1: '战略供应商', 2: '核心供应商', 3: '一般供应商', 4: '受限供应商' }
    tags.push({ key: 'supplierLevel', label: '等级', value: levelNames[queryParams.supplierLevel] })
  }
  if (queryParams.companyNature) {
    tags.push({ key: 'companyNature', label: '企业性质', value: queryParams.companyNature })
  }
  if (queryParams.creditRating) {
    tags.push({ key: 'creditRating', label: '信用评级', value: queryParams.creditRating })
  }
  if (queryParams.isVip !== null) {
    tags.push({ key: 'isVip', label: 'VIP', value: queryParams.isVip ? '是' : '否' })
  }
  return tags
})

// 批量选择
const selectedRows = ref([])
const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}
const clearSelection = () => {
  tableRef.value?.clearSelection()
}

// 列配置
const showColumnConfig = ref(false)
const defaultColumnVisible = {
  supplierCode: true,
  supplierName: true,
  companyNature: true,
  creditRating: true,
  contactPerson: true,
  contactPhone: true,
  supplierLevel: true,
  supplierStatus: true,
  industry: true,
  province: false,
  createTime: true,
  approveStatus: true
}
const columnVisible = reactive({ ...defaultColumnVisible })
const columnOptions = [
  { prop: 'supplierCode', label: '供应商编码' },
  { prop: 'supplierName', label: '供应商名称' },
  { prop: 'companyNature', label: '企业性质' },
  { prop: 'creditRating', label: '信用评级' },
  { prop: 'contactPerson', label: '联系人' },
  { prop: 'contactPhone', label: '联系电话' },
  { prop: 'supplierLevel', label: '等级' },
  { prop: 'supplierStatus', label: '状态' },
  { prop: 'industry', label: '所属行业' },
  { prop: 'province', label: '省份' },
  { prop: 'createTime', label: '创建时间' },
  { prop: 'approveStatus', label: '审批状态' }
]

const selectAllColumns = computed({
  get: () => Object.values(columnVisible).every(v => v),
  set: () => {}
})

const handleSelectAllColumns = (val) => {
  Object.keys(columnVisible).forEach(key => {
    columnVisible[key] = val
  })
}

const resetColumnConfig = () => {
  Object.assign(columnVisible, defaultColumnVisible)
}

const saveColumnConfig = () => {
  localStorage.setItem('supplier_archive_columns', JSON.stringify(columnVisible))
  ElMessage.success('列配置已保存')
  showColumnConfig.value = false
}

// 加载列配置
const loadColumnConfig = () => {
  const saved = localStorage.getItem('supplier_archive_columns')
  if (saved) {
    try {
      Object.assign(columnVisible, JSON.parse(saved))
    } catch (e) {
      console.error('加载列配置失败', e)
    }
  }
}

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const submitLoading = ref(false)

// 品类选项
const categoryOptions = ref([])

// 获取品类树
const getCategoryList = async () => {
  try {
    const res = await getCategoryTree()
    categoryOptions.value = res.data || []
  } catch (error) {
    console.error('获取品类失败：', error)
  }
}

// 表单数据
const form = reactive({
  id: undefined,
  supplierCode: '',
  supplierName: '',
  shortName: '',
  creditCode: '',
  legalPerson: '',
  companyNature: '',
  businessScope: '',
  employeeCount: null,
  annualRevenue: null,
  website: '',
  industry: '',
  isVip: 0,
  creditRating: '',
  registeredCapital: null,
  establishDate: null,
  contactPerson: '',
  contactPhone: '',
  contactEmail: '',
  address: '',
  bankName: '',
  bankAccount: '',
  taxNumber: '',
  supplierLevel: 3,
  categoryIds: [],
  cooperationStartDate: null,
  companyIntro: ''
})

// 表单验证规则
const rules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  creditCode: [{ required: true, message: '请输入统一社会信用代码', trigger: 'blur' }],
  contactPerson: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

// 搜索 — 重置页码后查询
const handleSearch = () => {
  handleQuery()
}

// 重置 — 清除关键词+重置参数
const handleReset = () => {
  keyword.value = ''
  resetQuery()
}

// 移除标签
const handleRemoveTag = (tag) => {
  if (tag.key === 'supplierStatus') queryParams.supplierStatus = null
  else if (tag.key === 'supplierLevel') queryParams.supplierLevel = null
  else if (tag.key === 'companyNature') queryParams.companyNature = null
  else if (tag.key === 'creditRating') queryParams.creditRating = null
  else if (tag.key === 'isVip') queryParams.isVip = null
  handleQuery()
}

// 清空所有
const handleClearAll = () => {
  handleReset()
}

// 排序
const handleSortChange = ({ prop, order }) => {
  queryParams.sortField = prop
  queryParams.sortOrder = order === 'ascending' ? 'asc' : order === 'descending' ? 'desc' : null
  _getList()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增供应商'
  dialogVisible.value = true
}

// 导出命令
const handleExportCommand = async (command) => {
  try {
    let params = {}
    if (command === 'current') {
      params = { ...queryParams }
    } else if (command === 'all') {
      params = { ...queryParams, pageSize: 10000 }
    } else if (command === 'selected') {
      params = { ids: selectedRows.value.map(r => r.id).join(',') }
    }
    await exportSupplier(params)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败')
  }
}

// 批量操作
const handleBatchCommand = async (command) => {
  if (command === 'export') {
    await handleExportCommand('selected')
  } else if (command === 'delete') {
    try {
      await ElMessageBox.confirm(`确定删除选中的 ${selectedRows.value.length} 条记录吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      const ids = selectedRows.value.map(r => r.id).join(',')
      await deleteSupplier(ids)
      ElMessage.success('删除成功')
      clearSelection()
      _getList()
    } catch (error) {
      console.error('删除失败：', error)
    }
  }
}

// 查看详情（跳转到详情页）
const handleView = (row) => {
  router.push(`/supplier/archive/detail/${row.id}`)
}

// 提交审批
const handleSubmitApprove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定提交供应商【${row.supplierName}】的准入审批吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await submitEntryApprove(row.id)
    ElMessage.success('提交成功')
    _getList()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑供应商'
  try {
    const res = await getSupplierDetail(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除供应商【${row.supplierName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSupplier(row.id)
    ElMessage.success('删除成功')
    _getList()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    id: undefined,
    supplierCode: '',
    supplierName: '',
    shortName: '',
    creditCode: '',
    legalPerson: '',
    companyNature: '',
    businessScope: '',
    employeeCount: null,
    annualRevenue: null,
    website: '',
    industry: '',
    isVip: 0,
    creditRating: '',
    registeredCapital: null,
    establishDate: null,
    contactPerson: '',
    contactPhone: '',
    contactEmail: '',
    address: '',
    bankName: '',
    bankAccount: '',
    taxNumber: '',
    supplierLevel: 3,
    categoryIds: [],
    cooperationStartDate: null,
    companyIntro: ''
  })
}

// 提交
const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateSupplier(form)
      ElMessage.success('修改成功')
    } else {
      await addSupplier(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    _getList()
  } catch (error) {
    console.error('保存失败：', error)
  } finally {
    submitLoading.value = false
  }
}

// 获取信用评级标签类型
const getCreditTagType = (rating) => {
  const types = { 'AAA': 'success', 'AA': 'success', 'A': 'primary', 'BBB': 'warning', 'BB': 'warning', 'B': 'danger', 'CCC': 'danger' }
  return types[rating] || 'info'
}

// 获取审批状态标签类型
const getApproveStatusTagType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

// 获取审批状态名称
const getApproveStatusName = (status) => {
  const names = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝' }
  return names[status] || ''
}

onMounted(() => {
  loadColumnConfig()
  _getList()
  getCategoryList()
})
</script>

<style lang="scss" scoped>
// 页面容器
.page-container {
  animation: fadeIn 0.3s ease;
}

// 高级搜索表单
.advanced-form {
  :deep(.el-form-item) {
    margin-bottom: 16px;
    margin-right: 24px;
  }

  .form-input {
    width: 180px;
  }

  .date-range {
    width: 260px;
  }
}

// 表格区域
.table-section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
  transition: all 0.25s ease;
  position: relative;
  overflow: hidden;

  // 顶部装饰线
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(90deg, #F0C041, #D4A830, #F0C041);
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    border-color: transparent;
  }

  &:hover::before {
    opacity: 1;
  }

  .table-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 20px;
    border-bottom: 1px solid #F0F0F0;
    gap: 16px;

    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;
      flex-shrink: 0;

      .table-title {
        font-size: 16px;
        font-weight: 600;
        color: #1A1A1A;
        display: flex;
        align-items: center;
        gap: 8px;
        white-space: nowrap;

        &::before {
          content: '';
          width: 4px;
          height: 18px;
          background: linear-gradient(180deg, #F0C041, #D4A830);
          border-radius: 2px;
          flex-shrink: 0;
        }
      }
    }

    .header-right {
      display: flex;
      gap: 8px;
      flex-shrink: 0;

      .el-button {
        min-width: 88px;
        white-space: nowrap;
      }
    }
  }

  .data-table {
    .code-text {
      font-family: 'Consolas', 'Monaco', monospace;
      color: #4A4A4A;
      font-size: 13px;
      cursor: pointer;

      &:hover {
        color: #D4A830;
      }
    }

    .supplier-name {
      display: flex;
      align-items: center;
      gap: 8px;

      .name-text {
        font-weight: 500;
        color: #1A1A1A;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        cursor: pointer;

        &:hover {
          color: #D4A830;
        }
      }

      .vip-tag {
        background: linear-gradient(135deg, #FFD700 0%, #DAA520 100%);
        border: none;
        color: #fff;
        font-size: 11px;
        box-shadow: 0 2px 6px rgba(218, 165, 32, 0.3);
        flex-shrink: 0;
      }
    }

    .empty-text {
      color: #A0A0A0;
    }

    .level-badge {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      min-width: 52px;
      padding: 6px 14px;
      border-radius: 12px;
      font-size: 13px;
      font-weight: 500;
      transition: transform 0.2s ease;
      white-space: nowrap;

      &:hover {
        transform: scale(1.05);
      }

      &.level-1 {
        background: rgba(240, 192, 65, 0.15);
        color: #D4A830;
      }

      &.level-2 {
        background: rgba(24, 144, 255, 0.12);
        color: #1890FF;
      }

      &.level-3 {
        background: rgba(250, 173, 20, 0.12);
        color: #FAAD14;
      }

      &.level-4 {
        background: rgba(255, 77, 79, 0.12);
        color: #FF4D4F;
      }
    }

    .status-badge {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 6px 14px;
      border-radius: 12px;
      font-size: 13px;
      transition: transform 0.2s ease;
      white-space: nowrap;

      &:hover {
        transform: scale(1.05);
      }

      .status-dot {
        width: 6px;
        height: 6px;
        border-radius: 50%;
        animation: pulse 2s ease-in-out infinite;
        flex-shrink: 0;
      }

      &.status-1 {
        background: rgba(144, 147, 153, 0.1);
        color: #909399;

        .status-dot { background: #909399; }
      }

      &.status-2 {
        background: rgba(240, 192, 65, 0.12);
        color: #D4A830;

        .status-dot { background: #F0C041; }
      }

      &.status-3 {
        background: rgba(24, 144, 255, 0.1);
        color: #1890FF;

        .status-dot { background: #1890FF; }
      }

      &.status-4 {
        background: rgba(82, 196, 26, 0.1);
        color: #52C41A;

        .status-dot { background: #52C41A; }
      }

      &.status-5, &.status-6 {
        background: rgba(255, 77, 79, 0.1);
        color: #FF4D4F;

        .status-dot { background: #FF4D4F; }
      }
    }

    .time-text {
      color: #A0A0A0;
      font-size: 13px;
      white-space: nowrap;
    }

    .action-buttons {
      display: flex;
      align-items: center;
      gap: 4px;
      white-space: nowrap;
      flex-shrink: 0;

      .el-button {
        padding: 4px 12px;
        height: auto;
        font-size: 13px;
        white-space: nowrap;

        .el-icon {
          margin-right: 4px;
          font-size: 14px;
        }
      }
    }
  }

  // 表格单元格样式
  :deep(.el-table) {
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

    // 等级徽章
    .level-badge,
    .status-badge {
      white-space: nowrap;
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #F0F0F0;
  }
}

// 列配置对话框
.column-config-dialog {
  .column-config-content {
    .config-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .column-list {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;
    }
  }
}

// 对话框
.form-dialog {
  .form-content {
    max-height: 60vh;
    overflow-y: auto;
    padding-right: 10px;

    &::-webkit-scrollbar {
      width: 6px;
    }

    &::-webkit-scrollbar-thumb {
      background: #D4D4D4;
      border-radius: 3px;
    }
  }

  .el-divider {
    margin: 24px 0 20px;

    :deep(.el-divider__text) {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
      color: #D4A830;
      font-size: 14px;

      .el-icon {
        font-size: 16px;
        color: #F0C041;
      }
    }
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
  }
}

// 响应式
@media screen and (max-width: 1200px) {
  .advanced-form {
    .form-input {
      width: 160px;
    }
  }
}

@media screen and (max-width: 768px) {
  .advanced-form {
    .form-input {
      width: 100%;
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

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.2);
  }
}
</style>
