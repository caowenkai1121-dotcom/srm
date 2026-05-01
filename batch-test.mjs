import { chromium } from 'playwright';
import fs from 'fs';

const BASE = 'http://localhost:8081';
const LOGIN_URL = `${BASE}/login`;

// All 34 pages with their routes and names
const PAGES = [
  // Dashboard
  { name: '工作台', route: '/dashboard' },
  // Supplier management
  { name: '供应商档案', route: '/supplier/profile' },
  { name: '供应商准入', route: '/supplier/onboarding' },
  { name: '供应商评估', route: '/supplier/evaluation' },
  { name: '供应商绩效', route: '/supplier/performance' },
  { name: '供应商风险', route: '/supplier/risk' },
  { name: '供应商分类', route: '/supplier/category' },
  { name: '供应商活动', route: '/supplier/activity' },
  { name: '供应商发展', route: '/supplier/development' },
  { name: '供应商ESG', route: '/supplier/esg' },
  // Procurement
  { name: '寻源需求', route: '/procurement/sourcing' },
  { name: '招标项目', route: '/procurement/bidding' },
  { name: '采购订单', route: '/procurement/order' },
  { name: '合同管理', route: '/procurement/contract' },
  // Quality
  { name: '质检标准', route: '/quality/standard' },
  { name: '来料检验', route: '/quality/inspection' },
  { name: '质量客诉', route: '/quality/complaint' },
  { name: '8D报告', route: '/quality/capa' },
  { name: '批次追溯', route: '/quality/trace' },
  // Finance
  { name: '发票管理', route: '/finance/invoice' },
  { name: '付款管理', route: '/finance/payment' },
  { name: '对账管理', route: '/finance/reconciliation' },
  // Data analysis
  { name: '采购分析', route: '/analysis/purchase' },
  { name: '供应商分析', route: '/analysis/supplier' },
  { name: '质量分析', route: '/analysis/quality' },
  // System management
  { name: '用户管理', route: '/system/user' },
  { name: '角色管理', route: '/system/role' },
  { name: '权限管理', route: '/system/permission' },
  { name: '部门管理', route: '/system/dept' },
  { name: '在线用户', route: '/system/online' },
  { name: '操作日志', route: '/system/log' },
  // Notification
  { name: '通知消息', route: '/notification' },
  // Profile
  { name: '个人中心', route: '/profile' },
  { name: '系统首页', route: '/home' },
];

// Pages that call stats/statistics endpoints
const STATS_PAGES = [
  '供应商绩效', '供应商风险', '供应商发展',
  '寻源需求', '采购订单',
  '来料检验', '质量客诉', '8D报告',
  '发票管理', '付款管理', '对账管理',
  '采购分析', '用户管理', '在线用户', '操作日志',
];

const results = [];
const errors = [];

async function run() {
  const browser = await chromium.launch({ headless: true });
  const context = await browser.newContext({
    viewport: { width: 1920, height: 1080 },
    locale: 'zh-CN',
  });
  const page = await context.newPage();

  // Collect console errors
  const consoleErrors = [];
  page.on('console', msg => {
    if (msg.type() === 'error') {
      consoleErrors.push({ page: currentPage, text: msg.text() });
    }
  });

  // Collect failed network requests
  const networkErrors = [];
  page.on('response', resp => {
    if (!resp.ok() && resp.url().includes('/api/')) {
      networkErrors.push({ page: currentPage, url: resp.url(), status: resp.status() });
    }
  });

  let currentPage = '';

  // 1. Login
  console.log('=== Logging in ===');
  await page.goto(LOGIN_URL, { waitUntil: 'networkidle', timeout: 15000 });
  await page.fill('input[placeholder*="用户名"]', 'admin');
  await page.fill('input[placeholder*="密码"]', 'admin123');
  await page.click('button:has-text("登录")');
  await page.waitForURL('**/dashboard', { timeout: 10000 });
  console.log('Login successful\n');

  // 2. Test each page
  for (const { name, route } of PAGES) {
    currentPage = name;
    console.log(`--- Testing: ${name} (${route}) ---`);

    try {
      // Navigate to page via router (use dashboard as base)
      await page.goto(`${BASE}/dashboard`, { waitUntil: 'networkidle', timeout: 10000 });
      await page.waitForTimeout(500);

      // Click sidebar menu item - use the route to find the menu
      await page.evaluate((path) => {
        const router = window.__VUE_APP__?.config?.globalProperties?.$router;
        if (router) {
          router.push(path);
        }
      }, route);

      // Alternative: use direct URL navigation
      await page.goto(`${BASE}${route}`, { waitUntil: 'networkidle', timeout: 15000 });
      await page.waitForTimeout(2000);

      const pageTitle = await page.title();
      const hasError = consoleErrors.some(e => e.page === name);
      const hasNetError = networkErrors.some(e => e.page === name);
      const hasElMessage = await page.$('.el-message--error').catch(() => false);

      const status = (hasError || hasNetError || hasElMessage) ? 'ERROR' : 'OK';
      const detail = [];

      if (hasError) {
        const pageErrors = consoleErrors.filter(e => e.page === name).map(e => e.text);
        detail.push(`Console: ${pageErrors.join('; ')}`);
      }
      if (hasNetError) {
        const pageNetErrors = networkErrors.filter(e => e.page === name).map(e => `${e.status} ${e.url}`);
        detail.push(`Network: ${pageNetErrors.join('; ')}`);
      }
      if (hasElMessage) detail.push('ElMessage error visible');

      const isStatsPage = STATS_PAGES.includes(name);
      const statsNote = isStatsPage ? ' [STATS]' : '';

      console.log(`  ${status}: ${name}${statsNote} ${detail.length ? '| ' + detail.join(' | ') : ''}`);
      results.push({ name, route, status, detail, isStatsPage });

      if (status === 'ERROR') {
        errors.push({ name, route, detail });
      }

    } catch (e) {
      console.log(`  FAIL: ${name} - ${e.message}`);
      results.push({ name, route, status: 'FAIL', detail: [e.message] });
      errors.push({ name, route, detail: [e.message] });
    }
  }

  // 3. Summary
  console.log('\n========================================');
  console.log('            TEST SUMMARY                 ');
  console.log('========================================');
  const okCount = results.filter(r => r.status === 'OK').length;
  const errCount = results.filter(r => r.status === 'ERROR' || r.status === 'FAIL').length;
  console.log(`Total pages: ${results.length}`);
  console.log(`OK: ${okCount}`);
  console.log(`ERRORS/FAILS: ${errCount}`);

  if (errors.length > 0) {
    console.log('\n--- Error Details ---');
    for (const e of errors) {
      console.log(`  [${e.name}] ${e.route}`);
      for (const d of e.detail) {
        console.log(`    - ${d}`);
      }
    }
  }

  // Save report
  const report = {
    timestamp: new Date().toISOString(),
    total: results.length,
    ok: okCount,
    errors: errCount,
    results,
    errorDetails: errors,
  };
  fs.writeFileSync('/opt/code/srm/test-report.json', JSON.stringify(report, null, 2));

  await browser.close();
  console.log('\nReport saved to test-report.json');
  process.exit(errCount > 0 ? 1 : 0);
}

run().catch(e => {
  console.error('Test runner error:', e);
  process.exit(1);
});
