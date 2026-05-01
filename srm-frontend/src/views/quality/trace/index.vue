<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="批次号">
          <el-input v-model="queryParams.batchNo" placeholder="请输入批次号" clearable />
        </el-form-item>
        <el-form-item label="物料名称">
          <el-input v-model="queryParams.materialName" placeholder="请输入物料名称" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="追溯类型">
          <el-select v-model="queryParams.traceType" placeholder="请选择" clearable>
            <el-option label="正向追溯" value="forward" />
            <el-option label="逆向追溯" value="reverse" />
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

    <!-- 追溯工具栏 -->
    <el-card class="trace-tools">
      <div class="tools-header">
        <div class="tools-title">
          <el-icon><Connection /></el-icon>
          <span>快速追溯</span>
        </div>
      </div>
      <div class="tools-content">
        <div class="trace-input-group">
          <el-input v-model="quickBatchNo" placeholder="输入批次号进行追溯" style="width: 300px" clearable>
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="handleQuickTrace('forward')">
            <el-icon><Right /></el-icon>正向追溯
          </el-button>
          <el-button type="warning" @click="handleQuickTrace('reverse')">
            <el-icon><Back /></el-icon>逆向追溯
          </el-button>
        </div>
        <div class="scan-btn">
          <el-button>
            <el-icon><Camera /></el-icon>扫码追溯
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>批次追溯列表</span>
          <div class="header-actions">
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon>导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="batchNo" label="批次号" width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleBatchDetail(row)">{{ row.batchNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="materialCode" label="物料编码" width="120" />
        <el-table-column prop="materialName" label="物料名称" min-width="150" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="quantity" label="数量" width="100" align="right" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="productionDate" label="生产日期" width="120" />
        <el-table-column prop="expiryDate" label="有效期至" width="120">
          <template #default="{ row }">
            <span :class="{ 'expired': isExpired(row.expiryDate) }">{{ row.expiryDate }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderCode" label="采购订单号" width="150" />
        <el-table-column prop="inspectionResultName" label="检验结果" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.inspectionResult === 1 ? 'success' : row.inspectionResult === 2 ? 'danger' : 'warning'" size="small">
              {{ row.inspectionResultName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getBatchStatusTag(row.status)" size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleTrace(row, 'forward')">正向追溯</el-button>
              <el-button type="warning" link @click="handleTrace(row, 'reverse')">逆向追溯</el-button>
              <el-button type="success" link @click="handleBatchDetail(row)">详情</el-button>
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

    <!-- 正向追溯对话框 -->
    <el-dialog v-model="traceVisible" title="正向追溯" width="1000px" destroy-on-close>
      <div class="trace-header">
        <div class="trace-info">
          <span class="trace-label">追溯批次：</span>
          <span class="trace-value">{{ currentBatchNo }}</span>
        </div>
        <div class="trace-time">
          <el-icon><Clock /></el-icon>
          <span>追溯时间：{{ traceTime }}</span>
        </div>
      </div>

      <el-steps :active="traceSteps.length" finish-status="success" simple style="margin-bottom: 20px;">
        <el-step v-for="(step, index) in traceSteps" :key="index" :title="step.title" :icon="step.icon" />
      </el-steps>

      <div class="trace-content">
        <el-timeline>
          <el-timeline-item v-for="(node, index) in traceData" :key="index" :timestamp="node.time" placement="top" :type="node.type" :hollow="true" size="large">
            <el-card shadow="hover" class="trace-node-card">
              <template #header>
                <div class="node-header">
                  <div class="node-title">
                    <el-icon :size="20" :style="{ color: getNodeColor(node.type) }"><component :is="node.icon || 'Document'" /></el-icon>
                    <span>{{ node.nodeName }}</span>
                  </div>
                  <el-tag :type="node.statusType" size="small">{{ node.statusName }}</el-tag>
                </div>
              </template>
              <el-descriptions :column="2" size="small">
                <el-descriptions-item label="操作人">{{ node.operator }}</el-descriptions-item>
                <el-descriptions-item label="操作时间">{{ node.time }}</el-descriptions-item>
                <el-descriptions-item label="数量">{{ node.quantity }}</el-descriptions-item>
                <el-descriptions-item label="地点">{{ node.location }}</el-descriptions-item>
                <el-descriptions-item label="关联单号" v-if="node.relatedNo">{{ node.relatedNo }}</el-descriptions-item>
                <el-descriptions-item label="备注" :span="2">{{ node.remark || '-' }}</el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <template #footer>
        <el-button @click="traceVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleExportTrace">导出追溯报告</el-button>
      </template>
    </el-dialog>

    <!-- 逆向追溯对话框 -->
    <el-dialog v-model="reverseVisible" title="逆向追溯" width="1100px" destroy-on-close>
      <div class="trace-header">
        <div class="trace-info">
          <span class="trace-label">追溯产品：</span>
          <span class="trace-value">{{ reverseProductInfo.productName }}</span>
        </div>
        <div class="trace-info">
          <span class="trace-label">成品批次：</span>
          <span class="trace-value">{{ reverseProductInfo.batchNo }}</span>
        </div>
      </div>

      <div class="reverse-input" style="margin-bottom: 20px;">
        <el-input v-model="reverseBatchNo" placeholder="请输入成品批次号" style="width: 350px" clearable>
          <template #prepend>成品批次号</template>
        </el-input>
        <el-button type="primary" @click="searchReverse" style="margin-left: 12px;">
          <el-icon><Search /></el-icon>查询
        </el-button>
      </div>

      <div class="reverse-tree-container" v-if="reverseTree.length > 0">
        <div class="tree-legend">
          <span class="legend-item"><el-icon style="color: #409EFF;"><Box /></el-icon> 成品</span>
          <span class="legend-item"><el-icon style="color: #67C23A;"><Goods /></el-icon> 原料</span>
          <span class="legend-item"><el-icon style="color: #E6A23C;"><Document /></el-icon> 文档</span>
        </div>

        <el-tree
          :data="reverseTree"
          :props="{ label: 'label', children: 'children' }"
          default-expand-all
          :expand-on-click-node="false"
          class="reverse-tree"
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <div class="node-info">
                <el-icon v-if="data.type === 'product'" style="color: #409EFF; font-size: 18px;"><Box /></el-icon>
                <el-icon v-else-if="data.type === 'material'" style="color: #67C23A; font-size: 18px;"><Goods /></el-icon>
                <el-icon v-else style="color: #E6A23C; font-size: 18px;"><Document /></el-icon>
                <span class="node-label">{{ data.label }}</span>
              </div>
              <div class="node-tags">
                <el-tag v-if="data.batchNo" size="small" type="info">批次：{{ data.batchNo }}</el-tag>
                <el-tag v-if="data.supplier" size="small">供应商：{{ data.supplier }}</el-tag>
                <el-tag v-if="data.quantity" size="small" type="warning">数量：{{ data.quantity }}</el-tag>
              </div>
            </div>
          </template>
        </el-tree>
      </div>
      <el-empty v-else description="请输入成品批次号进行逆向追溯" />
    </el-dialog>

    <!-- 批次详情对话框 -->
    <el-dialog v-model="detailVisible" title="批次详情" width="900px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="批次号">{{ batchDetail.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="物料编码">{{ batchDetail.materialCode }}</el-descriptions-item>
        <el-descriptions-item label="物料名称">{{ batchDetail.materialName }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ batchDetail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ batchDetail.quantity }} {{ batchDetail.unit }}</el-descriptions-item>
        <el-descriptions-item label="生产日期">{{ batchDetail.productionDate }}</el-descriptions-item>
        <el-descriptions-item label="有效期至">
          <span :class="{ 'expired': isExpired(batchDetail.expiryDate) }">{{ batchDetail.expiryDate }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="采购订单">{{ batchDetail.orderCode }}</el-descriptions-item>
        <el-descriptions-item label="入库时间">{{ batchDetail.inboundTime }}</el-descriptions-item>
        <el-descriptions-item label="检验结果">
          <el-tag :type="batchDetail.inspectionResult === 1 ? 'success' : batchDetail.inspectionResult === 2 ? 'danger' : 'warning'">
            {{ batchDetail.inspectionResultName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="入库仓库">{{ batchDetail.warehouse }}</el-descriptions-item>
        <el-descriptions-item label="库位">{{ batchDetail.location }}</el-descriptions-item>
        <el-descriptions-item label="当前库存">{{ batchDetail.currentStock }} {{ batchDetail.unit }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getBatchStatusTag(batchDetail.status)">{{ batchDetail.statusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ batchDetail.createTime }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">检验记录</el-divider>

      <el-table :data="batchDetail.inspectionRecords || []" border size="small">
        <el-table-column prop="inspectionNo" label="检验单号" width="150" />
        <el-table-column prop="inspectionType" label="检验类型" width="100" />
        <el-table-column prop="inspectionResultName" label="检验结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.inspectionResult === 1 ? 'success' : 'danger'" size="small">{{ row.inspectionResultName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectorName" label="检验员" width="100" />
        <el-table-column prop="inspectionTime" label="检验时间" width="160" />
        <el-table-column prop="remark" label="备注" />
      </el-table>

      <el-divider content-position="left">流转记录</el-divider>

      <el-table :data="batchDetail.flowRecords || []" border size="small">
        <el-table-column prop="operationType" label="操作类型" width="100" />
        <el-table-column prop="quantity" label="数量" width="100" align="right" />
        <el-table-column prop="fromLocation" label="来源" width="150" />
        <el-table-column prop="toLocation" label="去向" width="150" />
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="operationTime" label="操作时间" width="160" />
        <el-table-column prop="remark" label="备注" />
      </el-table>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleTrace({ batchNo: batchDetail.batchNo }, 'forward')">正向追溯</el-button>
        <el-button type="warning" @click="handleTrace({ batchNo: batchDetail.batchNo }, 'reverse')">逆向追溯</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, Connection, Right, Back, Camera, Clock, Box, Goods, Document } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const quickBatchNo = ref('')

const queryParams = reactive({
  batchNo: '',
  materialName: '',
  supplierName: '',
  traceType: null,
  page: 1,
  pageSize: 10
})

// 概览卡片
const overviewCards = ref([
  { title: '可追溯批次', value: '0', icon: 'Box', gradient: 'linear-gradient(135deg, #F0C041 0%, #D4A830 100%)' },
  { title: '今日追溯', value: '0', icon: 'Search', gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)' },
  { title: '异常批次', value: '0', icon: 'Warning', gradient: 'linear-gradient(135deg, #FF4D4F 0%, #FF7875 100%)' },
  { title: '追溯覆盖率', value: '0%', icon: 'DataLine', gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)' }
])

// 正向追溯
const traceVisible = ref(false)
const traceData = ref([])
const traceSteps = ref([])
const currentBatchNo = ref('')
const traceTime = ref('')

// 逆向追溯
const reverseVisible = ref(false)
const reverseBatchNo = ref('')
const reverseTree = ref([])
const reverseProductInfo = ref({
  productName: '',
  batchNo: ''
})

// 批次详情
const detailVisible = ref(false)
const batchDetail = ref({})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/quality/trace/list', method: 'get', params: queryParams })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    updateOverview(res.data?.statistics)
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 更新概览
const updateOverview = (statistics) => {
  if (statistics) {
    overviewCards.value[0].value = statistics.totalBatches || 0
    overviewCards.value[1].value = statistics.todayTraces || 0
    overviewCards.value[2].value = statistics.abnormalBatches || 0
    overviewCards.value[3].value = (statistics.coverageRate || 0) + '%'
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.batchNo = ''
  queryParams.materialName = ''
  queryParams.supplierName = ''
  queryParams.traceType = null
  handleQuery()
}

// 快速追溯
const handleQuickTrace = (type) => {
  if (!quickBatchNo.value) {
    ElMessage.warning('请输入批次号')
    return
  }
  handleTrace({ batchNo: quickBatchNo.value }, type)
}

// 正向追溯
const handleTrace = async (row, type) => {
  if (type === 'reverse') {
    reverseBatchNo.value = row.batchNo
    reverseTree.value = []
    reverseProductInfo.value = {
      productName: '',
      batchNo: row.batchNo
    }
    reverseVisible.value = true
    return
  }

  currentBatchNo.value = row.batchNo
  traceTime.value = new Date().toLocaleString()

  try {
    const res = await request({ url: '/quality/trace/forward', method: 'get', params: { batchNo: row.batchNo } })
    traceData.value = res.data?.nodes || []
    traceSteps.value = res.data?.steps || getDefaultSteps()
    traceVisible.value = true
  } catch (error) {
    console.error('获取追溯信息失败：', error)
    // 模拟数据
    traceData.value = getMockTraceData()
    traceSteps.value = getDefaultSteps()
    traceVisible.value = true
  }
}

// 获取默认步骤
const getDefaultSteps = () => [
  { title: '供应商发货', icon: 'Van' },
  { title: '到货检验', icon: 'DocumentChecked' },
  { title: '入库', icon: 'Box' },
  { title: '生产领料', icon: 'Tools' },
  { title: '成品入库', icon: 'Goods' }
]

// 获取模拟追溯数据
const getMockTraceData = () => [
  {
    nodeName: '供应商发货',
    operator: '张三',
    time: '2024-01-15 08:00:00',
    quantity: '100件',
    location: '上海仓库',
    statusType: 'success',
    statusName: '已完成',
    remark: '按期发货',
    type: 'primary',
    icon: 'Van',
    relatedNo: 'PO20240110001'
  },
  {
    nodeName: '到货检验',
    operator: '李四',
    time: '2024-01-15 14:00:00',
    quantity: '100件',
    location: '质检中心',
    statusType: 'success',
    statusName: '合格',
    remark: '抽检20件，全部合格',
    type: 'success',
    icon: 'DocumentChecked',
    relatedNo: 'IN20240115001'
  },
  {
    nodeName: '入库登记',
    operator: '王五',
    time: '2024-01-15 16:00:00',
    quantity: '100件',
    location: '原料仓A区',
    statusType: 'success',
    statusName: '已入库',
    remark: '',
    type: 'primary',
    icon: 'Box'
  },
  {
    nodeName: '生产领料',
    operator: '赵六',
    time: '2024-01-16 09:00:00',
    quantity: '80件',
    location: '生产车间',
    statusType: 'success',
    statusName: '已领用',
    remark: '生产订单：WO20240116001',
    type: 'warning',
    icon: 'Tools'
  },
  {
    nodeName: '成品入库',
    operator: '钱七',
    time: '2024-01-16 18:00:00',
    quantity: '800kg',
    location: '成品仓B区',
    statusType: 'success',
    statusName: '已入库',
    remark: '成品批次：CP20240116001',
    type: 'success',
    icon: 'Goods'
  }
]

// 获取节点颜色
const getNodeColor = (type) => {
  const colors = {
    primary: '#409EFF',
    success: '#67C23A',
    warning: '#E6A23C',
    danger: '#F56C6C',
    info: '#909399'
  }
  return colors[type] || '#409EFF'
}

// 逆向追溯
const searchReverse = async () => {
  if (!reverseBatchNo.value) {
    ElMessage.warning('请输入成品批次号')
    return
  }

  try {
    const res = await request({ url: '/quality/trace/reverse', method: 'get', params: { batchNo: reverseBatchNo.value } })
    reverseTree.value = res.data?.tree || []
    reverseProductInfo.value = res.data?.productInfo || { productName: '', batchNo: reverseBatchNo.value }
  } catch (error) {
    console.error('获取逆向追溯信息失败：', error)
    // 模拟数据
    reverseTree.value = getMockReverseTree()
    reverseProductInfo.value = {
      productName: '红烧肉',
      batchNo: reverseBatchNo.value
    }
  }
}

// 获取模拟逆向追溯数据
const getMockReverseTree = () => [
  {
    label: '成品：红烧肉',
    type: 'product',
    batchNo: 'CP20240115001',
    quantity: '500kg',
    children: [
      {
        label: '原料：猪肉',
        type: 'material',
        batchNo: 'YL20240110001',
        supplier: '供应商A',
        quantity: '200kg',
        children: [
          {
            label: '检验报告：IQ-20240110-001',
            type: 'document',
            batchNo: 'YL20240110001'
          },
          {
            label: '供应商资质',
            type: 'document'
          }
        ]
      },
      {
        label: '原料：调味料',
        type: 'material',
        batchNo: 'YL20240108002',
        supplier: '供应商B',
        quantity: '50kg',
        children: [
          {
            label: '检验报告：IQ-20240108-002',
            type: 'document',
            batchNo: 'YL20240108002'
          }
        ]
      },
      {
        label: '原料：包装材料',
        type: 'material',
        batchNo: 'YL20240107003',
        supplier: '供应商C',
        quantity: '500套',
        children: [
          {
            label: '检验报告：IQ-20240107-003',
            type: 'document',
            batchNo: 'YL20240107003'
          }
        ]
      }
    ]
  }
]

// 批次详情
const handleBatchDetail = async (row) => {
  try {
    const res = await request({ url: '/quality/trace/batch', method: 'get', params: { batchNo: row.batchNo } })
    batchDetail.value = res.data || row
    detailVisible.value = true
  } catch (error) {
    console.error('获取批次详情失败：', error)
    batchDetail.value = {
      ...row,
      warehouse: '原料仓A区',
      location: 'A-01-02',
      currentStock: row.quantity,
      status: 1,
      statusName: '正常',
      inboundTime: '2024-01-15 16:00:00',
      inspectionRecords: [
        { inspectionNo: 'IN20240115001', inspectionType: '来料检验', inspectionResult: 1, inspectionResultName: '合格', inspectorName: '李四', inspectionTime: '2024-01-15 14:00:00', remark: '抽检合格' }
      ],
      flowRecords: [
        { operationType: '入库', quantity: row.quantity, fromLocation: '供应商', toLocation: '原料仓A区', operatorName: '王五', operationTime: '2024-01-15 16:00:00', remark: '' }
      ]
    }
    detailVisible.value = true
  }
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 导出追溯报告
const handleExportTrace = () => {
  ElMessage.info('导出追溯报告功能开发中')
}

// 判断是否过期
const isExpired = (expiryDate) => {
  if (!expiryDate) return false
  return new Date(expiryDate) < new Date()
}

// 获取批次状态标签
const getBatchStatusTag = (status) => {
  const types = { 1: 'success', 2: 'warning', 3: 'danger', 4: 'info' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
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

// 追溯工具栏
.trace-tools {
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  background: linear-gradient(135deg, #FFF8E6 0%, #FFFFFF 100%);

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  .tools-header {
    margin-bottom: 16px;

    .tools-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 15px;
      font-weight: 600;
      color: #1A1A1A;

      .el-icon {
        color: #F0C041;
        font-size: 18px;
      }
    }
  }

  .tools-content {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .trace-input-group {
      display: flex;
      gap: 12px;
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
}

// 过期样式
.expired {
  color: #F56C6C;
  font-weight: 600;
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 追溯对话框样式
.trace-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: #FAFAFA;
  border-radius: 12px;

  .trace-info {
    display: flex;
    align-items: center;
    gap: 8px;

    .trace-label {
      color: #7A7A7A;
      font-size: 13px;
    }

    .trace-value {
      font-weight: 600;
      color: #1A1A1A;
    }
  }

  .trace-time {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #7A7A7A;
    font-size: 13px;

    .el-icon {
      color: #F0C041;
    }
  }
}

.trace-content {
  max-height: 500px;
  overflow-y: auto;
  padding-right: 12px;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background: #D9D9D9;
    border-radius: 3px;
  }
}

.trace-node-card {
  border-radius: 12px;
  transition: all 0.2s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  }

  .node-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .node-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
      color: #1A1A1A;
    }
  }
}

// 逆向追溯样式
.reverse-tree-container {
  background: #FAFAFA;
  border-radius: 12px;
  padding: 20px;

  .tree-legend {
    display: flex;
    gap: 24px;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #E8E8E8;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 13px;
      color: #7A7A7A;
    }
  }
}

.reverse-tree {
  background: transparent;

  :deep(.el-tree-node__content) {
    height: auto;
    padding: 8px 0;
  }
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 8px 12px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  .node-info {
    display: flex;
    align-items: center;
    gap: 8px;

    .node-label {
      font-size: 14px;
      color: #1A1A1A;
    }
  }

  .node-tags {
    display: flex;
    gap: 8px;
  }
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
