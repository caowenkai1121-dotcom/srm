<template>
  <div class="app-container">
    <!-- 订单统计概览 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon pending">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.pending || 0 }}</div>
            <div class="stat-label">待确认订单</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon shipping">
            <el-icon><Van /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.shipping || 0 }}</div>
            <div class="stat-label">发货中订单</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon completed">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.completed || 0 }}</div>
            <div class="stat-label">本月已完成</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon amount">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ formatAmount(statistics.totalAmount) }}</div>
            <div class="stat-label">订单总金额</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="订单编号">
          <el-input v-model="queryParams.orderCode" placeholder="请输入订单编号" clearable />
        </el-form-item>
        <el-form-item label="供应商名称">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.orderStatus" placeholder="请选择状态" clearable multiple collapse-tags>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="发货中" :value="3" />
            <el-option label="已收货" :value="4" />
            <el-option label="已完结" :value="5" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单类型">
          <el-select v-model="queryParams.orderType" placeholder="请选择类型" clearable>
            <el-option label="普通订单" :value="1" />
            <el-option label="合同订单" :value="2" />
            <el-option label="招标订单" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="交货日期">
          <el-date-picker
            v-model="queryParams.deliveryDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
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
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>采购订单列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增订单
            </el-button>
            <el-dropdown @command="handleBatchAction" :disabled="selectedRows.length === 0">
              <el-button>
                批量操作
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="confirm" :disabled="!canBatchConfirm">批量确认</el-dropdown-item>
                  <el-dropdown-item command="export">导出选中</el-dropdown-item>
                  <el-dropdown-item command="print">打印订单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button @click="showStatistics">
              <el-icon><DataAnalysis /></el-icon>
              统计图表
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
        row-key="id"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="orderCode" label="订单编号" width="150" fixed="left">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.orderCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商" min-width="150" show-overflow-tooltip />
        <el-table-column prop="orderTypeName" label="订单类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getOrderTypeTag(row.orderType)" size="small">{{ row.orderTypeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="130" align="right">
          <template #default="{ row }">
            <span class="amount-cell">¥{{ formatAmount(row.totalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" width="120" />
        <el-table-column prop="orderStatusName" label="订单状态" width="120">
          <template #default="{ row }">
            <el-popover placement="right" :width="280" trigger="hover">
              <template #reference>
                <el-tag :type="getStatusTagType(row.orderStatus)">{{ row.orderStatusName }}</el-tag>
              </template>
              <!-- 状态流转可视化 -->
              <div class="status-flow">
                <div class="flow-title">订单状态流转</div>
                <el-steps :active="getStatusStep(row.orderStatus)" align-center finish-status="success" simple>
                  <el-step title="待确认" />
                  <el-step title="已确认" />
                  <el-step title="发货中" />
                  <el-step title="已收货" />
                  <el-step title="已完结" />
                </el-steps>
                <div v-if="row.orderStatus === 6" class="cancelled-status">
                  <el-tag type="danger">已取消</el-tag>
                </div>
              </div>
            </el-popover>
          </template>
        </el-table-column>
        <el-table-column prop="receivedProgress" label="收货进度" width="150">
          <template #default="{ row }">
            <el-progress
              :percentage="row.receivedProgress || 0"
              :status="row.receivedProgress >= 100 ? 'success' : ''"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button v-if="row.orderStatus === 1" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.orderStatus === 1" type="success" link @click="handleConfirm(row)">确认</el-button>
            <el-button v-if="row.orderStatus === 2" type="warning" link @click="handleShip(row)">发货</el-button>
            <el-button v-if="row.orderStatus === 3" type="success" link @click="handleReceive(row)">收货</el-button>
            <el-button v-if="row.orderStatus >= 2 && row.orderStatus <= 4" type="info" link @click="handleChange(row)">变更</el-button>
            <el-button v-if="row.orderStatus <= 2" type="warning" link @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.orderStatus === 4" type="success" link @click="handleComplete(row)">完结</el-button>
            <el-button v-if="row.orderStatus === 1" type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="1100px" destroy-on-close top="5vh">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-tabs v-model="activeTab">
          <!-- 基本信息 -->
          <el-tab-pane label="基本信息" name="basic">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="订单来源" prop="orderSource">
                  <el-radio-group v-model="formData.orderSource" @change="handleSourceChange">
                    <el-radio-button :value="1">手动创建</el-radio-button>
                    <el-radio-button :value="2">合同生成</el-radio-button>
                    <el-radio-button :value="3">招标生成</el-radio-button>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col :span="8" v-if="formData.orderSource === 2">
                <el-form-item label="选择合同" prop="contractId">
                  <el-select
                    v-model="formData.contractId"
                    placeholder="请选择合同"
                    filterable
                    style="width: 100%"
                    @change="handleContractChange"
                  >
                    <el-option
                      v-for="item in contractList"
                      :key="item.id"
                      :label="item.contractName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8" v-if="formData.orderSource === 3">
                <el-form-item label="选择招标" prop="bidProjectId">
                  <el-select
                    v-model="formData.bidProjectId"
                    placeholder="请选择招标项目"
                    filterable
                    style="width: 100%"
                    @change="handleBidChange"
                  >
                    <el-option
                      v-for="item in bidProjectList"
                      :key="item.id"
                      :label="item.projectName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="供应商" prop="supplierId">
                  <el-select
                    v-model="formData.supplierId"
                    placeholder="请选择供应商"
                    filterable
                    style="width: 100%"
                    :disabled="formData.orderSource !== 1"
                  >
                    <el-option
                      v-for="item in supplierList"
                      :key="item.id"
                      :label="item.supplierName"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="订单类型" prop="orderType">
                  <el-select v-model="formData.orderType" placeholder="请选择订单类型" style="width: 100%">
                    <el-option label="普通订单" :value="1" />
                    <el-option label="合同订单" :value="2" />
                    <el-option label="招标订单" :value="3" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="交货日期" prop="deliveryDate">
                  <el-date-picker
                    v-model="formData.deliveryDate"
                    type="date"
                    placeholder="请选择交货日期"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="交货地址">
                  <el-input v-model="formData.deliveryAddress" placeholder="请输入交货地址" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="ERP订单号">
                  <el-input v-model="formData.erpOrderCode" placeholder="请输入ERP订单号" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="紧急程度">
                  <el-select v-model="formData.urgencyLevel" placeholder="请选择紧急程度" style="width: 100%">
                    <el-option label="普通" :value="1" />
                    <el-option label="紧急" :value="2" />
                    <el-option label="特急" :value="3" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="备注">
              <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </el-tab-pane>

          <!-- 订单明细 -->
          <el-tab-pane label="订单明细" name="items">
            <div class="item-toolbar">
              <el-button type="primary" size="small" @click="addItem">
                <el-icon><Plus /></el-icon>
                添加明细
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
            <el-table :data="formData.items" border size="small" max-height="400">
              <el-table-column label="物料编码" width="130">
                <template #default="{ row }">
                  <el-input v-model="row.materialCode" placeholder="物料编码" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="物料名称" min-width="150">
                <template #default="{ row }">
                  <el-input v-model="row.materialName" placeholder="物料名称" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="规格型号" width="120">
                <template #default="{ row }">
                  <el-input v-model="row.specification" placeholder="规格型号" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="单位" width="80">
                <template #default="{ row }">
                  <el-input v-model="row.unit" placeholder="单位" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="数量" width="100">
                <template #default="{ row }">
                  <el-input-number
                    v-model="row.quantity"
                    :min="0"
                    :precision="2"
                    controls-position="right"
                    size="small"
                    @change="calculateItemAmount(row)"
                  />
                </template>
              </el-table-column>
              <el-table-column label="单价" width="100">
                <template #default="{ row }">
                  <el-input-number
                    v-model="row.unitPrice"
                    :min="0"
                    :precision="2"
                    controls-position="right"
                    size="small"
                    @change="calculateItemAmount(row)"
                  />
                </template>
              </el-table-column>
              <el-table-column label="金额" width="100">
                <template #default="{ row }">
                  <span class="amount-cell">¥{{ formatAmount(row.quantity * row.unitPrice) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="交货日期" width="140">
                <template #default="{ row }">
                  <el-date-picker
                    v-model="row.deliveryDate"
                    type="date"
                    placeholder="交货日期"
                    value-format="YYYY-MM-DD"
                    size="small"
                    style="width: 120px"
                  />
                </template>
              </el-table-column>
              <el-table-column label="备注" width="120">
                <template #default="{ row }">
                  <el-input v-model="row.remark" placeholder="备注" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="60" fixed="right">
                <template #default="{ $index }">
                  <el-button type="danger" link size="small" @click="removeItem($index)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="total-amount">
              <el-row :gutter="20">
                <el-col :span="6">
                  <span class="label">明细数量：</span>
                  <span class="value">{{ formData.items.length }} 项</span>
                </el-col>
                <el-col :span="6">
                  <span class="label">总数量：</span>
                  <span class="value">{{ formData.items.reduce((sum, item) => sum + (item.quantity || 0), 0).toFixed(2) }}</span>
                </el-col>
                <el-col :span="12" class="amount-col">
                  <span class="label">订单总金额：</span>
                  <span class="amount">¥{{ calculateTotal }}</span>
                </el-col>
              </el-row>
            </div>
          </el-tab-pane>

          <!-- 附件信息 -->
          <el-tab-pane label="附件信息" name="attachments">
            <el-upload
              class="upload-area"
              drag
              multiple
              :action="uploadUrl"
              :headers="uploadHeaders"
              :on-success="handleUploadSuccess"
              :on-remove="handleUploadRemove"
              :file-list="formData.attachments"
            >
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
              <template #tip>
                <div class="el-upload__tip">支持上传合同、技术规格书等相关文档，单个文件不超过10MB</div>
              </template>
            </el-upload>
          </el-tab-pane>
        </el-tabs>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="1200px" destroy-on-close top="3vh">
      <el-tabs v-model="detailTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="3" border>
            <el-descriptions-item label="订单编号">
              <el-tag>{{ detailData.orderCode }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
            <el-descriptions-item label="订单类型">
              <el-tag :type="getOrderTypeTag(detailData.orderType)">{{ detailData.orderTypeName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="订单金额">
              <span class="amount-text">¥{{ formatAmount(detailData.totalAmount) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="交货日期">{{ detailData.deliveryDate }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusTagType(detailData.orderStatus)">{{ detailData.orderStatusName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="交货地址" :span="2">{{ detailData.deliveryAddress || '-' }}</el-descriptions-item>
            <el-descriptions-item label="紧急程度">
              <el-tag :type="getUrgencyTagType(detailData.urgencyLevel)">{{ getUrgencyText(detailData.urgencyLevel) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="ERP订单号">{{ detailData.erpOrderCode || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
            <el-descriptions-item label="创建人">{{ detailData.createBy || '-' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="3">{{ detailData.remark || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <!-- 订单明细 -->
        <el-tab-pane label="订单明细" name="items">
          <el-table :data="detailData.items" border size="small">
            <el-table-column prop="materialCode" label="物料编码" width="130" />
            <el-table-column prop="materialName" label="物料名称" min-width="150" />
            <el-table-column prop="specification" label="规格型号" width="100" />
            <el-table-column prop="unit" label="单位" width="60" />
            <el-table-column prop="quantity" label="订购数量" width="100" align="right" />
            <el-table-column prop="shippedQuantity" label="已发货" width="80" align="right">
              <template #default="{ row }">
                <span :class="{ 'text-warning': row.shippedQuantity > 0 }">{{ row.shippedQuantity || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="receivedQuantity" label="已收货" width="80" align="right">
              <template #default="{ row }">
                <span :class="{ 'text-success': row.receivedQuantity >= row.quantity }">{{ row.receivedQuantity || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="unitPrice" label="单价" width="100" align="right">
              <template #default="{ row }">¥{{ formatAmount(row.unitPrice) }}</template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="总价" width="100" align="right">
              <template #default="{ row }">¥{{ formatAmount(row.totalPrice) }}</template>
            </el-table-column>
            <el-table-column prop="deliveryDate" label="交货日期" width="120" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getItemStatusType(row)" size="small">{{ getItemStatusText(row) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 状态流转 -->
        <el-tab-pane label="状态流转" name="status">
          <div class="status-flow-container">
            <el-steps :active="getStatusStep(detailData.orderStatus)" align-center finish-status="success" class="status-steps">
              <el-step title="待确认" :description="'创建时间: ' + (detailData.createTime || '-')" />
              <el-step title="已确认" :description="detailData.confirmTime || '-'" />
              <el-step title="发货中" :description="detailData.firstShipTime || '-'" />
              <el-step title="已收货" :description="detailData.completeReceiveTime || '-'" />
              <el-step title="已完结" :description="detailData.completeTime || '-'" />
            </el-steps>
            <div v-if="detailData.orderStatus === 6" class="cancelled-info">
              <el-alert title="订单已取消" type="warning" :closable="false" show-icon>
                <template #default>
                  <p>取消时间：{{ detailData.cancelTime || '-' }}</p>
                  <p>取消原因：{{ detailData.cancelReason || '-' }}</p>
                  <p>取消人：{{ detailData.cancelBy || '-' }}</p>
                </template>
              </el-alert>
            </div>
          </div>
        </el-tab-pane>

        <!-- 发货/收货记录 -->
        <el-tab-pane label="发货/收货记录" name="shipment">
          <el-timeline>
            <el-timeline-item
              v-for="record in detailData.shipmentRecords"
              :key="record.id"
              :timestamp="record.operationTime"
              placement="top"
              :type="record.operationType === 'receive' ? 'success' : 'primary'"
            >
              <el-card class="record-card">
                <template #header>
                  <div class="record-header">
                    <el-tag :type="record.operationType === 'receive' ? 'success' : 'primary'">
                      {{ record.operationType === 'receive' ? '收货' : '发货' }}
                    </el-tag>
                    <span class="record-user">操作人：{{ record.operatorName }}</span>
                  </div>
                </template>
                <div class="record-content">
                  <p><strong>物流单号：</strong>{{ record.logisticsNo || '-' }}</p>
                  <p><strong>物流公司：</strong>{{ record.logisticsCompany || '-' }}</p>
                  <div class="record-items">
                    <el-tag v-for="item in record.items" :key="item.id" class="item-tag">
                      {{ item.materialName }} x {{ item.quantity }}
                    </el-tag>
                  </div>
                  <p v-if="record.remark"><strong>备注：</strong>{{ record.remark }}</p>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="!detailData.shipmentRecords || detailData.shipmentRecords.length === 0" description="暂无发货/收货记录" />
        </el-tab-pane>

        <!-- 变更记录 -->
        <el-tab-pane label="变更记录" name="changes">
          <el-table :data="detailData.changeRecords" border size="small">
            <el-table-column prop="changeTime" label="变更时间" width="160" />
            <el-table-column prop="changeType" label="变更类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getChangeTypeTag(row.changeType)">{{ row.changeTypeName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="changeContent" label="变更内容" min-width="200">
              <template #default="{ row }">
                <div class="change-content">
                  <span class="before">{{ row.beforeValue }}</span>
                  <el-icon><ArrowRight /></el-icon>
                  <span class="after">{{ row.afterValue }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="changeReason" label="变更原因" min-width="150" />
            <el-table-column prop="operatorName" label="操作人" width="100" />
            <el-table-column prop="approveStatusName" label="审批状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getApproveStatusTag(row.approveStatus)">{{ row.approveStatusName }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!detailData.changeRecords || detailData.changeRecords.length === 0" description="暂无变更记录" />
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 发货对话框 -->
    <el-dialog v-model="shipVisible" title="发货确认" width="700px">
      <el-form ref="shipFormRef" :model="shipForm" :rules="shipRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="物流公司" prop="logisticsCompany">
              <el-input v-model="shipForm.logisticsCompany" placeholder="请输入物流公司" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物流单号" prop="logisticsNo">
              <el-input v-model="shipForm.logisticsNo" placeholder="请输入物流单号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="发货明细">
          <el-table :data="shipForm.items" border size="small">
            <el-table-column prop="materialName" label="物料名称" min-width="150" />
            <el-table-column prop="quantity" label="订购数量" width="100" align="right" />
            <el-table-column prop="shippedQuantity" label="已发货" width="80" align="right" />
            <el-table-column label="本次发货" width="100">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.thisShipQuantity"
                  :min="0"
                  :max="row.quantity - row.shippedQuantity"
                  :precision="2"
                  size="small"
                  controls-position="right"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="shipForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmShip">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 收货对话框 -->
    <el-dialog v-model="receiveVisible" title="收货确认" width="700px">
      <el-form ref="receiveFormRef" :model="receiveForm" :rules="receiveRules" label-width="100px">
        <el-form-item label="收货明细">
          <el-table :data="receiveForm.items" border size="small">
            <el-table-column prop="materialName" label="物料名称" min-width="150" />
            <el-table-column prop="quantity" label="订购数量" width="100" align="right" />
            <el-table-column prop="shippedQuantity" label="已发货" width="80" align="right" />
            <el-table-column prop="receivedQuantity" label="已收货" width="80" align="right" />
            <el-table-column label="本次收货" width="100">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.thisReceiveQuantity"
                  :min="0"
                  :max="row.shippedQuantity - row.receivedQuantity"
                  :precision="2"
                  size="small"
                  controls-position="right"
                />
              </template>
            </el-table-column>
            <el-table-column label="质量状态" width="120">
              <template #default="{ row }">
                <el-select v-model="row.qualityStatus" size="small" placeholder="状态">
                  <el-option label="合格" :value="1" />
                  <el-option label="待检" :value="2" />
                  <el-option label="不合格" :value="3" />
                </el-select>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="receiveForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiveVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReceive">确认收货</el-button>
      </template>
    </el-dialog>

    <!-- 订单变更对话框 -->
    <el-dialog v-model="changeVisible" title="订单变更" width="600px">
      <el-form ref="changeFormRef" :model="changeForm" :rules="changeRules" label-width="100px">
        <el-form-item label="变更类型" prop="changeType">
          <el-select v-model="changeForm.changeType" placeholder="请选择变更类型" style="width: 100%">
            <el-option label="数量变更" :value="1" />
            <el-option label="交期变更" :value="2" />
            <el-option label="价格变更" :value="3" />
            <el-option label="物料变更" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="变更原因" prop="changeReason">
          <el-input v-model="changeForm.changeReason" type="textarea" :rows="2" placeholder="请输入变更原因" />
        </el-form-item>
        <el-form-item label="变更明细">
          <el-table :data="changeForm.items" border size="small">
            <el-table-column prop="materialName" label="物料名称" min-width="120" />
            <el-table-column prop="oldValue" label="原值" width="100" />
            <el-table-column label="新值" width="120">
              <template #default="{ row }">
                <el-input-number v-if="changeForm.changeType === 1" v-model="row.newQuantity" size="small" :min="0" controls-position="right" />
                <el-date-picker v-else-if="changeForm.changeType === 2" v-model="row.newDeliveryDate" size="small" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
                <el-input-number v-else-if="changeForm.changeType === 3" v-model="row.newPrice" size="small" :min="0" :precision="2" controls-position="right" />
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitChange">提交变更</el-button>
      </template>
    </el-dialog>

    <!-- 取消原因对话框 -->
    <el-dialog v-model="cancelVisible" title="取消订单" width="450px">
      <el-form ref="cancelFormRef" :model="cancelForm" :rules="cancelRules" label-width="80px">
        <el-form-item label="取消原因" prop="cancelReason">
          <el-input v-model="cancelForm.cancelReason" type="textarea" :rows="3" placeholder="请输入取消原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmCancel">确认取消</el-button>
      </template>
    </el-dialog>

    <!-- 统计图表对话框 -->
    <el-dialog v-model="chartVisible" title="订单统计分析" width="1000px" destroy-on-close>
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">订单状态分布</div>
            <div ref="statusChartRef" class="chart-area"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">月度订单金额趋势</div>
            <div ref="trendChartRef" class="chart-area"></div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">供应商订单TOP10</div>
            <div ref="supplierChartRef" class="chart-area"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">订单类型占比</div>
            <div ref="typeChartRef" class="chart-area"></div>
          </div>
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  getOrderList, getOrderDetail, addOrder, updateOrder, deleteOrder,
  confirmOrder, cancelOrder, completeOrder, shipOrder, receiveOrder,
  getOrderStatistics, changeOrder, batchConfirmOrder, exportOrder
} from '@/api/purchase'
import { getSupplierList } from '@/api/supplier'
import { getContractList } from '@/api/purchase'
import { getBidProjectList } from '@/api/bidding'

// 统计数据
const statistics = ref({
  pending: 0,
  shipping: 0,
  completed: 0,
  totalAmount: 0
})

// 列表数据
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedRows = ref([])
const tableRef = ref()

// 查询参数
const queryParams = reactive({
  orderCode: '',
  supplierName: '',
  orderStatus: [],
  orderType: null,
  deliveryDateRange: [],
  page: 1,
  pageSize: 10
})

// 供应商/合同/招标列表
const supplierList = ref([])
const contractList = ref([])
const bidProjectList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const activeTab = ref('basic')
const formRef = ref(null)
const formData = reactive({
  id: null,
  orderSource: 1,
  contractId: null,
  bidProjectId: null,
  supplierId: null,
  orderType: 1,
  deliveryDate: '',
  deliveryAddress: '',
  erpOrderCode: '',
  urgencyLevel: 1,
  remark: '',
  items: [],
  attachments: []
})

const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  orderType: [{ required: true, message: '请选择订单类型', trigger: 'change' }],
  deliveryDate: [{ required: true, message: '请选择交货日期', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailTab = ref('basic')
const detailData = ref({})

// 发货
const shipVisible = ref(false)
const shipFormRef = ref(null)
const shipForm = reactive({
  orderId: null,
  logisticsCompany: '',
  logisticsNo: '',
  items: [],
  remark: ''
})
const shipRules = {
  logisticsCompany: [{ required: true, message: '请输入物流公司', trigger: 'blur' }],
  logisticsNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
}

// 收货
const receiveVisible = ref(false)
const receiveFormRef = ref(null)
const receiveForm = reactive({
  orderId: null,
  items: [],
  remark: ''
})
const receiveRules = {}

// 变更
const changeVisible = ref(false)
const changeFormRef = ref(null)
const changeForm = reactive({
  orderId: null,
  changeType: 1,
  changeReason: '',
  items: []
})
const changeRules = {
  changeType: [{ required: true, message: '请选择变更类型', trigger: 'change' }],
  changeReason: [{ required: true, message: '请输入变更原因', trigger: 'blur' }]
}

// 取消
const cancelVisible = ref(false)
const cancelFormRef = ref(null)
const cancelForm = reactive({
  orderId: null,
  cancelReason: ''
})
const cancelRules = {
  cancelReason: [{ required: true, message: '请输入取消原因', trigger: 'blur' }]
}

// 图表
const chartVisible = ref(false)
const statusChartRef = ref()
const trendChartRef = ref()
const supplierChartRef = ref()
const typeChartRef = ref()
let statusChart = null
let trendChart = null
let supplierChart = null
let typeChart = null

// 上传配置
const uploadUrl = ref('/api/upload')
const uploadHeaders = ref({})

// 工具方法
const formatAmount = (amount) => {
  if (amount === null || amount === undefined) return '0.00'
  return Number(amount).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const getStatusTagType = (status) => {
  const types = { 1: 'warning', 2: '', 3: 'primary', 4: 'success', 5: 'info', 6: 'danger' }
  return types[status] || 'info'
}

const getOrderTypeTag = (type) => {
  const types = { 1: '', 2: 'success', 3: 'warning' }
  return types[type] || ''
}

const getStatusStep = (status) => {
  if (status === 6) return 0
  return status <= 5 ? status : 5
}

const getUrgencyTagType = (level) => {
  const types = { 1: 'info', 2: 'warning', 3: 'danger' }
  return types[level] || 'info'
}

const getUrgencyText = (level) => {
  const texts = { 1: '普通', 2: '紧急', 3: '特急' }
  return texts[level] || '普通'
}

const getItemStatusType = (row) => {
  if (row.receivedQuantity >= row.quantity) return 'success'
  if (row.receivedQuantity > 0) return 'warning'
  return 'info'
}

const getItemStatusText = (row) => {
  if (row.receivedQuantity >= row.quantity) return '已完成'
  if (row.receivedQuantity > 0) return '部分收货'
  return '待收货'
}

const getChangeTypeTag = (type) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'danger', 4: 'info' }
  return types[type] || 'info'
}

const getApproveStatusTag = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

const calculateTotal = computed(() => {
  return formData.items.reduce((sum, item) => {
    return sum + (item.quantity || 0) * (item.unitPrice || 0)
  }, 0).toFixed(2)
})

const canBatchConfirm = computed(() => {
  return selectedRows.value.length > 0 && selectedRows.value.every(row => row.orderStatus === 1)
})

// 获取统计概览
const getStatistics = async () => {
  try {
    const res = await getOrderStatistics()
    statistics.value = res.data || {}
  } catch (error) {
    console.error('获取统计数据失败：', error)
  }
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.orderStatus && params.orderStatus.length > 0) {
      params.orderStatus = params.orderStatus.join(',')
    } else {
      delete params.orderStatus
    }
    const res = await getOrderList(params)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 获取供应商列表
const getSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageSize: 1000, supplierStatus: 4 })
    supplierList.value = res.data?.list || []
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

// 获取合同列表
const getContracts = async () => {
  try {
    const res = await getContractList({ pageSize: 1000, contractStatus: 4 })
    contractList.value = res.data?.list || []
  } catch (error) {
    console.error('获取合同列表失败：', error)
  }
}

// 获取招标项目列表
const getBidProjects = async () => {
  try {
    const res = await getBidProjectList({ pageSize: 1000, projectStatus: 5 })
    bidProjectList.value = res.data?.records || []
  } catch (error) {
    console.error('获取招标项目列表失败：', error)
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.orderCode = ''
  queryParams.supplierName = ''
  queryParams.orderStatus = []
  queryParams.orderType = null
  queryParams.deliveryDateRange = []
  handleQuery()
}

// 选择变更
const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

// 批量操作
const handleBatchAction = async (command) => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择订单')
    return
  }
  const ids = selectedRows.value.map(row => row.id)
  switch (command) {
    case 'confirm':
      try {
        await ElMessageBox.confirm(`确定批量确认选中的 ${ids.length} 个订单吗？`, '批量确认', { type: 'info' })
        await batchConfirmOrder(ids)
        ElMessage.success('批量确认成功')
        getList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量确认失败：', error)
        }
      }
      break
    case 'export':
      try {
        const res = await exportOrder(ids)
        window.open(res.data?.url || res.data)
        ElMessage.success('导出成功')
      } catch (error) {
        console.error('导出失败：', error)
      }
      break
    case 'print':
      ElMessage.info('打印功能开发中')
      break
  }
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增采购订单'
  formData.id = null
  formData.orderSource = 1
  formData.contractId = null
  formData.bidProjectId = null
  formData.supplierId = null
  formData.orderType = 1
  formData.deliveryDate = ''
  formData.deliveryAddress = ''
  formData.erpOrderCode = ''
  formData.urgencyLevel = 1
  formData.remark = ''
  formData.items = []
  formData.attachments = []
  activeTab.value = 'basic'
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑采购订单'
  try {
    const res = await getOrderDetail(row.id)
    Object.assign(formData, res.data)
    formData.items = res.data.items || []
    formData.attachments = res.data.attachments || []
    activeTab.value = 'basic'
    dialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    detailData.value = res.data
    detailTab.value = 'basic'
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除订单【${row.orderCode}】吗？`, '提示', { type: 'warning' })
    await deleteOrder(row.id)
    ElMessage.success('删除成功')
    getList()
    getStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败：', error)
    }
  }
}

// 确认订单
const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm(`确定确认订单【${row.orderCode}】吗？`, '提示', { type: 'info' })
    await confirmOrder(row.id)
    ElMessage.success('确认成功')
    getList()
    getStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认失败：', error)
    }
  }
}

// 发货
const handleShip = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    shipForm.orderId = row.id
    shipForm.logisticsCompany = ''
    shipForm.logisticsNo = ''
    shipForm.remark = ''
    shipForm.items = (res.data.items || []).map(item => ({
      ...item,
      thisShipQuantity: 0
    }))
    shipVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败：', error)
  }
}

const confirmShip = async () => {
  try {
    await shipFormRef.value.validate()
    const hasShipItem = shipForm.items.some(item => item.thisShipQuantity > 0)
    if (!hasShipItem) {
      ElMessage.warning('请输入发货数量')
      return
    }
    await shipOrder(shipForm.orderId, {
      logisticsCompany: shipForm.logisticsCompany,
      logisticsNo: shipForm.logisticsNo,
      items: shipForm.items.filter(item => item.thisShipQuantity > 0).map(item => ({
        itemId: item.id,
        quantity: item.thisShipQuantity
      })),
      remark: shipForm.remark
    })
    ElMessage.success('发货成功')
    shipVisible.value = false
    getList()
  } catch (error) {
    console.error('发货失败：', error)
  }
}

// 收货
const handleReceive = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    receiveForm.orderId = row.id
    receiveForm.remark = ''
    receiveForm.items = (res.data.items || []).map(item => ({
      ...item,
      thisReceiveQuantity: 0,
      qualityStatus: 1
    }))
    receiveVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败：', error)
  }
}

const confirmReceive = async () => {
  try {
    const hasReceiveItem = receiveForm.items.some(item => item.thisReceiveQuantity > 0)
    if (!hasReceiveItem) {
      ElMessage.warning('请输入收货数量')
      return
    }
    await receiveOrder(receiveForm.orderId, {
      items: receiveForm.items.filter(item => item.thisReceiveQuantity > 0).map(item => ({
        itemId: item.id,
        quantity: item.thisReceiveQuantity,
        qualityStatus: item.qualityStatus
      })),
      remark: receiveForm.remark
    })
    ElMessage.success('收货成功')
    receiveVisible.value = false
    getList()
    getStatistics()
  } catch (error) {
    console.error('收货失败：', error)
  }
}

// 变更
const handleChange = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    changeForm.orderId = row.id
    changeForm.changeType = 1
    changeForm.changeReason = ''
    changeForm.items = (res.data.items || []).map(item => ({
      ...item,
      newQuantity: item.quantity,
      newDeliveryDate: item.deliveryDate,
      newPrice: item.unitPrice,
      oldValue: ''
    }))
    changeVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败：', error)
  }
}

const submitChange = async () => {
  try {
    await changeFormRef.value.validate()
    await changeOrder(changeForm.orderId, changeForm)
    ElMessage.success('变更申请已提交')
    changeVisible.value = false
    getList()
  } catch (error) {
    console.error('变更提交失败：', error)
  }
}

// 取消
const handleCancel = (row) => {
  cancelForm.orderId = row.id
  cancelForm.cancelReason = ''
  cancelVisible.value = true
}

const confirmCancel = async () => {
  try {
    await cancelFormRef.value.validate()
    await cancelOrder(cancelForm.orderId, cancelForm.cancelReason)
    ElMessage.success('取消成功')
    cancelVisible.value = false
    getList()
    getStatistics()
  } catch (error) {
    console.error('取消失败：', error)
  }
}

// 完结
const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定完结订单【${row.orderCode}】吗？`, '提示', { type: 'info' })
    await completeOrder(row.id)
    ElMessage.success('完结成功')
    getList()
    getStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完结失败：', error)
    }
  }
}

// 订单来源变更
const handleSourceChange = () => {
  if (formData.orderSource === 2) {
    getContracts()
  } else if (formData.orderSource === 3) {
    getBidProjects()
  }
}

// 合同选择变更
const handleContractChange = async (contractId) => {
  if (!contractId) return
  try {
    const res = await getContractDetail(contractId)
    formData.supplierId = res.data.supplierId
    formData.items = (res.data.items || []).map(item => ({
      materialCode: item.materialCode,
      materialName: item.materialName,
      specification: item.specification,
      unit: item.unit,
      quantity: item.quantity,
      unitPrice: item.unitPrice,
      deliveryDate: formData.deliveryDate,
      remark: ''
    }))
  } catch (error) {
    console.error('获取合同详情失败：', error)
  }
}

// 招标选择变更
const handleBidChange = async (bidProjectId) => {
  if (!bidProjectId) return
  try {
    const res = await getBidProjectDetail(bidProjectId)
    formData.supplierId = res.data.awardSupplierId
    formData.items = (res.data.items || []).map(item => ({
      materialCode: item.itemCode,
      materialName: item.itemName,
      specification: item.specification,
      unit: item.unit,
      quantity: item.quantity,
      unitPrice: item.awardPrice || item.estimatedPrice,
      deliveryDate: item.deliveryDate,
      remark: ''
    }))
  } catch (error) {
    console.error('获取招标详情失败：', error)
  }
}

// 添加明细
const addItem = () => {
  formData.items.push({
    materialCode: '',
    materialName: '',
    specification: '',
    unit: '',
    quantity: 0,
    unitPrice: 0,
    deliveryDate: formData.deliveryDate,
    remark: ''
  })
}

// 删除明细
const removeItem = (index) => {
  formData.items.splice(index, 1)
}

// 计算明细金额
const calculateItemAmount = (row) => {
  // 自动计算，无需额外操作
}

// 导入明细
const importItems = () => {
  ElMessage.info('批量导入功能开发中')
}

// 下载模板
const downloadTemplate = () => {
  window.open('/api/order/template')
}

// 上传成功
const handleUploadSuccess = (response, file, fileList) => {
  if (response.code === 200) {
    formData.attachments.push({
      name: file.name,
      url: response.data.url
    })
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 删除附件
const handleUploadRemove = (file, fileList) => {
  const index = formData.attachments.findIndex(item => item.name === file.name)
  if (index > -1) {
    formData.attachments.splice(index, 1)
  }
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    if (formData.items.length === 0) {
      ElMessage.warning('请添加订单明细')
      return
    }
    if (formData.id) {
      await updateOrder(formData)
      ElMessage.success('修改成功')
    } else {
      await addOrder(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
    getStatistics()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 显示统计图表
const showStatistics = async () => {
  chartVisible.value = true
  await nextTick()
  initCharts()
}

// 初始化图表
const initCharts = async () => {
  try {
    const res = await getOrderStatistics()
    const data = res.data || {}

    // 状态分布图
    statusChart = echarts.init(statusChartRef.value)
    statusChart.setOption({
      color: ['#F0C041', '#67C23A', '#409EFF', '#E6A23C', '#909399'],
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 10 },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        labelLine: { show: false },
        data: [
          { value: data.pending || 0, name: '待确认' },
          { value: data.confirmed || 0, name: '已确认' },
          { value: data.shipping || 0, name: '发货中' },
          { value: data.received || 0, name: '已收货' },
          { value: data.completed || 0, name: '已完结' }
        ]
      }]
    })

    // 金额趋势图
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      color: ['#F0C041'],
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: data.trendData?.months || ['1月', '2月', '3月', '4月', '5月', '6月']
      },
      yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
      series: [{
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(240, 192, 65, 0.2)' },
        data: data.trendData?.amounts || [120000, 132000, 101000, 134000, 90000, 230000]
      }]
    })

    // 供应商订单TOP10
    supplierChart = echarts.init(supplierChartRef.value)
    supplierChart.setOption({
      color: ['#F0C041'],
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'value' },
      yAxis: {
        type: 'category',
        data: data.supplierData?.names || ['供应商A', '供应商B', '供应商C', '供应商D', '供应商E']
      },
      series: [{
        type: 'bar',
        data: data.supplierData?.values || [120, 100, 80, 60, 50]
      }]
    })

    // 订单类型占比
    typeChart = echarts.init(typeChartRef.value)
    typeChart.setOption({
      color: ['#F0C041', '#67C23A', '#409EFF'],
      tooltip: { trigger: 'item' },
      legend: { bottom: 10 },
      series: [{
        type: 'pie',
        radius: '50%',
        data: [
          { value: data.normalCount || 0, name: '普通订单' },
          { value: data.contractCount || 0, name: '合同订单' },
          { value: data.bidCount || 0, name: '招标订单' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    })
  } catch (error) {
    console.error('获取统计数据失败：', error)
  }
}

// 窗口大小变化时重绘图表
const resizeCharts = () => {
  statusChart?.resize()
  trendChart?.resize()
  supplierChart?.resize()
  typeChart?.resize()
}

onMounted(() => {
  getList()
  getStatistics()
  getSuppliers()
  window.addEventListener('resize', resizeCharts)
})
</script>

<style lang="scss" scoped>
.app-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

// 统计卡片
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;
  transition: all 0.25s ease;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(90deg, #F0C041, #D4A830);
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
    transform: translateY(-2px);
  }

  &:hover::before {
    opacity: 1;
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;

    &.pending {
      background: linear-gradient(135deg, rgba(240, 192, 65, 0.1) 0%, rgba(240, 192, 65, 0.2) 100%);
      color: #F0C041;
    }

    &.shipping {
      background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(64, 158, 255, 0.2) 100%);
      color: #409EFF;
    }

    &.completed {
      background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(103, 194, 58, 0.2) 100%);
      color: #67C23A;
    }

    &.amount {
      background: linear-gradient(135deg, rgba(240, 192, 65, 0.1) 0%, rgba(240, 192, 65, 0.2) 100%);
      color: #F0C041;
    }
  }

  .stat-info {
    flex: 1;

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #1A1A1A;
      line-height: 1.2;
    }

    .stat-label {
      font-size: 14px;
      color: #7A7A7A;
      margin-top: 4px;
    }
  }
}

// 搜索栏
.search-bar {
  margin-bottom: 20px;
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  position: relative;
  overflow: hidden;
  transition: all 0.25s ease;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(90deg, #F0C041, #D4A830, #F0C041);
    opacity: 0;
    transition: opacity 0.3s ease;
    z-index: 1;
  }

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    border-color: transparent;
  }

  &:hover::before {
    opacity: 1;
  }

  :deep(.el-card__body) {
    padding: 24px;
  }

  :deep(.el-form) {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-end;
    gap: 16px 24px;
  }

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 0;
    flex-shrink: 0;

    .el-form-item__label {
      font-weight: 500;
      color: #4A4A4A;
      font-size: 13px;
      margin-bottom: 8px;
    }
  }
}

// 内容卡片
.content-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.25s ease;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(90deg, #F0C041, #D4A830, #F0C041);
    opacity: 0;
    transition: opacity 0.3s ease;
    z-index: 1;
  }

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    border-color: transparent;
  }

  &:hover::before {
    opacity: 1;
  }

  :deep(.el-card__header) {
    padding: 20px 24px;
    border-bottom: 1px solid #F0F0F0;
    background: linear-gradient(180deg, #FAFAFA 0%, #FFFFFF 100%);
  }

  :deep(.el-card__body) {
    padding: 24px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;

    span {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;
      display: flex;
      align-items: center;
      gap: 8px;
      white-space: nowrap;
      flex-shrink: 0;

      &::before {
        content: '';
        width: 4px;
        height: 18px;
        background: linear-gradient(180deg, #F0C041, #D4A830);
        border-radius: 2px;
        flex-shrink: 0;
      }
    }

    .header-actions {
      display: flex;
      gap: 12px;
      flex-shrink: 0;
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
      padding: 14px 0;
    }

    td.el-table__cell {
      font-size: 13px;
      color: #4A4A4A;
      padding: 14px 0;
    }

    .amount-cell {
      font-weight: 600;
      color: #F0C041;
    }
  }
}

// 状态流转
.status-flow {
  padding: 20px;

  .flow-title {
    font-size: 14px;
    font-weight: 600;
    color: #1A1A1A;
    margin-bottom: 20px;
    text-align: center;
  }

  .cancelled-status {
    margin-top: 16px;
    text-align: center;
  }

  :deep(.el-steps) {
    .el-step__title {
      font-size: 12px;
    }
  }
}

// 详情金额显示
.amount-text {
  font-size: 18px;
  font-weight: 700;
  color: #F0C041;
}

// 明细工具栏
.item-toolbar {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

// 订单总金额
.total-amount {
  margin-top: 20px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #FAFAFA 0%, #F5F5F5 100%);
  border-radius: 12px;
  border: 1px solid #F0F0F0;

  .label {
    font-size: 14px;
    color: #7A7A7A;
  }

  .value {
    font-size: 14px;
    font-weight: 600;
    color: #1A1A1A;
  }

  .amount-col {
    text-align: right;

    .amount {
      font-size: 24px;
      font-weight: 700;
      color: #F0C041;
    }
  }
}

// 分页容器
.pagination-container {
  margin-top: 20px;
  padding-top: 20px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid #F0F0F0;
}

// 状态流转容器
.status-flow-container {
  padding: 30px 20px;

  .status-steps {
    margin-bottom: 20px;
  }

  .cancelled-info {
    :deep(.el-alert) {
      p {
        margin: 4px 0;
        font-size: 13px;
      }
    }
  }
}

// 发货/收货记录
.record-card {
  :deep(.el-card__header) {
    padding: 12px 16px;
  }

  .record-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .record-user {
    font-size: 12px;
    color: #7A7A7A;
  }

  .record-content {
    p {
      margin: 8px 0;
      font-size: 13px;
      color: #4A4A4A;
    }
  }

  .record-items {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin: 12px 0;

    .item-tag {
      background: #F5F5F5;
      border: 1px solid #E8E8E8;
      color: #4A4A4A;
    }
  }
}

// 变更内容
.change-content {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;

  .before {
    color: #F56C6C;
    text-decoration: line-through;
  }

  .after {
    color: #67C23A;
    font-weight: 600;
  }
}

// 文本颜色
.text-warning {
  color: #E6A23C;
}

.text-success {
  color: #67C23A;
}

// 上传区域
.upload-area {
  :deep(.el-upload-dragger) {
    border-radius: 12px;
    border: 2px dashed #E0E0E0;
    transition: all 0.3s ease;

    &:hover {
      border-color: #F0C041;
    }
  }

  :deep(.el-icon--upload) {
    color: #F0C041;
    font-size: 48px;
  }
}

// 图表容器
.chart-container {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #F0F0F0;
  overflow: hidden;

  .chart-title {
    padding: 16px 20px;
    font-size: 14px;
    font-weight: 600;
    color: #1A1A1A;
    border-bottom: 1px solid #F0F0F0;
    background: #FAFAFA;

    &::before {
      content: '';
      display: inline-block;
      width: 3px;
      height: 14px;
      background: linear-gradient(180deg, #F0C041, #D4A830);
      border-radius: 2px;
      margin-right: 8px;
      vertical-align: middle;
    }
  }

  .chart-area {
    height: 280px;
    padding: 16px;
  }
}

// 对话框样式
:deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;

  .el-dialog__header {
    padding: 20px 24px;
    border-bottom: 1px solid #F0F0F0;
    background: linear-gradient(180deg, #FAFAFA 0%, #FFFFFF 100%);

    .el-dialog__title {
      font-size: 16px;
      font-weight: 600;
      color: #1A1A1A;
    }
  }

  .el-dialog__body {
    padding: 24px;
    max-height: 70vh;
    overflow-y: auto;
  }

  .el-dialog__footer {
    padding: 16px 24px;
    border-top: 1px solid #F0F0F0;
    background: #FAFAFA;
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
