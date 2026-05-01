<template>
  <div class="detail-container">
    <!-- 返回导航 -->
    <div class="nav-header">
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-content">
            <span class="supplier-name">{{ supplierInfo.supplierName || '供应商详情' }}</span>
            <div class="header-tags">
              <el-tag v-if="supplierInfo.isVip" type="danger" size="small" effect="dark" class="vip-tag">VIP</el-tag>
              <el-tag :type="getStatusTagType(supplierInfo.supplierStatus)" size="small" effect="light">
                {{ supplierInfo.supplierStatusName }}
              </el-tag>
              <el-tag :type="getLevelTagType(supplierInfo.supplierLevel)" size="small" effect="light">
                {{ supplierInfo.supplierLevelName }}
              </el-tag>
            </div>
          </div>
        </template>
        <template #extra>
          <div class="header-actions">
            <el-button type="primary" @click="handleEdit">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button v-if="supplierInfo.approveStatus === 0" type="success" @click="handleSubmitApprove">
              <el-icon><Check /></el-icon>
              提交审批
            </el-button>
            <el-button @click="handleViewPanorama">
              <el-icon><DataAnalysis /></el-icon>
              全景视图
            </el-button>
          </div>
        </template>
      </el-page-header>
    </div>

    <!-- 供应商全景概览卡片 -->
    <div class="panorama-overview">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-icon orders">
              <el-icon :size="28"><ShoppingCart /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">{{ overviewStats.orderCount || 0 }}</div>
              <div class="overview-label">累计订单数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-icon amount">
              <el-icon :size="28"><Money /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">{{ formatMoney(overviewStats.purchaseAmount) }}</div>
              <div class="overview-label">累计采购金额(万元)</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-icon score">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">
                <span :class="getScoreClass(latestPerformance.totalScore)">{{ latestPerformance.totalScore?.toFixed(1) || '-' }}</span>
              </div>
              <div class="overview-label">综合评分</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-icon risk">
              <el-icon :size="28"><Warning /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">
                <span :class="getRiskClass(riskSummary.riskScore)">{{ riskSummary.riskScore || 50 }}</span>
              </div>
              <div class="overview-label">风险分值</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 基本信息 + 联系人 -->
    <el-row :gutter="20" class="info-section">
      <el-col :span="16">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><OfficeBuilding /></el-icon>
                基本信息
              </span>
              <el-tag :type="getApproveStatusTagType(supplierInfo.approveStatus)" size="small">
                {{ getApproveStatusName(supplierInfo.approveStatus) }}
              </el-tag>
            </div>
          </template>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="供应商编码">
              <span class="code-text">{{ supplierInfo.supplierCode }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="供应商名称">{{ supplierInfo.supplierName }}</el-descriptions-item>
            <el-descriptions-item label="简称">{{ supplierInfo.shortName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="统一社会信用代码">{{ supplierInfo.creditCode }}</el-descriptions-item>
            <el-descriptions-item label="法人代表">{{ supplierInfo.legalPerson || '-' }}</el-descriptions-item>
            <el-descriptions-item label="企业性质">{{ supplierInfo.companyNature || '-' }}</el-descriptions-item>
            <el-descriptions-item label="注册资本">{{ supplierInfo.registeredCapital ? `${supplierInfo.registeredCapital} 万元` : '-' }}</el-descriptions-item>
            <el-descriptions-item label="成立日期">{{ supplierInfo.establishDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所属行业">{{ supplierInfo.industry || '-' }}</el-descriptions-item>
            <el-descriptions-item label="员工人数">{{ supplierInfo.employeeCount || '-' }}</el-descriptions-item>
            <el-descriptions-item label="年营业额">{{ supplierInfo.annualRevenue ? `${supplierInfo.annualRevenue} 万元` : '-' }}</el-descriptions-item>
            <el-descriptions-item label="信用评级">
              <el-tag v-if="supplierInfo.creditRating" :type="getCreditTagType(supplierInfo.creditRating)" size="small" effect="light">
                {{ supplierInfo.creditRating }}
              </el-tag>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="公司网址">
              <a v-if="supplierInfo.website" :href="supplierInfo.website" target="_blank" class="link">{{ supplierInfo.website }}</a>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="合作开始日期">{{ supplierInfo.cooperationStartDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ supplierInfo.createTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="地址" :span="3">{{ fullAddress }}</el-descriptions-item>
            <el-descriptions-item label="经营范围" :span="3">{{ supplierInfo.businessScope || '-' }}</el-descriptions-item>
            <el-descriptions-item label="公司简介" :span="3">{{ supplierInfo.companyIntro || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="contact-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><User /></el-icon>
                联系人
              </span>
              <el-button type="primary" link size="small" @click="handleAddContact">
                <el-icon><Plus /></el-icon>
                新增
              </el-button>
            </div>
          </template>
          <div class="contact-list">
            <div v-for="contact in contactList" :key="contact.id" class="contact-item" :class="{ 'is-default': contact.isDefault }">
              <div class="contact-main">
                <div class="contact-name">
                  {{ contact.contactName }}
                  <el-tag v-if="contact.isDefault" type="success" size="small">默认</el-tag>
                </div>
                <div class="contact-detail">
                  <span v-if="contact.position" class="position">{{ contact.position }}</span>
                  <span v-if="contact.mobile" class="mobile">{{ contact.mobile }}</span>
                </div>
                <div class="contact-actions">
                  <el-button type="primary" link size="small" @click="handleEditContact(contact)">编辑</el-button>
                  <el-button type="danger" link size="small" @click="handleDeleteContact(contact)">删除</el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="!contactList.length" description="暂无联系人" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab页签 -->
    <el-card class="tabs-card">
      <el-tabs v-model="activeTab" class="content-tabs">
        <!-- 银行账户 -->
        <el-tab-pane label="银行账户" name="bank">
          <div class="tab-header">
            <el-button type="primary" size="small" @click="handleAddBank">
              <el-icon><Plus /></el-icon>
              新增账户
            </el-button>
          </div>
          <el-table :data="bankAccountList" border stripe class="data-table">
            <el-table-column prop="bankName" label="开户银行" min-width="150" />
            <el-table-column prop="bankBranch" label="开户支行" min-width="180" />
            <el-table-column prop="accountNo" label="银行账号" min-width="180">
              <template #default="{ row }">
                <span class="code-text">{{ row.accountNo }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="accountName" label="账户名称" min-width="150" />
            <el-table-column prop="currency" label="币种" width="80" align="center">
              <template #default="{ row }">
                <el-tag size="small" effect="light">{{ getCurrencyName(row.currency) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="默认" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isDefault" type="success" size="small">是</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditBank(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteBank(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 资质证照 -->
        <el-tab-pane label="资质证照" name="qualification">
          <div class="tab-header">
            <el-button type="primary" size="small" @click="handleAddQualification">
              <el-icon><Plus /></el-icon>
              新增资质
            </el-button>
          </div>
          <el-table :data="qualificationList" border stripe class="data-table">
            <el-table-column prop="qualificationName" label="资质名称" min-width="180" />
            <el-table-column prop="qualificationType" label="资质类型" width="120" align="center">
              <template #default="{ row }">
                <el-tag size="small" effect="light">{{ row.qualificationType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="certificateNo" label="证书编号" min-width="150">
              <template #default="{ row }">
                <span class="code-text">{{ row.certificateNo || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="issueDate" label="发证日期" width="120" align="center" />
            <el-table-column prop="expiryDate" label="到期日期" width="120" align="center">
              <template #default="{ row }">
                <span :class="{ 'text-danger': isExpiring(row.expiryDate) }">{{ row.expiryDate }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="issueAuthority" label="发证机关" min-width="150" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="isExpired(row.expiryDate)" type="danger" size="small">已过期</el-tag>
                <el-tag v-else-if="isExpiring(row.expiryDate)" type="warning" size="small">即将到期</el-tag>
                <el-tag v-else type="success" size="small">有效</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewQualification(row)">查看</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteQualification(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 供应物料 -->
        <el-tab-pane label="供应物料" name="material">
          <div class="tab-header">
            <el-button type="primary" size="small" @click="handleAddMaterial">
              <el-icon><Plus /></el-icon>
              新增物料
            </el-button>
          </div>
          <el-table :data="materialList" border stripe class="data-table">
            <el-table-column prop="materialCode" label="物料编码" width="120">
              <template #default="{ row }">
                <span class="code-text">{{ row.materialCode }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="materialName" label="物料名称" min-width="180" />
            <el-table-column prop="specification" label="规格型号" min-width="150" />
            <el-table-column prop="unit" label="单位" width="80" align="center" />
            <el-table-column prop="price" label="单价" width="120" align="right">
              <template #default="{ row }">
                {{ row.price ? `${row.price} ${getCurrencyName(row.currency)}` : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="minOrderQty" label="最小起订量" width="100" align="center" />
            <el-table-column prop="leadTime" label="交货周期(天)" width="100" align="center" />
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditMaterial(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteMaterial(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 合作记录 -->
        <el-tab-pane label="合作记录" name="cooperation">
          <el-table :data="cooperationList" border stripe class="data-table">
            <el-table-column prop="orderNo" label="订单编号" min-width="150">
              <template #default="{ row }">
                <span class="code-text">{{ row.orderNo }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="orderName" label="订单名称" min-width="180" />
            <el-table-column prop="orderAmount" label="订单金额" width="120" align="right">
              <template #default="{ row }">
                {{ formatMoney(row.orderAmount) }} 万元
              </template>
            </el-table-column>
            <el-table-column prop="orderDate" label="下单日期" width="120" align="center" />
            <el-table-column prop="deliveryDate" label="交货日期" width="120" align="center" />
            <el-table-column prop="orderStatus" label="订单状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getOrderStatusTagType(row.orderStatus)" size="small" effect="light">
                  {{ getOrderStatusName(row.orderStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="qualityScore" label="质量评分" width="100" align="center">
              <template #default="{ row }">
                <span :class="getScoreClass(row.qualityScore)">{{ row.qualityScore?.toFixed(1) || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="deliveryScore" label="交付评分" width="100" align="center">
              <template #default="{ row }">
                <span :class="getScoreClass(row.deliveryScore)">{{ row.deliveryScore?.toFixed(1) || '-' }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 绩效历史 -->
        <el-tab-pane label="绩效历史" name="performance">
          <div class="performance-section">
            <el-row :gutter="20">
              <el-col :span="16">
                <el-card shadow="never">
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
                  <div ref="performanceChartRef" class="chart-container"></div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="never">
                  <template #header>
                    <span>最新评分维度</span>
                  </template>
                  <div ref="scoreRadarRef" class="chart-container"></div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          <el-table :data="performanceList" border stripe class="data-table" style="margin-top: 20px">
            <el-table-column prop="year" label="评估年度" width="100" align="center" />
            <el-table-column prop="periodName" label="评估周期" width="120" />
            <el-table-column prop="totalScore" label="综合得分" width="100" align="center">
              <template #default="{ row }">
                <span :class="getScoreClass(row.totalScore)">{{ row.totalScore?.toFixed(1) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="qualityScore" label="质量得分" width="100" align="center" />
            <el-table-column prop="deliveryScore" label="交付得分" width="100" align="center" />
            <el-table-column prop="serviceScore" label="服务得分" width="100" align="center" />
            <el-table-column prop="priceScore" label="价格得分" width="100" align="center" />
            <el-table-column prop="grade" label="等级" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="getGradeTagType(row.grade)" size="small">{{ row.grade }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="评估时间" width="160" />
          </el-table>
        </el-tab-pane>

        <!-- 风险画像 -->
        <el-tab-pane label="风险画像" name="risk">
          <div class="risk-section">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card shadow="never" class="risk-overview-card">
                  <template #header>
                    <span>风险概览</span>
                  </template>
                  <div class="risk-overview">
                    <div class="risk-gauge" ref="riskGaugeRef"></div>
                    <div class="risk-stats">
                      <div class="stat-item">
                        <span class="stat-value high">{{ riskSummary.highCount || 0 }}</span>
                        <span class="stat-label">高风险</span>
                      </div>
                      <div class="stat-item">
                        <span class="stat-value medium">{{ riskSummary.mediumCount || 0 }}</span>
                        <span class="stat-label">中风险</span>
                      </div>
                      <div class="stat-item">
                        <span class="stat-value low">{{ riskSummary.lowCount || 0 }}</span>
                        <span class="stat-label">低风险</span>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="16">
                <el-card shadow="never">
                  <template #header>
                    <span>风险标签画像</span>
                  </template>
                  <div class="profile-tags">
                    <div class="tag-group" v-for="group in riskProfileTags" :key="group.type">
                      <div class="tag-group-title">{{ group.name }}</div>
                      <div class="tag-list">
                        <el-tag v-for="tag in group.tags" :key="tag" :type="group.type" class="profile-tag">{{ tag }}</el-tag>
                        <span v-if="!group.tags.length" class="no-tag">暂无标签</span>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          <el-table :data="riskList" border stripe class="data-table" style="margin-top: 20px">
            <el-table-column prop="riskTypeName" label="风险类型" width="100" align="center">
              <template #default="{ row }">
                <el-tag size="small" effect="light">{{ row.riskTypeName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="riskLevelName" label="风险等级" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getRiskTagType(row.riskLevel)" size="small">{{ row.riskLevelName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="riskContent" label="风险描述" min-width="250" />
            <el-table-column prop="handleStatus" label="处理状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getHandleStatusTagType(row.handleStatus)" size="small">
                  {{ getHandleStatusName(row.handleStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handleResult" label="处理结果" min-width="150" />
            <el-table-column prop="createTime" label="发现时间" width="160" />
            <el-table-column prop="handleTime" label="处理时间" width="160" />
          </el-table>
        </el-tab-pane>

        <!-- 审批记录 -->
        <el-tab-pane label="审批记录" name="approve">
          <div class="approve-timeline">
            <el-timeline>
              <el-timeline-item
                v-for="record in approveRecords"
                :key="record.id"
                :type="record.approveStatus === 1 ? 'success' : record.approveStatus === 2 ? 'danger' : 'primary'"
                :timestamp="record.approveTime || record.createTime"
                placement="top"
              >
                <el-card shadow="never" class="timeline-card">
                  <div class="timeline-header">
                    <span class="approve-level">{{ record.approveLevel }}级审批</span>
                    <el-tag :type="record.approveStatus === 1 ? 'success' : record.approveStatus === 2 ? 'danger' : 'info'" size="small">
                      {{ record.approveStatus === 0 ? '待审批' : record.approveStatus === 1 ? '通过' : '拒绝' }}
                    </el-tag>
                  </div>
                  <div class="timeline-content">
                    <div v-if="record.approverName" class="info-item">
                      <span class="label">审批人：</span>
                      <span class="value">{{ record.approverName }}</span>
                    </div>
                    <div v-if="record.opinion" class="info-item">
                      <span class="label">审批意见：</span>
                      <span class="value">{{ record.opinion }}</span>
                    </div>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-if="!approveRecords.length" description="暂无审批记录" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 联系人对话框 -->
    <el-dialog v-model="contactDialogVisible" :title="contactForm.id ? '编辑联系人' : '新增联系人'" width="500px" class="form-dialog">
      <el-form ref="contactFormRef" :model="contactForm" :rules="contactRules" label-width="100px">
        <el-form-item label="姓名" prop="contactName">
          <el-input v-model="contactForm.contactName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="contactForm.position" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="部门" prop="department">
          <el-input v-model="contactForm.department" placeholder="请输入部门" />
        </el-form-item>
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="contactForm.mobile" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="座机" prop="phone">
          <el-input v-model="contactForm.phone" placeholder="请输入座机" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="contactForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="微信" prop="wechat">
          <el-input v-model="contactForm.wechat" placeholder="请输入微信号" />
        </el-form-item>
        <el-form-item label="默认联系人">
          <el-switch v-model="contactForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="contactDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitContact">确定</el-button>
      </template>
    </el-dialog>

    <!-- 银行账户对话框 -->
    <el-dialog v-model="bankDialogVisible" :title="bankForm.id ? '编辑银行账户' : '新增银行账户'" width="500px" class="form-dialog">
      <el-form ref="bankFormRef" :model="bankForm" :rules="bankRules" label-width="100px">
        <el-form-item label="开户银行" prop="bankName">
          <el-input v-model="bankForm.bankName" placeholder="请输入开户银行" />
        </el-form-item>
        <el-form-item label="开户支行" prop="bankBranch">
          <el-input v-model="bankForm.bankBranch" placeholder="请输入开户支行" />
        </el-form-item>
        <el-form-item label="银行账号" prop="accountNo">
          <el-input v-model="bankForm.accountNo" placeholder="请输入银行账号" />
        </el-form-item>
        <el-form-item label="账户名称" prop="accountName">
          <el-input v-model="bankForm.accountName" placeholder="请输入账户名称" />
        </el-form-item>
        <el-form-item label="币种" prop="currency">
          <el-select v-model="bankForm.currency" placeholder="请选择币种" style="width: 100%">
            <el-option label="人民币" value="CNY" />
            <el-option label="美元" value="USD" />
            <el-option label="欧元" value="EUR" />
          </el-select>
        </el-form-item>
        <el-form-item label="默认账户">
          <el-switch v-model="bankForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bankDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBank">确定</el-button>
      </template>
    </el-dialog>

    <!-- 资质对话框 -->
    <el-dialog v-model="qualificationDialogVisible" :title="qualificationForm.id ? '查看资质' : '新增资质'" width="600px" class="form-dialog">
      <el-form ref="qualificationFormRef" :model="qualificationForm" :rules="qualificationRules" label-width="100px">
        <el-form-item label="资质名称" prop="qualificationName">
          <el-input v-model="qualificationForm.qualificationName" placeholder="请输入资质名称" :disabled="!!qualificationForm.id" />
        </el-form-item>
        <el-form-item label="资质类型" prop="qualificationType">
          <el-select v-model="qualificationForm.qualificationType" placeholder="请选择资质类型" style="width: 100%" :disabled="!!qualificationForm.id">
            <el-option label="营业执照" value="营业执照" />
            <el-option label="生产许可证" value="生产许可证" />
            <el-option label="质量认证" value="质量认证" />
            <el-option label="环境认证" value="环境认证" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="证书编号" prop="certificateNo">
          <el-input v-model="qualificationForm.certificateNo" placeholder="请输入证书编号" />
        </el-form-item>
        <el-form-item label="发证日期" prop="issueDate">
          <el-date-picker v-model="qualificationForm.issueDate" type="date" placeholder="请选择发证日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="到期日期" prop="expiryDate">
          <el-date-picker v-model="qualificationForm.expiryDate" type="date" placeholder="请选择到期日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="发证机关" prop="issueAuthority">
          <el-input v-model="qualificationForm.issueAuthority" placeholder="请输入发证机关" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="qualificationForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="qualificationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitQualification" v-if="!qualificationForm.id">确定</el-button>
      </template>
    </el-dialog>

    <!-- 物料对话框 -->
    <el-dialog v-model="materialDialogVisible" :title="materialForm.id ? '编辑物料' : '新增物料'" width="600px" class="form-dialog">
      <el-form ref="materialFormRef" :model="materialForm" :rules="materialRules" label-width="100px">
        <el-form-item label="物料编码" prop="materialCode">
          <el-input v-model="materialForm.materialCode" placeholder="请输入物料编码" />
        </el-form-item>
        <el-form-item label="物料名称" prop="materialName">
          <el-input v-model="materialForm.materialName" placeholder="请输入物料名称" />
        </el-form-item>
        <el-form-item label="规格型号" prop="specification">
          <el-input v-model="materialForm.specification" placeholder="请输入规格型号" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="materialForm.unit" placeholder="请输入单位" />
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="materialForm.price" :min="0" :precision="4" style="width: 100%" />
        </el-form-item>
        <el-form-item label="币种" prop="currency">
          <el-select v-model="materialForm.currency" placeholder="请选择币种" style="width: 100%">
            <el-option label="人民币" value="CNY" />
            <el-option label="美元" value="USD" />
          </el-select>
        </el-form-item>
        <el-form-item label="最小起订量">
          <el-input-number v-model="materialForm.minOrderQty" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="交货周期(天)">
          <el-input-number v-model="materialForm.leadTime" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="有效期起">
          <el-date-picker v-model="materialForm.validFrom" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="有效期止">
          <el-date-picker v-model="materialForm.validTo" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="materialForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="materialDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMaterial">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  getSupplierDetail, getContactList, addContact, updateContact, deleteContact,
  getBankAccountList, addBankAccount, updateBankAccount, deleteBankAccount,
  getQualificationList, addQualification, updateQualification, deleteQualification,
  getMaterialBySupplier, addMaterial, updateMaterial, deleteMaterial,
  getPerformanceHistory, getRiskList, getApproveRecords, submitEntryApprove,
  getPanorama, getSupplierDashboardPerformanceTrend, getCooperationHistory, getAlertSummary, getProfile
} from '@/api/supplier'

const route = useRoute()
const router = useRouter()
const supplierId = route.params.id

const supplierInfo = ref({})
const activeTab = ref('bank')
const contactList = ref([])
const bankAccountList = ref([])
const qualificationList = ref([])
const materialList = ref([])
const performanceList = ref([])
const riskList = ref([])
const approveRecords = ref([])
const cooperationList = ref([])
const overviewStats = ref({})
const riskSummary = ref({})
const latestPerformance = ref({})
const riskProfileTags = ref([])

// 图表相关
const performanceChartRef = ref(null)
const scoreRadarRef = ref(null)
const riskGaugeRef = ref(null)
let performanceChart = null
let scoreRadarChart = null
let riskGaugeChart = null
const trendMonths = ref(12)

// 完整地址
const fullAddress = computed(() => {
  const { province, city, district, address } = supplierInfo.value
  return `${province || ''}${city || ''}${district || ''}${address || ''}` || '-'
})

// 获取供应商详情
const getDetail = async () => {
  try {
    const res = await getSupplierDetail(supplierId)
    supplierInfo.value = res.data || {}
  } catch (error) {
    console.error('获取详情失败：', error)
  }
}

// 获取概览数据
const getOverviewData = async () => {
  try {
    const res = await getPanorama(supplierId)
    overviewStats.value = res.data?.indicators || {}
    latestPerformance.value = res.data?.latestPerformance || {}
  } catch (error) {
    console.error('获取概览数据失败：', error)
  }
}

// 获取风险汇总
const getRiskSummary = async () => {
  try {
    const res = await getAlertSummary(supplierId)
    riskSummary.value = res.data || {}
  } catch (error) {
    console.error('获取风险汇总失败：', error)
  }
}

// 获取风险画像标签
const getRiskProfile = async () => {
  try {
    const res = await getProfile(supplierId)
    const tags = res.data?.profileTags || []
    riskProfileTags.value = [
      { type: 'primary', name: '能力标签', tags: tags.filter(t => t.tagType === 'ability').map(t => t.tagName) },
      { type: 'success', name: '质量标签', tags: tags.filter(t => t.tagType === 'quality').map(t => t.tagName) },
      { type: 'warning', name: '交付标签', tags: tags.filter(t => t.tagType === 'delivery').map(t => t.tagName) },
      { type: 'danger', name: '风险标签', tags: tags.filter(t => t.tagType === 'risk').map(t => t.tagName) }
    ]
  } catch (error) {
    console.error('获取风险画像失败：', error)
  }
}

// 获取联系人列表
const getContacts = async () => {
  try {
    const res = await getContactList(supplierId)
    contactList.value = res.data || []
  } catch (error) {
    console.error('获取联系人失败：', error)
  }
}

// 获取银行账户列表
const getBankAccounts = async () => {
  try {
    const res = await getBankAccountList(supplierId)
    bankAccountList.value = res.data || []
  } catch (error) {
    console.error('获取银行账户失败：', error)
  }
}

// 获取资质列表
const getQualifications = async () => {
  try {
    const res = await getQualificationList(supplierId)
    qualificationList.value = res.data || []
  } catch (error) {
    console.error('获取资质失败：', error)
  }
}

// 获取物料列表
const getMaterials = async () => {
  try {
    const res = await getMaterialBySupplier(supplierId)
    materialList.value = res.data || []
  } catch (error) {
    console.error('获取物料失败：', error)
  }
}

// 获取绩效历史
const getPerformances = async () => {
  try {
    const res = await getPerformanceHistory(supplierId)
    performanceList.value = res.data || []
  } catch (error) {
    console.error('获取绩效失败：', error)
  }
}

// 获取风险列表
const getRisks = async () => {
  try {
    const res = await getRiskList({ supplierId, pageSize: 100 })
    riskList.value = res.data?.records || []
  } catch (error) {
    console.error('获取风险记录失败：', error)
  }
}

// 获取审批记录
const getApproves = async () => {
  try {
    const res = await getApproveRecords(supplierId)
    approveRecords.value = res.data || []
  } catch (error) {
    console.error('获取审批记录失败：', error)
  }
}

// 获取合作记录
const getCooperations = async () => {
  try {
    const res = await getCooperationHistory(supplierId, 50)
    cooperationList.value = res.data || []
  } catch (error) {
    console.error('获取合作记录失败：', error)
  }
}

// 加载绩效趋势
const loadPerformanceTrend = async () => {
  try {
    const res = await getSupplierDashboardPerformanceTrend(supplierId, trendMonths.value)
    renderPerformanceChart(res.data || { periods: [], totalScores: [], qualityScores: [], deliveryScores: [] })
  } catch (error) {
    console.error('加载绩效趋势失败：', error)
    renderPerformanceChart({ periods: [], totalScores: [], qualityScores: [], deliveryScores: [] })
  }
}

// 渲染绩效趋势图
const renderPerformanceChart = (data) => {
  if (!performanceChartRef.value) return

  if (!performanceChart) {
    performanceChart = echarts.init(performanceChartRef.value)
  }

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['综合得分', '质量得分', '交付得分'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: data.periods || [], boundaryGap: false },
    yAxis: { type: 'value', min: 0, max: 100 },
    series: [
      { name: '综合得分', type: 'line', data: data.totalScores || [], smooth: true, lineStyle: { color: '#F0C041' }, areaStyle: { color: 'rgba(240, 192, 65, 0.1)' } },
      { name: '质量得分', type: 'line', data: data.qualityScores || [], smooth: true, lineStyle: { color: '#52C41A' } },
      { name: '交付得分', type: 'line', data: data.deliveryScores || [], smooth: true, lineStyle: { color: '#1890FF' } }
    ]
  }

  performanceChart.setOption(option)
}

// 渲染评分雷达图
const renderScoreRadar = () => {
  if (!scoreRadarRef.value) return

  if (!scoreRadarChart) {
    scoreRadarChart = echarts.init(scoreRadarRef.value)
  }

  const performance = latestPerformance.value || {}

  const option = {
    radar: {
      indicator: [
        { name: '质量', max: 100 },
        { name: '交付', max: 100 },
        { name: '价格', max: 100 },
        { name: '服务', max: 100 }
      ],
      radius: '60%'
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
        areaStyle: { color: 'rgba(240, 192, 65, 0.3)' },
        lineStyle: { color: '#F0C041' }
      }]
    }]
  }

  scoreRadarChart.setOption(option)
}

// 渲染风险仪表盘
const renderRiskGauge = () => {
  if (!riskGaugeRef.value) return

  if (!riskGaugeChart) {
    riskGaugeChart = echarts.init(riskGaugeRef.value)
  }

  const score = riskSummary.value.riskScore || 50

  const option = {
    series: [{
      type: 'gauge',
      startAngle: 180,
      endAngle: 0,
      min: 0,
      max: 100,
      splitNumber: 5,
      radius: '100%',
      center: ['50%', '70%'],
      axisLine: {
        lineStyle: {
          width: 20,
          color: [
            [0.3, '#52C41A'],
            [0.7, '#E6A23C'],
            [1, '#F56C6C']
          ]
        }
      },
      pointer: { width: 5, length: '60%' },
      axisTick: { show: false },
      splitLine: { length: 15, lineStyle: { width: 2, color: '#999' } },
      axisLabel: { distance: 25, fontSize: 10 },
      detail: {
        valueAnimation: true,
        formatter: '{value}分',
        fontSize: 20,
        offsetCenter: [0, '20%']
      },
      data: [{ value: score, name: '风险评分' }]
    }]
  }

  riskGaugeChart.setOption(option)
}

// 返回
const goBack = () => {
  router.back()
}

// 编辑
const handleEdit = () => {
  router.push(`/supplier/archive/edit/${supplierId}`)
}

// 查看全景视图
const handleViewPanorama = () => {
  router.push(`/supplier/panorama?id=${supplierId}`)
}

// 提交审批
const handleSubmitApprove = async () => {
  try {
    await ElMessageBox.confirm('确定提交准入审批吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await submitEntryApprove(supplierId)
    ElMessage.success('提交成功')
    getDetail()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 格式化金额
const formatMoney = (value) => {
  if (!value) return '0.00'
  return (value / 10000).toFixed(2)
}

// 获取币种名称
const getCurrencyName = (currency) => {
  const names = { CNY: '元', USD: '美元', EUR: '欧元' }
  return names[currency] || currency || '元'
}

// 获取等级标签类型
const getLevelTagType = (level) => {
  const types = { 1: 'success', 2: 'primary', 3: '', 4: 'warning' }
  return types[level] || 'info'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: '', 4: 'success', 5: 'danger', 6: 'danger' }
  return types[status] || 'info'
}

// 获取审批状态标签类型
const getApproveStatusTagType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

// 获取审批状态名称
const getApproveStatusName = (status) => {
  const names = { 0: '待提交', 1: '审批中', 2: '已通过', 3: '已拒绝' }
  return names[status] || ''
}

// 获取信用评级标签类型
const getCreditTagType = (rating) => {
  const types = { 'AAA': 'success', 'AA': 'success', 'A': 'primary', 'BBB': 'warning', 'BB': 'warning', 'B': 'danger', 'CCC': 'danger' }
  return types[rating] || 'info'
}

// 获取分数样式类
const getScoreClass = (score) => {
  if (score >= 80) return 'score-high'
  if (score >= 60) return 'score-medium'
  return 'score-low'
}

// 获取风险样式类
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

// 获取处理状态标签类型
const getHandleStatusTagType = (status) => {
  const types = { 0: 'warning', 1: 'info', 2: 'success', 3: 'info' }
  return types[status] || 'info'
}

// 获取处理状态名称
const getHandleStatusName = (status) => {
  const names = { 0: '未处理', 1: '处理中', 2: '已处理', 3: '已忽略' }
  return names[status] || ''
}

// 获取等级标签类型
const getGradeTagType = (grade) => {
  const types = { 'A': 'success', 'B': 'primary', 'C': 'warning', 'D': 'danger' }
  return types[grade] || 'info'
}

// 获取订单状态标签类型
const getOrderStatusTagType = (status) => {
  const types = { 1: 'info', 2: 'warning', 3: 'primary', 4: 'success', 5: 'danger' }
  return types[status] || 'info'
}

// 获取订单状态名称
const getOrderStatusName = (status) => {
  const names = { 1: '待确认', 2: '生产中', 3: '已发货', 4: '已完成', 5: '已取消' }
  return names[status] || ''
}

// 判断是否即将到期
const isExpiring = (expiryDate) => {
  if (!expiryDate) return false
  const today = new Date()
  const expiry = new Date(expiryDate)
  const diff = (expiry - today) / (1000 * 60 * 60 * 24)
  return diff <= 30 && diff > 0
}

// 判断是否已过期
const isExpired = (expiryDate) => {
  if (!expiryDate) return false
  const today = new Date()
  const expiry = new Date(expiryDate)
  return expiry < today
}

// 联系人对话框
const contactDialogVisible = ref(false)
const contactFormRef = ref()
const contactForm = reactive({
  id: null,
  supplierId: null,
  contactName: '',
  position: '',
  department: '',
  mobile: '',
  phone: '',
  email: '',
  wechat: '',
  isDefault: 0
})
const contactRules = {
  contactName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  mobile: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

// 银行账户对话框
const bankDialogVisible = ref(false)
const bankFormRef = ref()
const bankForm = reactive({
  id: null,
  supplierId: null,
  bankName: '',
  bankBranch: '',
  accountNo: '',
  accountName: '',
  currency: 'CNY',
  isDefault: 0
})
const bankRules = {
  bankName: [{ required: true, message: '请输入开户银行', trigger: 'blur' }],
  accountNo: [{ required: true, message: '请输入银行账号', trigger: 'blur' }],
  accountName: [{ required: true, message: '请输入账户名称', trigger: 'blur' }]
}

// 资质对话框
const qualificationDialogVisible = ref(false)
const qualificationFormRef = ref()
const qualificationForm = reactive({
  id: null,
  supplierId: null,
  qualificationName: '',
  qualificationType: '',
  certificateNo: '',
  issueDate: null,
  expiryDate: null,
  issueAuthority: '',
  remark: ''
})
const qualificationRules = {
  qualificationName: [{ required: true, message: '请输入资质名称', trigger: 'blur' }],
  qualificationType: [{ required: true, message: '请选择资质类型', trigger: 'change' }],
  expiryDate: [{ required: true, message: '请选择到期日期', trigger: 'change' }]
}

// 物料对话框
const materialDialogVisible = ref(false)
const materialFormRef = ref()
const materialForm = reactive({
  id: null,
  supplierId: null,
  materialCode: '',
  materialName: '',
  specification: '',
  unit: '',
  price: null,
  currency: 'CNY',
  minOrderQty: null,
  leadTime: null,
  validFrom: null,
  validTo: null,
  status: 1
})
const materialRules = {
  materialCode: [{ required: true, message: '请输入物料编码', trigger: 'blur' }],
  materialName: [{ required: true, message: '请输入物料名称', trigger: 'blur' }]
}

// 联系人操作
const handleAddContact = () => {
  Object.assign(contactForm, { id: null, supplierId: supplierId, contactName: '', position: '', department: '', mobile: '', phone: '', email: '', wechat: '', isDefault: 0 })
  contactDialogVisible.value = true
}
const handleEditContact = (row) => {
  Object.assign(contactForm, row)
  contactDialogVisible.value = true
}
const submitContact = async () => {
  await contactFormRef.value?.validate()
  try {
    if (contactForm.id) {
      await updateContact(contactForm)
      ElMessage.success('修改成功')
    } else {
      contactForm.supplierId = supplierId
      await addContact(contactForm)
      ElMessage.success('新增成功')
    }
    contactDialogVisible.value = false
    getContacts()
  } catch (error) {
    console.error('保存失败：', error)
  }
}
const handleDeleteContact = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该联系人吗？', '提示', { type: 'warning' })
    await deleteContact(row.id)
    ElMessage.success('删除成功')
    getContacts()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 银行账户操作
const handleAddBank = () => {
  Object.assign(bankForm, { id: null, supplierId: supplierId, bankName: '', bankBranch: '', accountNo: '', accountName: '', currency: 'CNY', isDefault: 0 })
  bankDialogVisible.value = true
}
const handleEditBank = (row) => {
  Object.assign(bankForm, row)
  bankDialogVisible.value = true
}
const submitBank = async () => {
  await bankFormRef.value?.validate()
  try {
    if (bankForm.id) {
      await updateBankAccount(bankForm)
      ElMessage.success('修改成功')
    } else {
      bankForm.supplierId = supplierId
      await addBankAccount(bankForm)
      ElMessage.success('新增成功')
    }
    bankDialogVisible.value = false
    getBankAccounts()
  } catch (error) {
    console.error('保存失败：', error)
  }
}
const handleDeleteBank = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该银行账户吗？', '提示', { type: 'warning' })
    await deleteBankAccount(row.id)
    ElMessage.success('删除成功')
    getBankAccounts()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 资质操作
const handleAddQualification = () => {
  Object.assign(qualificationForm, { id: null, supplierId: supplierId, qualificationName: '', qualificationType: '', certificateNo: '', issueDate: null, expiryDate: null, issueAuthority: '', remark: '' })
  qualificationDialogVisible.value = true
}
const handleViewQualification = (row) => {
  Object.assign(qualificationForm, row)
  qualificationDialogVisible.value = true
}
const submitQualification = async () => {
  await qualificationFormRef.value?.validate()
  try {
    if (qualificationForm.id) {
      await updateQualification(qualificationForm)
      ElMessage.success('修改成功')
    } else {
      qualificationForm.supplierId = supplierId
      await addQualification(qualificationForm)
      ElMessage.success('新增成功')
    }
    qualificationDialogVisible.value = false
    getQualifications()
  } catch (error) {
    console.error('保存失败：', error)
  }
}
const handleDeleteQualification = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该资质吗？', '提示', { type: 'warning' })
    await deleteQualification(row.id)
    ElMessage.success('删除成功')
    getQualifications()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 物料操作
const handleAddMaterial = () => {
  Object.assign(materialForm, { id: null, supplierId: supplierId, materialCode: '', materialName: '', specification: '', unit: '', price: null, currency: 'CNY', minOrderQty: null, leadTime: null, validFrom: null, validTo: null, status: 1 })
  materialDialogVisible.value = true
}
const handleEditMaterial = (row) => {
  Object.assign(materialForm, row)
  materialDialogVisible.value = true
}
const submitMaterial = async () => {
  await materialFormRef.value?.validate()
  try {
    if (materialForm.id) {
      await updateMaterial(materialForm)
      ElMessage.success('修改成功')
    } else {
      materialForm.supplierId = supplierId
      await addMaterial(materialForm)
      ElMessage.success('新增成功')
    }
    materialDialogVisible.value = false
    getMaterials()
  } catch (error) {
    console.error('保存失败：', error)
  }
}
const handleDeleteMaterial = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该物料吗？', '提示', { type: 'warning' })
    await deleteMaterial(row.id)
    ElMessage.success('删除成功')
    getMaterials()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 初始化
onMounted(async () => {
  await Promise.all([
    getDetail(),
    getContacts(),
    getBankAccounts(),
    getQualifications(),
    getMaterials(),
    getPerformances(),
    getRisks(),
    getApproves(),
    getCooperations(),
    getOverviewData(),
    getRiskSummary(),
    getRiskProfile()
  ])

  await nextTick()
  loadPerformanceTrend()
  renderScoreRadar()
  renderRiskGauge()
})

// 窗口resize时重新渲染图表
const handleResize = () => {
  performanceChart?.resize()
  scoreRadarChart?.resize()
  riskGaugeChart?.resize()
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  performanceChart?.dispose()
  scoreRadarChart?.dispose()
  riskGaugeChart?.dispose()
})
</script>

<style lang="scss" scoped>
.detail-container {
  padding: 20px;
  background: #F5F7FA;
  min-height: calc(100vh - 100px);
}

// 导航头部
.nav-header {
  background: #fff;
  border-radius: 16px;
  padding: 16px 24px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border: 1px solid #F0F0F0;

  .header-content {
    display: flex;
    align-items: center;
    gap: 16px;

    .supplier-name {
      font-size: 18px;
      font-weight: 600;
      color: #1A1A1A;
    }

    .header-tags {
      display: flex;
      gap: 8px;

      .vip-tag {
        background: linear-gradient(135deg, #FFD700 0%, #DAA520 100%);
        border: none;
        color: #fff;
      }
    }
  }

  .header-actions {
    display: flex;
    gap: 8px;
  }
}

// 全景概览卡片
.panorama-overview {
  margin-bottom: 20px;

  .overview-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    display: flex;
    align-items: center;
    gap: 20px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid #F0F0F0;
    transition: all 0.3s ease;

    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
      transform: translateY(-2px);
    }

    .overview-icon {
      width: 60px;
      height: 60px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;

      &.orders { background: linear-gradient(135deg, #E8F5E9, #C8E6C9); color: #52C41A; }
      &.amount { background: linear-gradient(135deg, #FFF3E0, #FFE0B2); color: #FA8C16; }
      &.score { background: linear-gradient(135deg, #E3F2FD, #BBDEFB); color: #1890FF; }
      &.risk { background: linear-gradient(135deg, #FCE4EC, #F8BBD0); color: #F5222D; }
    }

    .overview-content {
      flex: 1;

      .overview-value {
        font-size: 28px;
        font-weight: 600;
        color: #1A1A1A;
        margin-bottom: 4px;
      }

      .overview-label {
        font-size: 13px;
        color: #909399;
      }
    }
  }
}

// 分数颜色
.score-high { color: #52C41A; }
.score-medium { color: #E6A23C; }
.score-low { color: #F56C6C; }

// 风险颜色
.risk-high { color: #F56C6C; }
.risk-medium { color: #E6A23C; }
.risk-low { color: #52C41A; }

// 信息区块
.info-section {
  margin-bottom: 20px;
}

.info-card, .contact-card, .tabs-card {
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

    .el-icon { color: #F0C041; }
  }
}

.code-text {
  font-family: 'Consolas', 'Monaco', monospace;
  color: #4A4A4A;
  font-size: 13px;
}

.link {
  color: #1890FF;
  text-decoration: none;

  &:hover { text-decoration: underline; }
}

// 联系人列表
.contact-list {
  max-height: 300px;
  overflow-y: auto;

  .contact-item {
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 8px;
    background: #FAFAFA;
    transition: all 0.2s ease;

    &:last-child { margin-bottom: 0; }

    &:hover { background: #F0F0F0; }

    &.is-default { background: rgba(240, 192, 65, 0.1); border: 1px solid rgba(240, 192, 65, 0.3); }

    .contact-main {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .contact-name {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 500;
      color: #1A1A1A;
    }

    .contact-detail {
      display: flex;
      gap: 16px;
      font-size: 13px;
      color: #909399;

      .position { color: #606266; }
    }

    .contact-actions {
      display: flex;
      gap: 8px;
    }
  }
}

// 数据表格
.data-table {
  border-radius: 8px;
  overflow: hidden;
}

.tab-header {
  margin-bottom: 16px;
}

// 图表容器
.chart-container {
  height: 280px;
}

// 风险区块
.risk-section {
  margin-bottom: 20px;
}

.risk-overview-card {
  .risk-overview {
    .risk-gauge { height: 200px; }

    .risk-stats {
      display: flex;
      justify-content: space-around;
      padding-top: 16px;
      border-top: 1px solid #F0F0F0;
      margin-top: 16px;

      .stat-item {
        text-align: center;

        .stat-value {
          font-size: 24px;
          font-weight: 600;
          display: block;

          &.high { color: #F56C6C; }
          &.medium { color: #E6A23C; }
          &.low { color: #52C41A; }
        }

        .stat-label {
          font-size: 13px;
          color: #909399;
        }
      }
    }
  }
}

// 画像标签
.profile-tags {
  .tag-group {
    margin-bottom: 16px;

    &:last-child { margin-bottom: 0; }

    .tag-group-title {
      font-weight: 600;
      color: #606266;
      margin-bottom: 8px;
    }

    .tag-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      .profile-tag { margin: 0; }
      .no-tag { color: #909399; font-size: 13px; }
    }
  }
}

// 审批时间线
.approve-timeline {
  padding: 20px 0;

  .timeline-card {
    border: 1px solid #F0F0F0;

    .timeline-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      .approve-level {
        font-weight: 600;
        color: #1A1A1A;
      }
    }

    .timeline-content {
      .info-item {
        margin-bottom: 8px;
        font-size: 13px;

        &:last-child { margin-bottom: 0; }

        .label { color: #909399; }
        .value { color: #606266; }
      }
    }
  }
}

// 对话框
.form-dialog {
  :deep(.el-dialog__body) {
    padding: 20px 24px;
  }
}

// 危险文本
.text-danger {
  color: #F56C6C;
  font-weight: 600;
}

// 响应式
@media screen and (max-width: 1200px) {
  .panorama-overview {
    .el-col { margin-bottom: 16px; }
  }
}
</style>
