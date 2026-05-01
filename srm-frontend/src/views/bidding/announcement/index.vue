<template>
  <div class="announcement-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="项目编号">
          <el-input v-model="queryParams.projectCode" placeholder="请输入项目编号" clearable />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="公告类型">
          <el-select v-model="queryParams.announcementType" placeholder="请选择类型" clearable style="width: 140px">
            <el-option label="招标公告" :value="1" />
            <el-option label="更正公告" :value="2" />
            <el-option label="中标公告" :value="3" />
            <el-option label="废标公告" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布状态">
          <el-select v-model="queryParams.publishStatus" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="已发布" :value="1" />
            <el-option label="草稿" :value="0" />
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

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>招标公告管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>发布公告
            </el-button>
            <el-button @click="handleTemplate">
              <el-icon><Document /></el-icon>公告模板
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="projectCode" label="项目编号" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewProject(row)">{{ row.projectCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="announcementTypeName" label="公告类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getAnnouncementTagType(row.announcementType)" effect="dark">
              {{ row.announcementTypeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="announcementTitle" label="公告标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="publishStatus" label="发布状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.publishStatus ? 'success' : 'info'" effect="plain">
              {{ row.publishStatus ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.publishTime) }}</template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" min-width="100" align="center">
          <template #default="{ row }">
            <el-badge :value="row.viewCount || 0" type="primary" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" min-width="260" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">
                <el-icon><View /></el-icon>查看
              </el-button>
              <el-button v-if="!row.publishStatus" type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button v-if="!row.publishStatus" type="success" link @click="handlePublish(row)">
                <el-icon><Promotion /></el-icon>发布
              </el-button>
              <el-button v-if="row.publishStatus" type="info" link @click="handlePreview(row)">
                <el-icon><Link /></el-icon>预览
              </el-button>
              <el-button v-if="!row.publishStatus" type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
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

    <!-- 新增/编辑公告对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="1000px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="关联项目" prop="projectId">
              <el-select
                v-model="formData.projectId"
                placeholder="请选择关联项目"
                style="width: 100%"
                filterable
                @change="onProjectChange"
              >
                <el-option
                  v-for="item in projectList"
                  :key="item.id"
                  :label="`${item.projectCode} - ${item.projectName}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公告类型" prop="announcementType">
              <el-select v-model="formData.announcementType" placeholder="请选择公告类型" style="width: 100%">
                <el-option label="招标公告" :value="1" />
                <el-option label="更正公告" :value="2" />
                <el-option label="中标公告" :value="3" />
                <el-option label="废标公告" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="公告标题" prop="announcementTitle">
          <el-input v-model="formData.announcementTitle" placeholder="请输入公告标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="公告内容" prop="announcementContent">
          <el-input
            v-model="formData.announcementContent"
            type="textarea"
            :rows="12"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :file-list="fileList"
            multiple
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>上传附件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传 PDF、Word、Excel 等格式文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="saveDraft">保存草稿</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 查看公告对话框 -->
    <el-dialog v-model="viewVisible" title="公告详情" width="900px" destroy-on-close>
      <div class="announcement-view">
        <div class="view-header">
          <h2>{{ viewData.announcementTitle }}</h2>
          <div class="view-meta">
            <span><el-icon><Document /></el-icon>{{ viewData.announcementTypeName }}</span>
            <span><el-icon><Clock /></el-icon>{{ formatDateTime(viewData.publishTime) }}</span>
            <span><el-icon><View /></el-icon>浏览 {{ viewData.viewCount || 0 }} 次</span>
          </div>
        </div>
        <el-divider />
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="项目编号">{{ viewData.projectCode }}</el-descriptions-item>
          <el-descriptions-item label="项目名称">{{ viewData.projectName }}</el-descriptions-item>
          <el-descriptions-item label="发布状态">
            <el-tag :type="viewData.publishStatus ? 'success' : 'info'">
              {{ viewData.publishStatus ? '已发布' : '草稿' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ viewData.createTime }}</el-descriptions-item>
        </el-descriptions>
        <div class="view-content">
          <div class="content-title">公告内容</div>
          <div class="content-body" v-html="formatContent(viewData.announcementContent)"></div>
        </div>
        <div class="view-attachments" v-if="viewData.attachments && viewData.attachments.length > 0">
          <div class="content-title">附件下载</div>
          <div class="attachment-list">
            <div v-for="file in viewData.attachments" :key="file.id" class="attachment-item">
              <el-icon><Document /></el-icon>
              <span>{{ file.fileName }}</span>
              <el-button type="primary" link size="small" @click="downloadFile(file)">下载</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  getBidProjectList,
  getAnnouncements,
  saveAnnouncement,
  publishAnnouncement,
  deleteAnnouncement
} from '@/api/bidding'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const projectList = ref([])

const queryParams = reactive({
  projectCode: '',
  projectName: '',
  announcementType: null,
  publishStatus: null,
  page: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const fileList = ref([])
const formData = reactive({
  id: null,
  projectId: null,
  announcementType: 1,
  announcementTitle: '',
  announcementContent: '',
  files: ''
})

const rules = {
  projectId: [{ required: true, message: '请选择关联项目', trigger: 'change' }],
  announcementType: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  announcementTitle: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  announcementContent: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

// 查看公告
const viewVisible = ref(false)
const viewData = ref({})

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 格式化内容
const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br/>')
}

// 获取项目列表
const getProjectList = async () => {
  try {
    const res = await getBidProjectList({ pageSize: 1000 })
    projectList.value = res.data?.records || []
  } catch (error) {
    console.error('获取项目列表失败：', error)
  }
}

// 获取公告列表
const getList = async () => {
  loading.value = true
  try {
    const projectRes = await getBidProjectList({ pageSize: 1000 })
    const projects = projectRes.data?.records || []

    const announcements = []
    for (const project of projects) {
      try {
        const res = await getAnnouncements(project.id)
        if (res.data && res.data.length > 0) {
          res.data.forEach(item => {
            announcements.push({
              ...item,
              projectCode: project.projectCode,
              projectName: project.projectName
            })
          })
        }
      } catch (error) {
        // 忽略错误
      }
    }

    // 过滤
    let filtered = announcements
    if (queryParams.announcementType) {
      filtered = filtered.filter(a => a.announcementType === queryParams.announcementType)
    }
    if (queryParams.publishStatus !== null) {
      filtered = filtered.filter(a => a.publishStatus === queryParams.publishStatus)
    }
    if (queryParams.projectCode) {
      filtered = filtered.filter(a => a.projectCode.includes(queryParams.projectCode))
    }
    if (queryParams.projectName) {
      filtered = filtered.filter(a => a.projectName.includes(queryParams.projectName))
    }

    tableData.value = filtered
    total.value = filtered.length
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
  queryParams.announcementType = null
  queryParams.publishStatus = null
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '发布公告'
  formData.id = null
  formData.projectId = null
  formData.announcementType = 1
  formData.announcementTitle = ''
  formData.announcementContent = ''
  formData.files = ''
  fileList.value = []
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑公告'
  formData.id = row.id
  formData.projectId = row.projectId
  formData.announcementType = row.announcementType
  formData.announcementTitle = row.announcementTitle
  formData.announcementContent = row.announcementContent
  formData.files = row.files || ''
  fileList.value = []
  dialogVisible.value = true
}

// 查看
const handleView = (row) => {
  viewData.value = row
  viewVisible.value = true
}

// 查看项目
const handleViewProject = (row) => {
  router.push(`/procurement/bidding?id=${row.projectId}`)
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAnnouncement(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 发布
const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定发布该公告吗？发布后将对外公开。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await publishAnnouncement(row.id)
    ElMessage.success('发布成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 预览
const handlePreview = (row) => {
  ElMessage.info('预览功能开发中')
}

// 模板
const handleTemplate = () => {
  ElMessage.info('公告模板功能开发中')
}

// 项目变更
const onProjectChange = (projectId) => {
  const project = projectList.value.find(p => p.id === projectId)
  if (project && !formData.announcementTitle) {
    const typeNames = { 1: '招标公告', 2: '更正公告', 3: '中标公告', 4: '废标公告' }
    formData.announcementTitle = `${project.projectName}${typeNames[formData.announcementType]}`
  }
}

// 文件变化
const handleFileChange = (file) => {
  console.log('File changed:', file)
}

// 下载文件
const downloadFile = (file) => {
  ElMessage.info('下载功能开发中')
}

// 保存草稿
const saveDraft = async () => {
  try {
    await saveAnnouncement({ ...formData, publishStatus: 0 })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('保存失败：', error)
  }
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    await saveAnnouncement(formData)
    ElMessage.success(formData.id ? '修改成功' : '新增成功')
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 获取公告类型标签
const getAnnouncementTagType = (type) => {
  const types = { 1: 'primary', 2: 'warning', 3: 'success', 4: 'danger' }
  return types[type] || 'info'
}

onMounted(() => {
  getProjectList()
  getList()
})
</script>

<style lang="scss" scoped>
.announcement-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

.search-bar {
  margin-bottom: 20px;
  border-radius: 16px;
  border: 1px solid #F0F0F0;

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 16px;
  }
}

.content-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;

      &::before {
        content: '';
        width: 4px;
        height: 18px;
        background: linear-gradient(180deg, #F0C041, #D4A830);
        border-radius: 2px;
        margin-right: 8px;
        display: inline-block;
        vertical-align: middle;
      }
    }
  }
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: nowrap;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.announcement-view {
  .view-header {
    text-align: center;
    margin-bottom: 20px;

    h2 {
      margin: 0 0 12px;
      font-size: 20px;
      color: #1A1A1A;
    }

    .view-meta {
      display: flex;
      justify-content: center;
      gap: 24px;
      color: #7A7A7A;
      font-size: 14px;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }

  .view-content {
    margin-top: 20px;

    .content-title {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;
      margin-bottom: 12px;
      padding-left: 12px;
      border-left: 3px solid #F0C041;
    }

    .content-body {
      background: #FAFAFA;
      padding: 20px;
      border-radius: 8px;
      line-height: 1.8;
      color: #4A4A4A;
      white-space: pre-wrap;
    }
  }

  .view-attachments {
    margin-top: 20px;

    .content-title {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;
      margin-bottom: 12px;
      padding-left: 12px;
      border-left: 3px solid #F0C041;
    }

    .attachment-list {
      .attachment-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 12px;
        background: #FAFAFA;
        border-radius: 8px;
        margin-bottom: 8px;

        .el-icon {
          color: #F0C041;
          font-size: 18px;
        }

        span {
          flex: 1;
        }
      }
    }
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
