<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="项目编号">
          <el-input v-model="queryParams.projectCode" placeholder="请输入项目编号" clearable />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="招标类型">
          <el-select v-model="queryParams.bidType" placeholder="请选择类型" clearable>
            <el-option label="公开招标" :value="1" />
            <el-option label="邀请招标" :value="2" />
            <el-option label="线上定价" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="采购类型">
          <el-select v-model="queryParams.procurementType" placeholder="请选择" clearable>
            <el-option label="物资采购" :value="1" />
            <el-option label="工程采购" :value="2" />
            <el-option label="服务采购" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目状态">
          <el-select v-model="queryParams.projectStatus" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="1" />
            <el-option label="发布中" :value="2" />
            <el-option label="开标中" :value="3" />
            <el-option label="评标中" :value="4" />
            <el-option label="已定标" :value="5" />
            <el-option label="已流标" :value="6" />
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
          <span>招标项目列表</span>
          <div>
            <el-button type="primary" @click="handleAdd">新增招标</el-button>
            <el-button @click="handleTemplate">招标模板</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="projectCode" label="项目编号" width="150" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="bidTypeName" label="招标类型" width="100" />
        <el-table-column prop="procurementTypeName" label="采购类型" width="100" />
        <el-table-column prop="budgetAmount" label="预算金额" width="120">
          <template #default="{ row }">
            ¥{{ row.budgetAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="bidEndTime" label="截止时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.bidEndTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="submittedSupplierCount" label="投标数" width="80">
          <template #default="{ row }">
            {{ row.submittedSupplierCount || 0 }}家
          </template>
        </el-table-column>
        <el-table-column prop="projectStatusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.projectStatus)">{{ row.projectStatusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="380" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button v-if="row.projectStatus >= 2" type="primary" link @click="handleViewRecords(row)">投标记录</el-button>
            <el-button v-if="row.projectStatus === 1" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.projectStatus === 1" type="success" link @click="handlePublish(row)">发布</el-button>
            <el-button v-if="row.projectStatus === 2" type="warning" link @click="handleRevoke(row)">撤销</el-button>
            <el-button v-if="row.projectStatus === 2" type="info" link @click="handleOpen(row)">开标</el-button>
            <el-button v-if="row.projectStatus >= 3 && row.projectStatus < 5" type="primary" link @click="handleEvaluation(row)">评标</el-button>
            <el-button v-if="row.projectStatus >= 3 && row.projectStatus < 5" type="success" link @click="handleAward(row)">定标</el-button>
            <el-button v-if="row.projectStatus === 5 && !row.contractId" type="warning" link @click="handleCreateContract(row)">创建合同</el-button>
            <el-button v-if="row.projectStatus === 5 && row.contractId && !row.orderId" type="warning" link @click="handleCreateOrder(row)">创建订单</el-button>
            <el-button v-if="row.projectStatus === 5" type="primary" link @click="handleViewAward(row)">定标详情</el-button>
            <el-button v-if="row.projectStatus === 1" type="danger" link @click="handleDelete(row)">删除</el-button>
            <el-button type="default" link @click="handleClone(row)">克隆</el-button>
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
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目名称" prop="projectName">
              <el-input v-model="formData.projectName" placeholder="请输入项目名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招标类型" prop="bidType">
              <el-select v-model="formData.bidType" placeholder="请选择招标类型" style="width: 100%">
                <el-option label="公开招标" :value="1" />
                <el-option label="邀请招标" :value="2" />
                <el-option label="线上定价" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="采购类型">
              <el-select v-model="formData.procurementType" placeholder="请选择采购类型" style="width: 100%">
                <el-option label="物资采购" :value="1" />
                <el-option label="工程采购" :value="2" />
                <el-option label="服务采购" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评标方法">
              <el-select v-model="formData.evaluationMethod" placeholder="请选择评标方法" style="width: 100%">
                <el-option label="综合评分法" :value="1" />
                <el-option label="最低价中标法" :value="2" />
                <el-option label="性价比法" :value="3" />
              </el-select>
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
            <el-form-item label="品类">
              <el-cascader
                v-model="formData.categoryId"
                :options="categoryTree"
                :props="{ value: 'id', label: 'categoryName', checkStrictly: true }"
                placeholder="请选择品类"
                clearable
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="是否需要保证金">
              <el-switch v-model="formData.bondRequired" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="formData.bondRequired === 1">
            <el-form-item label="保证金金额">
              <el-input-number v-model="formData.bondAmount" :min="0" :precision="2" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="开始时间">
              <el-date-picker
                v-model="formData.bidStartTime"
                type="datetime"
                placeholder="请选择开始时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="截止时间" prop="bidEndTime">
              <el-date-picker
                v-model="formData.bidEndTime"
                type="datetime"
                placeholder="请选择截止时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开标时间">
              <el-date-picker
                v-model="formData.openBidTime"
                type="datetime"
                placeholder="请选择开标时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人">
              <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="交货地址">
              <el-input v-model="formData.deliveryAddress" placeholder="请输入交货地址" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="付款条件">
          <el-input v-model="formData.paymentTerms" type="textarea" :rows="2" placeholder="请输入付款条件" />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入项目描述" />
        </el-form-item>
        <el-form-item label="技术要求">
          <el-input v-model="formData.requirements" type="textarea" :rows="3" placeholder="请输入技术要求" />
        </el-form-item>

        <!-- 物料明细 -->
        <el-divider content-position="left">物料明细</el-divider>
        <div class="item-toolbar">
          <el-button type="primary" size="small" @click="addItem">添加物料</el-button>
          <el-button size="small" @click="importItems">批量导入</el-button>
        </div>
        <el-table :data="formData.items" border size="small" max-height="300">
          <el-table-column prop="materialCode" label="物料编码" width="120">
            <template #default="{ row }">
              <el-input v-model="row.materialCode" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="materialName" label="物料名称" width="150">
            <template #default="{ row }">
              <el-input v-model="row.materialName" size="small" />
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
              <el-input-number v-model="row.quantity" size="small" :min="0" :precision="2" controls-position="right" />
            </template>
          </el-table-column>
          <el-table-column prop="referencePrice" label="参考单价" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.referencePrice" size="small" :min="0" :precision="2" controls-position="right" />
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

        <!-- 邀请供应商（邀请招标时显示） -->
        <template v-if="formData.bidType === 2">
          <el-divider content-position="left">邀请供应商</el-divider>
          <div class="item-toolbar">
            <el-button type="primary" size="small" @click="selectSuppliers">选择供应商</el-button>
          </div>
          <el-table :data="selectedSuppliers" border size="small" max-height="200">
            <el-table-column prop="supplierCode" label="供应商编码" width="120" />
            <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
            <el-table-column prop="categoryName" label="主营品类" width="150" />
            <el-table-column label="操作" width="80">
              <template #default="{ $index }">
                <el-button type="danger" link size="small" @click="removeSupplier($index)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="招标项目详情" width="1000px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="项目编号">{{ detailData.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ detailData.projectName }}</el-descriptions-item>
        <el-descriptions-item label="招标类型">{{ detailData.bidTypeName }}</el-descriptions-item>
        <el-descriptions-item label="采购类型">{{ detailData.procurementTypeName }}</el-descriptions-item>
        <el-descriptions-item label="评标方法">{{ detailData.evaluationMethodName }}</el-descriptions-item>
        <el-descriptions-item label="预算金额">¥{{ detailData.budgetAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(detailData.bidStartTime) }}</el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ formatDateTime(detailData.bidEndTime) }}</el-descriptions-item>
        <el-descriptions-item label="开标时间">{{ formatDateTime(detailData.openBidTime) }}</el-descriptions-item>
        <el-descriptions-item label="投标数量">{{ detailData.submittedSupplierCount || 0 }}家</el-descriptions-item>
        <el-descriptions-item label="项目状态">
          <el-tag :type="getStatusTagType(detailData.projectStatus)">{{ detailData.projectStatusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detailData.contactPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="交货地址">{{ detailData.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="3">{{ detailData.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="技术要求" :span="3">{{ detailData.requirements || '-' }}</el-descriptions-item>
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

      <!-- 邀请供应商 -->
      <template v-if="detailData.inviteSuppliers && detailData.inviteSuppliers.length > 0">
        <el-divider content-position="left">邀请供应商</el-divider>
        <el-table :data="detailData.inviteSuppliers" border size="small">
          <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
          <el-table-column prop="inviteStatusName" label="邀请状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getInviteStatusTagType(row.inviteStatus)">{{ row.inviteStatusName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="isBid" label="是否投标" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isBid ? 'success' : 'info'">{{ row.isBid ? '已投标' : '未投标' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="inviteTime" label="邀请时间" width="160" />
        </el-table>
      </template>
    </el-dialog>

    <!-- 定标对话框 -->
    <el-dialog v-model="awardVisible" title="定标" width="900px">
      <el-form :model="awardForm" label-width="100px">
        <el-form-item label="中标供应商" required>
          <el-select v-model="awardForm.supplierId" placeholder="请选择中标供应商" style="width: 100%">
            <el-option
              v-for="item in bidRecordList"
              :key="item.supplierId"
              :label="`${item.supplierName} - ¥${item.bidAmount?.toFixed(2) || '0.00'}`"
              :value="item.supplierId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="中标金额">
          <el-input-number v-model="awardForm.awardAmount" :min="0" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="定标理由">
          <el-input v-model="awardForm.awardReason" type="textarea" :rows="2" placeholder="请输入定标理由" />
        </el-form-item>
        <el-form-item label="投标记录">
          <el-table :data="bidRecordList" border size="small" max-height="300">
            <el-table-column prop="supplierName" label="供应商" width="150" />
            <el-table-column prop="bidAmount" label="投标金额" width="120">
              <template #default="{ row }">
                ¥{{ row.bidAmount?.toFixed(2) || '0.00' }}
              </template>
          </el-table-column>
            <el-table-column prop="bidTime" label="投标时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.bidTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="bidStatusName" label="状态" width="100" />
            <el-table-column prop="totalScore" label="综合得分" width="100" />
            <el-table-column prop="ranking" label="排名" width="80" />
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="awardVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAward">确定定标</el-button>
      </template>
    </el-dialog>

    <!-- 投标记录对话框 -->
    <el-dialog v-model="recordsVisible" title="投标记录" width="900px">
      <el-table :data="bidRecordList" border stripe>
        <el-table-column prop="supplierName" label="供应商" width="150" />
        <el-table-column prop="bidAmount" label="投标金额" width="120">
          <template #default="{ row }">
            ¥{{ row.bidAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="bidTime" label="投标时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.bidTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="bidStatusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getBidStatusTagType(row.bidStatus)">{{ row.bidStatusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="综合得分" width="100" />
        <el-table-column prop="ranking" label="排名" width="80" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewTenderDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 供应商选择对话框 -->
    <el-dialog v-model="supplierSelectVisible" title="选择供应商" width="800px">
      <el-table :data="availableSuppliers" border @selection-change="handleSupplierSelection">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="supplierCode" label="供应商编码" width="120" />
        <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
        <el-table-column prop="categoryName" label="主营品类" width="150" />
        <el-table-column prop="performanceLevel" label="绩效等级" width="100" />
      </el-table>
      <template #footer>
        <el-button @click="supplierSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSupplierSelection">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import {
  getBidProjectList, getBidProjectDetail, addBidProject, updateBidProject, deleteBidProject,
  publishBidProject, revokeBidProject, cloneBidProject, openBidProject, awardBidProject,
  getBidRecords, getInviteSuppliers, addInviteSuppliers, createContractFromProject, createOrderFromProject
} from '@/api/bidding'
import { getSupplierList } from '@/api/supplier'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryTree = ref([])

const queryParams = reactive({
  projectCode: '',
  projectName: '',
  bidType: null,
  procurementType: null,
  projectStatus: null,
  page: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const formData = reactive({
  id: null,
  projectName: '',
  categoryId: null,
  bidType: 1,
  procurementType: 1,
  evaluationMethod: 1,
  budgetAmount: 0,
  bondRequired: 0,
  bondAmount: 0,
  bidStartTime: '',
  bidEndTime: '',
  openBidTime: '',
  deliveryAddress: '',
  paymentTerms: '',
  contactPerson: '',
  contactPhone: '',
  description: '',
  requirements: '',
  items: [],
  inviteSupplierIds: []
})

const rules = {
  projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  bidType: [{ required: true, message: '请选择招标类型', trigger: 'change' }],
  bidEndTime: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 定标
const awardVisible = ref(false)
const awardForm = reactive({
  projectId: null,
  supplierId: null,
  awardAmount: 0,
  awardReason: ''
})

// 投标记录
const recordsVisible = ref(false)
const bidRecordList = ref([])

// 供应商选择
const supplierSelectVisible = ref(false)
const availableSuppliers = ref([])
const selectedSuppliers = ref([])
const tempSelectedSuppliers = ref([])

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getBidProjectList(queryParams)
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
  queryParams.projectCode = ''
  queryParams.projectName = ''
  queryParams.bidType = null
  queryParams.procurementType = null
  queryParams.projectStatus = null
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增招标项目'
  formData.id = null
  formData.projectName = ''
  formData.categoryId = null
  formData.bidType = 1
  formData.procurementType = 1
  formData.evaluationMethod = 1
  formData.budgetAmount = 0
  formData.bondRequired = 0
  formData.bondAmount = 0
  formData.bidStartTime = ''
  formData.bidEndTime = ''
  formData.openBidTime = ''
  formData.deliveryAddress = ''
  formData.paymentTerms = ''
  formData.contactPerson = ''
  formData.contactPhone = ''
  formData.description = ''
  formData.requirements = ''
  formData.items = []
  formData.inviteSupplierIds = []
  selectedSuppliers.value = []
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑招标项目'
  try {
    const res = await getBidProjectDetail(row.id)
    Object.assign(formData, res.data)
    formData.items = res.data.items || []
    if (res.data.inviteSuppliers) {
      selectedSuppliers.value = res.data.inviteSuppliers.map(s => ({
        id: s.supplierId,
        supplierCode: s.supplierCode,
        supplierName: s.supplierName
      }))
      formData.inviteSupplierIds = selectedSuppliers.value.map(s => s.id)
    }
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getBidProjectDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteBidProject(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 发布
const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(`确定发布招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await publishBidProject(row.id)
    ElMessage.success('发布成功')
    getList()
  } catch (error) {
    console.error('发布失败：', error)
  }
}

// 撤销
const handleRevoke = async (row) => {
  try {
    await ElMessageBox.confirm(`确定撤销招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await revokeBidProject(row.id)
    ElMessage.success('撤销成功')
    getList()
  } catch (error) {
    console.error('撤销失败：', error)
  }
}

// 克隆
const handleClone = async (row) => {
  try {
    await ElMessageBox.confirm(`确定克隆招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await cloneBidProject(row.id)
    ElMessage.success('克隆成功')
    getList()
  } catch (error) {
    console.error('克隆失败：', error)
  }
}

// 开标
const handleOpen = async (row) => {
  try {
    await ElMessageBox.confirm(`确定开标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await openBidProject(row.id)
    ElMessage.success('开标成功')
    getList()
  } catch (error) {
    console.error('开标失败：', error)
  }
}

// 评标
const handleEvaluation = (row) => {
  router.push(`/bidding/evaluation?projectId=${row.id}`)
}

// 定标
const handleAward = async (row) => {
  awardForm.projectId = row.id
  awardForm.supplierId = null
  awardForm.awardAmount = row.budgetAmount || 0
  awardForm.awardReason = ''
  // 获取投标记录
  try {
    const res = await getBidRecords(row.id)
    bidRecordList.value = res.data || []
  } catch (error) {
    console.error('获取投标记录失败：', error)
    bidRecordList.value = []
  }
  awardVisible.value = true
}

const confirmAward = async () => {
  try {
    await awardBidProject(awardForm.projectId, awardForm)
    ElMessage.success('定标成功')
    awardVisible.value = false
    getList()
  } catch (error) {
    console.error('定标失败：', error)
  }
}

// 查看投标记录
const handleViewRecords = async (row) => {
  try {
    const res = await getBidRecords(row.id)
    bidRecordList.value = res.data || []
    recordsVisible.value = true
  } catch (error) {
    console.error('获取投标记录失败：', error)
  }
}

// 查看投标详情
const viewTenderDetail = (row) => {
  router.push(`/bidding/tender/${row.id}`)
}

// 查看定标详情
const handleViewAward = (row) => {
  router.push(`/bidding/award/${row.id}`)
}

// 创建合同
const handleCreateContract = async (row) => {
  try {
    await ElMessageBox.confirm(`确定根据招标项目【${row.projectName}】创建采购合同吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await createContractFromProject(row.id)
    ElMessage.success('合同创建成功')
    router.push(`/purchase/contract?contractId=${res.data}`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('创建合同失败：', error)
    }
  }
}

// 创建采购订单
const handleCreateOrder = async (row) => {
  try {
    await ElMessageBox.confirm(`确定根据招标项目【${row.projectName}】创建采购订单吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await createOrderFromProject(row.id)
    ElMessage.success('订单创建成功')
    router.push(`/purchase/order?orderId=${res.data}`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('创建订单失败：', error)
    }
  }
}

// 模板管理
const handleTemplate = () => {
  router.push('/bidding/template')
}

// 添加物料
const addItem = () => {
  formData.items.push({
    materialCode: '',
    materialName: '',
    specification: '',
    unit: '',
    quantity: 0,
    referencePrice: 0,
    deliveryDate: ''
  })
}

// 删除物料
const removeItem = (index) => {
  formData.items.splice(index, 1)
}

// 导入物料
const importItems = () => {
  ElMessage.info('请使用Excel批量导入功能')
}

// 选择供应商
const selectSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageSize: 1000, supplierStatus: 4 })
    availableSuppliers.value = res.data?.list || []
    supplierSelectVisible.value = true
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

const handleSupplierSelection = (selection) => {
  tempSelectedSuppliers.value = selection
}

const confirmSupplierSelection = () => {
  selectedSuppliers.value = [...selectedSuppliers.value, ...tempSelectedSuppliers.value.filter(
    s => !selectedSuppliers.value.some(sel => sel.id === s.id)
  )]
  formData.inviteSupplierIds = selectedSuppliers.value.map(s => s.id)
  supplierSelectVisible.value = false
}

const removeSupplier = (index) => {
  selectedSuppliers.value.splice(index, 1)
  formData.inviteSupplierIds = selectedSuppliers.value.map(s => s.id)
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    if (formData.id) {
      await updateBidProject(formData)
      ElMessage.success('修改成功')
    } else {
      await addBidProject(formData)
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
  const types = { 1: 'info', 2: 'warning', 3: 'primary', 4: '', 5: 'success', 6: 'danger' }
  return types[status] || 'info'
}

// 获取投标状态标签类型
const getBidStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'success', 4: 'danger' }
  return types[status] || 'info'
}

// 获取邀请状态标签类型
const getInviteStatusTagType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
  // 检查是否有从寻源需求转入的项目ID
  const projectId = route.query.projectId
  if (projectId) {
    // 延迟加载，确保列表数据已加载
    setTimeout(() => {
      const project = tableData.value.find(p => p.id === Number(projectId))
      if (project) {
        handleEdit(project)
      }
    }, 500)
  }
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
