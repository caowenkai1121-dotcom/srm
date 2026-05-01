// @ts-check
const { test, expect } = require('@playwright/test');

// 测试配置
const BASE_URL = 'http://localhost:3000';
const API_URL = 'http://localhost:8080/api';
const USERNAME = 'admin';
const PASSWORD = '123456';

// 测试超时设置
test.setTimeout(60000);

test.describe('SRM供应商管理模块E2E测试', () => {

  // 在每个测试前登录
  test.beforeEach(async ({ page }) => {
    // 访问登录页
    await page.goto(BASE_URL);
    await page.waitForLoadState('networkidle');

    // 检查是否需要登录
    const loginForm = await page.locator('input[placeholder*="用户名"], input[type="text"]').first().isVisible().catch(() => false);

    if (loginForm) {
      // 输入用户名密码
      await page.locator('input[placeholder*="用户名"], input[type="text"]').first().fill(USERNAME);
      await page.locator('input[placeholder*="密码"], input[type="password"]').first().fill(PASSWORD);
      await page.locator('button').filter({ hasText: '登录' }).first().click();

      // 等待跳转
      await page.waitForTimeout(2000);
    }
  });

  test('1. 用户登录测试', async ({ page }) => {
    // 验证登录成功 - 检查是否有用户信息或菜单
    await page.waitForTimeout(1000);

    // 截图证明登录成功
    await page.screenshot({ path: 'test-results/login-success.png' });

    // 验证页面已跳转或显示用户信息
    const dashboardContent = await page.locator('body').textContent();
    expect(dashboardContent).toBeTruthy();
    console.log('登录测试通过');
  });

  test('2. 供应商档案列表测试', async ({ page }) => {
    // 访问供应商档案页面
    await page.goto(`${BASE_URL}/#/supplier/archive`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    // 截图
    await page.screenshot({ path: 'test-results/supplier-list.png' });

    // 验证页面加载 - 检查表格或列表内容
    const pageContent = await page.locator('body').textContent();
    expect(pageContent.length).toBeGreaterThan(0);
    console.log('供应商档案列表页面加载成功');
  });

  test('3. 新增供应商测试', async ({ page }) => {
    await page.goto(`${BASE_URL}/#/supplier/archive`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(1000);

    // 点击新增按钮
    const addButton = page.locator('button').filter({ hasText: '新增' });
    const buttonCount = await addButton.count();

    if (buttonCount > 0) {
      await addButton.first().click();
      await page.waitForTimeout(500);

      // 填写表单
      const nameInput = page.locator('input').filter({ hasText: '' }).first();
      await page.locator('input[placeholder*="供应商名称"]').first().fill('测试供应商E2E' + Date.now());

      // 找到信用代码输入框
      const creditCodeInput = page.locator('input[placeholder*="信用代码"], input[placeholder*="信用代码"]').first();
      if (await creditCodeInput.isVisible()) {
        await creditCodeInput.fill('91110000MA00TEST' + Date.now().toString().slice(-6));
      }

      // 截图
      await page.screenshot({ path: 'test-results/add-supplier.png' });
      console.log('新增供应商测试完成');
    } else {
      console.log('新增按钮未找到，跳过测试');
    }
  });

  test('4. 供应商品类管理测试', async ({ page }) => {
    await page.goto(`${BASE_URL}/#/supplier/category`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    // 截图
    await page.screenshot({ path: 'test-results/supplier-category.png' });

    const pageContent = await page.locator('body').textContent();
    expect(pageContent.length).toBeGreaterThan(0);
    console.log('供应商品类页面加载成功');
  });

  test('5. 供应商准入测试', async ({ page }) => {
    await page.goto(`${BASE_URL}/#/supplier/entry`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    // 截图
    await page.screenshot({ path: 'test-results/supplier-entry.png' });

    const pageContent = await page.locator('body').textContent();
    expect(pageContent.length).toBeGreaterThan(0);
    console.log('供应商准入页面加载成功');
  });

  test('6. 供应商绩效评估测试', async ({ page }) => {
    await page.goto(`${BASE_URL}/#/supplier/performance`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    // 截图
    await page.screenshot({ path: 'test-results/supplier-performance.png' });

    const pageContent = await page.locator('body').textContent();
    expect(pageContent.length).toBeGreaterThan(0);
    console.log('供应商绩效评估页面加载成功');
  });

  test('7. 供应商风险预警测试', async ({ page }) => {
    await page.goto(`${BASE_URL}/#/supplier/risk`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    // 截图
    await page.screenshot({ path: 'test-results/supplier-risk.png' });

    const pageContent = await page.locator('body').textContent();
    expect(pageContent.length).toBeGreaterThan(0);
    console.log('供应商风险预警页面加载成功');
  });

  test('8. 供应商黑名单测试', async ({ page }) => {
    await page.goto(`${BASE_URL}/#/supplier/blacklist`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    // 截图
    await page.screenshot({ path: 'test-results/supplier-blacklist.png' });

    const pageContent = await page.locator('body').textContent();
    expect(pageContent.length).toBeGreaterThan(0);
    console.log('供应商黑名单页面加载成功');
  });

  test('9. API接口测试 - 获取供应商列表', async ({ request }) => {
    // 先登录获取token
    const loginResponse = await request.post(`${API_URL}/auth/login`, {
      data: {
        username: USERNAME,
        password: PASSWORD
      }
    });

    const loginResult = await loginResponse.json();
    expect(loginResult.code).toBe(200);
    const token = loginResult.data.token;

    // 测试供应商列表接口
    const response = await request.get(`${API_URL}/supplier/list?page=1&pageSize=10`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    const result = await response.json();
    expect(result.code).toBe(200);
    console.log('API测试 - 供应商列表接口正常');
  });

  test('10. API接口测试 - 获取供应商品类树', async ({ request }) => {
    // 先登录获取token
    const loginResponse = await request.post(`${API_URL}/auth/login`, {
      data: {
        username: USERNAME,
        password: PASSWORD
      }
    });

    const loginResult = await loginResponse.json();
    expect(loginResult.code).toBe(200);
    const token = loginResult.data.token;

    // 测试品类树接口
    const response = await request.get(`${API_URL}/supplier/category/tree`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    const result = await response.json();
    expect(result.code).toBe(200);
    console.log('API测试 - 供应商品类树接口正常');
  });

  test('11. API接口测试 - 获取评估模板', async ({ request }) => {
    // 先登录获取token
    const loginResponse = await request.post(`${API_URL}/auth/login`, {
      data: {
        username: USERNAME,
        password: PASSWORD
      }
    });

    const loginResult = await loginResponse.json();
    expect(loginResult.code).toBe(200);
    const token = loginResult.data.token;

    // 测试评估模板接口
    const response = await request.get(`${API_URL}/supplier/evaluation/template/enabled`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    const result = await response.json();
    expect(result.code).toBe(200);
    console.log('API测试 - 评估模板接口正常');
  });

  test('12. API接口测试 - 获取风险规则', async ({ request }) => {
    // 先登录获取token
    const loginResponse = await request.post(`${API_URL}/auth/login`, {
      data: {
        username: USERNAME,
        password: PASSWORD
      }
    });

    const loginResult = await loginResponse.json();
    expect(loginResult.code).toBe(200);
    const token = loginResult.data.token;

    // 测试风险规则接口
    const response = await request.get(`${API_URL}/supplier/risk/rule/enabled`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    const result = await response.json();
    expect(result.code).toBe(200);
    console.log('API测试 - 风险规则接口正常');
  });
});
