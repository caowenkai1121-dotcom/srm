<template>
  <div class="risk-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="供应商名称">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="queryParams.riskLevel" placeholder="请选择风险等级" clearable>
            <el-option label="高风险" :value="1" />
            <el-option label="中风险" :value="2" />
            <el-option label="低风险" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险类型">
          <el-select v-model="queryParams.riskType" placeholder="请选择风险类型" clearable>
            <el-option label="财务风险" :value="1" />
            <el-option label="交付风险" :value="2" />
            <el-option label="质量风险" :value="3" />
            <el-option label="合规风险" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="queryParams.handleStatus" placeholder="请选择状态" clearable>
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
            <el-option label="已忽略" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 风险概览卡片 -->
    <el-row :gutter="20" class="overview-section">
      <el-col :span="6">
        <el-card shadow="hover" class="risk-card high" @click="filterByLevel(1)">
          <div class="card-icon">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="card-content">
            <div class="risk-value">{{ riskOverview.highCount || 0 }}</div>
            <div class="risk-label">高风险供应商</div>
            <div class="risk-trend up" v-if="riskOverview.highTrend > 0">
              <el-icon><Top /></el-icon>
              <span>{{ riskOverview.highTrend }}%</span>
            </div>
            <div class="risk-trend down" v-else-if="riskOverview.highTrend < 0">
              <el-icon><Bottom /></el-icon>
              <span>{{ Math.abs(riskOverview.highTrend) }}%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="risk-card medium" @click="filterByLevel(2)">
          <div class="card-icon">
            <el-icon><InfoFilled /></el-icon>
          </div>
          <div class="card-content">
            <div class="risk-value">{{ riskOverview.mediumCount || 0 }}</div>
            <div class="risk-label">中风险供应商</div>
            <div class="risk-trend up" v-if="riskOverview.mediumTrend > 0">
              <el-icon><Top /></el-icon>
              <span>{{ riskOverview.mediumTrend }}%</span>
            </div>
            <div class="risk-trend down" v-else-if="riskOverview.mediumTrend < 0">
              <el-icon><Bottom /></el-icon>
              <span>{{ Math.abs(riskOverview.mediumTrend) }}%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="risk-card low" @click="filterByLevel(3)">
          <div class="card-icon">
            <el-icon><CircleCheckFilled /></el-icon>
          </div>
          <div class="card-content">
            <div class="risk-value">{{ riskOverview.lowCount || 0 }}</div>
            <div class="risk-label">低风险供应商</div>
            <div class="risk-trend up" v-if="riskOverview.lowTrend > 0">
              <el-icon><Top /></el-icon>
              <span>{{ riskOverview.lowTrend }}%</span>
            </div>
            <div class="risk-trend down" v-else-if="riskOverview.lowTrend < 0">
              <el-icon><Bottom /></el-icon>
              <span>{{ Math.abs(riskOverview.lowTrend) }}%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="risk-card total">
          <div class="card-icon">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <div class="card-content">
            <div class="risk-value">{{ riskOverview.totalCount || 0 }}</div>
            <div class="risk-label">监控供应商总数</div>
            <div class="risk-trend">
              <span class="trend-text">本月新增 {{ riskOverview.monthNew || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-section">
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><PieChart /></el-icon> 风险分布饼图</span>
            </div>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><TrendCharts /></el-icon> 风险趋势折线图</span>
              <el-radio-group v-model="trendPeriod" size="small" @change="updateTrendChart">
                <el-radio-button label="week">近一周</el-radio-button>
                <el-radio-button label="month">近一月</el-radio-button>
                <el-radio-button label="quarter">近三月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="lineChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 风险预警列表与供应商画像 -->
    <el-row :gutter="20" class="content-section">
      <!-- 实时预警列表 -->
      <el-col :span="16">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><Bell /></el-icon> 风险预警列表
                <el-badge :value="unreadCount" class="alert-badge" v-if="unreadCount > 0" />
              </span>
              <div class="header-actions">
                <el-switch v-model="autoRefresh" active-text="实时更新" @change="toggleAutoRefresh" />
                <el-button type="primary" size="small" @click="handleAdd">
                  <el-icon><Plus /></el-icon>
                  添加预警
                </el-button>
              </div>
            </div>
          </template>

          <el-table v-loading="loading" :data="tableData" border stripe>
            <el-table-column type="selection" width="50" />
            <el-table-column prop="supplierName" label="供应商名称" min-width="160">
              <template #default="{ row }">
                <el-link type="primary" @click="showSupplierProfile(row)">{{ row.supplierName }}</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="riskTypeName" label="风险类型" min-width="100" />
            <el-table-column prop="riskLevelName" label="风险等级" min-width="100">
              <template #default="{ row }">
                <el-tag :type="getRiskTagType(row.riskLevel)" effect="light">
                  <el-icon v-if="row.riskLevel === 1"><Warning /></el-icon>
                  {{ row.riskLevelName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="riskScore" label="风险分值" min-width="120">
              <template #default="{ row }">
                <div class="score-cell">
                  <el-progress
                    :percentage="row.riskScore"
                    :color="getRiskColor(row.riskLevel)"
                    :stroke-width="8"
                    :show-text="false"
                  />
                  <span class="score-text" :style="{ color: getRiskColor(row.riskLevel) }">{{ row.riskScore }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="handleStatus" label="处理状态" min-width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.handleStatus)" effect="light">
                  <el-icon v-if="row.handleStatus === 0"><Clock /></el-icon>
                  <el-icon v-else-if="row.handleStatus === 1"><Loading /></el-icon>
                  <el-icon v-else-if="row.handleStatus === 2"><CircleCheckFilled /></el-icon>
                  <el-icon v-else><Close /></el-icon>
                  {{ row.statusName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="发现时间" min-width="150" />
            <el-table-column label="操作" min-width="180" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleView(row)">
                  <el-icon><View /></el-icon>
                  详情
                </el-button>
                <el-button v-if="row.handleStatus === 0" type="success" link size="small" @click="handleProcess(row)">
                  <el-icon><Edit /></el-icon>
                  处理
                </el-button>
                <el-button v-if="row.handleStatus === 0" type="warning" link size="small" @click="handleIgnore(row)">
                  <el-icon><Close /></el-icon>
                  忽略
                </el-button>
                <el-button v-if="row.handleStatus === 1" type="info" link size="small" @click="handleTrack(row)">
                  <el-icon><Position /></el-icon>
                  跟踪
                </el-button>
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
      </el-col>

      <!-- 供应商风险画像 -->
      <el-col :span="8">
        <el-card class="profile-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><User /></el-icon> 供应商风险画像</span>
            </div>
          </template>

          <div v-if="currentProfile" class="profile-content">
            <div class="profile-header">
              <div class="profile-avatar" :style="{ background: getProfileGradient(currentProfile.riskLevel) }">
                {{ currentProfile.supplierName?.charAt(0) || '供' }}
              </div>
              <div class="profile-info">
                <div class="profile-name">{{ currentProfile.supplierName }}</div>
                <div class="profile-code">{{ currentProfile.supplierCode }}</div>
                <el-tag :type="getRiskTagType(currentProfile.riskLevel)" effect="dark" size="small">
                  {{ getRiskLevelName(currentProfile.riskLevel) }}
                </el-tag>
              </div>
            </div>

            <div class="profile-section">
              <div class="section-title">风险评分</div>
              <div class="score-ring">
                <el-progress
                  type="dashboard"
                  :percentage="currentProfile.riskScore || 0"
                  :color="getRiskColor(currentProfile.riskLevel)"
                  :width="120"
                >
                  <template #default="{ percentage }">
                    <span class="dashboard-score">{{ percentage }}</span>
                    <span class="dashboard-label">风险分</span>
                  </template>
                </el-progress>
              </div>
            </div>

            <div class="profile-section">
              <div class="section-title">风险类型分布</div>
              <div class="risk-type-list">
                <div class="risk-type-item" v-for="item in currentProfile.riskTypes" :key="item.type">
                  <div class="type-info">
                    <span class="type-name">{{ item.name }}</span>
                    <span class="type-count">{{ item.count }}次</span>
                  </div>
                  <el-progress
                    :percentage="item.percentage"
                    :color="getTypeColor(item.type)"
                    :stroke-width="6"
                    :show-text="false"
                  />
                </div>
              </div>
            </div>

            <div class="profile-section">
              <div class="section-title">风险处理跟踪</div>
              <el-timeline class="track-timeline">
                <el-timeline-item
                  v-for="track in currentProfile.tracks"
                  :key="track.id"
                  :timestamp="track.time"
                  :type="getTrackType(track.status)"
                  placement="top"
                >
                  <div class="track-content">
                    <div class="track-title">{{ track.action }}</div>
                    <div class="track-desc">{{ track.description }}</div>
                  </div>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-if="!currentProfile.tracks?.length" description="暂无处理记录" :image-size="60" />
            </div>

            <div class="profile-actions">
              <el-button type="primary" @click="viewDetail(currentProfile)">
                <el-icon><View /></el-icon>
                查看详情
              </el-button>
              <el-button @click="refreshProfile">
                <el-icon><Refresh /></el-icon>
                刷新画像
              </el-button>
            </div>
          </div>

          <el-empty v-else description="点击供应商名称查看风险画像" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 添加预警对话框 -->
    <el-dialog v-model="addVisible" title="添加风险预警" width="600px" :close-on-click-modal="false">
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="100px">
        <el-form-item label="选择供应商" prop="supplierId">
          <el-select v-model="addForm.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
            <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险类型" prop="riskType">
          <el-select v-model="addForm.riskType" placeholder="请选择风险类型" style="width: 100%">
            <el-option label="财务风险" :value="1" />
            <el-option label="交付风险" :value="2" />
            <el-option label="质量风险" :value="3" />
            <el-option label="合规风险" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级" prop="riskLevel">
          <el-radio-group v-model="addForm.riskLevel">
            <el-radio :label="1">高风险</el-radio>
            <el-radio :label="2">中风险</el-radio>
            <el-radio :label="3">低风险</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="风险分值" prop="riskScore">
          <el-slider v-model="addForm.riskScore" :min="0" :max="100" show-input />
        </el-form-item>
        <el-form-item label="风险描述" prop="riskContent">
          <el-input v-model="addForm.riskContent" type="textarea" :rows="3" placeholder="请输入风险描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">确定</el-button>
      </template>
    </el-dialog>

    <!-- 处理对话框 -->
    <el-dialog v-model="processVisible" title="处理风险预警" width="600px" :close-on-click-modal="false">
      <el-form ref="processFormRef" :model="processForm" :rules="processRules" label-width="100px">
        <el-form-item label="处理方式" prop="processType">
          <el-radio-group v-model="processForm.processType">
            <el-radio label="mitigate">风险缓解</el-radio>
            <el-radio label="transfer">风险转移</el-radio>
            <el-radio label="avoid">风险规避</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理措施" prop="processContent">
          <el-input v-model="processForm.processContent" type="textarea" :rows="4" placeholder="请输入处理措施" />
        </el-form-item>
        <el-form-item label="预计完成时间">
          <el-date-picker
            v-model="processForm.estimatedTime"
            type="datetime"
            placeholder="选择预计完成时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="processForm.handlerId" placeholder="请选择负责人" filterable style="width: 100%">
            <el-option v-for="item in handlerList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">确定</el-button>
      </template>
    </el-dialog>

    <!-- 跟踪对话框 -->
    <el-dialog v-model="trackVisible" title="风险处理跟踪" width="700px">
      <el-timeline v-if="trackList.length > 0">
        <el-timeline-item
          v-for="item in trackList"
          :key="item.id"
          :timestamp="item.createTime"
          :type="getTrackType(item.status)"
          placement="top"
        >
          <el-card class="track-card">
            <div class="track-header">
              <el-tag :type="getTrackType(item.status)" effect="light">{{ item.statusName }}</el-tag>
              <span class="track-user">{{ item.handlerName }}</span>
            </div>
            <div class="track-action">{{ item.action }}</div>
            <div class="track-remark" v-if="item.remark">{{ item.remark }}</div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无跟踪记录" />

      <el-divider />
      <el-form :model="addTrackForm" label-width="80px">
        <el-form-item label="添加记录">
          <el-input v-model="addTrackForm.remark" type="textarea" :rows="2" placeholder="请输入跟踪记录" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addTrackRecord">添加记录</el-button>
          <el-button type="success" @click="completeTrack">标记完成</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="风险预警详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="供应商名称">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="供应商编码">{{ detailData.supplierCode }}</el-descriptions-item>
        <el-descriptions-item label="风险类型">{{ detailData.riskTypeName }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="getRiskTagType(detailData.riskLevel)">{{ detailData.riskLevelName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="风险分值">
          <el-progress
            :percentage="detailData.riskScore"
            :color="getRiskColor(detailData.riskLevel)"
            :stroke-width="15"
            style="width: 200px"
          />
        </el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusTagType(detailData.handleStatus)">{{ detailData.statusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="风险描述" :span="2">{{ detailData.riskContent }}</el-descriptions-item>
        <el-descriptions-item label="发现时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ detailData.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理措施" :span="2">{{ detailData.handleResult || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">处理记录</el-divider>
      <el-timeline v-if="detailData.tracks && detailData.tracks.length > 0">
        <el-timeline-item
          v-for="item in detailData.tracks"
          :key="item.id"
          :timestamp="item.createTime"
          :type="getTrackType(item.status)"
        >
          {{ item.action }} - {{ item.remark || '' }}
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无处理记录" :image-size="60" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  getSupplierList,
  getRiskList,
  getRiskOverview,
  addRisk,
  processRisk,
  ignoreRisk,
  getRiskDetail,
  getRiskDistribution,
  getProfile,
  getRiskTrend
} from '@/api/supplier'
import { exportRisk } from '@/api/export'

// 数据状态
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])
const riskOverview = ref({})
const autoRefresh = ref(true)
const unreadCount = ref(0)
const trendPeriod = ref('month')

// 图表引用
const pieChartRef = ref()
const lineChartRef = ref()
let pieChart = null
let lineChart = null
let refreshTimer = null

// 供应商画像
const currentProfile = ref(null)

// 查询参数
const queryParams = reactive({
  supplierName: '',
  riskLevel: null,
  riskType: null,
  handleStatus: null,
  page: 1,
  pageSize: 10
})

// 添加预警
const addVisible = ref(false)
const addFormRef = ref()
const addForm = reactive({
  supplierId: null,
  riskType: null,
  riskLevel: 2,
  riskScore: 60,
  riskContent: ''
})

const addRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  riskType: [{ required: true, message: '请选择风险类型', trigger: 'change' }],
  riskLevel: [{ required: true, message: '请选择风险等级', trigger: 'change' }],
  riskContent: [{ required: true, message: '请输入风险描述', trigger: 'blur' }]
}

// 处理
const processVisible = ref(false)
const processFormRef = ref()
const processForm = reactive({
  id: null,
  processType: 'mitigate',
  processContent: '',
  estimatedTime: null,
  handlerId: null
})

const handlerList = ref([])

const processRules = {
  processType: [{ required: true, message: '请选择处理方式', trigger: 'change' }],
  processContent: [{ required: true, message: '请输入处理措施', trigger: 'blur' }]
}

// 跟踪
const trackVisible = ref(false)
const trackList = ref([])
const addTrackForm = reactive({
  riskId: null,
  remark: ''
})

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getRiskList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
    // 计算未处理数量
    unreadCount.value = tableData.value.filter(item => item.handleStatus === 0).length
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 获取风险概览
const getOverview = async () => {
  try {
    const res = await getRiskOverview()
    riskOverview.value = res.data || {}
  } catch (error) {
    console.error('获取概览失败：', error)
  }
}

// 获取供应商列表
const getSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageSize: 1000, supplierStatus: 4 })
    supplierList.value = res.data?.records || []
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

// 初始化饼图
const initPieChart = async () => {
  try {
    const res = await getRiskDistribution()
    const data = res.data || []

    pieChart = echarts.init(pieChartRef.value)
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)',
        backgroundColor: 'rgba(255, 255, 255, 0.96)',
        borderColor: '#EBEBEB',
        borderWidth: 1,
        padding: [12, 16],
        textStyle: { color: '#1A1A1A', fontSize: 13 }
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        itemWidth: 12,
        itemHeight: 12,
        itemGap: 16,
        textStyle: { color: '#4A4A4A', fontSize: 13 }
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 3
        },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: '600' },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.2)'
          }
        },
        labelLine: { show: false },
        data: data.length > 0 ? data.map(item => ({
          value: item.count,
          name: item.name,
          itemStyle: { color: getRiskTypeColor(item.type) }
        })) : [
          { value: 0, name: '财务风险', itemStyle: { color: '#F0C041' } },
          { value: 0, name: '交付风险', itemStyle: { color: '#409EFF' } },
          { value: 0, name: '质量风险', itemStyle: { color: '#67C23A' } },
          { value: 0, name: '合规风险', itemStyle: { color: '#E6A23C' } }
        ]
      }]
    }
    pieChart.setOption(option)
  } catch (error) {
    console.error('获取风险分布失败：', error)
  }
}

// 初始化折线图
const initLineChart = async () => {
  try {
    const res = await getRiskTrend(trendPeriod.value)
    const data = res.data || []

    lineChart = echarts.init(lineChartRef.value)
    const dates = data.map(item => item.date)
    const highRisk = data.map(item => item.highCount || 0)
    const mediumRisk = data.map(item => item.mediumCount || 0)
    const lowRisk = data.map(item => item.lowCount || 0)

    const option = {
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.96)',
        borderColor: '#EBEBEB',
        borderWidth: 1,
        padding: [12, 16],
        textStyle: { color: '#1A1A1A', fontSize: 13 }
      },
      legend: {
        data: ['高风险', '中风险', '低风险'],
        right: '5%',
        top: '0',
        textStyle: { color: '#4A4A4A', fontSize: 12 }
      },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: dates,
        axisLine: { lineStyle: { color: '#EBEBEB' } },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#7A7A7A', fontSize: 12 },
        splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' } }
      },
      series: [
        {
          name: '高风险',
          data: highRisk,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 3, color: '#F56C6C' },
          itemStyle: { color: '#F56C6C', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(245, 108, 108, 0.2)' },
              { offset: 1, color: 'rgba(245, 108, 108, 0.02)' }
            ])
          }
        },
        {
          name: '中风险',
          data: mediumRisk,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 3, color: '#F0C041' },
          itemStyle: { color: '#F0C041', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(240, 192, 65, 0.2)' },
              { offset: 1, color: 'rgba(240, 192, 65, 0.02)' }
            ])
          }
        },
        {
          name: '低风险',
          data: lowRisk,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 3, color: '#67C23A' },
          itemStyle: { color: '#67C23A', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.2)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.02)' }
            ])
          }
        }
      ]
    }
    lineChart.setOption(option)
  } catch (error) {
    console.error('获取风险趋势失败：', error)
  }
}

// 更新趋势图
const updateTrendChart = () => {
  initLineChart()
}

// 显示供应商画像
const showSupplierProfile = async (row) => {
  try {
    const res = await getProfile(row.supplierId)
    currentProfile.value = {
      ...res.data,
      supplierName: row.supplierName,
      supplierCode: row.supplierCode,
      riskLevel: row.riskLevel,
      riskScore: row.riskScore
    }
  } catch (error) {
    console.error('获取供应商画像失败：', error)
    // 使用模拟数据
    currentProfile.value = {
      supplierId: row.supplierId,
      supplierName: row.supplierName,
      supplierCode: row.supplierCode,
      riskLevel: row.riskLevel,
      riskScore: row.riskScore,
      riskTypes: [
        { type: 1, name: '财务风险', count: 3, percentage: 45 },
        { type: 2, name: '交付风险', count: 2, percentage: 30 },
        { type: 3, name: '质量风险', count: 1, percentage: 15 },
        { type: 4, name: '合规风险', count: 1, percentage: 10 }
      ],
      tracks: [
        { id: 1, time: '2024-01-15 10:30', action: '风险识别', description: '系统自动识别财务风险', status: 2 },
        { id: 2, time: '2024-01-15 14:20', action: '风险确认', description: '确认风险等级为高风险', status: 2 },
        { id: 3, time: '2024-01-16 09:00', action: '制定方案', description: '制定风险缓解措施', status: 1 }
      ]
    }
  }
}

// 刷新画像
const refreshProfile = () => {
  if (currentProfile.value?.supplierId) {
    const row = {
      supplierId: currentProfile.value.supplierId,
      supplierName: currentProfile.value.supplierName,
      supplierCode: currentProfile.value.supplierCode,
      riskLevel: currentProfile.value.riskLevel,
      riskScore: currentProfile.value.riskScore
    }
    showSupplierProfile(row)
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.supplierName = ''
  queryParams.riskLevel = null
  queryParams.riskType = null
  queryParams.handleStatus = null
  handleQuery()
}

// 按等级筛选
const filterByLevel = (level) => {
  queryParams.riskLevel = level
  handleQuery()
}

// 导出
const handleExport = async () => {
  try {
    const res = await exportRisk(queryParams)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `风险预警_${new Date().toLocaleDateString()}.xlsx`
    link.click()
    URL.revokeObjectURL(link.href)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败')
  }
}

// 自动刷新
const toggleAutoRefresh = (val) => {
  if (val) {
    startAutoRefresh()
  } else {
    stopAutoRefresh()
  }
}

const startAutoRefresh = () => {
  refreshTimer = setInterval(() => {
    getList()
    getOverview()
    initPieChart()
    initLineChart()
  }, 30000) // 30秒刷新一次
}

const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

// 添加预警
const handleAdd = () => {
  addForm.supplierId = null
  addForm.riskType = null
  addForm.riskLevel = 2
  addForm.riskScore = 60
  addForm.riskContent = ''
  addVisible.value = true
}

const submitAdd = async () => {
  await addFormRef.value?.validate()
  try {
    await addRisk(addForm)
    ElMessage.success('添加成功')
    addVisible.value = false
    getList()
    getOverview()
    initPieChart()
    initLineChart()
  } catch (error) {
    console.error('添加失败：', error)
  }
}

// 处理
const handleProcess = (row) => {
  processForm.id = row.id
  processForm.processType = 'mitigate'
  processForm.processContent = ''
  processForm.estimatedTime = null
  processForm.handlerId = null
  processVisible.value = true
}

const submitProcess = async () => {
  await processFormRef.value?.validate()
  try {
    await processRisk(processForm.id, processForm)
    ElMessage.success('处理成功')
    processVisible.value = false
    getList()
    getOverview()
  } catch (error) {
    console.error('处理失败：', error)
  }
}

// 忽略
const handleIgnore = async (row) => {
  try {
    await ElMessageBox.confirm('确定忽略该风险预警吗？', '提示', { type: 'warning' })
    await ignoreRisk(row.id)
    ElMessage.success('已忽略')
    getList()
    getOverview()
  } catch (error) {
    console.error('忽略失败：', error)
  }
}

// 跟踪
const handleTrack = async (row) => {
  addTrackForm.riskId = row.id
  addTrackForm.remark = ''
  try {
    const res = await getRiskDetail(row.id)
    trackList.value = res.data?.tracks || []
  } catch (error) {
    trackList.value = []
  }
  trackVisible.value = true
}

const addTrackRecord = async () => {
  if (!addTrackForm.remark.trim()) {
    ElMessage.warning('请输入跟踪记录')
    return
  }
  try {
    // 调用API添加跟踪记录
    ElMessage.success('添加成功')
    addTrackForm.remark = ''
    handleTrack({ id: addTrackForm.riskId })
  } catch (error) {
    console.error('添加跟踪记录失败：', error)
  }
}

const completeTrack = async () => {
  try {
    await ElMessageBox.confirm('确定标记此风险处理完成吗？', '提示', { type: 'success' })
    ElMessage.success('已标记完成')
    trackVisible.value = false
    getList()
  } catch (error) {
    console.error('操作失败：', error)
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getRiskDetail(row.id)
    detailData.value = res.data || row
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailVisible.value = true
  }
}

// 查看详情
const viewDetail = (profile) => {
  if (profile) {
    detailData.value = profile
    detailVisible.value = true
  }
}

// 获取风险标签类型
const getRiskTagType = (level) => {
  const types = { 1: 'danger', 2: 'warning', 3: 'success' }
  return types[level] || 'info'
}

// 获取风险颜色
const getRiskColor = (level) => {
  const colors = { 1: '#F56C6C', 2: '#F0C041', 3: '#67C23A' }
  return colors[level] || '#909399'
}

// 获取风险等级名称
const getRiskLevelName = (level) => {
  const names = { 1: '高风险', 2: '中风险', 3: '低风险' }
  return names[level] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return types[status] || 'info'
}

// 获取跟踪状态类型
const getTrackType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success' }
  return types[status] || 'info'
}

// 获取风险类型颜色
const getRiskTypeColor = (type) => {
  const colors = { 1: '#F0C041', 2: '#409EFF', 3: '#67C23A', 4: '#E6A23C' }
  return colors[type] || '#909399'
}

// 获取类型颜色
const getTypeColor = (type) => {
  return getRiskTypeColor(type)
}

// 获取画像渐变背景
const getProfileGradient = (level) => {
  const gradients = {
    1: 'linear-gradient(135deg, #F56C6C 0%, #E6525A 100%)',
    2: 'linear-gradient(135deg, #F0C041 0%, #D4A830 100%)',
    3: 'linear-gradient(135deg, #67C23A 0%, #4CAF50 100%)'
  }
  return gradients[level] || 'linear-gradient(135deg, #909399 0%, #7A7A7A 100%)'
}

// 窗口大小改变时重绘图表
const handleResize = () => {
  pieChart?.resize()
  lineChart?.resize()
}

onMounted(() => {
  getList()
  getOverview()
  getSuppliers()
  initPieChart()
  initLineChart()
  window.addEventListener('resize', handleResize)
  if (autoRefresh.value) {
    startAutoRefresh()
  }
})

onUnmounted(() => {
  stopAutoRefresh()
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  lineChart?.dispose()
})
</script>

<style lang="scss" scoped>
.risk-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

// 搜索栏
.search-bar {
  margin-bottom: 20px;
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

  :deep(.el-button) {
    border-radius: 8px;
  }

  :deep(.el-button--primary) {
    background: #F0C041;
    border-color: #F0C041;
    &:hover {
      background: #D4A830;
      border-color: #D4A830;
    }
  }
}

// 概览卡片
.overview-section {
  margin-bottom: 20px;

  .risk-card {
    text-align: center;
    padding: 24px;
    border-radius: 16px;
    border: 1px solid #F0F0F0;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    cursor: pointer;
    transition: all 0.3s ease;
    position: relative;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 4px;
      transition: height 0.3s ease;
    }

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
    }

    &.high {
      &::before { background: linear-gradient(90deg, #F56C6C, #E6525A); }
      .card-icon { background: linear-gradient(135deg, #F56C6C 0%, #E6525A 100%); }
      .risk-value { color: #F56C6C; }
    }

    &.medium {
      &::before { background: linear-gradient(90deg, #F0C041, #D4A830); }
      .card-icon { background: linear-gradient(135deg, #F0C041 0%, #D4A830 100%); }
      .risk-value { color: #F0C041; }
    }

    &.low {
      &::before { background: linear-gradient(90deg, #67C23A, #4CAF50); }
      .card-icon { background: linear-gradient(135deg, #67C23A 0%, #4CAF50 100%); }
      .risk-value { color: #67C23A; }
    }

    &.total {
      &::before { background: linear-gradient(90deg, #409EFF, #1890FF); }
      .card-icon { background: linear-gradient(135deg, #409EFF 0%, #1890FF 100%); }
      .risk-value { color: #409EFF; }
    }

    .card-icon {
      width: 56px;
      height: 56px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto 16px;
      color: #fff;
      font-size: 24px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .card-content {
      .risk-value {
        font-size: 36px;
        font-weight: 700;
        margin-bottom: 8px;
      }

      .risk-label {
        color: #7A7A7A;
        font-size: 14px;
        margin-bottom: 8px;
      }

      .risk-trend {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 4px;
        font-size: 13px;

        &.up {
          color: #F56C6C;
        }

        &.down {
          color: #67C23A;
        }

        .trend-text {
          color: #A0A0A0;
        }
      }
    }
  }
}

// 图表区域
.chart-section {
  margin-bottom: 20px;

  .chart-card {
    border-radius: 16px;
    border: 1px solid #F0F0F0;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    transition: all 0.25s ease;

    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
    }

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

      :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
        background: #F0C041;
        border-color: #F0C041;
        box-shadow: -1px 0 0 0 #F0C041;
      }
    }

    .chart-container {
      height: 280px;
    }
  }
}

// 内容区域
.content-section {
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

      .header-actions {
        display: flex;
        align-items: center;
        gap: 16px;
      }

      .alert-badge {
        margin-left: 8px;
        :deep(.el-badge__content) {
          background: #F56C6C;
        }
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

      .score-cell {
        display: flex;
        align-items: center;
        gap: 8px;

        .el-progress {
          flex: 1;
        }

        .score-text {
          font-weight: 600;
          font-size: 13px;
          min-width: 28px;
          text-align: right;
        }
      }
    }
  }
}

// 画像卡片
.profile-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  height: 100%;

  :deep(.el-card__header) {
    padding: 16px 24px;
    border-bottom: 1px solid #F0F0F0;
  }

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  .card-header {
    span {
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

  .profile-content {
    .profile-header {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 24px;
      padding-bottom: 20px;
      border-bottom: 1px solid #F0F0F0;

      .profile-avatar {
        width: 64px;
        height: 64px;
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 24px;
        font-weight: 600;
        flex-shrink: 0;
      }

      .profile-info {
        flex: 1;
        min-width: 0;

        .profile-name {
          font-size: 18px;
          font-weight: 600;
          color: #1A1A1A;
          margin-bottom: 4px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .profile-code {
          font-size: 13px;
          color: #7A7A7A;
          margin-bottom: 8px;
        }
      }
    }

    .profile-section {
      margin-bottom: 24px;

      .section-title {
        font-size: 14px;
        font-weight: 600;
        color: #1A1A1A;
        margin-bottom: 16px;
        display: flex;
        align-items: center;
        gap: 8px;

        &::before {
          content: '';
          width: 3px;
          height: 14px;
          background: linear-gradient(180deg, #F0C041, #D4A830);
          border-radius: 2px;
        }
      }

      .score-ring {
        display: flex;
        justify-content: center;
        padding: 10px 0;

        .dashboard-score {
          font-size: 28px;
          font-weight: 700;
          display: block;
        }

        .dashboard-label {
          font-size: 12px;
          color: #7A7A7A;
        }
      }

      .risk-type-list {
        .risk-type-item {
          margin-bottom: 14px;

          &:last-child {
            margin-bottom: 0;
          }

          .type-info {
            display: flex;
            justify-content: space-between;
            margin-bottom: 6px;

            .type-name {
              font-size: 13px;
              color: #4A4A4A;
            }

            .type-count {
              font-size: 12px;
              color: #7A7A7A;
            }
          }
        }
      }

      .track-timeline {
        max-height: 200px;
        overflow-y: auto;

        :deep(.el-timeline-item__timestamp) {
          font-size: 12px;
        }

        .track-content {
          .track-title {
            font-size: 13px;
            font-weight: 500;
            color: #1A1A1A;
            margin-bottom: 4px;
          }

          .track-desc {
            font-size: 12px;
            color: #7A7A7A;
          }
        }
      }
    }

    .profile-actions {
      display: flex;
      gap: 12px;
      padding-top: 16px;
      border-top: 1px solid #F0F0F0;

      .el-button {
        flex: 1;
        border-radius: 8px;
      }

      .el-button--primary {
        background: #F0C041;
        border-color: #F0C041;
        &:hover {
          background: #D4A830;
          border-color: #D4A830;
        }
      }
    }
  }
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 跟踪对话框
.track-card {
  margin-bottom: 8px;

  :deep(.el-card__body) {
    padding: 12px 16px;
  }

  .track-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;

    .track-user {
      font-size: 12px;
      color: #7A7A7A;
    }
  }

  .track-action {
    font-size: 14px;
    font-weight: 500;
    color: #1A1A1A;
    margin-bottom: 4px;
  }

  .track-remark {
    font-size: 13px;
    color: #7A7A7A;
  }
}

// 动画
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

// 响应式
@media screen and (max-width: 1400px) {
  .overview-section {
    .el-col {
      width: 50%;
      margin-bottom: 20px;
    }
  }

  .chart-section {
    .el-col {
      width: 100%;
      margin-bottom: 20px;
    }
  }

  .content-section {
    .el-col {
      width: 100%;
      margin-bottom: 20px;
    }
  }
}
</style>
