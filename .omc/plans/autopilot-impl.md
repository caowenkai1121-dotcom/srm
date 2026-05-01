# SRM系统升级实施计划

## 1. 实施策略

采用渐进式升级策略，优先完成核心功能，确保系统持续可用。

## 2. 任务分解

### 阶段一：供应商管理核心完善（P0）

#### 任务1.1：供应商绩效评估模块完善
**文件清单**：
- 后端：`SupplierPerformanceService.java`, `SupplierEvaluationController.java`
- 前端：`src/views/supplier/performance/index.vue`
- 数据库：新增评估维度表、评估记录表

**实现内容**：
1. 多维度评估模型（质量、成本、交付、服务、技术）
2. 权重可配置
3. 自动评分计算
4. 评估周期管理
5. 评估历史对比

#### 任务1.2：供应商风险管理模块完善
**文件清单**：
- 后端：`SupplierRiskService.java`, `SupplierRiskRuleService.java`
- 前端：`src/views/supplier/risk/index.vue`
- 定时任务：`SupplierRiskScanTask.java`

**实现内容**：
1. 风险规则配置增强
2. 风险自动扫描定时任务
3. 风险预警通知
4. 风险处理跟踪
5. 供应商画像

#### 任务1.3：供应商档案完善
**文件清单**：
- 后端：`SupplierController.java`, `SupplierService.java`
- 前端：`src/views/supplier/archive/index.vue`, `detail.vue`

**实现内容**：
1. 扩展信息字段
2. 资质证书管理
3. 供应物料清单
4. 供应商全景视图优化

### 阶段二：采购寻源模块完善（P0）

#### 任务2.1：招投标流程优化
**文件清单**：
- 后端：`BidProjectService.java`, `BidProjectController.java`
- 前端：`src/views/procurement/bidding/index.vue`
- 新增：`src/views/bidding/evaluation/index.vue`

**实现内容**：
1. 招标公告发布
2. 评分表UI优化
3. 评标报告生成
4. 多轮竞价支持

#### 任务2.2：询价管理完善
**文件清单**：
- 后端：`SourcingInquiryService.java`
- 前端：`src/views/procurement/sourcing/index.vue`

**实现内容**：
1. 报价对比分析优化
2. 历史价格参考
3. 询价模板

### 阶段三：合同与订单管理（P1）

#### 任务3.1：合同管理完善
**文件清单**：
- 后端：`ContractService.java`, `ContractController.java`
- 前端：`src/views/procurement/contract/index.vue`

**实现内容**：
1. 合同起草向导
2. 合同审批流程
3. 履约进度跟踪
4. 合同变更管理

#### 任务3.2：采购订单完善
**文件清单**：
- 后端：`PurchaseOrderService.java`
- 前端：`src/views/procurement/order/index.vue`

**实现内容**：
1. 从合同生成订单
2. 订单确认流程
3. 收货确认

### 阶段四：质量与财务管理（P1）

#### 任务4.1：质量管理完善
**文件清单**：
- 后端：`QualityInspectionService.java`, `QualityComplaintService.java`
- 前端：`src/views/quality/**/*.vue`

**实现内容**：
1. 检验记录完善
2. 不合格处理流程
3. 批次追溯优化

#### 任务4.2：财务协同完善
**文件清单**：
- 后端：`FinanceReconciliationService.java`, `FinanceInvoiceService.java`
- 前端：`src/views/finance/**/*.vue`

**实现内容**：
1. 对账单自动生成
2. 发票管理完善
3. 付款跟踪

### 阶段五：数据分析完善（P0）

#### 任务5.1：数据分析模块完善
**文件清单**：
- 后端：`AnalysisController.java`, `AnalysisService.java`
- 前端：`src/views/analysis/**/*.vue`

**实现内容**：
1. 采购趋势分析优化
2. 供应商绩效排名
3. 成本分析
4. 风险分析

### 阶段六：前端UI优化（P0）

#### 任务6.1：全局样式优化
**实现内容**：
1. 统一主题色
2. 卡片样式统一
3. 表格组件优化
4. 表单样式优化

#### 任务6.2：交互体验优化
**实现内容**：
1. 加载状态
2. 操作反馈
3. 表单验证
4. 快捷操作

## 3. 执行顺序

```
[1.1] → [1.2] → [1.3] → [5.1] → [2.1] → [2.2] → [3.1] → [3.2] → [4.1] → [4.2] → [6.1] → [6.2]
```

## 4. 技术实现要点

### 4.1 后端开发规范
- Controller只做参数校验和结果封装
- Service处理业务逻辑
- 使用@Transactional管理事务
- 统一异常处理
- 统一返回格式

### 4.2 前端开发规范
- 组件化开发
- 使用Composition API
- 统一请求封装
- 状态管理使用Pinia
- 样式使用SCSS

### 4.3 数据库规范
- 表名使用下划线命名
- 字段使用下划线命名
- 必备字段：id, create_time, update_time, create_by, update_by, deleted
- 使用逻辑删除

## 5. 测试计划

### 5.1 单元测试
- Service层测试覆盖
- 核心业务逻辑测试

### 5.2 集成测试
- API接口测试
- 业务流程测试

### 5.3 E2E测试
- 核心业务流程E2E
- 用户操作流程E2E

## 6. 交付物

1. 完整可运行的SRM系统
2. API文档
3. 部署文档
4. 测试报告

---

**计划版本**: v1.0
**创建日期**: 2026-04-29
