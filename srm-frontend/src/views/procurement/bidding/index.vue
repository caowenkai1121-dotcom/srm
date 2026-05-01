<template>
  <div class="bidding-container">
    <!-- 统计概览卡片 -->
    <div class="overview-section">
      <div class="overview-card" v-for="item in overviewCards" :key="item.title">
        <div class="card-icon" :style="{ background: item.gradient }">
          <el-icon :size="26"><component :is="item.icon" /></el-icon>
        </div>
        <div class="card-content">
          <div class="card-title">{{ item.title }}</div>
          <div class="card-value">{{ item.value }}</div>
          <div class="card-trend" :class="item.trend > 0 ? 'up' : 'down'" v-if="item.trend !== 0">
            <el-icon><component :is="item.trend > 0 ? 'Top' : 'Bottom'" /></el-icon>
            <span>{{ Math.abs(item.trend) }}%</span>
            <span class="trend-text">较上月</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="项目编号">
          <el-input v-model="queryParams.projectCode" placeholder="请输入项目编号" clearable />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="招标类型">
          <el-select v-model="queryParams.bidType" placeholder="请选择类型" clearable style="width: 140px">
            <el-option label="公开招标" :value="1" />
            <el-option label="邀请招标" :value="2" />
            <el-option label="线上定价" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="采购类型">
          <el-select v-model="queryParams.procurementType" placeholder="请选择" clearable style="width: 140px">
            <el-option label="物资采购" :value="1" />
            <el-option label="工程采购" :value="2" />
            <el-option label="服务采购" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目状态">
          <el-select v-model="queryParams.projectStatus" placeholder="请选择状态" clearable style="width: 140px">
            <el-option label="草稿" :value="1" />
            <el-option label="发布中" :value="2" />
            <el-option label="开标中" :value="3" />
            <el-option label="评标中" :value="4" />
            <el-option label="已定标" :value="5" />
            <el-option label="已流标" :value="6" />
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
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>招标项目列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增招标
            </el-button>
            <el-button @click="handleTemplate">
              <el-icon><Document /></el-icon>
              招标模板
            </el-button>
            <el-button @click="handleImport">
              <el-icon><Upload /></el-icon>
              批量导入
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="projectCode" label="项目编号" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.projectCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="bidTypeName" label="招标类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getBidTypeTagType(row.bidType)" effect="light">{{ row.bidTypeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="procurementTypeName" label="采购类型" min-width="100" />
        <el-table-column prop="budgetAmount" label="预算金额" min-width="130" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ formatAmount(row.budgetAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bidEndTime" label="截止时间" min-width="160">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isExpired(row.bidEndTime) }">
              {{ formatDateTime(row.bidEndTime) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="submittedSupplierCount" label="投标数" min-width="90" align="center">
          <template #default="{ row }">
            <el-badge :value="row.submittedSupplierCount || 0" :type="row.submittedSupplierCount > 0 ? 'primary' : 'info'" />
          </template>
        </el-table-column>
        <el-table-column prop="projectStatusName" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.projectStatus)" effect="dark">
              {{ row.projectStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" min-width="280" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" link @click="handleView(row)">
                <el-icon><View /></el-icon>查看
              </el-button>
              <el-button v-if="row.projectStatus >= 2" type="primary" link @click="handleViewRecords(row)">
                <el-icon><Document /></el-icon>投标记录
              </el-button>
              <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, row)">
                <el-button type="primary" link>
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-if="row.projectStatus === 1" command="edit">
                      <el-icon><Edit /></el-icon>编辑
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus === 1" command="publish" divided>
                      <el-icon><Promotion /></el-icon>发布
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus === 2" command="revoke">
                      <el-icon><RefreshLeft /></el-icon>撤销
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus === 2" command="open">
                      <el-icon><Unlock /></el-icon>开标
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus >= 3 && row.projectStatus < 5" command="evaluation" divided>
                      <el-icon><EditPen /></el-icon>评标
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus >= 3 && row.projectStatus < 5" command="award">
                      <el-icon><Trophy /></el-icon>定标
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus === 5 && !row.contractId" command="contract" divided>
                      <el-icon><Tickets /></el-icon>创建合同
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus === 5 && row.contractId && !row.orderId" command="order">
                      <el-icon><ShoppingCart /></el-icon>创建订单
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus === 5" command="awardDetail">
                      <el-icon><Medal /></el-icon>定标详情
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.projectStatus === 1" command="delete" divided>
                      <el-icon><Delete /></el-icon>删除
                    </el-dropdown-item>
                    <el-dropdown-item command="clone">
                      <el-icon><CopyDocument /></el-icon>克隆
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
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

    <!-- 招标创建向导对话框 -->
    <el-dialog v-model="wizardVisible" title="创建招标项目" width="1100px" destroy-on-close class="wizard-dialog">
      <el-steps :active="wizardStep" finish-status="success" align-center>
        <el-step title="基本信息" description="项目基本信息" />
        <el-step title="物料明细" description="添加采购物料" />
        <el-step title="供应商邀请" description="选择邀请供应商" />
        <el-step title="评标设置" description="配置评标规则" />
        <el-step title="确认提交" description="核对并提交" />
      </el-steps>

      <div class="wizard-content">
        <!-- 步骤1: 基本信息 -->
        <div v-show="wizardStep === 0" class="step-panel">
          <el-form ref="basicFormRef" :model="wizardData" :rules="basicRules" label-width="120px">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="项目名称" prop="projectName">
                  <el-input v-model="wizardData.projectName" placeholder="请输入项目名称" maxlength="100" show-word-limit />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="招标类型" prop="bidType">
                  <el-radio-group v-model="wizardData.bidType">
                    <el-radio-button :value="1">公开招标</el-radio-button>
                    <el-radio-button :value="2">邀请招标</el-radio-button>
                    <el-radio-button :value="3">线上定价</el-radio-button>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="采购类型" prop="procurementType">
                  <el-select v-model="wizardData.procurementType" placeholder="请选择采购类型" style="width: 100%">
                    <el-option label="物资采购" :value="1" />
                    <el-option label="工程采购" :value="2" />
                    <el-option label="服务采购" :value="3" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="评标方法" prop="evaluationMethod">
                  <el-select v-model="wizardData.evaluationMethod" placeholder="请选择评标方法" style="width: 100%">
                    <el-option label="综合评分法" :value="1" />
                    <el-option label="最低价中标法" :value="2" />
                    <el-option label="性价比法" :value="3" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="预算金额" prop="budgetAmount">
                  <el-input-number v-model="wizardData.budgetAmount" :min="0" :precision="2" controls-position="right" style="width: 100%">
                    <template #prefix>¥</template>
                  </el-input-number>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="品类">
                  <el-cascader
                    v-model="wizardData.categoryId"
                    :options="categoryTree"
                    :props="{ value: 'id', label: 'categoryName', checkStrictly: true }"
                    placeholder="请选择品类"
                    clearable
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="8">
                <el-form-item label="开始时间" prop="bidStartTime">
                  <el-date-picker
                    v-model="wizardData.bidStartTime"
                    type="datetime"
                    placeholder="请选择开始时间"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="截止时间" prop="bidEndTime">
                  <el-date-picker
                    v-model="wizardData.bidEndTime"
                    type="datetime"
                    placeholder="请选择截止时间"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="开标时间">
                  <el-date-picker
                    v-model="wizardData.openBidTime"
                    type="datetime"
                    placeholder="请选择开标时间"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="联系人">
                  <el-input v-model="wizardData.contactPerson" placeholder="请输入联系人" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话">
                  <el-input v-model="wizardData.contactPhone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="交货地址">
              <el-input v-model="wizardData.deliveryAddress" placeholder="请输入交货地址" />
            </el-form-item>
            <el-form-item label="保证金设置">
              <el-switch v-model="wizardData.bondRequired" :active-value="1" :inactive-value="0" active-text="需要保证金" />
              <el-input-number v-if="wizardData.bondRequired" v-model="wizardData.bondAmount" :min="0" :precision="2" style="width: 200px; margin-left: 16px" />
            </el-form-item>
            <el-form-item label="付款条件">
              <el-input v-model="wizardData.paymentTerms" type="textarea" :rows="2" placeholder="请输入付款条件" />
            </el-form-item>
            <el-form-item label="项目描述">
              <el-input v-model="wizardData.description" type="textarea" :rows="3" placeholder="请输入项目描述" />
            </el-form-item>
            <el-form-item label="技术要求">
              <el-input v-model="wizardData.requirements" type="textarea" :rows="3" placeholder="请输入技术要求" />
            </el-form-item>
          </el-form>
        </div>

        <!-- 步骤2: 物料明细 -->
        <div v-show="wizardStep === 1" class="step-panel">
          <div class="panel-toolbar">
            <el-button type="primary" @click="addItem">
              <el-icon><Plus /></el-icon>添加物料
            </el-button>
            <el-button @click="importItems">
              <el-icon><Upload /></el-icon>批量导入
            </el-button>
            <el-button @click="downloadTemplate">
              <el-icon><Download /></el-icon>下载模板
            </el-button>
          </div>
          <el-table :data="wizardData.items" border max-height="400">
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="materialCode" label="物料编码" min-width="130">
              <template #default="{ row }">
                <el-input v-model="row.materialCode" placeholder="物料编码" />
              </template>
            </el-table-column>
            <el-table-column prop="materialName" label="物料名称" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.materialName" placeholder="物料名称" />
              </template>
            </el-table-column>
            <el-table-column prop="specification" label="规格型号" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.specification" placeholder="规格型号" />
              </template>
            </el-table-column>
            <el-table-column prop="unit" label="单位" min-width="80">
              <template #default="{ row }">
                <el-select v-model="row.unit" placeholder="单位" style="width: 100%">
                  <el-option label="件" value="件" />
                  <el-option label="个" value="个" />
                  <el-option label="套" value="套" />
                  <el-option label="台" value="台" />
                  <el-option label="吨" value="吨" />
                  <el-option label="千克" value="千克" />
                  <el-option label="米" value="米" />
                  <el-option label="箱" value="箱" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" min-width="100">
              <template #default="{ row }">
                <el-input-number v-model="row.quantity" :min="0" :precision="2" controls-position="right" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column prop="referencePrice" label="参考单价" min-width="120">
              <template #default="{ row }">
                <el-input-number v-model="row.referencePrice" :min="0" :precision="2" controls-position="right" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column prop="deliveryDate" label="交货日期" min-width="150">
              <template #default="{ row }">
                <el-date-picker v-model="row.deliveryDate" type="date" placeholder="交货日期" value-format="YYYY-MM-DD" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ $index }">
                <el-button type="danger" link @click="removeItem($index)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="items-summary" v-if="wizardData.items.length > 0">
            <span>共 <b>{{ wizardData.items.length }}</b> 项物料</span>
            <span>预估总金额：<b class="text-warning">¥{{ formatAmount(calculateItemsTotal()) }}</b></span>
          </div>
        </div>

        <!-- 步骤3: 邀请供应商 -->
        <div v-show="wizardStep === 2" class="step-panel">
          <el-alert v-if="wizardData.bidType !== 2" type="info" :closable="false" style="margin-bottom: 16px">
            公开招标和线上定价项目无需邀请供应商，供应商可直接报名参与
          </el-alert>
          <template v-if="wizardData.bidType === 2">
            <div class="panel-toolbar">
              <el-button type="primary" @click="selectSuppliers">
                <el-icon><Plus /></el-icon>选择供应商
              </el-button>
              <el-button @click="batchAddSuppliers">
                <el-icon><Upload /></el-icon>批量添加
              </el-button>
            </div>
            <el-table :data="wizardData.inviteSuppliers" border max-height="400">
              <el-table-column type="index" label="序号" width="60" />
              <el-table-column prop="supplierCode" label="供应商编码" min-width="120" />
              <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
              <el-table-column prop="categoryName" label="主营品类" min-width="150" />
              <el-table-column prop="performanceLevel" label="绩效等级" min-width="100">
                <template #default="{ row }">
                  <el-tag :type="getLevelTagType(row.performanceLevel)" size="small">
                    {{ getLevelName(row.performanceLevel) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="contactPerson" label="联系人" min-width="100" />
              <el-table-column prop="contactPhone" label="联系电话" min-width="120" />
              <el-table-column label="操作" width="80" fixed="right">
                <template #default="{ $index }">
                  <el-button type="danger" link @click="removeSupplier($index)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="items-summary" v-if="wizardData.inviteSuppliers.length > 0">
              <span>已邀请 <b>{{ wizardData.inviteSuppliers.length }}</b> 家供应商</span>
            </div>
          </template>
        </div>

        <!-- 步骤4: 评标设置 -->
        <div v-show="wizardStep === 3" class="step-panel">
          <el-form label-width="100px">
            <el-form-item label="评标委员会">
              <el-button type="primary" @click="addEvaluator">
                <el-icon><Plus /></el-icon>添加评委
              </el-button>
            </el-form-item>
          </el-form>
          <el-table :data="wizardData.evaluators" border max-height="200">
            <el-table-column prop="userName" label="评委姓名" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.userName" placeholder="评委姓名" />
              </template>
            </el-table-column>
            <el-table-column prop="department" label="所属部门" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.department" placeholder="所属部门" />
              </template>
            </el-table-column>
            <el-table-column prop="roleType" label="评委角色" min-width="120">
              <template #default="{ row }">
                <el-select v-model="row.roleType" placeholder="评委角色" style="width: 100%">
                  <el-option label="普通评委" :value="1" />
                  <el-option label="组长" :value="2" />
                  <el-option label="监督员" :value="3" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="expertise" label="专业领域" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.expertise" placeholder="专业领域" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ $index }">
                <el-button type="danger" link @click="removeEvaluator($index)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-divider content-position="left">评标标准</el-divider>
          <div class="panel-toolbar">
            <el-button type="primary" @click="addCriteria">
              <el-icon><Plus /></el-icon>添加评审项
            </el-button>
            <el-button @click="loadDefaultCriteria">
              <el-icon><Document /></el-icon>加载默认标准
            </el-button>
          </div>
          <el-table :data="wizardData.criteria" border max-height="300">
            <el-table-column prop="criteriaType" label="评审类型" min-width="120">
              <template #default="{ row }">
                <el-select v-model="row.criteriaType" placeholder="评审类型" style="width: 100%">
                  <el-option label="技术评审" :value="1" />
                  <el-option label="商务评审" :value="2" />
                  <el-option label="价格评审" :value="3" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="criteriaName" label="评审项名称" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.criteriaName" placeholder="评审项名称" />
              </template>
            </el-table-column>
            <el-table-column prop="criteriaDesc" label="评审项说明" min-width="180">
              <template #default="{ row }">
                <el-input v-model="row.criteriaDesc" placeholder="评审项说明" />
              </template>
            </el-table-column>
            <el-table-column prop="maxScore" label="满分分值" min-width="100">
              <template #default="{ row }">
                <el-input-number v-model="row.maxScore" :min="0" :max="100" controls-position="right" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column prop="weight" label="权重(%)" min-width="100">
              <template #default="{ row }">
                <el-input-number v-model="row.weight" :min="0" :max="100" controls-position="right" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column prop="scoringMethod" label="评分方式" min-width="120">
              <template #default="{ row }">
                <el-select v-model="row.scoringMethod" placeholder="评分方式" style="width: 100%">
                  <el-option label="手动打分" :value="1" />
                  <el-option label="公式计算" :value="2" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ $index }">
                <el-button type="danger" link @click="removeCriteria($index)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="items-summary" v-if="wizardData.criteria.length > 0">
            <span>权重合计：<b :class="criteriaWeightTotal === 100 ? 'text-success' : 'text-danger'">{{ criteriaWeightTotal }}%</b></span>
          </div>
        </div>

        <!-- 步骤5: 确认提交 -->
        <div v-show="wizardStep === 4" class="step-panel">
          <el-descriptions title="基本信息" :column="3" border>
            <el-descriptions-item label="项目名称">{{ wizardData.projectName }}</el-descriptions-item>
            <el-descriptions-item label="招标类型">{{ getBidTypeName(wizardData.bidType) }}</el-descriptions-item>
            <el-descriptions-item label="采购类型">{{ getProcurementTypeName(wizardData.procurementType) }}</el-descriptions-item>
            <el-descriptions-item label="评标方法">{{ getEvaluationMethodName(wizardData.evaluationMethod) }}</el-descriptions-item>
            <el-descriptions-item label="预算金额">
              <span class="text-warning">¥{{ formatAmount(wizardData.budgetAmount) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="保证金">
              {{ wizardData.bondRequired ? '¥' + formatAmount(wizardData.bondAmount) : '不需要' }}
            </el-descriptions-item>
            <el-descriptions-item label="开始时间">{{ wizardData.bidStartTime }}</el-descriptions-item>
            <el-descriptions-item label="截止时间">{{ wizardData.bidEndTime }}</el-descriptions-item>
            <el-descriptions-item label="开标时间">{{ wizardData.openBidTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系人">{{ wizardData.contactPerson || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ wizardData.contactPhone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="交货地址">{{ wizardData.deliveryAddress || '-' }}</el-descriptions-item>
          </el-descriptions>

          <el-divider content-position="left">物料明细（{{ wizardData.items.length }}项）</el-divider>
          <el-table :data="wizardData.items" border size="small" max-height="200">
            <el-table-column prop="materialCode" label="物料编码" min-width="120" />
            <el-table-column prop="materialName" label="物料名称" min-width="150" />
            <el-table-column prop="specification" label="规格型号" min-width="100" />
            <el-table-column prop="unit" label="单位" width="60" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="referencePrice" label="参考单价" width="100">
              <template #default="{ row }">¥{{ formatAmount(row.referencePrice) }}</template>
            </el-table-column>
            <el-table-column prop="deliveryDate" label="交货日期" width="110" />
          </el-table>
          <div class="summary-row">
            <span>预估总金额：<b class="text-warning">¥{{ formatAmount(calculateItemsTotal()) }}</b></span>
          </div>

          <template v-if="wizardData.bidType === 2">
            <el-divider content-position="left">邀请供应商（{{ wizardData.inviteSuppliers.length }}家）</el-divider>
            <el-table :data="wizardData.inviteSuppliers" border size="small" max-height="150">
              <el-table-column prop="supplierCode" label="供应商编码" min-width="120" />
              <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
              <el-table-column prop="categoryName" label="主营品类" min-width="120" />
              <el-table-column prop="performanceLevel" label="绩效等级" width="100" />
            </el-table>
          </template>

          <el-divider content-position="left">评标设置</el-divider>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-statistic title="评委人数" :value="wizardData.evaluators.length" suffix="人" />
            </el-col>
            <el-col :span="12">
              <el-statistic title="评审项数" :value="wizardData.criteria.length" suffix="项" />
            </el-col>
          </el-row>
        </div>
      </div>

      <template #footer>
        <div class="wizard-footer">
          <el-button v-if="wizardStep > 0" @click="wizardStep--">
            <el-icon><ArrowLeft /></el-icon>上一步
          </el-button>
          <el-button v-if="wizardStep < 4" type="primary" @click="nextStep">
            下一步<el-icon><ArrowRight /></el-icon>
          </el-button>
          <el-button v-if="wizardStep === 4" type="success" @click="submitWizard" :loading="submitLoading">
            <el-icon><Check /></el-icon>提交招标
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="招标项目详情" width="1000px" destroy-on-close>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="项目编号">{{ detailData.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ detailData.projectName }}</el-descriptions-item>
        <el-descriptions-item label="招标类型">{{ detailData.bidTypeName }}</el-descriptions-item>
        <el-descriptions-item label="采购类型">{{ detailData.procurementTypeName }}</el-descriptions-item>
        <el-descriptions-item label="评标方法">{{ detailData.evaluationMethodName }}</el-descriptions-item>
        <el-descriptions-item label="预算金额">
          <span class="text-warning">¥{{ formatAmount(detailData.budgetAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(detailData.bidStartTime) }}</el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ formatDateTime(detailData.bidEndTime) }}</el-descriptions-item>
        <el-descriptions-item label="开标时间">{{ formatDateTime(detailData.openBidTime) }}</el-descriptions-item>
        <el-descriptions-item label="投标数量">
          <el-tag type="primary">{{ detailData.submittedSupplierCount || 0 }}家</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="项目状态">
          <el-tag :type="getStatusTagType(detailData.projectStatus)">{{ detailData.projectStatusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detailData.contactPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="交货地址">{{ detailData.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="3">{{ detailData.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="技术要求" :span="3">{{ detailData.requirements || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 物料明细 -->
      <el-divider content-position="left">物料明细</el-divider>
      <el-table :data="detailData.items" border size="small">
        <el-table-column prop="itemCode" label="物料编码" width="120" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="estimatedPrice" label="预估单价" width="100">
          <template #default="{ row }">¥{{ formatAmount(row.estimatedPrice) }}</template>
        </el-table-column>
        <el-table-column prop="estimatedAmount" label="预估金额" width="100">
          <template #default="{ row }">¥{{ formatAmount(row.estimatedAmount) }}</template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" width="110" />
      </el-table>

      <!-- 邀请供应商 -->
      <template v-if="detailData.inviteSuppliers && detailData.inviteSuppliers.length > 0">
        <el-divider content-position="left">邀请供应商</el-divider>
        <el-table :data="detailData.inviteSuppliers" border size="small">
          <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
          <el-table-column prop="inviteStatusName" label="邀请状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getInviteStatusTagType(row.inviteStatus)">{{ row.inviteStatusName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="isBid" label="是否投标" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isBid ? 'success' : 'info'">{{ row.isBid ? '已投标' : '未投标' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="inviteTime" label="邀请时间" width="160" />
        </el-table>
      </template>
    </el-dialog>

    <!-- 定标对话框 -->
    <el-dialog v-model="awardVisible" title="定标" width="900px" destroy-on-close>
      <el-form :model="awardForm" label-width="100px">
        <el-form-item label="中标供应商" required>
          <el-select v-model="awardForm.supplierId" placeholder="请选择中标供应商" style="width: 100%">
            <el-option
              v-for="item in bidRecordList"
              :key="item.supplierId"
              :label="`${item.supplierName} - ¥${formatAmount(item.bidAmount)}`"
              :value="item.supplierId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="中标金额">
          <el-input-number v-model="awardForm.awardAmount" :min="0" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="定标理由">
          <el-input v-model="awardForm.awardReason" type="textarea" :rows="2" placeholder="请输入定标理由" />
        </el-form-item>
        <el-form-item label="投标记录">
          <el-table :data="bidRecordList" border size="small" max-height="300">
            <el-table-column prop="supplierName" label="供应商" width="150" />
            <el-table-column prop="bidAmount" label="投标金额" width="120">
              <template #default="{ row }">¥{{ formatAmount(row.bidAmount) }}</template>
            </el-table-column>
            <el-table-column prop="bidTime" label="投标时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.bidTime) }}</template>
            </el-table-column>
            <el-table-column prop="bidStatusName" label="状态" width="100" />
            <el-table-column prop="totalScore" label="综合得分" width="100">
              <template #default="{ row }">
                <span v-if="row.totalScore">{{ row.totalScore.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="ranking" label="排名" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.ranking === 1" type="danger" effect="dark">{{ row.ranking }}</el-tag>
                <el-tag v-else-if="row.ranking === 2" type="warning" effect="dark">{{ row.ranking }}</el-tag>
                <el-tag v-else-if="row.ranking === 3" type="success" effect="dark">{{ row.ranking }}</el-tag>
                <span v-else>{{ row.ranking }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="awardVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAward">确定定标</el-button>
      </template>
    </el-dialog>

    <!-- 投标记录对话框 -->
    <el-dialog v-model="recordsVisible" title="投标记录" width="900px" destroy-on-close>
      <el-table :data="bidRecordList" border stripe>
        <el-table-column prop="supplierName" label="供应商" width="150" />
        <el-table-column prop="bidAmount" label="投标金额" width="120">
          <template #default="{ row }">¥{{ formatAmount(row.bidAmount) }}</template>
        </el-table-column>
        <el-table-column prop="bidTime" label="投标时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.bidTime) }}</template>
        </el-table-column>
        <el-table-column prop="bidStatusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getBidStatusTagType(row.bidStatus)">{{ row.bidStatusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="综合得分" width="100">
          <template #default="{ row }">
            <span v-if="row.totalScore">{{ row.totalScore.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ranking" label="排名" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.ranking === 1" type="danger" effect="dark">{{ row.ranking }}</el-tag>
            <el-tag v-else-if="row.ranking === 2" type="warning" effect="dark">{{ row.ranking }}</el-tag>
            <el-tag v-else-if="row.ranking === 3" type="success" effect="dark">{{ row.ranking }}</el-tag>
            <span v-else>{{ row.ranking }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewTenderDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 供应商选择对话框 -->
    <el-dialog v-model="supplierSelectVisible" title="选择供应商" width="900px" destroy-on-close>
      <div class="supplier-search">
        <el-input v-model="supplierSearchKey" placeholder="搜索供应商名称或编码" clearable style="width: 300px">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="supplierLevelFilter" placeholder="绩效等级" clearable style="width: 120px; margin-left: 12px">
          <el-option label="战略" :value="1" />
          <el-option label="核心" :value="2" />
          <el-option label="一般" :value="3" />
          <el-option label="受限" :value="4" />
        </el-select>
      </div>
      <el-table
        ref="supplierTableRef"
        :data="filteredSuppliers"
        border
        @selection-change="handleSupplierSelection"
        max-height="400"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="supplierCode" label="供应商编码" min-width="120" />
        <el-table-column prop="supplierName" label="供应商名称" min-width="180" />
        <el-table-column prop="categoryName" label="主营品类" min-width="150" />
        <el-table-column prop="performanceLevel" label="绩效等级" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.performanceLevel)" size="small">
              {{ getLevelName(row.performanceLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" min-width="100" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="120" />
      </el-table>
      <template #footer>
        <el-button @click="supplierSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSupplierSelection">
          确定（已选 {{ tempSelectedSuppliers.length }} 家）
        </el-button>
      </template>
    </el-dialog>

    <!-- 导入物料对话框 -->
    <el-dialog v-model="importVisible" title="批量导入物料" width="600px" destroy-on-close>
      <el-upload
        ref="uploadRef"
        drag
        action="#"
        :auto-upload="false"
        :limit="1"
        accept=".xlsx,.xls"
        @change="handleFileChange"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          拖拽文件到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            只能上传 xlsx/xls 文件，请先下载模板
          </div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="downloadTemplate">
          <el-icon><Download /></el-icon>下载模板
        </el-button>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmImport">确认导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import * as echarts from 'echarts'
import {
  getBidProjectList, getBidProjectDetail, addBidProject, updateBidProject, deleteBidProject,
  publishBidProject, revokeBidProject, cloneBidProject, openBidProject, awardBidProject,
  getBidRecords, getInviteSuppliers, addInviteSuppliers, createContractFromProject, createOrderFromProject
} from '@/api/bidding'
import { getSupplierList } from '@/api/supplier'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryTree = ref([])

const queryParams = reactive({
  projectCode: '',
  projectName: '',
  bidType: null,
  procurementType: null,
  projectStatus: null,
  page: 1,
  pageSize: 10
})

// 概览卡片数据
const overviewCards = reactive([
  {
    title: '进行中项目',
    value: '0',
    icon: 'Document',
    gradient: 'linear-gradient(135deg, #F0C041 0%, #D4A830 100%)',
    trend: 5.2
  },
  {
    title: '待开标',
    value: '0',
    icon: 'Unlock',
    gradient: 'linear-gradient(135deg, #1890FF 0%, #40A9FF 100%)',
    trend: -2.1
  },
  {
    title: '待评标',
    value: '0',
    icon: 'EditPen',
    gradient: 'linear-gradient(135deg, #52C41A 0%, #73D13D 100%)',
    trend: 1.8
  },
  {
    title: '本月定标',
    value: '0',
    icon: 'Trophy',
    gradient: 'linear-gradient(135deg, #722ED1 0%, #9254DE 100%)',
    trend: 12.5
  }
])

// 向导相关
const wizardVisible = ref(false)
const wizardStep = ref(0)
const basicFormRef = ref(null)
const wizardData = reactive({
  projectName: '',
  bidType: 1,
  procurementType: 1,
  evaluationMethod: 1,
  budgetAmount: 0,
  categoryId: null,
  bidStartTime: '',
  bidEndTime: '',
  openBidTime: '',
  contactPerson: '',
  contactPhone: '',
  deliveryAddress: '',
  bondRequired: 0,
  bondAmount: 0,
  paymentTerms: '',
  description: '',
  requirements: '',
  items: [],
  inviteSuppliers: [],
  evaluators: [],
  criteria: []
})

const basicRules = {
  projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  bidType: [{ required: true, message: '请选择招标类型', trigger: 'change' }],
  procurementType: [{ required: true, message: '请选择采购类型', trigger: 'change' }],
  evaluationMethod: [{ required: true, message: '请选择评标方法', trigger: 'change' }],
  budgetAmount: [{ required: true, message: '请输入预算金额', trigger: 'blur' }],
  bidStartTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  bidEndTime: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

// 详情
const detailVisible = ref(false)
const detailData = ref({})

// 定标
const awardVisible = ref(false)
const awardForm = reactive({
  projectId: null,
  supplierId: null,
  awardAmount: 0,
  awardReason: ''
})

// 投标记录
const recordsVisible = ref(false)
const bidRecordList = ref([])

// 供应商选择
const supplierSelectVisible = ref(false)
const availableSuppliers = ref([])
const tempSelectedSuppliers = ref([])
const supplierSearchKey = ref('')
const supplierLevelFilter = ref(null)
const supplierTableRef = ref(null)

// 导入
const importVisible = ref(false)
const uploadRef = ref(null)
const importFile = ref(null)

// 格式化金额
const formatAmount = (amount) => {
  if (!amount && amount !== 0) return '0.00'
  return Number(amount).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 判断是否过期
const isExpired = (datetime) => {
  if (!datetime) return false
  return new Date(datetime) < new Date()
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getBidProjectList(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
    // 更新概览数据
    updateOverview()
  } catch (error) {
    console.error('获取列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 更新概览数据
const updateOverview = () => {
  const projects = tableData.value
  overviewCards[0].value = projects.filter(p => p.projectStatus >= 2 && p.projectStatus <= 4).length
  overviewCards[1].value = projects.filter(p => p.projectStatus === 2).length
  overviewCards[2].value = projects.filter(p => p.projectStatus === 4).length
  overviewCards[3].value = projects.filter(p => p.projectStatus === 5).length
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
  queryParams.bidType = null
  queryParams.procurementType = null
  queryParams.projectStatus = null
  handleQuery()
}

// 新增 - 打开向导
const handleAdd = () => {
  wizardStep.value = 0
  Object.assign(wizardData, {
    projectName: '',
    bidType: 1,
    procurementType: 1,
    evaluationMethod: 1,
    budgetAmount: 0,
    categoryId: null,
    bidStartTime: '',
    bidEndTime: '',
    openBidTime: '',
    contactPerson: '',
    contactPhone: '',
    deliveryAddress: '',
    bondRequired: 0,
    bondAmount: 0,
    paymentTerms: '',
    description: '',
    requirements: '',
    items: [],
    inviteSuppliers: [],
    evaluators: [],
    criteria: []
  })
  wizardVisible.value = true
}

// 下一步
const nextStep = async () => {
  if (wizardStep.value === 0) {
    try {
      await basicFormRef.value.validate()
      wizardStep.value++
    } catch (error) {
      // 验证失败
    }
  } else if (wizardStep.value === 1) {
    if (wizardData.items.length === 0) {
      ElMessage.warning('请至少添加一项物料')
      return
    }
    wizardStep.value++
  } else if (wizardStep.value === 2) {
    if (wizardData.bidType === 2 && wizardData.inviteSuppliers.length === 0) {
      ElMessage.warning('邀请招标请至少选择一家供应商')
      return
    }
    wizardStep.value++
  } else if (wizardStep.value === 3) {
    if (wizardData.criteria.length === 0) {
      ElMessage.warning('请至少添加一项评审标准')
      return
    }
    if (criteriaWeightTotal.value !== 100) {
      ElMessage.warning('评审标准权重之和必须为100%')
      return
    }
    wizardStep.value++
  }
}

// 计算物料总金额
const calculateItemsTotal = () => {
  return wizardData.items.reduce((sum, item) => sum + (item.quantity || 0) * (item.referencePrice || 0), 0)
}

// 计算权重合计
const criteriaWeightTotal = computed(() => {
  return wizardData.criteria.reduce((sum, c) => sum + (c.weight || 0), 0)
})

// 添加物料
const addItem = () => {
  wizardData.items.push({
    materialCode: '',
    materialName: '',
    specification: '',
    unit: '',
    quantity: 0,
    referencePrice: 0,
    deliveryDate: '',
    remark: ''
  })
}

// 删除物料
const removeItem = (index) => {
  wizardData.items.splice(index, 1)
}

// 导入物料
const importItems = () => {
  importVisible.value = true
}

// 下载模板
const downloadTemplate = () => {
  ElMessage.info('请下载物料导入模板')
}

// 选择供应商
const selectSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageSize: 1000, supplierStatus: 4 })
    availableSuppliers.value = res.data?.list || []
    supplierSelectVisible.value = true
  } catch (error) {
    console.error('获取供应商列表失败：', error)
  }
}

// 过滤后的供应商
const filteredSuppliers = computed(() => {
  let list = availableSuppliers.value
  if (supplierSearchKey.value) {
    list = list.filter(s =>
      s.supplierName.includes(supplierSearchKey.value) ||
      s.supplierCode.includes(supplierSearchKey.value)
    )
  }
  if (supplierLevelFilter.value) {
    list = list.filter(s => s.performanceLevel === supplierLevelFilter.value)
  }
  return list
})

// 供应商选择变化
const handleSupplierSelection = (selection) => {
  tempSelectedSuppliers.value = selection
}

// 确认供应商选择
const confirmSupplierSelection = () => {
  const existingIds = wizardData.inviteSuppliers.map(s => s.id)
  const newSuppliers = tempSelectedSuppliers.value.filter(s => !existingIds.includes(s.id))
  wizardData.inviteSuppliers.push(...newSuppliers.map(s => ({
    id: s.id,
    supplierCode: s.supplierCode,
    supplierName: s.supplierName,
    categoryName: s.categoryName,
    performanceLevel: s.performanceLevel,
    contactPerson: s.contactPerson,
    contactPhone: s.contactPhone
  })))
  supplierSelectVisible.value = false
}

// 移除供应商
const removeSupplier = (index) => {
  wizardData.inviteSuppliers.splice(index, 1)
}

// 批量添加供应商
const batchAddSuppliers = () => {
  ElMessage.info('批量添加供应商功能')
}

// 添加评委
const addEvaluator = () => {
  wizardData.evaluators.push({
    userName: '',
    department: '',
    roleType: 1,
    expertise: ''
  })
}

// 移除评委
const removeEvaluator = (index) => {
  wizardData.evaluators.splice(index, 1)
}

// 添加评审标准
const addCriteria = () => {
  wizardData.criteria.push({
    criteriaType: 1,
    criteriaName: '',
    criteriaDesc: '',
    maxScore: 10,
    weight: 10,
    scoringMethod: 1
  })
}

// 移除评审标准
const removeCriteria = (index) => {
  wizardData.criteria.splice(index, 1)
}

// 加载默认评审标准
const loadDefaultCriteria = () => {
  wizardData.criteria = [
    { criteriaType: 1, criteriaName: '技术方案', criteriaDesc: '技术方案的可行性、完整性', maxScore: 30, weight: 30, scoringMethod: 1 },
    { criteriaType: 1, criteriaName: '质量保证', criteriaDesc: '质量保证措施', maxScore: 20, weight: 20, scoringMethod: 1 },
    { criteriaType: 2, criteriaName: '商务条款', criteriaDesc: '商务条款响应情况', maxScore: 15, weight: 15, scoringMethod: 1 },
    { criteriaType: 2, criteriaName: '企业资质', criteriaDesc: '企业资质、业绩', maxScore: 10, weight: 10, scoringMethod: 1 },
    { criteriaType: 3, criteriaName: '投标报价', criteriaDesc: '投标报价合理性', maxScore: 25, weight: 25, scoringMethod: 2 }
  ]
}

// 提交向导
const submitWizard = async () => {
  submitLoading.value = true
  try {
    const submitData = {
      ...wizardData,
      items: wizardData.items,
      inviteSupplierIds: wizardData.inviteSuppliers.map(s => s.id),
      evaluators: wizardData.evaluators,
      criteriaList: wizardData.criteria
    }
    await addBidProject(submitData)
    ElMessage.success('招标项目创建成功')
    wizardVisible.value = false
    getList()
  } catch (error) {
    console.error('创建失败：', error)
  } finally {
    submitLoading.value = false
  }
}

// 处理命令
const handleCommand = (command, row) => {
  switch (command) {
    case 'edit':
      handleEdit(row)
      break
    case 'publish':
      handlePublish(row)
      break
    case 'revoke':
      handleRevoke(row)
      break
    case 'open':
      handleOpen(row)
      break
    case 'evaluation':
      handleEvaluation(row)
      break
    case 'award':
      handleAward(row)
      break
    case 'contract':
      handleCreateContract(row)
      break
    case 'order':
      handleCreateOrder(row)
      break
    case 'awardDetail':
      handleViewAward(row)
      break
    case 'delete':
      handleDelete(row)
      break
    case 'clone':
      handleClone(row)
      break
  }
}

// 编辑
const handleEdit = async (row) => {
  try {
    const res = await getBidProjectDetail(row.id)
    Object.assign(wizardData, res.data)
    wizardData.items = res.data.items || []
    if (res.data.inviteSuppliers) {
      wizardData.inviteSuppliers = res.data.inviteSuppliers
    }
    wizardStep.value = 0
    wizardVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getBidProjectDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteBidProject(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 发布
const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(`确定发布招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await publishBidProject(row.id)
    ElMessage.success('发布成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 撤销
const handleRevoke = async (row) => {
  try {
    await ElMessageBox.confirm(`确定撤销招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await revokeBidProject(row.id)
    ElMessage.success('撤销成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 克隆
const handleClone = async (row) => {
  try {
    await ElMessageBox.confirm(`确定克隆招标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await cloneBidProject(row.id)
    ElMessage.success('克隆成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 开标
const handleOpen = async (row) => {
  try {
    await ElMessageBox.confirm(`确定开标项目【${row.projectName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await openBidProject(row.id)
    ElMessage.success('开标成功')
    getList()
  } catch (error) {
    // 取消不处理
  }
}

// 评标
const handleEvaluation = (row) => {
  router.push(`/bidding/evaluation?projectId=${row.id}`)
}

// 定标
const handleAward = async (row) => {
  awardForm.projectId = row.id
  awardForm.supplierId = null
  awardForm.awardAmount = row.budgetAmount || 0
  awardForm.awardReason = ''
  try {
    const res = await getBidRecords(row.id)
    bidRecordList.value = res.data || []
  } catch (error) {
    bidRecordList.value = []
  }
  awardVisible.value = true
}

const confirmAward = async () => {
  if (!awardForm.supplierId) {
    ElMessage.warning('请选择中标供应商')
    return
  }
  try {
    await awardBidProject(awardForm.projectId, awardForm)
    ElMessage.success('定标成功')
    awardVisible.value = false
    getList()
  } catch (error) {
    console.error('定标失败：', error)
  }
}

// 查看投标记录
const handleViewRecords = async (row) => {
  try {
    const res = await getBidRecords(row.id)
    bidRecordList.value = res.data || []
    recordsVisible.value = true
  } catch (error) {
    console.error('获取投标记录失败：', error)
  }
}

// 查看投标详情
const viewTenderDetail = (row) => {
  router.push(`/bidding/tender/${row.id}`)
}

// 查看定标详情
const handleViewAward = (row) => {
  router.push(`/bidding/award/${row.id}`)
}

// 创建合同
const handleCreateContract = async (row) => {
  try {
    await ElMessageBox.confirm(`确定根据招标项目【${row.projectName}】创建采购合同吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await createContractFromProject(row.id)
    ElMessage.success('合同创建成功')
    router.push(`/purchase/contract?contractId=${res.data}`)
  } catch (error) {
    // 取消不处理
  }
}

// 创建采购订单
const handleCreateOrder = async (row) => {
  try {
    await ElMessageBox.confirm(`确定根据招标项目【${row.projectName}】创建采购订单吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await createOrderFromProject(row.id)
    ElMessage.success('订单创建成功')
    router.push(`/purchase/order?orderId=${res.data}`)
  } catch (error) {
    // 取消不处理
  }
}

// 模板管理
const handleTemplate = () => {
  router.push('/bidding/template')
}

// 批量导入
const handleImport = () => {
  importVisible.value = true
}

// 文件变化
const handleFileChange = (file) => {
  importFile.value = file.raw
}

// 确认导入
const confirmImport = () => {
  ElMessage.info('导入功能开发中')
  importVisible.value = false
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'primary', 4: '', 5: 'success', 6: 'danger' }
  return types[status] || 'info'
}

// 获取招标类型标签类型
const getBidTypeTagType = (type) => {
  const types = { 1: 'primary', 2: 'warning', 3: 'success' }
  return types[type] || 'info'
}

// 获取投标状态标签类型
const getBidStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'success', 4: 'danger' }
  return types[status] || 'info'
}

// 获取邀请状态标签类型
const getInviteStatusTagType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

// 获取等级标签类型
const getLevelTagType = (level) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'info', 4: 'danger' }
  return types[level] || 'info'
}

// 获取等级名称
const getLevelName = (level) => {
  const names = { 1: '战略', 2: '核心', 3: '一般', 4: '受限' }
  return names[level] || ''
}

// 获取招标类型名称
const getBidTypeName = (type) => {
  const names = { 1: '公开招标', 2: '邀请招标', 3: '线上定价' }
  return names[type] || ''
}

// 获取采购类型名称
const getProcurementTypeName = (type) => {
  const names = { 1: '物资采购', 2: '工程采购', 3: '服务采购' }
  return names[type] || ''
}

// 获取评标方法名称
const getEvaluationMethodName = (type) => {
  const names = { 1: '综合评分法', 2: '最低价中标法', 3: '性价比法' }
  return names[type] || ''
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.bidding-container {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

// 概览卡片
.overview-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;

  .overview-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    display: flex;
    align-items: flex-start;
    gap: 16px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid #F0F0F0;
    transition: all 0.25s ease;
    cursor: pointer;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
    }

    .card-icon {
      width: 56px;
      height: 56px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .card-content {
      flex: 1;

      .card-title {
        font-size: 14px;
        color: #7A7A7A;
        margin-bottom: 8px;
      }

      .card-value {
        font-size: 32px;
        font-weight: 700;
        color: #1A1A1A;
        margin-bottom: 8px;
      }

      .card-trend {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 13px;

        &.up { color: #52C41A; }
        &.down { color: #FF4D4F; }

        .trend-text {
          color: #A0A0A0;
        }
      }
    }
  }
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

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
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
  }

  .header-actions {
    display: flex;
    gap: 8px;
  }
}

// 金额样式
.amount {
  font-weight: 600;
  color: #D4A830;
}

// 过期时间样式
.text-danger {
  color: #FF4D4F !important;
}

.text-warning {
  color: #D4A830 !important;
}

.text-success {
  color: #52C41A !important;
}

// 操作按钮
.action-buttons {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: nowrap;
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
    padding: 24px;
  }
}

.wizard-content {
  margin-top: 24px;
  min-height: 400px;
}

.step-panel {
  animation: fadeIn 0.3s ease;
}

.panel-toolbar {
  margin-bottom: 16px;
  display: flex;
  gap: 12px;
}

.items-summary {
  margin-top: 16px;
  padding: 12px 16px;
  background: #FAFAFA;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #7A7A7A;

  b {
    color: #1A1A1A;
  }
}

.wizard-footer {
  display: flex;
  justify-content: space-between;
  width: 100%;
}

// 供应商搜索
.supplier-search {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

// 摘要行
.summary-row {
  margin-top: 16px;
  text-align: right;
  font-size: 16px;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

// 响应式
@media screen and (max-width: 1400px) {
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
