<template>
  <div class="create-container">
    <!-- 返回导航 -->
    <div class="nav-header">
      <el-page-header @back="goBack">
        <template #content>
          <span class="page-title">{{ isEdit ? '编辑8D报告' : '创建8D报告' }}</span>
        </template>
      </el-page-header>
    </div>

    <!-- 基本信息 -->
    <el-card class="form-card">
      <template #header>
        <span class="card-title"><el-icon><Edit /></el-icon>基本信息</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="责任供应商" prop="supplierId">
              <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
                <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="严重程度" prop="severity">
              <el-select v-model="form.severity" placeholder="请选择严重程度" style="width: 100%">
                <el-option label="严重" value="critical" />
                <el-option label="重大" value="major" />
                <el-option label="一般" value="minor" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="问题描述" prop="problemDescription">
          <el-input v-model="form.problemDescription" type="textarea" :rows="3" placeholder="请详细描述发现的问题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发现日期" prop="discoverDate">
              <el-date-picker v-model="form.discoverDate" type="date" placeholder="请选择发现日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联客诉单号">
              <el-input v-model="form.complaintNo" placeholder="请输入关联客诉单号（选填）" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="涉及产品">
              <el-input v-model="form.productName" placeholder="请输入涉及产品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="涉及批次">
              <el-input v-model="form.batchNo" placeholder="请输入涉及批次号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="附件">
          <el-upload action="#" :auto-upload="false" :limit="5">
            <el-button size="small" type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传jpg/png/pdf文件，单个文件不超过10MB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 提交 -->
    <div class="form-actions">
      <el-button @click="goBack">取消</el-button>
      <el-button type="primary" @click="handleSubmit">提交</el-button>
      <el-button @click="handleSaveDraft">保存草稿</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'
import { createCAPA, updateCAPA, getCAPADetail } from '@/api/capa'
import { getSupplierList } from '@/api/supplier'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const supplierList = ref([])

const isEdit = computed(() => !!route.query.id)

const form = reactive({
  supplierId: null,
  severity: 'major',
  problemDescription: '',
  discoverDate: '',
  complaintNo: '',
  productName: '',
  batchNo: ''
})

const rules = {
  supplierId: [{ required: true, message: '请选择责任供应商', trigger: 'change' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }],
  problemDescription: [{ required: true, message: '请输入问题描述', trigger: 'blur' }],
  discoverDate: [{ required: true, message: '请选择发现日期', trigger: 'change' }]
}

const goBack = () => {
  router.push({ name: 'CAPA' })
}

const getSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageSize: 1000, supplierStatus: 4 })
    supplierList.value = res.data?.list || res.data?.records || []
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

const loadDetail = async () => {
  if (!isEdit.value) return
  try {
    const res = await getCAPADetail(route.query.id)
    const data = res.data || {}
    Object.assign(form, {
      supplierId: data.supplierId || null,
      severity: data.severity || 'major',
      problemDescription: data.problemDescription || '',
      discoverDate: data.discoverDate || '',
      complaintNo: data.complaintNo || '',
      productName: data.productName || '',
      batchNo: data.batchNo || ''
    })
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  try {
    if (isEdit.value) {
      await updateCAPA({ id: route.query.id, ...form })
      ElMessage.success('8D报告更新成功')
    } else {
      await createCAPA(form)
      ElMessage.success('8D报告创建成功')
    }
    goBack()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

const handleSaveDraft = () => {
  ElMessage.success('草稿保存成功')
}

onMounted(() => {
  getSuppliers()
  loadDetail()
})
</script>

<style lang="scss" scoped>
.create-container {
  padding: 24px;
  max-width: 1000px;
  animation: fadeIn 0.3s ease;
}

.nav-header {
  margin-bottom: 20px;

  :deep(.el-page-header) {
    .page-title {
      font-size: 18px;
      font-weight: 600;
      color: #1A1A1A;
    }
  }
}

.form-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 24px;
  }

  .card-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 600;
    color: #1A1A1A;

    .el-icon {
      color: #F0C041;
    }
  }
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 20px 0;

  .el-button--primary {
    background: #F0C041;
    border-color: #F0C041;
    &:hover {
      background: #D4A830;
      border-color: #D4A830;
    }
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
