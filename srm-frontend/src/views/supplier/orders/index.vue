<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="订单编号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单编号" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待确认" :value="0" />
            <el-option label="已确认" :value="1" />
            <el-option label="生产中" :value="2" />
            <el-option label="已发货" :value="3" />
            <el-option label="已签收" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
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

    <!-- 数据表格 -->
    <el-card class="content-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部订单" name="all">
          <template #label>
            <span><el-icon><List /></el-icon> 全部订单</span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="待处理" name="pending">
          <template #label>
            <span><el-icon><Clock /></el-icon> 待处理</span>
          </template>
        </el-tab-pane>
      </el-tabs>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="orderNo" label="订单编号" min-width="160" />
        <el-table-column prop="productName" label="产品名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="quantity" label="数量" min-width="80" align="right" />
        <el-table-column prop="unitPrice" label="单价(元)" min-width="100" align="right">
          <template #default="{ row }">
            ¥{{ (row.unitPrice || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额(元)" min-width="120" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ (row.totalAmount || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="订单状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getOrderStatusTag(row.status)">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交付日期" min-width="120" />
        <el-table-column prop="createTime" label="下单时间" min-width="160" />
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
            <el-button v-if="row.status === 0" type="success" link @click="handleConfirm(row)">确认接单</el-button>
            <el-button v-if="row.status === 2" type="warning" link @click="handleShip(row)">确认发货</el-button>
            <el-button v-if="row.status === 0" type="danger" link @click="handleReject(row)">拒绝</el-button>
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

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="900px" destroy-on-close>
      <template v-if="currentOrder">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getOrderStatusTag(currentOrder.status)">{{ currentOrder.statusName }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="采购方">{{ currentOrder.buyerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产品名称">{{ currentOrder.productName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="规格型号">{{ currentOrder.specification || '-' }}</el-descriptions-item>
          <el-descriptions-item label="数量">{{ currentOrder.quantity || 0 }}</el-descriptions-item>
          <el-descriptions-item label="单价">¥{{ (currentOrder.unitPrice || 0).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="总金额">
            <span class="amount-text">¥{{ (currentOrder.totalAmount || 0).toFixed(2) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ currentOrder.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="交付日期">{{ currentOrder.deliveryDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.deliveryAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">物流信息</el-divider>
        <el-timeline v-if="currentOrder.logistics && currentOrder.logistics.length > 0">
          <el-timeline-item
            v-for="item in currentOrder.logistics"
            :key="item.id"
            :timestamp="item.time || ''"
            placement="top"
            :type="item.type || 'primary'"
          >
            {{ item.content }}
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无物流信息" :image-size="60" />

        <el-divider content-position="left">订单附件</el-divider>
        <div class="attachment-list" v-if="currentOrder.attachments && currentOrder.attachments.length > 0">
          <el-link v-for="file in currentOrder.attachments" :key="file.url" type="primary" :href="file.url" target="_blank">
            <el-icon><Link /></el-icon>{{ file.name }}
          </el-link>
        </div>
        <el-empty v-else description="暂无附件" :image-size="60" />
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, List, Clock, Link } from '@element-plus/icons-vue'
import { getOrderList, getOrderDetail, confirmOrder, shipOrder, cancelOrder } from '@/api/purchase'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const activeTab = ref('all')
const dateRange = ref([])

const queryParams = reactive({
  orderNo: '',
  status: null,
  startDate: '',
  endDate: '',
  page: 1,
  pageSize: 10
})

const overviewCards = ref([
  { title: '待确认', value: 0, icon: 'Clock', gradient: 'linear-gradient(135deg, #FAAD14 0%, #F0C041 100%)' },
  { title: '生产中', value: 0, icon: 'Loading', gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)' },
  { title: '已发货', value: 0, icon: 'Van', gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)' },
  { title: '本月订单', value: 0, icon: 'Document', gradient: 'linear-gradient(135deg, #722ED1 0%, #9254DE 100%)' }
])

const detailVisible = ref(false)
const currentOrder = ref(null)

const getList = async () => {
  loading.value = true
  try {
    if (dateRange.value && dateRange.value.length === 2) {
      queryParams.startDate = dateRange.value[0]
      queryParams.endDate = dateRange.value[1]
    } else {
      queryParams.startDate = ''
      queryParams.endDate = ''
    }
    const res = await getOrderList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    if (res.data?.statistics) {
      overviewCards.value[0].value = res.data.statistics.pendingConfirm || 0
      overviewCards.value[1].value = res.data.statistics.inProduction || 0
      overviewCards.value[2].value = res.data.statistics.shipped || 0
      overviewCards.value[3].value = res.data.statistics.monthNew || 0
    }
  } catch (error) {
    console.error('获取订单列表失败：', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getList()
}

const resetQuery = () => {
  queryParams.orderNo = ''
  queryParams.status = null
  dateRange.value = []
  handleQuery()
}

const handleTabChange = (tab) => {
  if (tab === 'pending') {
    queryParams.status = 0
  } else {
    queryParams.status = null
  }
  handleQuery()
}

const handleViewDetail = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data || row
  } catch (error) {
    console.error('获取订单详情失败：', error)
    currentOrder.value = row
  }
  detailVisible.value = true
}

const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确认接单后将开始准备生产，确定接单吗？', '确认接单', { type: 'success' })
    await confirmOrder(row.id)
    ElMessage.success('已确认接单')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败：', error)
    }
  }
}

const handleShip = async (row) => {
  try {
    await ElMessageBox.confirm('确认该订单已发货？', '确认发货', { type: 'warning' })
    await shipOrder(row.id)
    ElMessage.success('已确认发货')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败：', error)
    }
  }
}

const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm('拒绝接单后订单将被取消，确定拒绝吗？', '拒绝接单', { type: 'danger' })
    await cancelOrder(row.id, '供应商拒绝接单')
    ElMessage.success('已拒绝接单')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败：', error)
    }
  }
}

const getOrderStatusTag = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: '', 3: 'success', 4: 'success', 5: 'info', 6: 'danger' }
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

  :deep(.el-button--primary) {
    background: #F0C041;
    border-color: #F0C041;
    &:hover {
      background: #D4A830;
      border-color: #D4A830;
    }
  }
}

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

.content-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  :deep(.el-tabs__item) {
    font-size: 14px;
    font-weight: 500;

    .el-icon {
      margin-right: 6px;
      color: #F0C041;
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

.amount-text {
  color: #FF4D4F;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.attachment-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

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
</style>
