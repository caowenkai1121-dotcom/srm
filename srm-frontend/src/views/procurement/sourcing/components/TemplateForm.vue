<template>
  <div class="template-form">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-row :gutter="24">
        <el-col :span="12">
          <el-form-item label="模板名称" prop="templateName">
            <el-input v-model="formData.templateName" placeholder="请输入模板名称" maxlength="50" show-word-limit />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="模板分类" prop="category">
            <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%">
              <el-option label="物资采购" value="material" />
              <el-option label="工程采购" value="engineering" />
              <el-option label="服务采购" value="service" />
              <el-option label="设备采购" value="equipment" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="模板说明">
        <el-input v-model="formData.description" type="textarea" :rows="2" placeholder="请输入模板说明" maxlength="200" show-word-limit />
      </el-form-item>

      <!-- 物料清单 -->
      <el-divider content-position="left">
        <span class="divider-title">物料清单</span>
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
      </div>
      <el-table :data="formData.items" border size="small" max-height="400">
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
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150">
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

      <!-- 表单按钮 -->
      <div class="form-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { addTemplate, updateTemplate } from '@/api/sourcing'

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

const formData = reactive({
  id: null,
  templateName: '',
  category: '',
  description: '',
  status: 1,
  items: []
})

const rules = {
  templateName: [
    { required: true, message: '请输入模板名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  category: [{ required: true, message: '请选择模板分类', trigger: 'change' }]
}

// 初始化
onMounted(() => {
  if (props.editData) {
    Object.assign(formData, props.editData)
    if (props.editData.items) {
      formData.items = [...props.editData.items]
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
    remark: ''
  })
}

// 删除物料
const removeItem = (index) => {
  formData.items.splice(index, 1)
}

// 批量导入
const importItems = () => {
  ElMessage.info('请使用Excel批量导入物料')
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (formData.items.length === 0) {
      ElMessage.warning('请至少添加一条物料')
      return
    }
    if (props.isEdit) {
      await updateTemplate(formData)
      ElMessage.success('修改成功')
    } else {
      await addTemplate(formData)
      ElMessage.success('新增成功')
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
.template-form {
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

.form-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 24px;
  margin-top: 24px;
  border-top: 1px solid #F0F0F0;
}
</style>
