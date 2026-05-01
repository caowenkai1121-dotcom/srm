<template>
  <div class="create-container">
    <!-- 返回导航 -->
    <div class="nav-header">
      <el-page-header @back="goBack">
        <template #content>
          <span class="page-title">{{ isEdit ? '编辑发展计划' : '创建发展计划' }}</span>
        </template>
      </el-page-header>
    </div>

    <!-- 计划基本信息 -->
    <el-card class="form-card">
      <template #header>
        <span class="card-title"><el-icon><Edit /></el-icon>计划信息</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="计划名称" prop="planName">
              <el-input v-model="form.planName" placeholder="请输入发展计划名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
                <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="计划目标" prop="objective">
          <el-input v-model="form.objective" type="textarea" :rows="3" placeholder="请描述此发展计划的目标和期望" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startDate">
              <el-date-picker v-model="form.startDate" type="date" placeholder="请选择开始时间" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计完成" prop="endDate">
              <el-date-picker v-model="form.endDate" type="date" placeholder="请选择预计完成时间" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 里程碑编辑 -->
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span class="card-title"><el-icon><Clock /></el-icon>里程碑计划</span>
          <el-button type="primary" size="small" @click="addMilestone">
            <el-icon><Plus /></el-icon>添加里程碑
          </el-button>
        </div>
      </template>

      <div class="milestone-list" v-if="form.milestones.length > 0">
        <div class="milestone-item" v-for="(item, index) in form.milestones" :key="index">
          <div class="milestone-index">{{ index + 1 }}</div>
          <div class="milestone-body">
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="名称" :prop="`milestones.${index}.milestoneName`" label-width="60px">
                  <el-input v-model="item.milestoneName" size="small" placeholder="里程碑名称" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="日期" label-width="60px">
                  <el-date-picker v-model="item.plannedDate" size="small" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="负责人" label-width="60px">
                  <el-input v-model="item.ownerName" size="small" placeholder="负责人" />
                </el-form-item>
              </el-col>
              <el-col :span="4">
                <el-form-item label="排序" label-width="60px">
                  <el-input-number v-model="item.sortOrder" size="small" :min="1" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="描述" label-width="60px">
              <el-input v-model="item.description" size="small" type="textarea" :rows="2" placeholder="里程碑详细描述" />
            </el-form-item>
          </div>
          <div class="milestone-actions">
            <el-button type="danger" link size="small" @click="removeMilestone(index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-else description="暂无里程碑，请点击上方按钮添加" :image-size="60" />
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
import { Edit, Clock, Plus, Delete } from '@element-plus/icons-vue'
import { createDevelopmentPlan, updateDevelopmentPlan, getDevelopmentPlanDetail } from '@/api/development'
import { getSupplierList } from '@/api/supplier'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const supplierList = ref([])

const isEdit = computed(() => !!route.query.id)

const form = reactive({
  planName: '',
  supplierId: null,
  objective: '',
  startDate: '',
  endDate: '',
  milestones: []
})

const rules = {
  planName: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  objective: [{ required: true, message: '请输入计划目标', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择预计完成时间', trigger: 'change' }]
}

const goBack = () => {
  router.push({ name: 'Development' })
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
    const res = await getDevelopmentPlanDetail(route.query.id)
    const data = res.data || {}
    Object.assign(form, {
      planName: data.planName || '',
      supplierId: data.supplierId || null,
      objective: data.objective || '',
      startDate: data.startDate || '',
      endDate: data.endDate || '',
      milestones: data.milestones || []
    })
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

const addMilestone = () => {
  form.milestones.push({
    milestoneName: '',
    plannedDate: '',
    ownerName: '',
    sortOrder: form.milestones.length + 1,
    description: ''
  })
}

const removeMilestone = (index) => {
  form.milestones.splice(index, 1)
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  try {
    if (isEdit.value) {
      await updateDevelopmentPlan({ id: route.query.id, ...form })
      ElMessage.success('发展计划更新成功')
    } else {
      await createDevelopmentPlan(form)
      ElMessage.success('发展计划创建成功')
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
  max-width: 1100px;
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

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .el-button--primary {
      background: #F0C041;
      border-color: #F0C041;
      &:hover {
        background: #D4A830;
        border-color: #D4A830;
      }
    }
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

.milestone-list {
  .milestone-item {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 16px;
    margin-bottom: 12px;
    background: #FAFAFA;
    border-radius: 12px;
    border: 1px solid #F0F0F0;
    transition: all 0.25s ease;

    &:hover {
      border-color: #F0C041;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    }

    .milestone-index {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 28px;
      height: 28px;
      background: linear-gradient(135deg, #F0C041, #D4A830);
      color: #fff;
      border-radius: 50%;
      font-size: 13px;
      font-weight: 600;
      flex-shrink: 0;
      margin-top: 4px;
    }

    .milestone-body {
      flex: 1;
      min-width: 0;

      :deep(.el-form-item) {
        margin-bottom: 10px;
      }
    }

    .milestone-actions {
      flex-shrink: 0;
      padding-top: 4px;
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
