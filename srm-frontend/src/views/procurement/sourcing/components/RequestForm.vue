<template>
  <el-form ref="formRef" :model="formData" :rules="rules" label-width="110px" class="request-form">
    <el-row :gutter="24">
      <el-col :span="12">
        <el-form-item label="需求名称" prop="requestName">
          <el-input v-model="formData.requestName" placeholder="请输入需求名称" maxlength="100" show-word-limit />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="需求类型" prop="requestType">
          <el-select v-model="formData.requestType" placeholder="请选择需求类型" style="width: 100%">
            <el-option label="物资采购" :value="1" />
            <el-option label="工程采购" :value="2" />
            <el-option label="服务采购" :value="3" />
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="24">
      <el-col :span="12">
        <el-form-item label="紧急程度" prop="urgency">
          <el-select v-model="formData.urgency" placeholder="请选择紧急程度" style="width: 100%">
            <el-option label="普通" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="特急" :value="3" />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="期望完成日期" prop="expectDate">
          <el-date-picker
            v-model="formData.expectDate"
            type="date"
            placeholder="请选择期望完成日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="24">
      <el-col :span="12">
        <el-form-item label="预算金额" prop="budgetAmount">
          <el-input-number
            v-model="formData.budgetAmount"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 100%"
            placeholder="请输入预算金额"
          />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="币种">
          <el-select v-model="formData.currency" placeholder="请选择币种" style="width: 100%">
            <el-option label="人民币 (CNY)" value="CNY" />
            <el-option label="美元 (USD)" value="USD" />
            <el-option label="欧元 (EUR)" value="EUR" />
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="24">
      <el-col :span="12">
        <el-form-item label="采购方式">
          <el-select v-model="formData.purchaseMethod" placeholder="请选择采购方式" style="width: 100%">
            <el-option label="公开招标" :value="1" />
            <el-option label="邀请招标" :value="2" />
            <el-option label="竞争性谈判" :value="3" />
            <el-option label="询价采购" :value="4" />
            <el-option label="单一来源" :value="5" />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="供应商要求">
          <el-select v-model="formData.supplierRequirement" placeholder="请选择供应商要求" style="width: 100%">
            <el-option label="无特殊要求" :value="1" />
            <el-option label="需要资质认证" :value="2" />
            <el-option label="需要行业经验" :value="3" />
            <el-option label="需要本地服务" :value="4" />
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
    <el-form-item label="交货地址">
      <el-input v-model="formData.deliveryAddress" placeholder="请输入交货地址" maxlength="200" show-word-limit />
    </el-form-item>
    <el-form-item label="付款条件">
      <el-input v-model="formData.paymentTerms" type="textarea" :rows="2" placeholder="请输入付款条件" maxlength="500" />
    </el-form-item>
    <el-form-item label="需求描述" prop="requirementDesc">
      <el-input v-model="formData.requirementDesc" type="textarea" :rows="3" placeholder="请输入需求描述" maxlength="1000" show-word-limit />
    </el-form-item>
    <el-form-item label="技术要求">
      <el-input v-model="formData.technicalRequirement" type="textarea" :rows="3" placeholder="请输入技术要求" maxlength="1000" show-word-limit />
    </el-form-item>
    <el-form-item label="附件上传">
      <el-upload
        v-model:file-list="fileList"
        action="/api/file/upload"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :on-remove="handleUploadRemove"
        :limit="5"
        :file-size="10"
        accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.png"
      >
        <el-button type="primary">
          <el-icon><Upload /></el-icon>
          上传附件
        </el-button>
        <template #tip>
          <div class="upload-tip">支持 PDF、Word、Excel、图片格式，单个文件不超过10MB，最多上传5个</div>
        </template>
      </el-upload>
    </el-form-item>

    <!-- 物料明细 -->
    <el-divider content-position="left">
      <span class="divider-title">物料明细</span>
    </el-divider>
    <div class="item-toolbar">
      <el-button type="primary" size="small" @click="addItem">
        <el-icon><Plus /></el-icon>
        添加物料
      </el-button>
      <el-button size="small" @click="importItems">
        <el-icon><Upload /></el-icon>
        批量导入
      </el-button>
      <el-button size="small" @click="downloadTemplate">
        <el-icon><Download /></el-icon>
        下载模板
      </el-button>
    </div>
    <el-table :data="formData.items" border size="small" max-height="400" class="item-table">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="itemCode" label="物料编码" width="130">
        <template #default="{ row }">
          <el-input v-model="row.itemCode" size="small" placeholder="物料编码" />
        </template>
      </el-table-column>
      <el-table-column prop="itemName" label="物料名称" min-width="150">
        <template #default="{ row }">
          <el-input v-model="row.itemName" size="small" placeholder="物料名称" />
        </template>
      </el-table-column>
      <el-table-column prop="specification" label="规格型号" width="130">
        <template #default="{ row }">
          <el-input v-model="row.specification" size="small" placeholder="规格型号" />
        </template>
      </el-table-column>
      <el-table-column prop="unit" label="单位" width="90">
        <template #default="{ row }">
          <el-select v-model="row.unit" size="small" placeholder="单位" style="width: 100%">
            <el-option label="个" value="个" />
            <el-option label="件" value="件" />
            <el-option label="台" value="台" />
            <el-option label="套" value="套" />
            <el-option label="米" value="米" />
            <el-option label="千克" value="千克" />
            <el-option label="吨" value="吨" />
            <el-option label="立方米" value="立方米" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="100">
        <template #default="{ row }">
          <el-input-number
            v-model="row.quantity"
            size="small"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 100%"
            @change="calculateAmount(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="estimatedPrice" label="预估单价" width="110">
        <template #default="{ row }">
          <el-input-number
            v-model="row.estimatedPrice"
            size="small"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 100%"
            @change="calculateAmount(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="estimatedAmount" label="预估金额" width="100" align="right">
        <template #default="{ row }">
          <span class="amount-text">{{ formatMoney(row.estimatedAmount) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="deliveryDate" label="交货日期" width="150">
        <template #default="{ row }">
          <el-date-picker
            v-model="row.deliveryDate"
            type="date"
            size="small"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            placeholder="交货日期"
          />
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" width="120">
        <template #default="{ row }">
          <el-input v-model="row.remark" size="small" placeholder="备注" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" fixed="right" align="center">
        <template #default="{ $index }">
          <el-button type="danger" link size="small" @click="removeItem($index)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 汇总信息 -->
    <div class="summary-info">
      <div class="summary-item">
        <span class="label">物料数量：</span>
        <span class="value">{{ formData.items.length }} 项</span>
      </div>
      <div class="summary-item">
        <span class="label">总数量：</span>
        <span class="value">{{ totalQuantity }}</span>
      </div>
      <div class="summary-item highlight">
        <span class="label">预估总金额：</span>
        <span class="value">{{ formatMoney(totalAmount) }}</span>
      </div>
    </div>

    <!-- 表单按钮 -->
    <div class="form-footer">
      <el-button @click="handleCancel">取消</el-button>
      <el-button v-if="!isEdit" @click="handleSaveDraft">保存草稿</el-button>
      <el-button type="primary" @click="handleSubmit">提交</el-button>
    </div>
  </el-form>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { addSourcingRequest, updateSourcingRequest } from '@/api/sourcing'
import { getToken } from '@/utils/auth'

const props = defineProps({
  editData: {
    type: Object,
    default: null
  },
  isEdit: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['success', 'cancel'])

const formRef = ref(null)
const fileList = ref([])

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`
}))

const formData = reactive({
  id: null,
  requestName: '',
  requestType: 1,
  urgency: 1,
  budgetAmount: 0,
  currency: 'CNY',
  purchaseMethod: 1,
  supplierRequirement: 1,
  expectDate: '',
  deliveryAddress: '',
  paymentTerms: '',
  requirementDesc: '',
  technicalRequirement: '',
  attachments: [],
  items: []
})

const rules = {
  requestName: [
    { required: true, message: '请输入需求名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  requestType: [{ required: true, message: '请选择需求类型', trigger: 'change' }],
  urgency: [{ required: true, message: '请选择紧急程度', trigger: 'change' }],
  budgetAmount: [{ required: true, message: '请输入预算金额', trigger: 'blur' }],
  expectDate: [{ required: true, message: '请选择期望完成日期', trigger: 'change' }],
  requirementDesc: [{ required: true, message: '请输入需求描述', trigger: 'blur' }]
}

// 计算总数量
const totalQuantity = computed(() => {
  return formData.items.reduce((sum, item) => sum + (item.quantity || 0), 0)
})

// 计算总金额
const totalAmount = computed(() => {
  return formData.items.reduce((sum, item) => sum + (item.estimatedAmount || 0), 0)
})

// 禁用过去的日期
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

// 初始化
onMounted(() => {
  if (props.editData) {
    Object.assign(formData, props.editData)
    if (props.editData.items) {
      formData.items = [...props.editData.items]
    }
    if (props.editData.attachments) {
      fileList.value = props.editData.attachments.map((url, index) => ({
        name: `附件${index + 1}`,
        url
      }))
    }
  }
})

// 添加物料
const addItem = () => {
  formData.items.push({
    itemCode: '',
    itemName: '',
    specification: '',
    unit: '个',
    quantity: 0,
    estimatedPrice: 0,
    estimatedAmount: 0,
    deliveryDate: '',
    remark: ''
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

// 批量导入
const importItems = () => {
  ElMessage.info('请使用Excel批量导入物料')
}

// 下载模板
const downloadTemplate = () => {
  const link = document.createElement('a')
  link.href = '/templates/物料导入模板.xlsx'
  link.download = '物料导入模板.xlsx'
  link.click()
}

// 上传成功
const handleUploadSuccess = (response, file) => {
  if (response.code === 200) {
    formData.attachments.push(response.data.url)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 移除文件
const handleUploadRemove = (file) => {
  const index = formData.attachments.findIndex(url => url === file.url || url === file.response?.data?.url)
  if (index > -1) {
    formData.attachments.splice(index, 1)
  }
}

// 格式化金额
const formatMoney = (value) => {
  if (value === null || value === undefined) return '¥0.00'
  return '¥' + Number(value).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 保存草稿
const handleSaveDraft = async () => {
  try {
    await addSourcingRequest(formData)
    ElMessage.success('保存草稿成功')
    emit('success')
  } catch (error) {
    console.error('保存失败：', error)
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (formData.items.length === 0) {
      ElMessage.warning('请至少添加一条物料明细')
      return
    }
    if (props.isEdit) {
      await updateSourcingRequest(formData)
      ElMessage.success('修改成功')
    } else {
      await addSourcingRequest(formData)
      ElMessage.success('提交成功')
    }
    emit('success')
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 取消
const handleCancel = () => {
  emit('cancel')
}
</script>

<style lang="scss" scoped>
.request-form {
  padding: 20px 0;
}

.divider-title {
  font-size: 15px;
  font-weight: 600;
  color: #1A1A1A;
}

.item-toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.item-table {
  :deep(.el-input-number) {
    width: 100%;
  }
}

.amount-text {
  color: #D4A830;
  font-weight: 600;
  font-size: 13px;
}

.summary-info {
  display: flex;
  justify-content: flex-end;
  gap: 24px;
  padding: 16px 20px;
  background: #FFFCF5;
  border-radius: 8px;
  margin-top: 16px;
  border: 1px solid #F0E6D2;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 8px;

  .label {
    font-size: 13px;
    color: #7A7A7A;
  }

  .value {
    font-size: 14px;
    font-weight: 600;
    color: #1A1A1A;
  }

  &.highlight {
    .value {
      color: #D4A830;
      font-size: 16px;
    }
  }
}

.upload-tip {
  font-size: 12px;
  color: #A0A0A0;
  margin-top: 8px;
}

.form-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 24px;
  margin-top: 24px;
  border-top: 1px solid #F0F0F0;
}
</style>
