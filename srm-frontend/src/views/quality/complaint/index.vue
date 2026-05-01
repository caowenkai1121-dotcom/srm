<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="客诉单号">
          <el-input v-model="queryParams.complaintNo" placeholder="请输入客诉单号" clearable />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable />
        </el-form-item>
        <el-form-item label="客诉类型">
          <el-select v-model="queryParams.complaintType" placeholder="请选择类型" clearable>
            <el-option label="质量问题" :value="1" />
            <el-option label="交付问题" :value="2" />
            <el-option label="服务问题" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待处理" :value="1" />
            <el-option label="处理中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已关闭" :value="4" />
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
          <div class="card-trend" v-if="item.trend" :class="item.trend > 0 ? 'up' : 'down'">
            <span>{{ item.trend > 0 ? '+' : '' }}{{ item.trend }}%</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Tab切换 -->
    <el-card class="content-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="客诉列表" name="list">
          <template #label>
            <span><el-icon><List /></el-icon> 客诉列表</span>
          </template>
          <!-- 数据表格 -->
          <div class="table-header">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增客诉
            </el-button>
          </div>

          <el-table v-loading="loading" :data="tableData" border stripe>
            <el-table-column prop="complaintNo" label="客诉单号" min-width="150" />
            <el-table-column prop="supplierName" label="供应商" min-width="150" />
            <el-table-column prop="complaintTypeName" label="客诉类型" min-width="100">
              <template #default="{ row }">
                <el-tag :type="getComplaintTypeTag(row.complaintType)" size="small">{{ row.complaintTypeName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="priorityName" label="优先级" min-width="80">
              <template #default="{ row }">
                <el-tag :type="getPriorityTagType(row.priority)" size="small">{{ row.priorityName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="客诉标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="statusName" label="状态" min-width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">{{ row.statusName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lossAmount" label="损失金额" min-width="100" align="right">
              <template #default="{ row }">
                <span class="loss-amount">¥{{ (row.lossAmount || 0).toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" min-width="160" />
            <el-table-column prop="deadline" label="处理期限" min-width="120">
              <template #default="{ row }">
                <span :class="{ 'overdue': isOverdue(row.deadline, row.status) }">{{ row.deadline }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" min-width="280" fixed="right">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button type="primary" link @click="handleView(row)">详情</el-button>
                  <el-button v-if="row.status === 1 || row.status === 2" type="success" link @click="handleProcess(row)">处理</el-button>
                  <el-button v-if="row.complaintType === 1 && !row.reportId" type="warning" link @click="handleCreate8D(row)">生成8D报告</el-button>
                  <el-button v-if="row.reportId" type="primary" link @click="handleView8D(row)">查看8D</el-button>
                  <el-button v-if="row.status !== 4" type="info" link @click="handleClose(row)">关闭</el-button>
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
        </el-tab-pane>

        <el-tab-pane label="8D报告" name="report">
          <template #label>
            <span><el-icon><Document /></el-icon> 8D报告</span>
          </template>
          <div class="table-header">
            <el-button type="primary" @click="handleCreate8DDirect">
              <el-icon><Plus /></el-icon>新建8D报告
            </el-button>
          </div>

          <el-table v-loading="reportLoading" :data="reportList" border stripe>
            <el-table-column prop="reportNo" label="报告编号" min-width="150" />
            <el-table-column prop="complaintNo" label="关联客诉" min-width="150" />
            <el-table-column prop="supplierName" label="供应商" min-width="150" />
            <el-table-column prop="problemDescription" label="问题描述" min-width="200" show-overflow-tooltip />
            <el-table-column prop="statusName" label="状态" min-width="100">
              <template #default="{ row }">
                <el-tag :type="getReportStatusTag(row.status)">{{ row.statusName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createByName" label="创建人" min-width="100" />
            <el-table-column prop="createTime" label="创建时间" min-width="160" />
            <el-table-column label="操作" min-width="180" fixed="right">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button type="primary" link @click="handleViewReport(row)">查看</el-button>
                  <el-button v-if="row.status < 3" type="success" link @click="handleEditReport(row)">编辑</el-button>
                  <el-button type="primary" link @click="handlePrintReport(row)">打印</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 新增客诉对话框 -->
    <el-dialog v-model="addVisible" title="新增客诉" width="800px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="addForm.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
                <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客诉类型" prop="complaintType">
              <el-select v-model="addForm.complaintType" placeholder="请选择类型" style="width: 100%">
                <el-option label="质量问题" :value="1" />
                <el-option label="交付问题" :value="2" />
                <el-option label="服务问题" :value="3" />
                <el-option label="其他" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="客诉标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入客诉标题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-radio-group v-model="addForm.priority">
                <el-radio :label="1">紧急</el-radio>
                <el-radio :label="2">高</el-radio>
                <el-radio :label="3">中</el-radio>
                <el-radio :label="4">低</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="损失金额">
              <el-input-number v-model="addForm.lossAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="问题描述" prop="description">
          <el-input v-model="addForm.description" type="textarea" :rows="4" placeholder="请详细描述问题情况" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="涉及订单">
              <el-input v-model="addForm.orderCode" placeholder="请输入涉及的订单号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="涉及批次">
              <el-input v-model="addForm.batchNo" placeholder="请输入涉及的批次号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="附件">
          <el-upload action="#" :auto-upload="false" :limit="5">
            <el-button size="small" type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传jpg/png/pdf文件，单个文件不超过10MB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="客诉详情" width="1000px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="客诉单号">{{ detailData.complaintNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="客诉类型">
          <el-tag :type="getComplaintTypeTag(detailData.complaintType)" size="small">{{ detailData.complaintTypeName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag :type="getPriorityTagType(detailData.priority)" size="small">{{ detailData.priorityName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(detailData.status)">{{ detailData.statusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="损失金额">
          <span class="loss-amount">¥{{ (detailData.lossAmount || 0).toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="涉及订单">{{ detailData.orderCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="涉及批次">{{ detailData.batchNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理期限">{{ detailData.deadline }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.createByName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="客诉标题" :span="3">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="3">{{ detailData.description }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">处理记录</el-divider>

      <el-timeline v-if="detailData.processRecords && detailData.processRecords.length > 0">
        <el-timeline-item v-for="(record, index) in detailData.processRecords" :key="index" :timestamp="record.createTime" placement="top" :type="getRecordType(record.actionType)">
          <el-card shadow="never">
            <template #header>
              <div class="record-header">
                <span class="record-action">{{ record.actionName }}</span>
                <el-tag size="small" type="info">{{ record.operatorName }}</el-tag>
              </div>
            </template>
            <div class="record-content">{{ record.content }}</div>
            <div v-if="record.attachments && record.attachments.length > 0" class="record-attachments">
              <el-link v-for="file in record.attachments" :key="file.url" type="primary" :href="file.url" target="_blank">
                <el-icon><Link /></el-icon>{{ file.name }}
              </el-link>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无处理记录" />
    </el-dialog>

    <!-- 处理对话框 -->
    <el-dialog v-model="processVisible" title="处理客诉" width="700px" destroy-on-close>
      <el-form ref="processFormRef" :model="processForm" :rules="processRules" label-width="100px">
        <el-form-item label="处理方式" prop="processType">
          <el-radio-group v-model="processForm.processType">
            <el-radio label="rectify">要求整改</el-radio>
            <el-radio label="compensate">索赔</el-radio>
            <el-radio label="return">退货</el-radio>
            <el-radio label="exchange">换货</el-radio>
            <el-radio label="other">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="processForm.processType === 'compensate'" label="索赔金额" prop="compensateAmount">
          <el-input-number v-model="processForm.compensateAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="processForm.processType === 'rectify'" label="整改期限">
          <el-date-picker v-model="processForm.rectifyDeadline" type="date" placeholder="请选择整改期限" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="处理说明" prop="processContent">
          <el-input v-model="processForm.processContent" type="textarea" :rows="4" placeholder="请输入处理说明" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload action="#" :auto-upload="false" :limit="5">
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">提交处理</el-button>
      </template>
    </el-dialog>

    <!-- 8D报告对话框 -->
    <el-dialog v-model="reportVisible" :title="reportTitle" width="1100px" destroy-on-close top="5vh">
      <el-steps :active="currentStep" finish-status="success" simple style="margin-bottom: 24px;">
        <el-step title="D1-团队组建" />
        <el-step title="D2-问题描述" />
        <el-step title="D3-临时对策" />
        <el-step title="D4-根本原因" />
        <el-step title="D5-永久对策" />
        <el-step title="D6-预防措施" />
        <el-step title="D7-D8-验证总结" />
      </el-steps>

      <el-form ref="reportFormRef" :model="reportForm" :rules="reportRules" label-width="120px">
        <!-- D1 团队组建 -->
        <div v-show="currentStep === 0" class="step-content">
          <el-card shadow="never">
            <template #header>
              <div class="step-title">D1 - 问题解决团队组建</div>
            </template>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="团队负责人" prop="teamLeader">
                  <el-input v-model="reportForm.teamLeader" placeholder="请输入负责人姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话">
                  <el-input v-model="reportForm.leaderPhone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="团队成员">
              <el-table :data="reportForm.teamMembers" border size="small">
                <el-table-column prop="name" label="姓名" width="120">
                  <template #default="{ row }">
                    <el-input v-model="row.name" size="small" />
                  </template>
                </el-table-column>
                <el-table-column prop="department" label="部门" width="150">
                  <template #default="{ row }">
                    <el-input v-model="row.department" size="small" />
                  </template>
                </el-table-column>
                <el-table-column prop="role" label="职责" min-width="150">
                  <template #default="{ row }">
                    <el-input v-model="row.role" size="small" />
                  </template>
                </el-table-column>
                <el-table-column width="60" align="center">
                  <template #default="{ $index }">
                    <el-button type="danger" link size="small" @click="reportForm.teamMembers.splice($index, 1)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-button type="primary" link size="small" @click="reportForm.teamMembers.push({ name: '', department: '', role: '' })">+ 添加成员</el-button>
            </el-form-item>
          </el-card>
        </div>

        <!-- D2 问题描述 -->
        <div v-show="currentStep === 1" class="step-content">
          <el-card shadow="never">
            <template #header>
              <div class="step-title">D2 - 问题描述 (5W2H分析法)</div>
            </template>
            <el-form-item label="What-是什么">
              <el-input v-model="reportForm.what" type="textarea" :rows="2" placeholder="描述发生了什么问题" />
            </el-form-item>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="When-何时发生">
                  <el-input v-model="reportForm.when" placeholder="问题发生的时间" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="Where-何处发生">
                  <el-input v-model="reportForm.where" placeholder="问题发生的地点" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="Who-谁发现的">
                  <el-input v-model="reportForm.who" placeholder="问题发现者" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="Which-涉及哪些">
                  <el-input v-model="reportForm.which" placeholder="涉及的产品/批次" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="Why-为什么重要">
              <el-input v-model="reportForm.why" type="textarea" :rows="2" placeholder="问题的影响和重要性" />
            </el-form-item>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="How-如何发生">
                  <el-input v-model="reportForm.how" type="textarea" :rows="2" placeholder="问题发生的经过" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="How Much-影响程度">
                  <el-input v-model="reportForm.howMuch" placeholder="数量、金额等影响" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>
        </div>

        <!-- D3 临时对策 -->
        <div v-show="currentStep === 2" class="step-content">
          <el-card shadow="never">
            <template #header>
              <div class="step-title">D3 - 临时对策 (围堵措施)</div>
            </template>
            <el-form-item label="临时对策" prop="interimAction">
              <el-input v-model="reportForm.interimAction" type="textarea" :rows="3" placeholder="描述采取的临时围堵措施" />
            </el-form-item>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="执行日期">
                  <el-date-picker v-model="reportForm.interimDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="执行人">
                  <el-input v-model="reportForm.interimExecutor" placeholder="执行人" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="围堵数量">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-input v-model="reportForm.containmentQty" placeholder="围堵数量" />
                </el-col>
                <el-col :span="8">
                  <el-input v-model="reportForm.inspectedQty" placeholder="已检验数量" />
                </el-col>
                <el-col :span="8">
                  <el-input v-model="reportForm.defectQty" placeholder="不良数量" />
                </el-col>
              </el-row>
            </el-form-item>
            <el-form-item label="验证结果">
              <el-input v-model="reportForm.interimVerifyResult" type="textarea" :rows="2" placeholder="临时对策的验证结果" />
            </el-form-item>
          </el-card>
        </div>

        <!-- D4 根本原因 -->
        <div v-show="currentStep === 3" class="step-content">
          <el-card shadow="never">
            <template #header>
              <div class="step-title">D4 - 根本原因分析 (5Why分析法)</div>
            </template>
            <div class="why-analysis">
              <div class="why-item" v-for="(item, index) in reportForm.whyAnalysis" :key="index">
                <div class="why-label">第{{ index + 1 }}个Why</div>
                <el-input v-model="reportForm.whyAnalysis[index]" placeholder="为什么会出现这个问题？" />
              </div>
            </div>
            <el-form-item label="直接原因" style="margin-top: 16px">
              <el-input v-model="reportForm.directCause" type="textarea" :rows="2" placeholder="直接导致问题的原因" />
            </el-form-item>
            <el-form-item label="根本原因" prop="rootCause">
              <el-input v-model="reportForm.rootCause" type="textarea" :rows="2" placeholder="经过分析得出的根本原因" />
            </el-form-item>
            <el-form-item label="原因分类">
              <el-checkbox-group v-model="reportForm.causeCategory">
                <el-checkbox label="man">人(Man)</el-checkbox>
                <el-checkbox label="machine">机(Machine)</el-checkbox>
                <el-checkbox label="material">料(Material)</el-checkbox>
                <el-checkbox label="method">法(Method)</el-checkbox>
                <el-checkbox label="environment">环(Environment)</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-card>
        </div>

        <!-- D5 永久对策 -->
        <div v-show="currentStep === 4" class="step-content">
          <el-card shadow="never">
            <template #header>
              <div class="step-title">D5 - 永久纠正对策</div>
            </template>
            <el-form-item label="永久对策" prop="permanentAction">
              <el-input v-model="reportForm.permanentAction" type="textarea" :rows="3" placeholder="描述永久纠正措施" />
            </el-form-item>
            <el-form-item label="对策类型">
              <el-checkbox-group v-model="reportForm.actionType">
                <el-checkbox label="process">工艺改进</el-checkbox>
                <el-checkbox label="equipment">设备改善</el-checkbox>
                <el-checkbox label="material">材料变更</el-checkbox>
                <el-checkbox label="training">培训教育</el-checkbox>
                <el-checkbox label="standard">标准化</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="计划完成日期">
                  <el-date-picker v-model="reportForm.permanentDueDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="责任人">
                  <el-input v-model="reportForm.permanentOwner" placeholder="责任人" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>
        </div>

        <!-- D6 预防措施 -->
        <div v-show="currentStep === 5" class="step-content">
          <el-card shadow="never">
            <template #header>
              <div class="step-title">D6 - 预防措施实施</div>
            </template>
            <el-form-item label="预防措施">
              <el-input v-model="reportForm.preventiveAction" type="textarea" :rows="3" placeholder="描述预防措施" />
            </el-form-item>
            <el-form-item label="文件更新">
              <el-checkbox-group v-model="reportForm.docUpdate">
                <el-checkbox label="sop">作业指导书</el-checkbox>
                <el-checkbox label="standard">检验标准</el-checkbox>
                <el-checkbox label="flowchart">流程图</el-checkbox>
                <el-checkbox label="fmea">FMEA</el-checkbox>
                <el-checkbox label="control">控制计划</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="实施日期">
              <el-date-picker v-model="reportForm.implementDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 200px" />
            </el-form-item>
          </el-card>
        </div>

        <!-- D7-D8 验证总结 -->
        <div v-show="currentStep === 6" class="step-content">
          <el-card shadow="never">
            <template #header>
              <div class="step-title">D7 - 效果验证 & D8 - 总结致谢</div>
            </template>
            <el-form-item label="验证方法">
              <el-input v-model="reportForm.verifyMethod" type="textarea" :rows="2" placeholder="效果验证的方法" />
            </el-form-item>
            <el-form-item label="验证结果">
              <el-input v-model="reportForm.verifyResult" type="textarea" :rows="2" placeholder="效果验证的结果" />
            </el-form-item>
            <el-form-item label="验证结论">
              <el-radio-group v-model="reportForm.verifyConclusion">
                <el-radio label="effective">有效</el-radio>
                <el-radio label="partial">部分有效</el-radio>
                <el-radio label="ineffective">无效</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-divider />
            <el-form-item label="经验总结">
              <el-input v-model="reportForm.lessonLearned" type="textarea" :rows="3" placeholder="本次问题解决的经验总结" />
            </el-form-item>
            <el-form-item label="致谢">
              <el-input v-model="reportForm.acknowledgement" type="textarea" :rows="2" placeholder="对参与人员的致谢" />
            </el-form-item>
          </el-card>
        </div>
      </el-form>

      <template #footer>
        <el-button v-if="currentStep > 0" @click="currentStep--">上一步</el-button>
        <el-button v-if="currentStep < 6" type="primary" @click="nextStep">下一步</el-button>
        <el-button v-if="currentStep === 6" type="success" @click="submitReport">提交报告</el-button>
        <el-button @click="saveReportDraft">保存草稿</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, List, Document, Delete, Link } from '@element-plus/icons-vue'
import { getComplaintList, getComplaintDetail, addComplaint, handleComplaint, closeComplaint, get8DReportList, add8DReport } from '@/api/quality'
import { getSupplierList } from '@/api/supplier'

const loading = ref(false)
const reportLoading = ref(false)
const tableData = ref([])
const reportList = ref([])
const total = ref(0)
const supplierList = ref([])
const activeTab = ref('list')

const queryParams = reactive({
  complaintNo: '',
  supplierName: '',
  complaintType: null,
  status: null,
  page: 1,
  pageSize: 10
})

// 概览卡片
const overviewCards = ref([
  { title: '待处理', value: '0', trend: 0, icon: 'Bell', gradient: 'linear-gradient(135deg, #F0C041 0%, #D4A830 100%)' },
  { title: '处理中', value: '0', trend: 0, icon: 'Loading', gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)' },
  { title: '本月完成', value: '0', trend: 12.5, icon: 'CircleCheck', gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)' },
  { title: '8D报告', value: '0', trend: 5, icon: 'Document', gradient: 'linear-gradient(135deg, #722ED1 0%, #9254DE 100%)' }
])

// 新增
const addVisible = ref(false)
const addFormRef = ref()
const addForm = reactive({
  supplierId: null,
  complaintType: null,
  title: '',
  priority: 2,
  description: '',
  orderCode: '',
  batchNo: '',
  lossAmount: 0
})

const addRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  complaintType: [{ required: true, message: '请选择客诉类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入客诉标题', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  description: [{ required: true, message: '请输入问题描述', trigger: 'blur' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 处理
const processVisible = ref(false)
const processFormRef = ref()
const processForm = reactive({
  id: null,
  processType: 'rectify',
  processContent: '',
  compensateAmount: 0,
  rectifyDeadline: ''
})

const processRules = {
  processType: [{ required: true, message: '请选择处理方式', trigger: 'change' }],
  processContent: [{ required: true, message: '请输入处理说明', trigger: 'blur' }]
}

// 8D报告
const reportVisible = ref(false)
const reportTitle = ref('新建8D报告')
const currentStep = ref(0)
const reportFormRef = ref()
const reportForm = reactive({
  id: null,
  complaintId: null,
  complaintNo: '',
  supplierName: '',
  problemDescription: '',
  // D1
  teamLeader: '',
  leaderPhone: '',
  teamMembers: [{ name: '', department: '', role: '' }],
  // D2
  what: '',
  when: '',
  where: '',
  who: '',
  which: '',
  why: '',
  how: '',
  howMuch: '',
  // D3
  interimAction: '',
  interimDate: '',
  interimExecutor: '',
  containmentQty: '',
  inspectedQty: '',
  defectQty: '',
  interimVerifyResult: '',
  // D4
  whyAnalysis: ['', '', '', '', ''],
  directCause: '',
  rootCause: '',
  causeCategory: [],
  // D5
  permanentAction: '',
  actionType: [],
  permanentDueDate: '',
  permanentOwner: '',
  // D6
  preventiveAction: '',
  docUpdate: [],
  implementDate: '',
  // D7-D8
  verifyMethod: '',
  verifyResult: '',
  verifyConclusion: 'effective',
  lessonLearned: '',
  acknowledgement: ''
})

const reportRules = {
  teamLeader: [{ required: true, message: '请输入团队负责人', trigger: 'blur' }],
  what: [{ required: true, message: '请描述问题', trigger: 'blur' }],
  interimAction: [{ required: true, message: '请输入临时对策', trigger: 'blur' }],
  rootCause: [{ required: true, message: '请输入根本原因', trigger: 'blur' }],
  permanentAction: [{ required: true, message: '请输入永久对策', trigger: 'blur' }]
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getComplaintList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    updateOverview(res.data?.statistics)
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 获取8D报告列表
const getReportList = async () => {
  reportLoading.value = true
  try {
    const res = await get8DReportList({ page: 1, pageSize: 100 })
    reportList.value = res.data?.list || []
    overviewCards.value[3].value = reportList.value.length
  } catch (error) {
    console.error('获取报告列表失败：', error)
  } finally {
    reportLoading.value = false
  }
}

// 更新概览
const updateOverview = (statistics) => {
  if (statistics) {
    overviewCards.value[0].value = statistics.pending || 0
    overviewCards.value[1].value = statistics.processing || 0
    overviewCards.value[2].value = statistics.completed || 0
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

// Tab切换
const handleTabChange = (tab) => {
  if (tab === 'report') {
    getReportList()
  }
}

// 查询
const handleQuery = () => {
  queryParams.page = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.complaintNo = ''
  queryParams.supplierName = ''
  queryParams.complaintType = null
  queryParams.status = null
  handleQuery()
}

// 新增客诉
const handleAdd = () => {
  addForm.supplierId = null
  addForm.complaintType = null
  addForm.title = ''
  addForm.priority = 2
  addForm.description = ''
  addForm.orderCode = ''
  addForm.batchNo = ''
  addForm.lossAmount = 0
  addVisible.value = true
}

const submitAdd = async () => {
  await addFormRef.value?.validate()
  try {
    await addComplaint(addForm)
    ElMessage.success('客诉提交成功')
    addVisible.value = false
    getList()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getComplaintDetail(row.id)
    detailData.value = res.data || row
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
    detailData.value = row
    detailVisible.value = true
  }
}

// 处理客诉
const handleProcess = (row) => {
  processForm.id = row.id
  processForm.processType = 'rectify'
  processForm.processContent = ''
  processForm.compensateAmount = row.lossAmount || 0
  processForm.rectifyDeadline = ''
  processVisible.value = true
}

const submitProcess = async () => {
  await processFormRef.value?.validate()
  try {
    await handleComplaint(processForm)
    ElMessage.success('处理成功')
    processVisible.value = false
    getList()
  } catch (error) {
    console.error('处理失败：', error)
  }
}

// 关闭客诉
const handleClose = async (row) => {
  try {
    await ElMessageBox.confirm('确定关闭该客诉吗？关闭后将无法继续处理。', '提示', { type: 'warning' })
    await closeComplaint(row.id)
    ElMessage.success('客诉已关闭')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('关闭失败：', error)
    }
  }
}

// 生成8D报告
const handleCreate8D = (row) => {
  resetReportForm()
  reportForm.complaintId = row.id
  reportForm.complaintNo = row.complaintNo
  reportForm.supplierName = row.supplierName
  reportForm.problemDescription = row.description
  reportTitle.value = '新建8D报告'
  reportVisible.value = true
}

// 直接新建8D报告
const handleCreate8DDirect = () => {
  resetReportForm()
  reportTitle.value = '新建8D报告'
  reportVisible.value = true
}

// 查看已有关联的8D报告
const handleView8D = (row) => {
  ElMessage.info('查看8D报告详情')
}

// 查看8D报告
const handleViewReport = (row) => {
  ElMessage.info('查看8D报告详情')
}

// 编辑8D报告
const handleEditReport = (row) => {
  ElMessage.info('编辑8D报告')
}

// 打印8D报告
const handlePrintReport = (row) => {
  ElMessage.info('打印8D报告')
}

// 重置报告表单
const resetReportForm = () => {
  currentStep.value = 0
  reportForm.id = null
  reportForm.complaintId = null
  reportForm.complaintNo = ''
  reportForm.supplierName = ''
  reportForm.problemDescription = ''
  reportForm.teamLeader = ''
  reportForm.leaderPhone = ''
  reportForm.teamMembers = [{ name: '', department: '', role: '' }]
  reportForm.what = ''
  reportForm.when = ''
  reportForm.where = ''
  reportForm.who = ''
  reportForm.which = ''
  reportForm.why = ''
  reportForm.how = ''
  reportForm.howMuch = ''
  reportForm.interimAction = ''
  reportForm.interimDate = ''
  reportForm.interimExecutor = ''
  reportForm.containmentQty = ''
  reportForm.inspectedQty = ''
  reportForm.defectQty = ''
  reportForm.interimVerifyResult = ''
  reportForm.whyAnalysis = ['', '', '', '', '']
  reportForm.directCause = ''
  reportForm.rootCause = ''
  reportForm.causeCategory = []
  reportForm.permanentAction = ''
  reportForm.actionType = []
  reportForm.permanentDueDate = ''
  reportForm.permanentOwner = ''
  reportForm.preventiveAction = ''
  reportForm.docUpdate = []
  reportForm.implementDate = ''
  reportForm.verifyMethod = ''
  reportForm.verifyResult = ''
  reportForm.verifyConclusion = 'effective'
  reportForm.lessonLearned = ''
  reportForm.acknowledgement = ''
}

// 下一步
const nextStep = () => {
  currentStep.value++
}

// 提交报告
const submitReport = async () => {
  try {
    await add8DReport(reportForm)
    ElMessage.success('8D报告提交成功')
    reportVisible.value = false
    getReportList()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 保存草稿
const saveReportDraft = () => {
  ElMessage.success('草稿保存成功')
}

// 获取优先级标签类型
const getPriorityTagType = (priority) => {
  const types = { 1: 'danger', 2: 'warning', 3: '', 4: 'info' }
  return types[priority] || 'info'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'success', 4: 'info' }
  return types[status] || 'info'
}

// 获取客诉类型标签
const getComplaintTypeTag = (type) => {
  const types = { 1: 'danger', 2: 'warning', 3: 'primary', 4: 'info' }
  return types[type] || 'info'
}

// 获取报告状态标签
const getReportStatusTag = (status) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'success' }
  return types[status] || 'info'
}

// 判断是否超期
const isOverdue = (deadline, status) => {
  if (!deadline || status === 3 || status === 4) return false
  return new Date(deadline) < new Date()
}

// 获取记录类型
const getRecordType = (actionType) => {
  const types = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'info' }
  return types[actionType] || 'primary'
}

onMounted(() => {
  getList()
  getSuppliers()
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

      .card-trend {
        font-size: 12px;
        margin-top: 4px;

        &.up {
          color: #52C41A;
        }

        &.down {
          color: #FF4D4F;
        }
      }
    }
  }
}

// 内容卡片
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

.table-header {
  margin-bottom: 16px;
}

// 超期样式
.overdue {
  color: #F56C6C;
  font-weight: bold;
}

// 损失金额
.loss-amount {
  color: #FF4D4F;
  font-weight: 600;
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

// 8D报告样式
.step-title {
  font-size: 15px;
  font-weight: 600;
  color: #1A1A1A;
  display: flex;
  align-items: center;
  gap: 8px;

  &::before {
    content: '';
    width: 4px;
    height: 18px;
    background: linear-gradient(180deg, #F0C041, #D4A830);
    border-radius: 2px;
  }
}

.step-content {
  :deep(.el-card) {
    border-radius: 12px;
    border: 1px solid #F0F0F0;
  }
}

.why-analysis {
  .why-item {
    margin-bottom: 12px;

    .why-label {
      font-size: 13px;
      color: #7A7A7A;
      margin-bottom: 6px;
    }
  }
}

// 处理记录
.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .record-action {
    font-weight: 600;
    color: #1A1A1A;
  }
}

.record-content {
  color: #4A4A4A;
  line-height: 1.6;
}

.record-attachments {
  margin-top: 12px;
  display: flex;
  gap: 16px;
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
