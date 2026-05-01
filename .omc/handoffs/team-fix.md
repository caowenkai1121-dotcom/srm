## Handoff: team-fix → team-verify
- **Decided**: 重命名第788行`getPerformanceTrend`为`getSupplierDashboardPerformanceTrend`解决重复导出冲突。保留第151行版本不变（供performance页面使用）。`system/user/index.vue`的分页处理器经检查已正确解构，无需修改。
- **Rejected**: 无。方案明确。
- **Risks**: `panorama/index.vue`和`archive/detail.vue`中引用了重命名后的函数，需确认全景图和归档详情页的绩效趋势图正常显示。
- **Files**: `api/supplier.js`（重命名导出）, `views/supplier/panorama/index.vue`（更新import和调用）, `views/supplier/archive/detail.vue`（更新import和调用）
- **Remaining**: 前端构建通过（29s），需重新验证全部18项检查点。
