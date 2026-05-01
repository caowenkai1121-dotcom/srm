# 皇家小虎 SRM 系统全面重构升级计划

> 版本: v3.0 | 日期: 2026-04-30 | 基于三份深度分析报告综合制定

---

## 一、当前系统评估总览

| 维度 | 评分 | 关键问题 |
|------|------|---------|
| 后端架构 | 6/10 | 三层架构清晰但缺少领域层，服务层过厚 |
| 后端安全 | 3/10 | 明文密码、用户ID解析错误、审计字段无效 |
| 后端代码 | 4/10 | Lombok使用不一致，大量存根方法，硬编码值 |
| 前端架构 | 5/10 | 组件复用极低，巨型组件严重(最大1828行) |
| 前端UI/UX | 6/10 | 品牌色统一，但一致性不足，无TypeScript |
| 数据库设计 | 5/10 | 81表，0外键约束，categoryIds违反1NF |
| 测试覆盖 | 1/10 | 后端0%，前端1个E2E文件 |
| 技术栈健康 | 3/10 | Java 8 + Spring Boot 2.7 接近EOL |
| **综合评分** | **4.5/10** | **需要全面重构升级** |

---

## 二、重构升级目标

### 2.1 后端升级目标
- **技术栈现代化**: Java 17 + Spring Boot 3.2 + Spring Security 6 + MyBatis-Plus 3.5.5
- **架构升级**: 引入 DDD 分层(接口层/应用层/领域层/基础设施层)
- **安全加固**: 修复所有P0/P1安全漏洞，增加XSS过滤、接口限流、敏感数据加密
- **功能完善**: 实现存根方法，引入工作流引擎(Flowable)，集成消息通知

### 2.2 前端升级目标
- **技术栈升级**: Vue 3.4 + TypeScript + Element Plus 2.5 + Vite 5
- **架构重构**: 抽象 composables，拆分巨型组件，建立通用组件库
- **UI/UX 升级**: 简洁优雅的设计语言，一致的操作体验，完整的响应式适配
- **开发体验**: TypeScript 类型安全，ESLint + Prettier 规范，单元测试覆盖

### 2.3 数据库升级目标
- 添加外键约束保证数据完整性
- 修复反模式设计(categoryIds → 关联表)
- 补充缺失索引
- 敏感字段加密存储

---

## 三、重构升级路线图

### 阶段一：安全修复与代码规范 (P0/P1) — 预计 2天
**优先级: 严重**

| # | 任务 | 类型 | 文件 |
|---|------|------|------|
| 1.1 | 修复 resetPassword 明文密码 → 使用 passwordEncoder.encode() | Bug修复 | SysUserServiceImpl.java |
| 1.2 | 修复 SecurityUtils.getCurrentUserId() → 从JWT Claims解析 | Bug修复 | SecurityUtils.java |
| 1.3 | 实现 SecurityUtils.getCurrentSupplierId() | 功能实现 | SecurityUtils.java |
| 1.4 | 修复 MyMetaObjectHandler → 从SecurityContext获取真实用户 | Bug修复 | MyMetaObjectHandler.java |
| 1.5 | JWT密钥移至环境变量 | 安全加固 | application.yml, JwtUtils.java |
| 1.6 | CORS限制为具体域名 | 安全加固 | WebConfig.java |
| 1.7 | 统一使用Lombok @Data替换手工getter/setter | 代码规范 | Supplier.java, SupplierSaveDTO.java, SupplierVO.java |
| 1.8 | 添加 @EnableScheduling 使定时任务生效 | Bug修复 | SrmApplication.java |

### 阶段二：技术栈升级 (Spring Boot 3 + Java 17) — 预计 5天
**优先级: 高**

| # | 任务 | 类型 |
|---|------|------|
| 2.1 | pom.xml 升级: Java 17, Spring Boot 3.2, 依赖版本升级 | 升级 |
| 2.2 | javax.* → jakarta.* 全面替换 (50+文件) | 迁移 |
| 2.3 | WebSecurityConfigurerAdapter → SecurityFilterChain Bean | 迁移 |
| 2.4 | Swagger springfox → springdoc-openapi 迁移 | 迁移 |
| 2.5 | MyBatis-Plus 升级到 Spring Boot 3 兼容版本 | 升级 |
| 2.6 | Spring Data Redis API 适配 | 迁移 |
| 2.7 | 编译验证与集成测试 | 验证 |

### 阶段三：前端技术栈升级与架构重构 — 预计 5天
**优先级: 高**

| # | 任务 | 类型 |
|---|------|------|
| 3.1 | 引入 TypeScript，定义核心类型接口 | 新建 |
| 3.2 | 抽象 useTable / useForm / useDetail composables | 重构 |
| 3.3 | 拆分巨型组件 (bidding→向导/列表/详情, sourcing→tab分离) | 重构 |
| 3.4 | 建立通用组件库 (SearchBar, TableCard, FormDialog, StatCard) | 新建 |
| 3.5 | 统一API调用规范，修复18个页面绕过API层问题 | 修复 |
| 3.6 | Vite 5 升级 + 构建优化 (manualChunks, ECharts按需引入) | 优化 |
| 3.7 | Element Plus 图标按需引入 | 优化 |

### 阶段四：数据库与数据层优化 — 预计 3天
**优先级: 高**

| # | 任务 | 类型 |
|---|------|------|
| 4.1 | 添加核心表外键约束 (supplier, contract, purchase_order, 等) | 数据库 |
| 4.2 | categoryIds 逗号分隔 → supplier_category_rel 关联表迁移 | 数据库 |
| 4.3 | 补充缺失索引 (supplier表5个+索引, 其他表业务索引) | 数据库 |
| 4.4 | 敏感字段加密 (bank_account, tax_number, contact_phone) | 加密 |
| 4.5 | database migration 工具引入 (Flyway) | 工具引入 |

### 阶段五：后端功能完善 — 预计 5天
**优先级: 中**

| # | 任务 | 类型 |
|---|------|------|
| 5.1 | 实现风险扫描存根方法 (交付延迟/取消率/质量/退货率) | 功能实现 |
| 5.2 | 供应商编码生成改用雪花算法 | 修复 |
| 5.3 | 引入接口限流 (Bucket4j/Guava RateLimiter) | 安全 |
| 5.4 | 添加XSS过滤器 | 安全 |
| 5.5 | 实现文件上传安全检查 (类型/大小/病毒扫描) | 安全 |
| 5.6 | 密码策略增强 (复杂度/过期/历史检查) | 安全 |
| 5.7 | 操作日志完善 (记录IP/参数/耗时) | 功能增强 |

### 阶段六：前端UI/UX全面升级 — 预计 5天
**优先级: 中**

| # | 任务 | 类型 |
|---|------|------|
| 6.1 | 全新仪表盘 (数据大屏风格，全屏模式) | 新建 |
| 6.2 | 供应商档案页面重构 (全景视图/360画像) | 重构 |
| 6.3 | 供应商自助门户完善 (订单/质量/财务协同) | 新建 |
| 6.4 | 消息中心实时推送 (WebSocket集成) | 新建 |
| 6.5 | 全局搜索组件 (跨模块关键词搜索) | 新建 |
| 6.6 | 统一的暗色/亮色主题切换 | 新建 |
| 6.7 | 打印模板 (合同/报价单/订单) | 新建 |
| 6.8 | 移动端响应式适配增强 | 增强 |

### 阶段七：测试体系建设 — 预计 3天
**优先级: 中**

| # | 任务 | 类型 |
|---|------|------|
| 7.1 | 后端 Service 层单元测试 (覆盖率 > 60%) | 测试 |
| 7.2 | 后端 Controller 层集成测试 | 测试 |
| 7.3 | 前端组件单元测试 (Vitest) | 测试 |
| 7.4 | 前端 E2E 测试 (Playwright, 核心流程) | 测试 |
| 7.5 | API 契约测试 | 测试 |

### 阶段八：部署与交付 — 预计 2天
**优先级: 中**

| # | 任务 | 类型 |
|---|------|------|
| 8.1 | docker-compose.yml 完整编排 | 部署 |
| 8.2 | 多阶段 Docker 构建 (前后端) | 部署 |
| 8.3 | 环境变量/密钥管理规范化 | 部署 |
| 8.4 | 健康检查完善 (依赖服务检测) | 部署 |
| 8.5 | 交付文档与部署手册 | 文档 |

---

## 四、技术决策记录

| 决策 | 选择 | 参考依据 |
|------|------|---------|
| 后端框架 | Spring Boot 3.2 | 最新稳定版，Spring 6 核心 |
| Java 版本 | Java 17 LTS | 长期支持，现代化特性 |
| 安全框架 | Spring Security 6 | SB3内置，声明式+函数式配置 |
| API 文档 | springdoc-openapi 2.3 | springfox已停维护 |
| 工作流引擎 | Flowable 7.0 | 轻量级，Spring Boot原生集成 |
| 前端语言 | TypeScript 5.3 | 类型安全，减少运行时错误 |
| 构建工具 | Vite 5 | 更快HMR，更好Tree Shaking |
| 数据库版本 | Flyway 9 | 成熟稳定，Spring Boot集成好 |
| 限流方案 | Bucket4j + Redis | 分布式限流，令牌桶算法 |
| 密码加密 | BCrypt (strength=12) | 行业标准 |

### 参考的业界优秀SRM系统
- **SAP Ariba**: 供应商全生命周期管理、寻源到付款全流程
- **Coupa**: 支出分析、供应商协同门户、AI智能推荐
- **Jaggaer**: 合同全生命周期、风险管理、合规审查
- **甄云科技**: 国内SRM标杆，供应商360画像、移动端协同
- **企企通**: 供应商绩效评估、质量协同、财务对账

---

## 五、风险与缓解

| 风险 | 概率 | 影响 | 缓解措施 |
|------|------|------|---------|
| Spring Boot 3迁移兼容性问题 | 中 | 高 | 逐模块升级，充分测试 |
| 数据库迁移数据丢失 | 低 | 高 | 先备份，Flyway迁移脚本验证 |
| 前端重构引入回归bug | 中 | 中 | TypeScript类型检查 + E2E测试 |
| 开发周期过长 | 中 | 中 | 并行开发，功能优先级排序 |
| Docker环境差异 | 低 | 中 | 多阶段构建，统一基础镜像 |

---

## 六、成功标准

- [ ] 所有 P0/P1 安全漏洞已修复
- [ ] 后端编译通过 (mvn clean package -DskipTests)
- [ ] 前端构建成功 (npm run build 无错误)
- [ ] Docker 一键启动所有服务
- [ ] 核心业务流程端到端验证通过 (供应商准入→寻源→合同→订单→质量→财务)
- [ ] 后端 Service 层测试覆盖率 > 60%
- [ ] 前端 TypeScript strict 模式通过
- [ ] 无严重或高危安全漏洞
- [ ] 交付文档完整

---

## 七、总时间预估

| 阶段 | 预计时间 | 并行度 |
|------|---------|--------|
| 安全修复与代码规范 | 2天 | 可并行 |
| 后端技术栈升级 | 5天 | 与前端独立并行 |
| 前端架构重构 | 5天 | 与后端独立并行 |
| 数据库优化 | 3天 | 可并行 |
| 后端功能完善 | 5天 | 依赖阶段二 |
| 前端UI/UX升级 | 5天 | 依赖阶段三 |
| 测试体系建设 | 3天 | 依赖阶段五六 |
| 部署与交付 | 2天 | 依赖阶段七 |
| **总计** | **30天** | **并行后约15-20工作日** |
