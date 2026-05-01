import request from '@/utils/request'

// ==================== 招标项目管理 ====================

// 获取招标项目列表
export function getBidProjectList(params) {
  return request({
    url: '/bidding/project/list',
    method: 'get',
    params
  })
}

// 获取招标项目详情
export function getBidProjectDetail(id) {
  return request({
    url: `/bidding/project/${id}`,
    method: 'get'
  })
}

// 新增招标项目
export function addBidProject(data) {
  return request({
    url: '/bidding/project',
    method: 'post',
    data
  })
}

// 修改招标项目
export function updateBidProject(data) {
  return request({
    url: '/bidding/project',
    method: 'put',
    data
  })
}

// 删除招标项目
export function deleteBidProject(ids) {
  return request({
    url: `/bidding/project/${ids}`,
    method: 'delete'
  })
}

// 发布招标
export function publishBidProject(id) {
  return request({
    url: `/bidding/project/publish/${id}`,
    method: 'post'
  })
}

// 撤销招标
export function revokeBidProject(id) {
  return request({
    url: `/bidding/project/revoke/${id}`,
    method: 'post'
  })
}

// 克隆招标项目
export function cloneBidProject(id) {
  return request({
    url: `/bidding/project/clone/${id}`,
    method: 'post'
  })
}

// ==================== 物料明细管理 ====================

// 获取招标物料明细列表
export function getBidProjectItems(projectId) {
  return request({
    url: `/bidding/project/item/list/${projectId}`,
    method: 'get'
  })
}

// 保存招标物料明细
export function saveBidProjectItems(projectId, data) {
  return request({
    url: `/bidding/project/item/save/${projectId}`,
    method: 'post',
    data
  })
}

// 删除招标物料明细
export function deleteBidProjectItems(itemIds) {
  return request({
    url: `/bidding/project/item/${itemIds}`,
    method: 'delete'
  })
}

// ==================== 文件管理 ====================

// 获取招标文件列表
export function getBidProjectFiles(projectId) {
  return request({
    url: `/bidding/project/file/list/${projectId}`,
    method: 'get'
  })
}

// 删除招标文件
export function deleteBidProjectFile(fileId) {
  return request({
    url: `/bidding/project/file/${fileId}`,
    method: 'delete'
  })
}

// 下载招标文件
export function downloadBidProjectFile(fileId) {
  return request({
    url: `/bidding/project/file/download/${fileId}`,
    method: 'get'
  })
}

// ==================== 邀请供应商管理 ====================

// 获取邀请供应商列表
export function getInviteSuppliers(projectId) {
  return request({
    url: `/bidding/project/invite/list/${projectId}`,
    method: 'get'
  })
}

// 添加邀请供应商
export function addInviteSuppliers(projectId, supplierIds) {
  return request({
    url: `/bidding/project/invite/${projectId}`,
    method: 'post',
    data: supplierIds
  })
}

// 发送邀请通知
export function sendInviteNotification(projectId, supplierId) {
  return request({
    url: `/bidding/project/invite/send/${projectId}/${supplierId}`,
    method: 'post'
  })
}

// 批量发送邀请通知
export function sendInviteNotifications(projectId) {
  return request({
    url: `/bidding/project/invite/send-all/${projectId}`,
    method: 'post'
  })
}

// 撤回邀请
export function cancelInvite(projectId, supplierId) {
  return request({
    url: `/bidding/project/invite/${projectId}/${supplierId}`,
    method: 'delete'
  })
}

// ==================== 投标管理 ====================

// 投标
export function submitBid(projectId, data) {
  return request({
    url: `/bidding/project/bid/${projectId}`,
    method: 'post',
    data
  })
}

// 获取供应商可见的招标项目
export function getSupplierBidProjects() {
  return request({
    url: '/bidding/project/supplier',
    method: 'get'
  })
}

// 获取投标记录列表
export function getBidRecords(projectId) {
  return request({
    url: `/bidding/project/records/${projectId}`,
    method: 'get'
  })
}

// 获取供应商投标记录
export function getSupplierBidRecords() {
  return request({
    url: '/bidding/project/supplier/records',
    method: 'get'
  })
}

// 获取投标详情
export function getTenderDetail(tenderId) {
  return request({
    url: `/bidding/project/tender/${tenderId}`,
    method: 'get'
  })
}

// ==================== 开标管理 ====================

// 开标
export function openBidProject(id) {
  return request({
    url: `/bidding/project/open/${id}`,
    method: 'post'
  })
}

// 获取开标记录
export function getOpeningRecords(projectId) {
  return request({
    url: `/bidding/project/opening/${projectId}`,
    method: 'get'
  })
}

// 废标处理
export function invalidBid(tenderId, invalidReason) {
  return request({
    url: `/bidding/project/invalid/${tenderId}`,
    method: 'post',
    params: { invalidReason }
  })
}

// ==================== 评标管理 ====================

// 获取评标委员会
export function getEvaluationCommittee(projectId) {
  return request({
    url: `/bidding/project/committee/${projectId}`,
    method: 'get'
  })
}

// 设置评标委员会
export function setEvaluationCommittee(data) {
  return request({
    url: '/bidding/project/committee',
    method: 'post',
    data
  })
}

// 获取评标标准
export function getEvaluationCriteria(projectId) {
  return request({
    url: `/bidding/project/criteria/${projectId}`,
    method: 'get'
  })
}

// 设置评标标准
export function setEvaluationCriteria(data) {
  return request({
    url: '/bidding/project/criteria',
    method: 'post',
    data
  })
}

// 评委提交评分
export function submitEvaluationScore(data) {
  return request({
    url: '/bidding/project/score',
    method: 'post',
    data
  })
}

// 获取评委评分情况
export function getEvaluatorScores(projectId, evaluatorId) {
  return request({
    url: `/bidding/project/score/${projectId}/${evaluatorId}`,
    method: 'get'
  })
}

// 计算评标结果
export function calculateEvaluationResult(projectId) {
  return request({
    url: `/bidding/project/calculate/${projectId}`,
    method: 'post'
  })
}

// 获取评标结果
export function getEvaluationResults(projectId) {
  return request({
    url: `/bidding/project/result/${projectId}`,
    method: 'get'
  })
}

// ==================== 定标管理 ====================

// 定标
export function awardBidProject(id, data) {
  return request({
    url: `/bidding/project/award/${id}`,
    method: 'post',
    data
  })
}

// 获取定标记录
export function getAwardRecord(projectId) {
  return request({
    url: `/bidding/project/award-record/${projectId}`,
    method: 'get'
  })
}

// 发送中标通知书
export function sendAwardNotice(projectId) {
  return request({
    url: `/bidding/project/notice/${projectId}`,
    method: 'post'
  })
}

// 退还保证金
export function refundBond(projectId, supplierId) {
  return request({
    url: `/bidding/project/bond/refund/${projectId}/${supplierId}`,
    method: 'post'
  })
}

// ==================== 公告管理 ====================

// 获取公告列表
export function getAnnouncements(projectId) {
  return request({
    url: `/bidding/project/announcement/${projectId}`,
    method: 'get'
  })
}

// 保存公告
export function saveAnnouncement(data) {
  return request({
    url: '/bidding/project/announcement',
    method: 'post',
    data
  })
}

// 发布公告
export function publishAnnouncement(id) {
  return request({
    url: `/bidding/project/announcement/publish/${id}`,
    method: 'post'
  })
}

// 删除公告
export function deleteAnnouncement(id) {
  return request({
    url: `/bidding/project/announcement/${id}`,
    method: 'delete'
  })
}

// ==================== 历史价格 ====================

// 查询历史价格
export function getHistoryPrices(params) {
  return request({
    url: '/bidding/project/history-price',
    method: 'get',
    params
  })
}

// ==================== 模板管理 ====================

// 获取模板列表
export function getTemplates(templateType) {
  return request({
    url: '/bidding/project/template',
    method: 'get',
    params: { templateType }
  })
}

// 保存模板
export function saveTemplate(data) {
  return request({
    url: '/bidding/project/template',
    method: 'post',
    data
  })
}

// 删除模板
export function deleteTemplate(id) {
  return request({
    url: `/bidding/project/template/${id}`,
    method: 'delete'
  })
}

// ==================== 合同与订单 ====================

// 从招标项目创建合同
export function createContractFromProject(projectId) {
  return request({
    url: `/contract/createFromProject/${projectId}`,
    method: 'post'
  })
}

// 从招标项目创建采购订单
export function createOrderFromProject(projectId) {
  return request({
    url: '/purchase/order/createFromProject/' + projectId,
    method: 'post'
  })
}
