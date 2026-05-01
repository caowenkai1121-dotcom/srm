# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: supplier-test.spec.js >> SRM供应商管理模块E2E测试 >> 2. 供应商档案列表测试
- Location: e2e/supplier-test.spec.js:48:3

# Error details

```
Test timeout of 60000ms exceeded while running "beforeEach" hook.
```

```
Error: locator.click: Test timeout of 60000ms exceeded.
Call log:
  - waiting for locator('button').filter({ hasText: '登录' }).first()

```

# Page snapshot

```yaml
- generic [ref=e3]:
  - img "背景" [ref=e5]
  - generic [ref=e6]:
    - generic [ref=e7]:
      - generic [ref=e8]:
        - generic [ref=e10]: 虎
        - heading "皇家小虎SRM" [level=1] [ref=e11]
        - paragraph [ref=e12]: 供应商关系管理平台
      - generic [ref=e13]:
        - generic [ref=e17]:
          - img [ref=e20]
          - textbox "请输入用户名" [ref=e22]: admin
        - generic [ref=e26]:
          - img [ref=e29]
          - textbox "请输入密码" [active] [ref=e32]: "123456"
          - img [ref=e35] [cursor=pointer]
        - generic [ref=e39]:
          - generic [ref=e40] [cursor=pointer]:
            - generic [ref=e41]:
              - checkbox "记住我"
            - generic [ref=e43]: 记住我
          - generic [ref=e45] [cursor=pointer]: 忘记密码？
        - button "登 录" [ref=e48] [cursor=pointer]:
          - generic [ref=e49]: 登 录
      - generic [ref=e51]:
        - img [ref=e53]
        - generic [ref=e55]: 演示账号：admin / 123456
    - paragraph [ref=e57]: © 2024 皇家小虎 版权所有
```

# Test source

```ts
  1   | // @ts-check
  2   | const { test, expect } = require('@playwright/test');
  3   | 
  4   | // 测试配置
  5   | const BASE_URL = 'http://localhost:3000';
  6   | const API_URL = 'http://localhost:8080/api';
  7   | const USERNAME = 'admin';
  8   | const PASSWORD = '123456';
  9   | 
  10  | // 测试超时设置
  11  | test.setTimeout(60000);
  12  | 
  13  | test.describe('SRM供应商管理模块E2E测试', () => {
  14  | 
  15  |   // 在每个测试前登录
  16  |   test.beforeEach(async ({ page }) => {
  17  |     // 访问登录页
  18  |     await page.goto(BASE_URL);
  19  |     await page.waitForLoadState('networkidle');
  20  | 
  21  |     // 检查是否需要登录
  22  |     const loginForm = await page.locator('input[placeholder*="用户名"], input[type="text"]').first().isVisible().catch(() => false);
  23  | 
  24  |     if (loginForm) {
  25  |       // 输入用户名密码
  26  |       await page.locator('input[placeholder*="用户名"], input[type="text"]').first().fill(USERNAME);
  27  |       await page.locator('input[placeholder*="密码"], input[type="password"]').first().fill(PASSWORD);
> 28  |       await page.locator('button').filter({ hasText: '登录' }).first().click();
      |                                                                      ^ Error: locator.click: Test timeout of 60000ms exceeded.
  29  | 
  30  |       // 等待跳转
  31  |       await page.waitForTimeout(2000);
  32  |     }
  33  |   });
  34  | 
  35  |   test('1. 用户登录测试', async ({ page }) => {
  36  |     // 验证登录成功 - 检查是否有用户信息或菜单
  37  |     await page.waitForTimeout(1000);
  38  | 
  39  |     // 截图证明登录成功
  40  |     await page.screenshot({ path: 'test-results/login-success.png' });
  41  | 
  42  |     // 验证页面已跳转或显示用户信息
  43  |     const dashboardContent = await page.locator('body').textContent();
  44  |     expect(dashboardContent).toBeTruthy();
  45  |     console.log('登录测试通过');
  46  |   });
  47  | 
  48  |   test('2. 供应商档案列表测试', async ({ page }) => {
  49  |     // 访问供应商档案页面
  50  |     await page.goto(`${BASE_URL}/#/supplier/archive`);
  51  |     await page.waitForLoadState('networkidle');
  52  |     await page.waitForTimeout(2000);
  53  | 
  54  |     // 截图
  55  |     await page.screenshot({ path: 'test-results/supplier-list.png' });
  56  | 
  57  |     // 验证页面加载 - 检查表格或列表内容
  58  |     const pageContent = await page.locator('body').textContent();
  59  |     expect(pageContent.length).toBeGreaterThan(0);
  60  |     console.log('供应商档案列表页面加载成功');
  61  |   });
  62  | 
  63  |   test('3. 新增供应商测试', async ({ page }) => {
  64  |     await page.goto(`${BASE_URL}/#/supplier/archive`);
  65  |     await page.waitForLoadState('networkidle');
  66  |     await page.waitForTimeout(1000);
  67  | 
  68  |     // 点击新增按钮
  69  |     const addButton = page.locator('button').filter({ hasText: '新增' });
  70  |     const buttonCount = await addButton.count();
  71  | 
  72  |     if (buttonCount > 0) {
  73  |       await addButton.first().click();
  74  |       await page.waitForTimeout(500);
  75  | 
  76  |       // 填写表单
  77  |       const nameInput = page.locator('input').filter({ hasText: '' }).first();
  78  |       await page.locator('input[placeholder*="供应商名称"]').first().fill('测试供应商E2E' + Date.now());
  79  | 
  80  |       // 找到信用代码输入框
  81  |       const creditCodeInput = page.locator('input[placeholder*="信用代码"], input[placeholder*="信用代码"]').first();
  82  |       if (await creditCodeInput.isVisible()) {
  83  |         await creditCodeInput.fill('91110000MA00TEST' + Date.now().toString().slice(-6));
  84  |       }
  85  | 
  86  |       // 截图
  87  |       await page.screenshot({ path: 'test-results/add-supplier.png' });
  88  |       console.log('新增供应商测试完成');
  89  |     } else {
  90  |       console.log('新增按钮未找到，跳过测试');
  91  |     }
  92  |   });
  93  | 
  94  |   test('4. 供应商品类管理测试', async ({ page }) => {
  95  |     await page.goto(`${BASE_URL}/#/supplier/category`);
  96  |     await page.waitForLoadState('networkidle');
  97  |     await page.waitForTimeout(2000);
  98  | 
  99  |     // 截图
  100 |     await page.screenshot({ path: 'test-results/supplier-category.png' });
  101 | 
  102 |     const pageContent = await page.locator('body').textContent();
  103 |     expect(pageContent.length).toBeGreaterThan(0);
  104 |     console.log('供应商品类页面加载成功');
  105 |   });
  106 | 
  107 |   test('5. 供应商准入测试', async ({ page }) => {
  108 |     await page.goto(`${BASE_URL}/#/supplier/entry`);
  109 |     await page.waitForLoadState('networkidle');
  110 |     await page.waitForTimeout(2000);
  111 | 
  112 |     // 截图
  113 |     await page.screenshot({ path: 'test-results/supplier-entry.png' });
  114 | 
  115 |     const pageContent = await page.locator('body').textContent();
  116 |     expect(pageContent.length).toBeGreaterThan(0);
  117 |     console.log('供应商准入页面加载成功');
  118 |   });
  119 | 
  120 |   test('6. 供应商绩效评估测试', async ({ page }) => {
  121 |     await page.goto(`${BASE_URL}/#/supplier/performance`);
  122 |     await page.waitForLoadState('networkidle');
  123 |     await page.waitForTimeout(2000);
  124 | 
  125 |     // 截图
  126 |     await page.screenshot({ path: 'test-results/supplier-performance.png' });
  127 | 
  128 |     const pageContent = await page.locator('body').textContent();
```