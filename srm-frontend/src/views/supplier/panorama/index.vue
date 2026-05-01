<template>
  <div class="supplier-panorama">
    <!-- 供应商选择区域 -->
    <el-card class="supplier-select-card" v-if="!selectedSupplierId">
      <template #header>
        <span>请选择供应商</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-input v-model="searchKeyword" placeholder="输入供应商名称搜索" clearable @keyup.enter="searchSuppliers">
            <template #append>
              <el-button icon="Search" @click="searchSuppliers" />
            </template>
          </el-input>
        </el-col>
      </el-row>
      <el-table :data="supplierList" v-loading="loading" border stripe style="margin-top: 15px" max-height="400">
        <el-table-column prop="supplierCode" label="供应商编码" width="180" />
        <el-table-column prop="supplierName" label="供应商名称" />
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="140" />
        <el-table-column prop="supplierLevel" label="等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.supplierLevel)">{{ getLevelName(row.supplierLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="supplierStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.supplierStatus)">{{ getStatusName(row.supplierStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="selectSupplier(row)">查看全景</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 15px; justify-content: flex-end"
        @size-change="searchSuppliers"
        @current-change="searchSuppliers"
      />
    </el-card>

    <!-- 供应商全景视图 -->
    <template v-if="selectedSupplierId">
      <!-- 返回按钮 -->
      <div class="back-bar">
        <el-button type="primary" link @click="clearSelection">
          <el-icon><ArrowLeft /></el-icon>
          返回选择供应商
        </el-button>
        <span class="supplier-title">{{ panorama.basic?.supplierName || '加载中...' }}</span>
      </div>

      <!-- 顶部概览卡片 -->
      <el-row :gutter="20" class="overview-section">
        <el-col :span="6">
          <el-card shadow="hover" class="overview-card">
            <div class="overview-item">
              <div class="overview-value">{{ panorama.indicators?.orderCount || 0 }}</div>
              <div class="overview-label">累计订单数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="overview-card">
            <div class="overview-item">
              <div class="overview-value">{{ formatMoney(panorama.indicators?.purchaseAmount) }}</div>
              <div class="overview-label">累计采购金额(万元)</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="overview-card">
            <div class="overview-item">
              <div class="overview-value">
                <el-progress type="circle" :width="60" :percentage="panorama.indicators?.compositeScore || 0" :color="getScoreColor(panorama.indicators?.compositeScore)" />
              </div>
              <div class="overview-label">综合评分</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="overview-card">
            <div class="overview-item">
              <div class="overview-value">
                <span :class="['risk-badge', getRiskClass(panorama.indicators?.riskScore)]">{{ panorama.indicators?.riskScore || 50 }}</span>
              </div>
              <div class="overview-label">风险分值</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 基本信息 + 联系人 -->
      <el-row :gutter="20" class="info-section">
        <el-col :span="16">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>基本信息</span>
                <el-tag :type="getStatusTagType(panorama.basic?.supplierStatus)">{{ getStatusName(panorama.basic?.supplierStatus) }}</el-tag>
              </div>
            </template>
            <el-descriptions :column="3" border>
              <el-descriptions-item label="供应商编码">{{ panorama.basic?.supplierCode }}</el-descriptions-item>
              <el-descriptions-item label="供应商名称">{{ panorama.basic?.supplierName }}</el-descriptions-item>
              <el-descriptions-item label="简称">{{ panorama.basic?.shortName }}</el-descriptions-item>
              <el-descriptions-item label="供应商等级">
                <el-tag :type="getLevelTagType(panorama.basic?.supplierLevel)">{{ getLevelName(panorama.basic?.supplierLevel) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="企业性质">{{ panorama.basic?.companyNature }}</el-descriptions-item>
              <el-descriptions-item label="所属行业">{{ panorama.basic?.industry }}</el-descriptions-item>
              <el-descriptions-item label="统一社会信用代码">{{ panorama.basic?.creditCode }}</el-descriptions-item>
              <el-descriptions-item label="法人代表">{{ panorama.basic?.legalPerson }}</el-descriptions-item>
              <el-descriptions-item label="注册资本">{{ panorama.basic?.registeredCapital }}万元</el-descriptions-item>
              <el-descriptions-item label="成立日期">{{ panorama.basic?.establishDate }}</el-descriptions-item>
              <el-descriptions-item label="员工人数">{{ panorama.basic?.employeeCount }}</el-descriptions-item>
              <el-descriptions-item label="年营业额">{{ panorama.basic?.annualRevenue }}万元</el-descriptions-item>
              <el-descriptions-item label="省份">{{ panorama.basic?.province }}</el-descriptions-item>
              <el-descriptions-item label="城市">{{ panorama.basic?.city }}</el-descriptions-item>
              <el-descriptions-item label="详细地址" :span="3">{{ panorama.basic?.address }}</el-descriptions-item>
              <el-descriptions-item label="公司简介" :span="3">{{ panorama.basic?.companyIntro }}</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>联系人信息</span>
              </div>
            </template>
            <div class="contact-list">
              <div v-for="contact in panorama.contacts" :key="contact.id" class="contact-item">
                <div class="contact-name">{{ contact.contactName }}</div>
                <div class="contact-info">
                  <span v-if="contact.position">{{ contact.position }}</span>
                  <span v-if="contact.mobile">{{ contact.mobile }}</span>
                </div>
                <el-tag v-if="contact.isDefault" type="success" size="small">默认</el-tag>
              </div>
              <el-empty v-if="!panorama.contacts?.length" description="暂无联系人" />
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 画像标签 + 风险预警 -->
      <el-row :gutter="20" class="profile-section">
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>供应商画像</span>
              </div>
            </template>
            <div class="profile-tags">
              <div class="tag-group">
                <div class="tag-group-title">能力标签</div>
                <div class="tag-list">
                  <el-tag v-for="tag in panorama.profileTags?.filter(t => t.tagType === 'ability')" :key="tag.id" class="profile-tag">{{ tag.tagName }}</el-tag>
                  <span v-if="!panorama.profileTags?.filter(t => t.tagType === 'ability').length" class="no-tag">暂无标签</span>
                </div>
              </div>
              <div class="tag-group">
                <div class="tag-group-title">质量标签</div>
                <div class="tag-list">
                  <el-tag v-for="tag in panorama.profileTags?.filter(t => t.tagType === 'quality')" :key="tag.id" type="success" class="profile-tag">{{ tag.tagName }}</el-tag>
                  <span v-if="!panorama.profileTags?.filter(t => t.tagType === 'quality').length" class="no-tag">暂无标签</span>
                </div>
              </div>
              <div class="tag-group">
                <div class="tag-group-title">交付标签</div>
                <div class="tag-list">
                  <el-tag v-for="tag in panorama.profileTags?.filter(t => t.tagType === 'delivery')" :key="tag.id" type="warning" class="profile-tag">{{ tag.tagName }}</el-tag>
                  <span v-if="!panorama.profileTags?.filter(t => t.tagType === 'delivery').length" class="no-tag">暂无标签</span>
                </div>
              </div>
              <div class="tag-group">
                <div class="tag-group-title">风险标签</div>
                <div class="tag-list">
                  <el-tag v-for="tag in panorama.profileTags?.filter(t => t.tagType === 'risk')" :key="tag.id" type="danger" class="profile-tag">{{ tag.tagName }}</el-tag>
                  <span v-if="!panorama.profileTags?.filter(t => t.tagType === 'risk').length" class="no-tag">暂无标签</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>风险预警</span>
                <el-badge :value="alertSummary.pendingCount || 0" class="alert-badge" />
              </div>
            </template>
            <div class="risk-list">
              <div v-for="risk in panorama.risks?.slice(0, 5)" :key="risk.id" class="risk-item">
                <div class="risk-header">
                  <el-tag :type="getRiskTagType(risk.riskLevel)" size="small">{{ risk.riskLevelName }}</el-tag>
                  <span class="risk-type">{{ risk.riskTypeName }}</span>
                </div>
                <div class="risk-content">{{ risk.riskContent }}</div>
                <div class="risk-time">{{ risk.createTime }}</div>
              </div>
              <el-empty v-if="!panorama.risks?.length" description="暂无风险预警" />
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 绩效趋势 + 评分维度 -->
      <el-row :gutter="20" class="chart-section">
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>绩效趋势</span>
                <el-select v-model="trendMonths" size="small" @change="loadPerformanceTrend">
                  <el-option label="近6个月" :value="6" />
                  <el-option label="近12个月" :value="12" />
                  <el-option label="近24个月" :value="24" />
                </el-select>
              </div>
            </template>
            <div ref="performanceChart" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>评分维度</span>
            </template>
            <div ref="scoreChart" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 资质信息 + 供应物料 -->
      <el-row :gutter="20" class="detail-section">
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>资质信息</span>
              </div>
            </template>
            <el-table :data="panorama.qualifications?.slice(0, 5)" border stripe size="small">
              <el-table-column prop="qualificationName" label="资质名称" />
              <el-table-column prop="qualificationNo" label="证书编号" />
              <el-table-column prop="expireDate" label="有效期至">
                <template #default="{ row }">
                  <span :class="{ 'text-danger': isExpiringSoon(row.expireDate) }">{{ row.expireDate }}</span>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!panorama.qualifications?.length" description="暂无资质信息" />
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>供应物料</span>
              </div>
            </template>
            <el-table :data="panorama.materials?.slice(0, 5)" border stripe size="small">
              <el-table-column prop="materialCode" label="物料编码" />
              <el-table-column prop="materialName" label="物料名称" />
              <el-table-column prop="price" label="单价">
                <template #default="{ row }">{{ row.price ? `${row.price} ${row.currency || '元'}` : '-' }}</template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!panorama.materials?.length" description="暂无供应物料" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 生命周期时间线 -->
      <el-row :gutter="20" class="lifecycle-section">
        <el-col :span="24">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>供应商生命周期</span>
              </div>
            </template>
            <div class="lifecycle-timeline" v-if="lifecycleTimeline?.timeline?.length">
              <el-timeline>
                <el-timeline-item
                  v-for="item in lifecycleTimeline.timeline"
                  :key="item.id"
                  :timestamp="item.operateTime"
                  :type="getLifecycleType(item.operateType)"
                  placement="top"
                >
                  <div class="lifecycle-item">
                    <div class="lifecycle-title">
                      <el-tag :type="getLifecycleType(item.operateType)" size="small">{{ getOperateTypeName(item.operateType) }}</el-tag>
                      <span class="lifecycle-content">{{ item.operateContent }}</span>
                    </div>
                    <div class="lifecycle-operator" v-if="item.operatorName">操作人：{{ item.operatorName }}</div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </div>
            <el-empty v-else description="暂无生命周期记录" />
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getPanorama, getSupplierDashboardPerformanceTrend, getAlertSummary, getSupplierList, getLifecycleTimeline } from '@/api/supplier'

const route = useRoute()

const selectedSupplierId = ref(null)
const searchKeyword = ref('')
const supplierList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const panorama = ref({})
const alertSummary = ref({})
const trendMonths = ref(12)
const performanceChart = ref(null)
const scoreChart = ref(null)
const lifecycleTimeline = ref({})

// 搜索供应商
const searchSuppliers = async () => {
  loading.value = true
  try {
    const res = await getSupplierList({
      page: pageNum.value,
      pageSize: pageSize.value,
      supplierName: searchKeyword.value
    })
    supplierList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('搜索供应商失败：', error)
  } finally {
    loading.value = false
  }
}

// 选择供应商
const selectSupplier = (supplier) => {
  selectedSupplierId.value = supplier.id
  loadPanorama()
  loadAlertSummary()
  loadLifecycleTimeline()
}

// 清除选择
const clearSelection = () => {
  selectedSupplierId.value = null
  panorama.value = {}
  alertSummary.value = {}
  lifecycleTimeline.value = {}
}

// 加载全景数据
const loadPanorama = async () => {
  if (!selectedSupplierId.value) return
  try {
    const res = await getPanorama(selectedSupplierId.value)
    panorama.value = res.data || {}
    await nextTick()
    renderCharts()
  } catch (error) {
    console.error('加载全景数据失败：', error)
  }
}

// 加载预警汇总
const loadAlertSummary = async () => {
  if (!selectedSupplierId.value) return
  try {
    const res = await getAlertSummary(selectedSupplierId.value)
    alertSummary.value = res.data || {}
  } catch (error) {
    console.error('加载预警汇总失败：', error)
  }
}

// 加载生命周期时间线
const loadLifecycleTimeline = async () => {
  if (!selectedSupplierId.value) return
  try {
    const res = await getLifecycleTimeline(selectedSupplierId.value)
    lifecycleTimeline.value = res.data || {}
  } catch (error) {
    console.error('加载生命周期时间线失败：', error)
    lifecycleTimeline.value = {}
  }
}

// 加载绩效趋势
const loadPerformanceTrend = async () => {
  if (!selectedSupplierId.value) return
  try {
    console.log('加载绩效趋势, supplierId:', selectedSupplierId.value, 'months:', trendMonths.value)
    const res = await getSupplierDashboardPerformanceTrend(selectedSupplierId.value, trendMonths.value)
    console.log('绩效趋势响应:', res)
    // 确保数据格式正确
    const data = res.data || { periods: [], totalScores: [], qualityScores: [], deliveryScores: [] }
    renderPerformanceChart(data)
  } catch (error) {
    console.error('加载绩效趋势失败：', error)
    // 即使失败也要渲染空图表
    renderPerformanceChart({ periods: [], totalScores: [], qualityScores: [], deliveryScores: [] })
  }
}

// 渲染图表
const renderCharts = () => {
  renderScoreChart()
  loadPerformanceTrend()
}

// 渲染评分雷达图
const renderScoreChart = () => {
  if (!scoreChart.value) return

  const chart = echarts.init(scoreChart.value)
  const performance = panorama.value.latestPerformance || {}

  const option = {
    radar: {
      indicator: [
        { name: '质量', max: 100 },
        { name: '交付', max: 100 },
        { name: '价格', max: 100 },
        { name: '服务', max: 100 }
      ]
    },
    series: [{
      type: 'radar',
      data: [{
        value: [
          performance.qualityScore || 0,
          performance.deliveryScore || 0,
          performance.priceScore || 0,
          performance.serviceScore || 0
        ],
        name: '当前评分',
        areaStyle: {
          color: 'rgba(64, 158, 255, 0.3)'
        }
      }]
    }]
  }

  chart.setOption(option)
}

// 渲染绩效趋势图
const renderPerformanceChart = (data) => {
  if (!performanceChart.value) return

  const chart = echarts.init(performanceChart.value)

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['综合得分', '质量得分', '交付得分']
    },
    xAxis: {
      type: 'category',
      data: data.periods || []
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100
    },
    series: [
      {
        name: '综合得分',
        type: 'line',
        data: data.totalScores || [],
        smooth: true
      },
      {
        name: '质量得分',
        type: 'line',
        data: data.qualityScores || [],
        smooth: true
      },
      {
        name: '交付得分',
        type: 'line',
        data: data.deliveryScores || [],
        smooth: true
      }
    ]
  }

  chart.setOption(option)
}

// 格式化金额
const formatMoney = (value) => {
  if (!value) return '0'
  return (value / 10000).toFixed(2)
}

// 获取评分颜色
const getScoreColor = (score) => {
  if (score >= 80) return '#67C23A'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}

// 获取风险等级样式类
const getRiskClass = (score) => {
  if (score >= 70) return 'risk-high'
  if (score >= 40) return 'risk-medium'
  return 'risk-low'
}

// 获取风险标签类型
const getRiskTagType = (level) => {
  const types = { 1: 'danger', 2: 'warning', 3: 'success' }
  return types[level] || 'info'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: '', 4: 'success', 5: 'danger', 6: 'danger' }
  return types[status] || 'info'
}

// 获取状态名称
const getStatusName = (status) => {
  const names = { 1: '注册', 2: '准入', 3: '潜在', 4: '合格', 5: '淘汰', 6: '黑名单' }
  return names[status] || '未知'
}

// 获取等级标签类型
const getLevelTagType = (level) => {
  const types = { 1: 'success', 2: 'primary', 3: 'info', 4: 'warning' }
  return types[level] || 'info'
}

// 获取等级名称
const getLevelName = (level) => {
  const names = { 1: '战略', 2: '核心', 3: '一般', 4: '受限' }
  return names[level] || '未知'
}

// 检查是否即将过期
const isExpiringSoon = (date) => {
  if (!date) return false
  const expireDate = new Date(date)
  const today = new Date()
  const diffDays = (expireDate - today) / (1000 * 60 * 60 * 24)
  return diffDays <= 30
}

// 获取生命周期操作类型标签颜色
const getLifecycleType = (operateType) => {
  const types = {
    'create': 'primary',
    'submit': 'info',
    'approve': 'success',
    'reject': 'danger',
    'level_change': 'warning',
    'status_change': 'warning',
    'blacklist': 'danger',
    'remove_blacklist': 'success'
  }
  return types[operateType] || 'info'
}

// 获取生命周期操作类型名称
const getOperateTypeName = (operateType) => {
  const names = {
    'create': '创建',
    'submit': '提交审批',
    'approve': '审批通过',
    'reject': '审批拒绝',
    'level_change': '等级变更',
    'status_change': '状态变更',
    'blacklist': '加入黑名单',
    'remove_blacklist': '解除黑名单'
  }
  return names[operateType] || operateType
}

// 检查是否有路由参数
onMounted(() => {
  if (route.params.id || route.query.id) {
    selectedSupplierId.value = route.params.id || route.query.id
    loadPanorama()
    loadAlertSummary()
  } else {
    searchSuppliers()
  }
})
</script>

<style lang="scss" scoped>
.supplier-panorama {
  padding: 20px;
}

.supplier-select-card {
  margin-bottom: 20px;
}

.back-bar {
  display: flex;
  align-items: center;
  margin-bottom: 15px;

  .supplier-title {
    font-size: 18px;
    font-weight: bold;
    margin-left: 20px;
    color: #303133;
  }
}

.overview-section {
  margin-bottom: 20px;
}

.overview-card {
  .overview-item {
    text-align: center;
    padding: 10px;
  }

  .overview-value {
    font-size: 28px;
    font-weight: bold;
    color: #409EFF;
    margin-bottom: 10px;
  }

  .overview-label {
    color: #909399;
    font-size: 14px;
  }
}

.risk-badge {
  font-size: 24px;
  font-weight: bold;
}

.risk-badge.risk-high {
  color: #F56C6C;
}

.risk-badge.risk-medium {
  color: #E6A23C;
}

.risk-badge.risk-low {
  color: #67C23A;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-section,
.profile-section,
.chart-section,
.detail-section {
  margin-bottom: 20px;
}

.contact-list {
  .contact-item {
    display: flex;
    align-items: center;
    padding: 10px;
    border-bottom: 1px solid #EBEEF5;

    &:last-child {
      border-bottom: none;
    }

    .contact-name {
      font-weight: bold;
      margin-right: 10px;
      min-width: 80px;
    }

    .contact-info {
      flex: 1;
      color: #909399;
      font-size: 12px;

      span {
        margin-right: 15px;
      }
    }
  }
}

.profile-tags {
  .tag-group {
    margin-bottom: 15px;

    .tag-group-title {
      font-weight: bold;
      margin-bottom: 8px;
      color: #606266;
    }

    .tag-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      .profile-tag {
        margin: 0;
      }

      .no-tag {
        color: #909399;
        font-size: 13px;
      }
    }
  }
}

.risk-list {
  .risk-item {
    padding: 10px;
    border-bottom: 1px solid #EBEEF5;

    &:last-child {
      border-bottom: none;
    }

    .risk-header {
      display: flex;
      align-items: center;
      margin-bottom: 5px;

      .risk-type {
        margin-left: 10px;
        font-weight: bold;
      }
    }

    .risk-content {
      color: #606266;
      font-size: 13px;
      margin-bottom: 5px;
    }

    .risk-time {
      color: #909399;
      font-size: 12px;
    }
  }
}

.chart-container {
  height: 300px;
}

.text-danger {
  color: #F56C6C;
  font-weight: bold;
}

.lifecycle-section {
  margin-bottom: 20px;
}

.lifecycle-timeline {
  padding: 10px 0;
  max-height: 400px;
  overflow-y: auto;

  .lifecycle-item {
    .lifecycle-title {
      display: flex;
      align-items: center;
      gap: 10px;

      .lifecycle-content {
        font-size: 14px;
        color: #606266;
      }
    }

    .lifecycle-operator {
      margin-top: 5px;
      font-size: 12px;
      color: #909399;
    }
  }
}
</style>
