<template>
  <div class="contract-container">
    <!-- 到期预警提示 -->
    <el-alert
      v-if="expiringContracts.length > 0"
      :title="`您有 ${expiringContracts.length} 份合同即将到期，请及时处理`"
      type="warning"
      show-icon
      closable
      class="expiry-alert"
    >
      <template #default>
        <div class="expiry-content">
          <span v-for="(item, index) in expiringContracts.slice(0, 3)" :key="item.id">
            {{ item.contractName }}（{{ item.daysLeft }}天后到期）{{ index < Math.min(expiringContracts.length - 1, 2) ? '、' : '' }}
          </span>
          <el-button type="primary" link @click="showExpiringDialog = true" v-if="expiringContracts.length > 3">
            查看全部
          </el-button>
        </div>
      </template>
    </el-alert>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="合同编号">
          <el-input v-model="queryParams.contractCode" placeholder="请输入合同编号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="合同名称">
          <el-input v-model="queryParams.contractName" placeholder="请输入合同名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="queryParams.supplierId" placeholder="请选择供应商" clearable filterable style="width: 180px">
            <el-option
              v-for="item in supplierList"
              :key="item.id"
              :label="item.supplierName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="合同类型">
          <el-select v-model="queryParams.contractType" placeholder="请选择类型" clearable style="width: 140px">
            <el-option label="采购合同" :value="1" />
            <el-option label="框架协议" :value="2" />
            <el-option label="服务合同" :value="3" />
            <el-option label="补充协议" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="合同状态">
          <el-select v-model="queryParams.contractStatus" placeholder="请选择状态" clearable style="width: 140px">
            <el-option label="草稿" :value="1" />
            <el-option label="审批中" :value="2" />
            <el-option label="已签订" :value="3" />
            <el-option label="执行中" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已终止" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker
            v-model="queryParams.expiryDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 220px"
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

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Document /></el-icon>
            合同列表
          </span>
          <div class="card-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增合同
            </el-button>
            <el-button @click="handleExport" :loading="exportLoading">
              <el-icon><Download /></el-icon>导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @sort-change="handleSortChange"
      >
        <el-table-column prop="contractCode" label="合同编号" width="150" sortable="custom">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.contractCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="contractName" label="合同名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商" width="150" show-overflow-tooltip />
        <el-table-column prop="contractTypeName" label="合同类型" width="100" />
        <el-table-column prop="contractAmount" label="合同金额" width="130" align="right" sortable="custom">
          <template #default="{ row }">
            <span class="amount">¥{{ formatAmount(row.contractAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="executedAmount" label="执行金额" width="130" align="right">
          <template #default="{ row }">
            <span class="executed-amount">¥{{ formatAmount(row.executedAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="履约进度" width="180">
          <template #default="{ row }">
            <div class="progress-cell" v-if="row.contractStatus >= 4">
              <el-progress
                :percentage="getProgress(row)"
                :color="getProgressColor(row)"
                :stroke-width="8"
              />
              <span class="progress-text">{{ getProgressText(row) }}</span>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="110" sortable="custom" />
        <el-table-column prop="endDate" label="结束日期" width="160" sortable="custom">
          <template #default="{ row }">
            <div class="end-date-cell">
              <span :class="{ 'text-danger': isExpiringSoon(row.endDate) }">
                {{ row.endDate }}
              </span>
              <el-tag
                v-if="getDaysLeft(row.endDate) <= 60 && getDaysLeft(row.endDate) > 0 && row.contractStatus === 4"
                :type="getDaysLeft(row.endDate) <= 7 ? 'danger' : getDaysLeft(row.endDate) <= 30 ? 'warning' : 'info'"
                size="small"
                class="countdown-tag"
              >
                {{ getDaysLeft(row.endDate) <= 0 ? '已到期' : '剩' + getDaysLeft(row.endDate) + '天' }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="contractStatusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.contractStatus)" effect="light">
              {{ row.contractStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">
              <el-icon><View /></el-icon>详情
            </el-button>
            <el-button v-if="row.contractStatus === 1" type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button v-if="row.contractStatus === 1" type="success" link @click="handleSubmit(row)">
              <el-icon><Position /></el-icon>提交
            </el-button>
            <el-button v-if="row.contractStatus >= 4" type="warning" link @click="handleChange(row)">
              <el-icon><EditPen /></el-icon>变更
            </el-button>
            <el-button v-if="row.contractStatus === 1" type="danger" link @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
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

    <!-- 合同起草向导对话框 -->
    <el-dialog
      v-model="wizardVisible"
      title="合同起草向导"
      width="900px"
      destroy-on-close
      :close-on-click-modal="false"
      class="wizard-dialog"
    >
      <el-steps :active="wizardStep" finish-status="success" simple class="wizard-steps">
        <el-step title="基本信息" :icon="Document" />
        <el-step title="合同条款" :icon="DocumentCopy" />
        <el-step title="付款计划" :icon="Money" />
        <el-step title="附件上传" :icon="Folder" />
      </el-steps>

      <div class="wizard-content">
        <!-- 步骤1：基本信息 -->
        <div v-show="wizardStep === 0" class="step-panel">
          <el-form
            ref="wizardForm1"
            :model="wizardData"
            :rules="wizardRules"
            label-width="120px"
          >
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="合同名称" prop="contractName">
                  <el-input v-model="wizardData.contractName" placeholder="请输入合同名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="合同类型" prop="contractType">
                  <el-select v-model="wizardData.contractType" placeholder="请选择合同类型" style="width: 100%">
                    <el-option label="采购合同" :value="1" />
                    <el-option label="框架协议" :value="2" />
                    <el-option label="服务合同" :value="3" />
                    <el-option label="补充协议" :value="4" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="供应商" prop="supplierId">
                  <el-select
                    v-model="wizardData.supplierId"
                    placeholder="请选择供应商"
                    filterable
                    style="width: 100%"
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
                <el-form-item label="合同金额" prop="contractAmount">
                  <el-input-number
                    v-model="wizardData.contractAmount"
                    :min="0"
                    :precision="2"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="8">
                <el-form-item label="开始日期" prop="startDate">
                  <el-date-picker
                    v-model="wizardData.startDate"
                    type="date"
                    placeholder="请选择开始日期"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="结束日期" prop="endDate">
                  <el-date-picker
                    v-model="wizardData.endDate"
                    type="date"
                    placeholder="请选择结束日期"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="签订日期">
                  <el-date-picker
                    v-model="wizardData.signDate"
                    type="date"
                    placeholder="请选择签订日期"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="交货地址">
                  <el-input v-model="wizardData.deliveryAddress" placeholder="请输入交货地址" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系人">
                  <el-input v-model="wizardData.contactPerson" placeholder="请输入联系人" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>

        <!-- 步骤2：合同条款 -->
        <div v-show="wizardStep === 1" class="step-panel">
          <el-form
            ref="wizardForm2"
            :model="wizardData"
            :rules="wizardRules"
            label-width="120px"
          >
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="付款方式" prop="paymentMethod">
                  <el-select v-model="wizardData.paymentMethod" placeholder="请选择付款方式" style="width: 100%">
                    <el-option label="月结30天" value="月结30天" />
                    <el-option label="月结60天" value="月结60天" />
                    <el-option label="月结90天" value="月结90天" />
                    <el-option label="预付款" value="预付款" />
                    <el-option label="货到付款" value="货到付款" />
                    <el-option label="分期付款" value="分期付款" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="结算币种">
                  <el-select v-model="wizardData.currency" placeholder="请选择币种" style="width: 100%">
                    <el-option label="人民币 (CNY)" value="CNY" />
                    <el-option label="美元 (USD)" value="USD" />
                    <el-option label="欧元 (EUR)" value="EUR" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="质保期">
                  <el-input v-model="wizardData.warrantyPeriod" placeholder="如：12个月" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="违约金比例">
                  <el-input-number
                    v-model="wizardData.penaltyRate"
                    :min="0"
                    :max="100"
                    :precision="2"
                    controls-position="right"
                    style="width: 100%"
                  />
                  <span class="ml-2">%</span>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="合同条款">
              <el-input
                v-model="wizardData.terms"
                type="textarea"
                :rows="6"
                placeholder="请输入合同主要条款内容"
              />
            </el-form-item>
            <el-form-item label="特殊约定">
              <el-input
                v-model="wizardData.specialTerms"
                type="textarea"
                :rows="3"
                placeholder="请输入特殊约定事项"
              />
            </el-form-item>
          </el-form>
        </div>

        <!-- 步骤3：付款计划 -->
        <div v-show="wizardStep === 2" class="step-panel">
          <div class="payment-header">
            <span class="payment-title">付款计划明细</span>
            <el-button type="primary" size="small" @click="addPaymentItem">
              <el-icon><Plus /></el-icon>添加付款节点
            </el-button>
          </div>
          <el-table :data="wizardData.paymentPlan" border stripe class="payment-table">
            <el-table-column prop="nodeName" label="节点名称" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.nodeName" placeholder="请输入节点名称" />
              </template>
            </el-table-column>
            <el-table-column prop="paymentRatio" label="付款比例" width="140">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.paymentRatio"
                  :min="0"
                  :max="100"
                  :precision="0"
                  controls-position="right"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column prop="paymentAmount" label="付款金额" width="150" align="right">
              <template #default="{ row }">
                <span class="amount">¥{{ formatAmount(row.paymentRatio ? (wizardData.contractAmount * row.paymentRatio / 100) : 0) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="planDate" label="计划付款日期" width="160">
              <template #default="{ row }">
                <el-date-picker
                  v-model="row.planDate"
                  type="date"
                  placeholder="选择日期"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="请输入备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ $index }">
                <el-button type="danger" link @click="removePaymentItem($index)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="payment-summary">
            <span>付款比例合计：<strong :class="{ 'text-danger': paymentTotalRatio !== 100 }">{{ paymentTotalRatio }}%</strong></span>
            <span class="ml-4">付款金额合计：<strong>¥{{ formatAmount(wizardData.contractAmount) }}</strong></span>
          </div>
        </div>

        <!-- 步骤4：附件上传 -->
        <div v-show="wizardStep === 3" class="step-panel">
          <el-form label-width="100px">
            <el-form-item label="合同附件">
              <el-upload
                ref="uploadRef"
                :file-list="wizardData.attachments"
                :auto-upload="false"
                :on-change="handleFileChange"
                :on-remove="handleFileRemove"
                multiple
                drag
              >
                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <template #tip>
                  <div class="el-upload__tip">支持上传合同扫描件、补充协议等，单个文件不超过50MB</div>
                </template>
              </el-upload>
            </el-form-item>
            <el-form-item label="备注">
              <el-input
                v-model="wizardData.remark"
                type="textarea"
                :rows="3"
                placeholder="请输入备注信息"
              />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <template #footer>
        <div class="wizard-footer">
          <el-button v-if="wizardStep > 0" @click="wizardPrevStep">上一步</el-button>
          <el-button v-if="wizardStep < 3" type="primary" @click="wizardNextStep">下一步</el-button>
          <el-button v-if="wizardStep === 3" type="success" @click="wizardSubmit" :loading="wizardLoading">提交合同</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 合同详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="合同详情"
      width="1100px"
      destroy-on-close
      class="detail-dialog"
    >
      <el-tabs v-model="detailTab" type="border-card">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="3" border class="detail-desc">
            <el-descriptions-item label="合同编号">{{ detailData.contractCode }}</el-descriptions-item>
            <el-descriptions-item label="合同名称" :span="2">{{ detailData.contractName }}</el-descriptions-item>
            <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
            <el-descriptions-item label="合同类型">{{ detailData.contractTypeName }}</el-descriptions-item>
            <el-descriptions-item label="合同状态">
              <el-tag :type="getStatusTagType(detailData.contractStatus)">{{ detailData.contractStatusName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="合同金额">
              <span class="amount-large">¥{{ formatAmount(detailData.contractAmount) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="已执行金额">
              <span class="executed-amount">¥{{ formatAmount(detailData.executedAmount) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="剩余金额">
              <span>¥{{ formatAmount(detailData.contractAmount - detailData.executedAmount) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="开始日期">{{ detailData.startDate }}</el-descriptions-item>
            <el-descriptions-item label="结束日期">
              <span :class="{ 'text-danger': isExpiringSoon(detailData.endDate) }">{{ detailData.endDate }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="签订日期">{{ detailData.signDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="付款方式">{{ detailData.paymentMethod || '-' }}</el-descriptions-item>
            <el-descriptions-item label="交货地址" :span="2">{{ detailData.deliveryAddress || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系人">{{ detailData.contactPerson || '-' }}</el-descriptions-item>
            <el-descriptions-item label="质保期">{{ detailData.warrantyPeriod || '-' }}</el-descriptions-item>
            <el-descriptions-item label="币种">{{ detailData.currency || 'CNY' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
            <el-descriptions-item label="创建人">{{ detailData.createBy || '-' }}</el-descriptions-item>
            <el-descriptions-item label="最后更新">{{ detailData.updateTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="3">{{ detailData.remark || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <!-- 审批流程 -->
        <el-tab-pane label="审批流程" name="approval">
          <div class="approval-flow">
            <el-timeline>
              <el-timeline-item
                v-for="(item, index) in approvalRecords"
                :key="index"
                :type="getApprovalTimelineType(item.approveStatus)"
                :hollow="item.approveStatus === 0"
                :timestamp="item.approveTime"
                placement="top"
              >
                <div class="approval-item">
                  <div class="approval-header">
                    <span class="approver">{{ item.approverName }}</span>
                    <el-tag :type="getApprovalTagType(item.approveStatus)" size="small">
                      {{ getApprovalStatusText(item.approveStatus) }}
                    </el-tag>
                  </div>
                  <div class="approval-node">{{ item.node_name || '审批节点' }}</div>
                  <div class="approval-remark" v-if="item.approveRemark">
                    审批意见：{{ item.approveRemark }}
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-if="approvalRecords.length === 0" description="暂无审批记录" />
          </div>
        </el-tab-pane>

        <!-- 履约进度 -->
        <el-tab-pane label="履约进度" name="progress">
          <div class="execution-progress">
            <div class="progress-summary">
              <div class="progress-item">
                <div class="progress-label">合同金额</div>
                <div class="progress-value amount-large">¥{{ formatAmount(detailData.contractAmount) }}</div>
              </div>
              <div class="progress-item">
                <div class="progress-label">已执行金额</div>
                <div class="progress-value executed-amount">¥{{ formatAmount(detailData.executedAmount) }}</div>
              </div>
              <div class="progress-item">
                <div class="progress-label">执行进度</div>
                <div class="progress-value">{{ getProgress(detailData) }}%</div>
              </div>
            </div>
            <div class="progress-bar-container">
              <el-progress
                :percentage="getProgress(detailData)"
                :color="getProgressColor(detailData)"
                :stroke-width="20"
                :show-text="false"
              />
            </div>
            <div class="execution-list">
              <div class="list-header">
                <span class="list-title">执行明细</span>
              </div>
              <el-table :data="executionRecords" border stripe>
                <el-table-column prop="orderCode" label="订单编号" width="150" />
                <el-table-column prop="orderName" label="订单名称" min-width="150" />
                <el-table-column prop="orderAmount" label="订单金额" width="130" align="right">
                  <template #default="{ row }">
                    ¥{{ formatAmount(row.orderAmount) }}
                  </template>
                </el-table-column>
                <el-table-column prop="executedAmount" label="已执行金额" width="130" align="right">
                  <template #default="{ row }">
                    ¥{{ formatAmount(row.executedAmount) }}
                  </template>
                </el-table-column>
                <el-table-column prop="orderDate" label="订单日期" width="110" />
                <el-table-column prop="statusName" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">
                      {{ row.statusName }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>

        <!-- 付款计划 -->
        <el-tab-pane label="付款计划" name="payment">
          <el-table :data="paymentRecords" border stripe>
            <el-table-column prop="nodeName" label="节点名称" min-width="150" />
            <el-table-column prop="paymentRatio" label="付款比例" width="100" align="center">
              <template #default="{ row }">{{ row.paymentRatio }}%</template>
            </el-table-column>
            <el-table-column prop="paymentAmount" label="付款金额" width="130" align="right">
              <template #default="{ row }">
                <span class="amount">¥{{ formatAmount(row.paymentAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="planDate" label="计划日期" width="110" />
            <el-table-column prop="actualDate" label="实际付款日期" width="110">
              <template #default="{ row }">{{ row.actualDate || '-' }}</template>
            </el-table-column>
            <el-table-column prop="statusName" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getPaymentStatusTagType(row.status)" size="small">{{ row.statusName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
          </el-table>
        </el-tab-pane>

        <!-- 状态时间线 -->
        <el-tab-pane label="状态时间线" name="timeline">
          <div class="status-timeline" v-if="statusTimeline.length">
            <el-timeline>
              <el-timeline-item
                v-for="item in statusTimeline"
                :key="item.id"
                :timestamp="item.createTime"
                :type="getTimelineType(item.contractStatus)"
                placement="top"
              >
                <div class="timeline-item">
                  <div class="timeline-header">
                    <el-tag :type="getStatusTagType(item.contractStatus)" size="small">
                      {{ item.contractStatusName }}
                    </el-tag>
                    <span class="timeline-operator">{{ item.createBy }}</span>
                  </div>
                  <div class="timeline-content" v-if="item.remark">{{ item.remark }}</div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
          <el-empty v-else description="暂无状态变更记录" />
        </el-tab-pane>

        <!-- 变更记录 -->
        <el-tab-pane label="变更记录" name="change">
          <el-table :data="changeRecords" border stripe>
            <el-table-column prop="changeType" label="变更类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getChangeTypeTagType(row.changeType)" size="small">{{ row.changeTypeName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="changeContent" label="变更内容" min-width="200" show-overflow-tooltip />
            <el-table-column prop="beforeValue" label="变更前" width="150" />
            <el-table-column prop="afterValue" label="变更后" width="150" />
            <el-table-column prop="changeReason" label="变更原因" min-width="150" show-overflow-tooltip />
            <el-table-column prop="createTime" label="变更时间" width="160" />
            <el-table-column prop="createBy" label="变更人" width="100" />
          </el-table>
          <el-empty v-if="changeRecords.length === 0" description="暂无变更记录" />
        </el-tab-pane>

        <!-- 附件 -->
        <el-tab-pane label="附件" name="attachment">
          <el-table :data="attachmentList" border stripe>
            <el-table-column prop="fileName" label="文件名称" min-width="200">
              <template #default="{ row }">
                <el-icon class="file-icon"><Document /></el-icon>
                {{ row.fileName }}
              </template>
            </el-table-column>
            <el-table-column prop="fileSize" label="文件大小" width="120">
              <template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template>
            </el-table-column>
            <el-table-column prop="uploadTime" label="上传时间" width="160" />
            <el-table-column prop="uploadBy" label="上传人" width="100" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleDownloadFile(row)">
                  <el-icon><Download /></el-icon>下载
                </el-button>
                <el-button type="danger" link @click="handleDeleteFile(row)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="attachmentList.length === 0" description="暂无附件" />
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 合同变更对话框 -->
    <el-dialog v-model="changeVisible" title="合同变更申请" width="700px" destroy-on-close>
      <el-form ref="changeFormRef" :model="changeForm" :rules="changeRules" label-width="100px">
        <el-form-item label="变更类型" prop="changeType">
          <el-select v-model="changeForm.changeType" placeholder="请选择变更类型" style="width: 100%">
            <el-option label="金额变更" :value="1" />
            <el-option label="期限变更" :value="2" />
            <el-option label="条款变更" :value="3" />
            <el-option label="其他变更" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="变更内容" prop="changeContent">
          <el-input v-model="changeForm.changeContent" type="textarea" :rows="3" placeholder="请输入变更内容" />
        </el-form-item>
        <el-form-item label="变更前内容">
          <el-input v-model="changeForm.beforeValue" placeholder="请输入变更前的内容" />
        </el-form-item>
        <el-form-item label="变更后内容">
          <el-input v-model="changeForm.afterValue" placeholder="请输入变更后的内容" />
        </el-form-item>
        <el-form-item label="变更原因" prop="changeReason">
          <el-input v-model="changeForm.changeReason" type="textarea" :rows="3" placeholder="请输入变更原因" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            :file-list="changeForm.attachments"
            :auto-upload="false"
            :on-change="handleChangeFileChange"
            :on-remove="handleChangeFileRemove"
            multiple
          >
            <el-button type="primary">上传附件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitChange" :loading="changeLoading">提交变更</el-button>
      </template>
    </el-dialog>

    <!-- 到期合同列表对话框 -->
    <el-dialog v-model="showExpiringDialog" title="即将到期合同" width="900px">
      <el-table :data="expiringContracts" border stripe>
        <el-table-column prop="contractCode" label="合同编号" width="150" />
        <el-table-column prop="contractName" label="合同名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商" width="150" />
        <el-table-column prop="endDate" label="到期日期" width="110" />
        <el-table-column label="剩余天数" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.daysLeft <= 7 ? 'danger' : row.daysLeft <= 30 ? 'warning' : 'info'">
              {{ row.daysLeft }}天
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="success" link @click="handleRenew(row)">续签</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document, Search, Refresh, Plus, Download, View, Edit, Delete,
  Position, EditPen, Folder, Money, UploadFilled, DocumentCopy
} from '@element-plus/icons-vue'
import request from '@/utils/request'

// 列表数据
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const supplierList = ref([])
const exportLoading = ref(false)

// 查询参数
const queryParams = reactive({
  contractCode: '',
  contractName: '',
  supplierId: null,
  contractType: null,
  contractStatus: null,
  expiryDateRange: null,
  page: 1,
  pageSize: 10
})

// 到期预警
const expiringContracts = ref([])
const showExpiringDialog = ref(false)

// 向导相关
const wizardVisible = ref(false)
const wizardStep = ref(0)
const wizardLoading = ref(false)
const wizardForm1 = ref(null)
const wizardForm2 = ref(null)
const uploadRef = ref(null)

const wizardData = reactive({
  contractName: '',
  contractType: 1,
  supplierId: null,
  contractAmount: 0,
  startDate: '',
  endDate: '',
  signDate: '',
  deliveryAddress: '',
  contactPerson: '',
  paymentMethod: '',
  currency: 'CNY',
  warrantyPeriod: '',
  penaltyRate: 0,
  terms: '',
  specialTerms: '',
  paymentPlan: [
    { nodeName: '首付款', paymentRatio: 30, planDate: '', remark: '' },
    { nodeName: '尾款', paymentRatio: 70, planDate: '', remark: '' }
  ],
  attachments: [],
  remark: ''
})

const wizardRules = {
  contractName: [{ required: true, message: '请输入合同名称', trigger: 'blur' }],
  contractType: [{ required: true, message: '请选择合同类型', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  contractAmount: [{ required: true, message: '请输入合同金额', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  paymentMethod: [{ required: true, message: '请选择付款方式', trigger: 'change' }]
}

// 详情相关
const detailVisible = ref(false)
const detailTab = ref('info')
const detailData = ref({})
const approvalRecords = ref([])
const executionRecords = ref([])
const paymentRecords = ref([])
const changeRecords = ref([])
const attachmentList = ref([])
const statusTimeline = ref([])

// 变更相关
const changeVisible = ref(false)
const changeFormRef = ref(null)
const changeLoading = ref(false)
const changeForm = reactive({
  contractId: null,
  changeType: null,
  changeContent: '',
  beforeValue: '',
  afterValue: '',
  changeReason: '',
  attachments: []
})

const changeRules = {
  changeType: [{ required: true, message: '请选择变更类型', trigger: 'change' }],
  changeContent: [{ required: true, message: '请输入变更内容', trigger: 'blur' }],
  changeReason: [{ required: true, message: '请输入变更原因', trigger: 'blur' }]
}

// 计算属性
const paymentTotalRatio = computed(() => {
  return wizardData.paymentPlan.reduce((sum, item) => sum + (item.paymentRatio || 0), 0)
})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/contract/list', method: 'get', params: queryParams })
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
    const res = await request({ url: '/supplier/list', method: 'get', params: { pageSize: 1000, supplierStatus: 4 } })
    supplierList.value = res.data?.list || []
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

// 获取到期预警
const getExpiringContracts = async () => {
  try {
    const res = await request({ url: '/contract/expiring', method: 'get', params: { days: 60 } })
    expiringContracts.value = res.data || []
  } catch (error) {
    console.error('获取到期预警失败：', error)
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.contractCode = ''
  queryParams.contractName = ''
  queryParams.supplierId = null
  queryParams.contractType = null
  queryParams.contractStatus = null
  queryParams.expiryDateRange = null
  handleQuery()
}

// 排序
const handleSortChange = ({ prop, order }) => {
  queryParams.sortField = prop
  queryParams.sortOrder = order === 'ascending' ? 'asc' : order === 'descending' ? 'desc' : ''
  handleQuery()
}

// 新增合同
const handleAdd = () => {
  wizardStep.value = 0
  Object.assign(wizardData, {
    contractName: '',
    contractType: 1,
    supplierId: null,
    contractAmount: 0,
    startDate: '',
    endDate: '',
    signDate: '',
    deliveryAddress: '',
    contactPerson: '',
    paymentMethod: '',
    currency: 'CNY',
    warrantyPeriod: '',
    penaltyRate: 0,
    terms: '',
    specialTerms: '',
    paymentPlan: [
      { nodeName: '首付款', paymentRatio: 30, planDate: '', remark: '' },
      { nodeName: '尾款', paymentRatio: 70, planDate: '', remark: '' }
    ],
    attachments: [],
    remark: ''
  })
  wizardVisible.value = true
}

// 向导上一步
const wizardPrevStep = () => {
  if (wizardStep.value > 0) {
    wizardStep.value--
  }
}

// 向导下一步
const wizardNextStep = async () => {
  try {
    if (wizardStep.value === 0) {
      await wizardForm1.value?.validate()
    } else if (wizardStep.value === 1) {
      await wizardForm2.value?.validate()
    }
    wizardStep.value++
  } catch (error) {
    console.log('验证失败', error)
  }
}

// 添加付款节点
const addPaymentItem = () => {
  wizardData.paymentPlan.push({
    nodeName: '',
    paymentRatio: 0,
    planDate: '',
    remark: ''
  })
}

// 删除付款节点
const removePaymentItem = (index) => {
  wizardData.paymentPlan.splice(index, 1)
}

// 文件变化
const handleFileChange = (file, fileList) => {
  wizardData.attachments = fileList
}

// 文件移除
const handleFileRemove = (file, fileList) => {
  wizardData.attachments = fileList
}

// 提交向导
const wizardSubmit = async () => {
  if (paymentTotalRatio.value !== 100) {
    ElMessage.warning('付款比例合计必须为100%')
    return
  }
  wizardLoading.value = true
  try {
    await request({ url: '/contract', method: 'post', data: wizardData })
    ElMessage.success('合同创建成功')
    wizardVisible.value = false
    getList()
  } catch (error) {
    console.error('创建失败：', error)
  } finally {
    wizardLoading.value = false
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await request({ url: `/contract/${row.id}`, method: 'get' })
    detailData.value = res.data
    detailTab.value = 'info'
    detailVisible.value = true

    // 获取审批记录
    const approvalRes = await request({ url: `/contract/${row.id}/approval`, method: 'get' })
    approvalRecords.value = approvalRes.data || []

    // 获取执行记录
    const executionRes = await request({ url: `/contract/${row.id}/execution`, method: 'get' })
    executionRecords.value = executionRes.data || []

    // 获取付款计划
    const paymentRes = await request({ url: `/contract/${row.id}/payment`, method: 'get' })
    paymentRecords.value = paymentRes.data || []

    // 获取变更记录
    const changeRes = await request({ url: `/contract/${row.id}/change`, method: 'get' })
    changeRecords.value = changeRes.data || []

    // 获取状态时间线
    const timelineRes = await request({ url: `/contract/${row.id}/timeline`, method: 'get' })
    statusTimeline.value = timelineRes.data || []

    // 获取附件
    const attachRes = await request({ url: `/contract/${row.id}/attachment`, method: 'get' })
    attachmentList.value = attachRes.data || []
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 编辑
const handleEdit = async (row) => {
  // 简单编辑模式
  handleAdd()
  try {
    const res = await request({ url: `/contract/${row.id}`, method: 'get' })
    Object.assign(wizardData, res.data)
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 提交审批
const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm(`确定提交合同【${row.contractName}】进行审批吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await request({ url: `/contract/submit/${row.id}`, method: 'post' })
    ElMessage.success('提交成功')
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 变更申请
const handleChange = (row) => {
  changeForm.contractId = row.id
  changeForm.changeType = null
  changeForm.changeContent = ''
  changeForm.beforeValue = ''
  changeForm.afterValue = ''
  changeForm.changeReason = ''
  changeForm.attachments = []
  changeVisible.value = true
}

// 变更文件变化
const handleChangeFileChange = (file, fileList) => {
  changeForm.attachments = fileList
}

// 变更文件移除
const handleChangeFileRemove = (file, fileList) => {
  changeForm.attachments = fileList
}

// 提交变更
const submitChange = async () => {
  try {
    await changeFormRef.value?.validate()
    changeLoading.value = true
    await request({ url: '/contract/change', method: 'post', data: changeForm })
    ElMessage.success('变更申请提交成功')
    changeVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  } finally {
    changeLoading.value = false
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除合同【${row.contractName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({ url: `/contract/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 导出
const handleExport = async () => {
  exportLoading.value = true
  try {
    const res = await request({
      url: '/contract/export',
      method: 'post',
      data: queryParams,
      responseType: 'blob'
    })
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `合同列表_${new Date().toLocaleDateString()}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
  } finally {
    exportLoading.value = false
  }
}

// 续签
const handleRenew = (row) => {
  ElMessage.info('续签功能开发中')
}

// 下载附件
const handleDownloadFile = (row) => {
  window.open(row.fileUrl)
}

// 删除附件
const handleDeleteFile = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该附件吗？', '提示', { type: 'warning' })
    await request({ url: `/contract/attachment/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    // 刷新附件列表
    const res = await request({ url: `/contract/${detailData.value.id}/attachment`, method: 'get' })
    attachmentList.value = res.data || []
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 工具函数
const formatAmount = (amount) => {
  if (amount == null || amount === '') return '0.00'
  return Number(amount).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const getStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: '', 4: 'success', 5: 'success', 6: 'danger' }
  return types[status] || 'info'
}

const getProgress = (row) => {
  if (!row.contractAmount) return 0
  return Math.round((row.executedAmount || 0) / row.contractAmount * 100)
}

const getProgressColor = (row) => {
  const progress = getProgress(row)
  if (progress < 30) return '#F0C041'
  if (progress < 70) return '#1890FF'
  return '#52C41A'
}

const getProgressText = (row) => {
  return `已执行 ${formatAmount(row.executedAmount)} / ${formatAmount(row.contractAmount)}`
}

const isExpiringSoon = (date) => {
  if (!date) return false
  const days = Math.ceil((new Date(date) - new Date()) / (1000 * 60 * 60 * 24))
  return days <= 60 && days > 0
}

const getDaysLeft = (date) => {
  if (!date) return 0
  return Math.ceil((new Date(date) - new Date()) / (1000 * 60 * 60 * 24))
}

const getApprovalTimelineType = (status) => {
  if (status === 1) return 'success'
  if (status === 0) return 'danger'
  return 'primary'
}

const getApprovalTagType = (status) => {
  if (status === 1) return 'success'
  if (status === 0) return 'danger'
  return 'warning'
}

const getApprovalStatusText = (status) => {
  if (status === 1) return '通过'
  if (status === 0) return '拒绝'
  return '审批中'
}

const getPaymentStatusTagType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success' }
  return types[status] || 'info'
}

const getTimelineType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'primary', 4: 'success', 5: 'success', 6: 'danger' }
  return types[status] || 'info'
}

const getChangeTypeTagType = (type) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'success', 4: 'info' }
  return types[type] || 'info'
}

onMounted(() => {
  getList()
  getSuppliers()
  getExpiringContracts()
})
</script>

<style lang="scss" scoped>
.contract-container {
  animation: fadeIn 0.3s ease;
}

// 到期预警
.expiry-alert {
  margin-bottom: 16px;
  border-radius: 12px;

  .expiry-content {
    font-size: 13px;
  }
}

// 搜索卡片
.search-card {
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  :deep(.el-card__body) {
    padding: 16px 20px;
  }
}

// 内容卡片
.content-card {
  border-radius: 16px;
  border: 1px solid #F0F0F0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.25s ease;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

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

    .card-actions {
      display: flex;
      gap: 12px;
    }
  }
}

// 金额样式
.amount {
  font-weight: 600;
  color: #D4A830;
}

.executed-amount {
  color: #1890FF;
}

.amount-large {
  font-size: 18px;
  font-weight: 700;
  color: #D4A830;
}

// 进度条
.progress-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;

  :deep(.el-progress) {
    line-height: 1;
  }

  .progress-text {
    font-size: 12px;
    color: #7A7A7A;
  }
}

// 文本样式
.text-muted {
  color: #A0A0A0;
}

.text-danger {
  color: #FF4D4F;
}

.ml-2 {
  margin-left: 8px;
}

.ml-4 {
  margin-left: 16px;
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 向导对话框
.wizard-dialog {
  :deep(.el-dialog__body) {
    padding: 20px 24px;
  }
}

.wizard-steps {
  margin-bottom: 24px;

  :deep(.el-step__title) {
    font-size: 14px;
  }

  :deep(.el-step.is-success .el-step__icon) {
    background: #F0C041;
    border-color: #F0C041;
  }
}

.wizard-content {
  min-height: 350px;
}

.step-panel {
  padding: 20px 0;
}

// 付款计划
.payment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;

  .payment-title {
    font-size: 15px;
    font-weight: 600;
    color: #1A1A1A;
  }
}

.payment-table {
  margin-bottom: 16px;
}

.payment-summary {
  padding: 12px 16px;
  background: #F5F5F5;
  border-radius: 8px;
  font-size: 14px;
  color: #4A4A4A;

  strong {
    color: #D4A830;
    font-size: 16px;
    margin: 0 4px;
  }
}

// 详情对话框
.detail-dialog {
  :deep(.el-dialog__body) {
    padding: 0;
  }
}

.detail-desc {
  margin: 16px;
}

// 审批流程
.approval-flow {
  padding: 20px;
  max-height: 500px;
  overflow-y: auto;

  .approval-item {
    .approval-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 4px;

      .approver {
        font-weight: 600;
        color: #1A1A1A;
      }
    }

    .approval-node {
      font-size: 13px;
      color: #7A7A7A;
      margin-bottom: 4px;
    }

    .approval-remark {
      font-size: 13px;
      color: #4A4A4A;
      padding: 8px 12px;
      background: #F5F5F5;
      border-radius: 6px;
      margin-top: 8px;
    }
  }
}

// 履约进度
.execution-progress {
  padding: 20px;

  .progress-summary {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
    margin-bottom: 20px;

    .progress-item {
      text-align: center;
      padding: 16px;
      background: #F5F5F5;
      border-radius: 12px;

      .progress-label {
        font-size: 14px;
        color: #7A7A7A;
        margin-bottom: 8px;
      }

      .progress-value {
        font-size: 24px;
        font-weight: 700;
      }
    }
  }

  .progress-bar-container {
    margin-bottom: 24px;
  }

  .execution-list {
    .list-header {
      margin-bottom: 12px;

      .list-title {
        font-size: 15px;
        font-weight: 600;
        color: #1A1A1A;
      }
    }
  }
}

// 文件图标
.file-icon {
  color: #F0C041;
  margin-right: 8px;
}

// 到期倒计时
.end-date-cell {
  display: flex;
  align-items: center;
  gap: 6px;

  .countdown-tag {
    font-size: 11px;
  }
}

// 状态时间线
.status-timeline {
  padding: 20px;
  max-height: 500px;
  overflow-y: auto;

  .timeline-item {
    .timeline-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 4px;

      .timeline-operator {
        font-size: 13px;
        color: #7A7A7A;
      }
    }

    .timeline-content {
      margin-top: 8px;
      padding: 8px 12px;
      background: #F5F5F5;
      border-radius: 6px;
      font-size: 13px;
      color: #4A4A4A;
    }
  }
}

// 响应式
@media screen and (max-width: 1400px) {
  .payment-summary {
    .progress-summary {
      grid-template-columns: 1fr;
    }
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
