## Handoff: Stage 3 Complete → Stage 4 (数据库优化)

### Decided
- TypeScript ~5.5 + vue-tsc 2.x 组合（兼容 Vite 4.4）
- 增量迁移：核心基础设施转 TS（utils, composables, router, main），API 和 Vue 组件保持 JS 兼容
- 严格模式开启（strict: true）
- Element Plus 本地化通过 `as any` 绕过严格类型（zh-cn.mjs 无类型声明）
- 扩展 axios InternalAxiosRequestConfig 以支持 `silent` 属性

### Rejected
- 一次性全量 JS→TS 转换（57 个 Vue 文件工作量过大，风险高）
- Vite 5 升级（与 vue-tsc TypeScript 模式兼容性校验成本高，留给 Stage 6）
- TSX 格式（项目已有大量 SFC，迁移 TSX 收益不大）

### Files Created
- **tsconfig.json / tsconfig.node.json**: TypeScript 配置
- **src/env.d.ts**: Vue SFC、SCSS、Element Plus locale 类型声明
- **src/types/api.d.ts**: ApiResponse, PageResult, PageParams, UserInfo, Supplier 等类型
- **src/composables/useTable.ts**: 泛型化 useTable composable
- **src/composables/useForm.ts**: 泛型化 useForm composable

### Files Migrated (JS → TS)
- **vite.config.js → vite.config.ts**
- **src/main.js → src/main.ts**
- **src/router/index.js → src/router/index.ts**
- **src/utils/request.js → src/utils/request.ts** (含 axios silent 扩展)
- **src/utils/auth.js → src/utils/auth.ts**

### Verification
- `vue-tsc --noEmit`: 零错误
- `vite build`: 构建成功 (27s)
- `npm run build`: 组合类型检查+构建

### Remaining for Stage 4
- 数据库外键约束添加
- 索引优化
- 视图创建（供应商绩效汇总等）
- 数据完整性检查
