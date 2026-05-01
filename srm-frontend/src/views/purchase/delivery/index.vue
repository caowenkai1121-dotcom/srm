<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="发货单号">
          <el-input v-model="queryParams.deliveryNo" placeholder="请输入发货单号" clearable />
        </el-form-item>
        <el-form-item label="采购订单">
          <el-input v-model="queryParams.orderCode" placeholder="请输入订单编号" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="发货状态">
          <el-select v-model="queryParams.deliveryStatus" placeholder="请选择状态" clearable>
            <el-option label="待发货" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="运输中" :value="3" />
            <el-option label="已送达" :value="4" />
            <el-option label="已签收" :value="5" />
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
          <span>交付物流列表</span>
          <el-button type="primary" @click="handleShip">发货</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="deliveryNo" label="发货单号" width="150" />
        <el-table-column prop="orderCode" label="采购订单号" width="150" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="materialName" label="物料名称" min-width="120" />
        <el-table-column prop="deliveryCount" label="发货数量" width="100" />
        <el-table-column prop="deliveryTime" label="发货时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.deliveryTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expectedArrivalTime" label="预计到货时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.expectedArrivalTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="deliveryStatusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.deliveryStatus)">{{ row.deliveryStatusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="logisticsCompany" label="物流公司" width="120" />
        <el-table-column prop="logisticsNo" label="物流单号" width="150" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button type="primary" link @click="handleTrack(row)">物流追踪</el-button>
            <el-button v-if="row.deliveryStatus === 4" type="success" link @click="handleSign(row)">签收</el-button>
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

    <!-- 发货对话框 -->
    <el-dialog v-model="shipVisible" title="发货" width="700px">
      <el-form ref="shipFormRef" :model="shipForm" :rules="shipRules" label-width="100px">
        <el-form-item label="选择订单" prop="orderId">
          <el-select v-model="shipForm.orderId" placeholder="请选择待发货订单" filterable style="width: 100%" @change="handleOrderChange">
            <el-option v-for="item in pendingOrders" :key="item.id" :label="`${item.orderCode} - ${item.supplierName}`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发货数量" prop="deliveryCount">
          <el-input-number v-model="shipForm.deliveryCount" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预计到货时间" prop="expectedArrivalTime">
          <el-date-picker v-model="shipForm.expectedArrivalTime" type="datetime" placeholder="请选择预计到货时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="物流公司" prop="logisticsCompany">
          <el-select v-model="shipForm.logisticsCompany" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="京东物流" value="京东物流" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="韵达快递" value="韵达快递" />
            <el-option label="申通快递" value="申通快递" />
            <el-option label="自提" value="自提" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号" prop="logisticsNo">
          <el-input v-model="shipForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
        <el-form-item label="发货地址">
          <el-input v-model="shipForm.fromAddress" placeholder="请输入发货地址" />
        </el-form-item>
        <el-form-item label="收货地址">
          <el-input v-model="shipForm.toAddress" placeholder="请输入收货地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="shipForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="发货详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="发货单号">{{ detailData.deliveryNo }}</el-descriptions-item>
        <el-descriptions-item label="采购订单号">{{ detailData.orderCode }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="物料名称">{{ detailData.materialName }}</el-descriptions-item>
        <el-descriptions-item label="发货数量">{{ detailData.deliveryCount }}</el-descriptions-item>
        <el-descriptions-item label="发货状态">
          <el-tag :type="getStatusTagType(detailData.deliveryStatus)">{{ detailData.deliveryStatusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发货时间">{{ formatDateTime(detailData.deliveryTime) }}</el-descriptions-item>
        <el-descriptions-item label="预计到货">{{ formatDateTime(detailData.expectedArrivalTime) }}</el-descriptions-item>
        <el-descriptions-item label="物流公司">{{ detailData.logisticsCompany }}</el-descriptions-item>
        <el-descriptions-item label="物流单号">{{ detailData.logisticsNo }}</el-descriptions-item>
        <el-descriptions-item label="发货地址" :span="2">{{ detailData.fromAddress }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailData.toAddress }}</el-descriptions-item>
        <el-descriptions-item label="签收人">{{ detailData.signPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="签收时间">{{ formatDateTime(detailData.signTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 物流追踪对话框 -->
    <el-dialog v-model="trackVisible" title="物流追踪" width="600px">
      <el-timeline v-if="trackList.length > 0">
        <el-timeline-item v-for="(item, index) in trackList" :key="index" :timestamp="item.time" placement="top" :type="index === 0 ? 'primary' : 'info'">
          {{ item.content }}
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无物流信息" />
    </el-dialog>

    <!-- 签收对话框 -->
    <el-dialog v-model="signVisible" title="签收确认" width="500px">
      <el-form ref="signFormRef" :model="signForm" :rules="signRules" label-width="100px">
        <el-form-item label="签收数量" prop="signCount">
          <el-input-number v-model="signForm.signCount" :min="0" :max="signForm.maxCount" style="width: 100%" />
        </el-form-item>
        <el-form-item label="签收人" prop="signPerson">
          <el-input v-model="signForm.signPerson" placeholder="请输入签收人" />
        </el-form-item>
        <el-form-item label="签收说明">
          <el-input v-model="signForm.remark" type="textarea" :rows="2" placeholder="请输入签收说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="signVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSign">确认签收</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pendingOrders = ref([])

const queryParams = reactive({
  deliveryNo: '',
  orderCode: '',
  supplierName: '',
  deliveryStatus: null,
  page: 1,
  pageSize: 10
})

// 发货
const shipVisible = ref(false)
const shipFormRef = ref()
const shipForm = reactive({
  orderId: null,
  deliveryCount: 1,
  expectedArrivalTime: '',
  logisticsCompany: '',
  logisticsNo: '',
  fromAddress: '',
  toAddress: '',
  remark: ''
})

const shipRules = {
  orderId: [{ required: true, message: '请选择订单', trigger: 'change' }],
  deliveryCount: [{ required: true, message: '请输入发货数量', trigger: 'blur' }],
  expectedArrivalTime: [{ required: true, message: '请选择预计到货时间', trigger: 'change' }],
  logisticsCompany: [{ required: true, message: '请选择物流公司', trigger: 'change' }],
  logisticsNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 物流追踪
const trackVisible = ref(false)
const trackList = ref([])

// 签收
const signVisible = ref(false)
const signFormRef = ref()
const signForm = reactive({
  id: null,
  signCount: 0,
  maxCount: 0,
  signPerson: '',
  remark: ''
})

const signRules = {
  signCount: [{ required: true, message: '请输入签收数量', trigger: 'blur' }],
  signPerson: [{ required: true, message: '请输入签收人', trigger: 'blur' }]
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/purchase/delivery/list', method: 'get', params: queryParams })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 获取待发货订单
const getPendingOrders = async () => {
  try {
    const res = await request({ url: '/purchase/order/list', method: 'get', params: { orderStatus: 2, pageSize: 100 } })
    pendingOrders.value = res.data?.list || []
  } catch (error) {
    console.error('获取待发货订单失败：', error)
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.deliveryNo = ''
  queryParams.orderCode = ''
  queryParams.supplierName = ''
  queryParams.deliveryStatus = null
  handleQuery()
}

// 发货
const handleShip = () => {
  shipForm.orderId = null
  shipForm.deliveryCount = 1
  shipForm.expectedArrivalTime = ''
  shipForm.logisticsCompany = ''
  shipForm.logisticsNo = ''
  shipForm.fromAddress = ''
  shipForm.toAddress = ''
  shipForm.remark = ''
  shipVisible.value = true
}

// 订单选择变化
const handleOrderChange = (orderId) => {
  const order = pendingOrders.value.find(o => o.id === orderId)
  if (order) {
    shipForm.deliveryCount = order.orderCount || 1
    shipForm.toAddress = order.deliveryAddress || ''
  }
}

// 提交发货
const submitShip = async () => {
  await shipFormRef.value?.validate()
  try {
    await request({ url: '/purchase/delivery', method: 'post', data: shipForm })
    ElMessage.success('发货成功')
    shipVisible.value = false
    getList()
    getPendingOrders()
  } catch (error) {
    console.error('发货失败：', error)
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await request({ url: `/purchase/delivery/${row.id}`, method: 'get' })
    detailData.value = res.data || row
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailVisible.value = true
  }
}

// 物流追踪
const handleTrack = async (row) => {
  try {
    const res = await request({ url: `/purchase/delivery/track/${row.id}`, method: 'get' })
    trackList.value = res.data || []
    trackVisible.value = true
  } catch (error) {
    console.error('获取物流信息失败：', error)
    trackList.value = []
    trackVisible.value = true
  }
}

// 签收
const handleSign = (row) => {
  signForm.id = row.id
  signForm.signCount = row.deliveryCount
  signForm.maxCount = row.deliveryCount
  signForm.signPerson = ''
  signForm.remark = ''
  signVisible.value = true
}

const submitSign = async () => {
  await signFormRef.value?.validate()
  try {
    await request({ url: `/purchase/delivery/sign/${signForm.id}`, method: 'post', data: signForm })
    ElMessage.success('签收成功')
    signVisible.value = false
    getList()
  } catch (error) {
    console.error('签收失败：', error)
  }
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'primary', 4: '', 5: 'success' }
  return types[status] || 'info'
}

onMounted(() => {
  getList()
  getPendingOrders()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
