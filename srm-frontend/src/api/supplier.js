import request from '@/utils/request'

// 获取供应商列表
export function getSupplierList(params) {
  return request({
    url: '/supplier/list',
    method: 'get',
    params
  })
}

// 获取供应商详情
export function getSupplierDetail(id) {
  return request({
    url: `/supplier/${id}`,
    method: 'get'
  })
}

// 新增供应商
export function addSupplier(data) {
  return request({
    url: '/supplier',
    method: 'post',
    data
  })
}

// 修改供应商
export function updateSupplier(data) {
  return request({
    url: '/supplier',
    method: 'put',
    data
  })
}

// 删除供应商
export function deleteSupplier(ids) {
  return request({
    url: `/supplier/${ids}`,
    method: 'delete'
  })
}

// 审批供应商（旧接口，保留兼容）
export function approveSupplierEntry(id, approved, opinion) {
  return request({
    url: '/supplier/approve',
    method: 'post',
    params: { id, approved, opinion }
  })
}

// 获取供应商品类树
export function getCategoryTree() {
  return request({
    url: '/supplier/category/tree',
    method: 'get'
  })
}

// 获取品类详情
export function getCategoryDetail(id) {
  return request({
    url: `/supplier/category/${id}`,
    method: 'get'
  })
}

// 新增品类
export function addCategory(data) {
  return request({
    url: '/supplier/category',
    method: 'post',
    data
  })
}

// 修改品类
export function updateCategory(data) {
  return request({
    url: '/supplier/category',
    method: 'put',
    data
  })
}

// 删除品类
export function deleteCategory(id) {
  return request({
    url: `/supplier/category/${id}`,
    method: 'delete'
  })
}

// ==================== 绩效评估 ====================

// 获取绩效列表
export function getPerformanceList(params) {
  return request({
    url: '/supplier/performance/list',
    method: 'get',
    params
  })
}

// 提交绩效评估
export function submitPerformance(data) {
  return request({
    url: '/supplier/performance',
    method: 'post',
    data
  })
}

// 获取绩效详情
export function getPerformanceDetail(id) {
  return request({
    url: `/supplier/performance/${id}`,
    method: 'get'
  })
}

// 获取供应商历史绩效
export function getPerformanceHistory(supplierId) {
  return request({
    url: '/supplier/performance/history',
    method: 'get',
    params: { supplierId }
  })
}

// 获取绩效概览
export function getPerformanceOverview() {
  return request({
    url: '/supplier/performance/overview',
    method: 'get'
  })
}

// 获取绩效雷达图数据
export function getPerformanceRadar(supplierId) {
  return request({
    url: `/supplier/performance/radar/${supplierId}`,
    method: 'get'
  })
}

// 获取绩效趋势数据
export function getPerformanceTrend(months) {
  return request({
    url: '/supplier/performance/trend',
    method: 'get',
    params: { months }
  })
}

// 获取绩效排名
export function getPerformanceRanking(type, limit) {
  return request({
    url: '/supplier/performance/ranking',
    method: 'get',
    params: { type, limit }
  })
}

// 批量提交绩效评估
export function submitPerformanceBatch(data) {
  return request({
    url: '/supplier/performance/batch',
    method: 'post',
    data
  })
}

// ==================== 风险预警 ====================

// 获取风险预警列表
export function getRiskList(params) {
  return request({
    url: '/supplier/risk/list',
    method: 'get',
    params
  })
}

// 获取风险概览
export function getRiskOverview() {
  return request({
    url: '/supplier/risk/overview',
    method: 'get'
  })
}

// 添加风险预警
export function addRisk(data) {
  return request({
    url: '/supplier/risk',
    method: 'post',
    data
  })
}

// 处理风险预警
export function processRisk(id, data) {
  return request({
    url: `/supplier/risk/process/${id}`,
    method: 'put',
    data
  })
}

// 忽略风险预警
export function ignoreRisk(id) {
  return request({
    url: `/supplier/risk/ignore/${id}`,
    method: 'put'
  })
}

// 获取风险详情
export function getRiskDetail(id) {
  return request({
    url: `/supplier/risk/${id}`,
    method: 'get'
  })
}

// ==================== 供应商资质 ====================

// 获取供应商资质列表
export function getQualificationList(supplierId) {
  return request({
    url: `/supplier/qualification/supplier/${supplierId}`,
    method: 'get'
  })
}

// 新增资质
export function addQualification(data) {
  return request({
    url: '/supplier/qualification',
    method: 'post',
    data
  })
}

// 修改资质
export function updateQualification(data) {
  return request({
    url: '/supplier/qualification',
    method: 'put',
    data
  })
}

// 删除资质
export function deleteQualification(id) {
  return request({
    url: `/supplier/qualification/${id}`,
    method: 'delete'
  })
}

// 获取即将到期的资质
export function getExpiringQualifications(days = 30) {
  return request({
    url: '/supplier/qualification/expiring',
    method: 'get',
    params: { days }
  })
}

// ==================== 供应商联系人 ====================

// 获取联系人列表
export function getContactList(supplierId) {
  return request({
    url: `/supplier/contact/supplier/${supplierId}`,
    method: 'get'
  })
}

// 新增联系人
export function addContact(data) {
  return request({
    url: '/supplier/contact',
    method: 'post',
    data
  })
}

// 修改联系人
export function updateContact(data) {
  return request({
    url: '/supplier/contact',
    method: 'put',
    data
  })
}

// 删除联系人
export function deleteContact(id) {
  return request({
    url: `/supplier/contact/${id}`,
    method: 'delete'
  })
}

// 设置默认联系人
export function setDefaultContact(supplierId, contactId) {
  return request({
    url: `/supplier/contact/setDefault/${supplierId}/${contactId}`,
    method: 'put'
  })
}

// ==================== 供应商银行账户 ====================

// 获取银行账户列表
export function getBankAccountList(supplierId) {
  return request({
    url: `/supplier/bank/supplier/${supplierId}`,
    method: 'get'
  })
}

// 新增银行账户
export function addBankAccount(data) {
  return request({
    url: '/supplier/bank',
    method: 'post',
    data
  })
}

// 修改银行账户
export function updateBankAccount(data) {
  return request({
    url: '/supplier/bank',
    method: 'put',
    data
  })
}

// 删除银行账户
export function deleteBankAccount(id) {
  return request({
    url: `/supplier/bank/${id}`,
    method: 'delete'
  })
}

// 设置默认账户
export function setDefaultBankAccount(supplierId, accountId) {
  return request({
    url: `/supplier/bank/setDefault/${supplierId}/${accountId}`,
    method: 'put'
  })
}

// ==================== 供应商附件 ====================

// 获取附件列表
export function getAttachmentList(supplierId, category) {
  const url = category
    ? `/supplier/attachment/supplier/${supplierId}/category/${category}`
    : `/supplier/attachment/supplier/${supplierId}`
  return request({
    url,
    method: 'get'
  })
}

// 新增附件
export function addAttachment(data) {
  return request({
    url: '/supplier/attachment',
    method: 'post',
    data
  })
}

// 删除附件
export function deleteAttachment(id) {
  return request({
    url: `/supplier/attachment/${id}`,
    method: 'delete'
  })
}

// 下载附件
export function downloadAttachment(id) {
  return request({
    url: `/supplier/attachment/download/${id}`,
    method: 'post'
  })
}

// ==================== 供应商黑名单 ====================

// 获取黑名单列表
export function getBlacklistList(params) {
  return request({
    url: '/supplier/blacklist/list',
    method: 'get',
    params
  })
}

// 添加到黑名单
export function addToBlacklist(data) {
  return request({
    url: '/supplier/blacklist',
    method: 'post',
    data
  })
}

// 解除黑名单
export function removeFromBlacklist(id) {
  return request({
    url: `/supplier/blacklist/remove/${id}`,
    method: 'put'
  })
}

// 检查是否在黑名单
export function checkBlacklist(supplierId) {
  return request({
    url: `/supplier/blacklist/check/${supplierId}`,
    method: 'get'
  })
}

// ==================== 评估模板 ====================

// 获取启用的评估模板
export function getEnabledTemplates() {
  return request({
    url: '/supplier/evaluation/template/enabled',
    method: 'get'
  })
}

// 获取默认评估模板
export function getDefaultTemplate() {
  return request({
    url: '/supplier/evaluation/template/default',
    method: 'get'
  })
}

// 获取评估模板详情
export function getTemplateDetail(id) {
  return request({
    url: `/supplier/evaluation/template/${id}`,
    method: 'get'
  })
}

// 新增评估模板
export function addTemplate(data) {
  return request({
    url: '/supplier/evaluation/template',
    method: 'post',
    data
  })
}

// 修改评估模板
export function updateTemplate(data) {
  return request({
    url: '/supplier/evaluation/template',
    method: 'put',
    data
  })
}

// 删除评估模板
export function deleteTemplate(id) {
  return request({
    url: `/supplier/evaluation/template/${id}`,
    method: 'delete'
  })
}

// 设置默认模板
export function setDefaultTemplate(id) {
  return request({
    url: `/supplier/evaluation/template/setDefault/${id}`,
    method: 'put'
  })
}

// ==================== 评估任务 ====================

// 获取评估任务列表
export function getEvaluationTaskList(params) {
  return request({
    url: '/supplier/evaluation/task/list',
    method: 'get',
    params
  })
}

// 获取评估任务详情
export function getEvaluationTaskDetail(id) {
  return request({
    url: `/supplier/evaluation/task/${id}`,
    method: 'get'
  })
}

// 创建评估任务
export function createEvaluationTask(data) {
  return request({
    url: '/supplier/evaluation/task',
    method: 'post',
    data
  })
}

// 修改评估任务
export function updateEvaluationTask(data) {
  return request({
    url: '/supplier/evaluation/task',
    method: 'put',
    data
  })
}

// 删除评估任务
export function deleteEvaluationTask(id) {
  return request({
    url: `/supplier/evaluation/task/${id}`,
    method: 'delete'
  })
}

// 分配评估人
export function assignEvaluators(taskId, supplierIds, evaluatorIds) {
  return request({
    url: `/supplier/evaluation/task/${taskId}/assign`,
    method: 'post',
    params: { supplierIds, evaluatorIds }
  })
}

// 启动评估任务
export function startEvaluationTask(id) {
  return request({
    url: `/supplier/evaluation/task/start/${id}`,
    method: 'put'
  })
}

// 完成评估任务
export function completeEvaluationTask(id) {
  return request({
    url: `/supplier/evaluation/task/complete/${id}`,
    method: 'put'
  })
}

// ==================== 供应物料 ====================

// 获取供应物料列表
export function getMaterialList(params) {
  return request({
    url: '/supplier/material/list',
    method: 'get',
    params
  })
}

// 根据供应商获取物料
export function getMaterialBySupplier(supplierId) {
  return request({
    url: `/supplier/material/supplier/${supplierId}`,
    method: 'get'
  })
}

// 根据物料编码获取供应商
export function getSupplierByMaterialCode(materialCode) {
  return request({
    url: `/supplier/material/code/${materialCode}`,
    method: 'get'
  })
}

// 新增供应物料
export function addMaterial(data) {
  return request({
    url: '/supplier/material',
    method: 'post',
    data
  })
}

// 修改供应物料
export function updateMaterial(data) {
  return request({
    url: '/supplier/material',
    method: 'put',
    data
  })
}

// 删除供应物料
export function deleteMaterial(id) {
  return request({
    url: `/supplier/material/${id}`,
    method: 'delete'
  })
}

// 更新物料状态
export function updateMaterialStatus(id, status) {
  return request({
    url: `/supplier/material/status/${id}`,
    method: 'put',
    params: { status }
  })
}

// ==================== 风险规则 ====================

// 获取风险规则列表
export function getRiskRuleList(params) {
  return request({
    url: '/supplier/risk/rule/list',
    method: 'get',
    params
  })
}

// 获取启用的规则
export function getEnabledRiskRules() {
  return request({
    url: '/supplier/risk/rule/enabled',
    method: 'get'
  })
}

// 新增风险规则
export function addRiskRule(data) {
  return request({
    url: '/supplier/risk/rule',
    method: 'post',
    data
  })
}

// 修改风险规则
export function updateRiskRule(data) {
  return request({
    url: '/supplier/risk/rule',
    method: 'put',
    data
  })
}

// 删除风险规则
export function deleteRiskRule(id) {
  return request({
    url: `/supplier/risk/rule/${id}`,
    method: 'delete'
  })
}

// 更新规则启用状态
export function updateRiskRuleEnabled(id, isEnabled) {
  return request({
    url: `/supplier/risk/rule/enable/${id}`,
    method: 'put',
    params: { isEnabled }
  })
}

// 执行风险扫描
export function executeRiskScan() {
  return request({
    url: '/supplier/risk/rule/scan',
    method: 'post'
  })
}

// ==================== 供应商审批 ====================

// 提交准入申请
export function submitEntryApprove(supplierId) {
  return request({
    url: `/supplier/approve/submit/${supplierId}`,
    method: 'post'
  })
}

// 审批通过
export function approveSupplier(supplierId, approveType, opinion) {
  return request({
    url: `/supplier/approve/pass/${supplierId}`,
    method: 'post',
    params: { approveType, opinion }
  })
}

// 审批拒绝
export function rejectSupplier(supplierId, approveType, opinion) {
  return request({
    url: `/supplier/approve/reject/${supplierId}`,
    method: 'post',
    params: { approveType, opinion }
  })
}

// 获取审批记录
export function getApproveRecords(supplierId) {
  return request({
    url: `/supplier/approve/records/${supplierId}`,
    method: 'get'
  })
}

// 获取待审批列表
export function getPendingApproveList(approveType, approveLevel) {
  return request({
    url: '/supplier/approve/pending',
    method: 'get',
    params: { approveType, approveLevel }
  })
}

// ==================== 供应商全景视图 ====================

// 获取供应商全景视图
export function getPanorama(supplierId) {
  return request({
    url: `/supplier/dashboard/panorama/${supplierId}`,
    method: 'get'
  })
}

// 获取供应商概览统计
export function getDashboardOverview() {
  return request({
    url: '/supplier/dashboard/overview',
    method: 'get'
  })
}

// 获取风险分布
export function getRiskDistribution() {
  return request({
    url: '/supplier/dashboard/risk-distribution',
    method: 'get'
  })
}

// 获取风险趋势
export function getRiskTrend(period = 'month') {
  return request({
    url: '/supplier/dashboard/risk-trend',
    method: 'get',
    params: { period }
  })
}

// 获取等级分布
export function getLevelDistribution() {
  return request({
    url: '/supplier/dashboard/level-distribution',
    method: 'get'
  })
}

// 获取分类分布
export function getCategoryDistribution() {
  return request({
    url: '/supplier/dashboard/category-distribution',
    method: 'get'
  })
}

// 获取供应商看板绩效趋势
export function getSupplierDashboardPerformanceTrend(supplierId, months = 12) {
  return request({
    url: `/supplier/dashboard/performance-trend/${supplierId}`,
    method: 'get',
    params: { months }
  })
}

// 获取采购统计
export function getPurchaseStats(supplierId) {
  return request({
    url: `/supplier/dashboard/purchase-stats/${supplierId}`,
    method: 'get'
  })
}

// 获取合作历史
export function getCooperationHistory(supplierId, limit = 10) {
  return request({
    url: `/supplier/dashboard/cooperation-history/${supplierId}`,
    method: 'get',
    params: { limit }
  })
}

// 获取供应商画像
export function getProfile(supplierId) {
  return request({
    url: `/supplier/dashboard/profile/${supplierId}`,
    method: 'get'
  })
}

// 获取预警汇总
export function getAlertSummary(supplierId) {
  return request({
    url: `/supplier/dashboard/alert-summary/${supplierId}`,
    method: 'get'
  })
}

// 获取生命周期时间线
export function getLifecycleTimeline(supplierId) {
  return request({
    url: `/supplier/dashboard/lifecycle-timeline/${supplierId}`,
    method: 'get'
  })
}

// 供应商对比
export function compareSuppliers(supplierIds) {
  return request({
    url: '/supplier/dashboard/compare',
    method: 'post',
    data: supplierIds
  })
}

// 获取推荐列表
export function getRecommendList(categoryId, keyword, limit = 10) {
  return request({
    url: '/supplier/dashboard/recommend',
    method: 'get',
    params: { categoryId, keyword, limit }
  })
}

// 获取评分明细
export function getScoreDetail(supplierId, periodValue) {
  return request({
    url: `/supplier/dashboard/score-detail/${supplierId}`,
    method: 'get',
    params: { periodValue }
  })
}
