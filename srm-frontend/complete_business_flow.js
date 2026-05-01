const { chromium } = require('playwright');
const fs = require('fs');

// 配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 日志
const logFile = '/opt/code/docker/complete_flow_test.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图目录
const ssDir = '/opt/code/docker/complete_flow_screenshots';
if (!fs.existsSync(ssDir)) fs.mkdirSync(ssDir, { recursive: true });
let ssNum = 0;
async function screenshot(page, name) {
    ssNum++;
    const path = `${ssDir}/${String(ssNum).padStart(2, '0')}_${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图: ${name}`);
}

// 安全操作
async function safeClick(page, selector, desc) {
    try {
        const el = page.locator(selector);
        if (await el.count() > 0) {
            await el.first().click();
            log(`点击: ${desc}`);
            await page.waitForTimeout(800);
            return true;
        }
    } catch (e) {}
    return false;
}

async function safeFill(page, label, value) {
    try {
        const formItem = page.locator(`.el-form-item:has(.el-form-item__label:has-text("${label}"))`);
        if (await formItem.count() > 0) {
            const input = formItem.locator('input.el-input__inner').first();
            await input.fill(value);
            log(`填写 ${label}: ${value}`);
            return true;
        }
    } catch (e) {}
    return false;
}

async function navigate(page, menu, submenu) {
    try {
        log(`导航: ${menu} -> ${submenu}`);

        // 关闭可能存在的对话框
        await page.keyboard.press('Escape');
        await page.waitForTimeout(300);

        // 点击主菜单
        const mainMenu = page.locator(`.el-sub-menu:has-text("${menu}"), .el-menu-item:has-text("${menu}")`);
        await mainMenu.first().click();
        await page.waitForTimeout(800);

        // 点击子菜单
        if (submenu) {
            const subMenu = page.locator(`.el-menu-item:has-text("${submenu}")`);
            await subMenu.click();
            await page.waitForTimeout(2000);
        }

        await page.waitForLoadState('networkidle');
        log(`导航成功: ${submenu || menu}`);
        return true;
    } catch (e) {
        log(`导航失败: ${e.message.substring(0, 50)}`);
        return false;
    }
}

async function main() {
    log('========================================');
    log('SRM完整业务流程浏览器自动化测试');
    log('供应商 → 审批 → 招标 → 投标 → 中标 → 采购订单 → 合同 → 发票 → 对账 → 付款');
    log('========================================');

    const browser = await chromium.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-dev-shm-usage']
    });

    const context = await browser.newContext({
        viewport: { width: 1920, height: 1080 },
        locale: 'zh-CN'
    });

    const page = await context.newPage();

    page.on('request', req => {
        if (req.url().includes('/api/')) {
            const apiPath = req.url().split('/api')[1]?.split('?')[0];
            log(`API: ${req.method()} ${apiPath}`);
        }
    });

    try {
        // ==================== 1. 登录 ====================
        log('\n【步骤1】登录系统');
        await page.goto(BASE_URL);
        await page.waitForTimeout(2000);
        await screenshot(page, '登录页面');

        await page.locator('.el-input__inner[type="text"]').first().fill(ADMIN_USER);
        await page.locator('.el-input__inner[type="password"]').first().fill(ADMIN_PASS);
        await page.locator('.login-btn').click();
        await page.waitForTimeout(3000);
        await page.waitForLoadState('networkidle');
        await screenshot(page, '登录成功首页');

        // ==================== 2. 供应商管理 ====================
        log('\n【步骤2】供应商管理');

        await navigate(page, '供应商管理', '供应商档案');
        await screenshot(page, '供应商档案列表');

        // 查找新创建的供应商进行审批
        const approveBtn = page.locator('button:has-text("审批")').first();
        if (await approveBtn.count() > 0) {
            await approveBtn.click();
            await page.waitForTimeout(1000);
            await screenshot(page, '供应商审批窗口');

            // 填写审批意见
            await safeFill(page, '审批意见', '审核通过，供应商资质符合要求');

            // 点击通过按钮
            await safeClick(page, 'button:has-text("通过")', '审批通过');
            await page.waitForTimeout(1500);
            await screenshot(page, '审批完成');
        }

        // ==================== 3. 招标管理 ====================
        log('\n【步骤3】招标管理');

        await navigate(page, '采购寻源', '招标管理');
        await screenshot(page, '招标项目列表');

        // 创建招标项目
        await safeClick(page, 'button:has-text("新增")', '新增招标项目');
        await page.waitForTimeout(1000);
        await screenshot(page, '招标项目表单');

        await safeFill(page, '项目名称', '北京优质原料采购招标项目');
        await safeFill(page, '预算金额', '500000');

        await screenshot(page, '招标表单已填写');
        await safeClick(page, 'button:has-text("确定")', '提交招标项目');
        await page.waitForTimeout(1500);
        await page.keyboard.press('Escape');
        await screenshot(page, '招标创建结果');

        // ==================== 4. 投标管理 ====================
        log('\n【步骤4】投标管理');

        await navigate(page, '采购寻源', '投标管理');
        await screenshot(page, '投标管理列表');

        // ==================== 5. 采购订单 ====================
        log('\n【步骤5】采购订单');

        await navigate(page, '采购寻源', '采购订单');
        await screenshot(page, '采购订单列表');

        // 创建采购订单
        await safeClick(page, 'button:has-text("新增")', '新增采购订单');
        await page.waitForTimeout(1000);
        await screenshot(page, '采购订单表单');

        await safeFill(page, '订单编号', 'PO-2024-001');
        await safeFill(page, '订单金额', '460000');

        await screenshot(page, '采购订单已填写');
        await safeClick(page, 'button:has-text("确定")', '提交采购订单');
        await page.waitForTimeout(1500);
        await page.keyboard.press('Escape');
        await screenshot(page, '采购订单创建结果');

        // ==================== 6. 合同管理 ====================
        log('\n【步骤6】合同管理');

        await navigate(page, '采购寻源', '合同管理');
        await screenshot(page, '合同列表');

        // 创建合同
        await safeClick(page, 'button:has-text("新增")', '新增合同');
        await page.waitForTimeout(1000);
        await screenshot(page, '合同表单');

        await safeFill(page, '合同编号', 'CT-2024-001');
        await safeFill(page, '合同名称', '北京优质原料采购合同');
        await safeFill(page, '合同金额', '460000');

        await screenshot(page, '合同已填写');
        await safeClick(page, 'button:has-text("确定")', '提交合同');
        await page.waitForTimeout(1500);
        await page.keyboard.press('Escape');
        await screenshot(page, '合同创建结果');

        // ==================== 7. 发票管理 ====================
        log('\n【步骤7】发票管理');

        await navigate(page, '财务管理', '发票管理');
        await screenshot(page, '发票列表');

        // 创建发票
        await safeClick(page, 'button:has-text("新增")', '新增发票');
        await page.waitForTimeout(1000);
        await screenshot(page, '发票表单');

        await safeFill(page, '发票编号', 'INV-2024-001');
        await safeFill(page, '发票金额', '59800');

        await screenshot(page, '发票已填写');
        await safeClick(page, 'button:has-text("确定")', '提交发票');
        await page.waitForTimeout(1500);
        await page.keyboard.press('Escape');
        await screenshot(page, '发票创建结果');

        // ==================== 8. 对账管理 ====================
        log('\n【步骤8】对账管理');

        await navigate(page, '财务管理', '对账管理');
        await screenshot(page, '对账列表');

        // 创建对账单
        await safeClick(page, 'button:has-text("新增")', '新增对账单');
        await page.waitForTimeout(1000);
        await screenshot(page, '对账单表单');

        await safeFill(page, '对账编号', 'REC-2024-001');
        await safeFill(page, '对账金额', '460000');

        await screenshot(page, '对账单已填写');
        await safeClick(page, 'button:has-text("确定")', '提交对账单');
        await page.waitForTimeout(1500);
        await page.keyboard.press('Escape');
        await screenshot(page, '对账创建结果');

        // ==================== 9. 付款管理 ====================
        log('\n【步骤9】付款管理');

        await navigate(page, '财务管理', '付款管理');
        await screenshot(page, '付款列表');

        // 创建付款单
        await safeClick(page, 'button:has-text("新增")', '新增付款单');
        await page.waitForTimeout(1000);
        await screenshot(page, '付款单表单');

        await safeFill(page, '付款编号', 'PAY-2024-001');
        await safeFill(page, '付款金额', '460000');

        await screenshot(page, '付款单已填写');
        await safeClick(page, 'button:has-text("确定")', '提交付款单');
        await page.waitForTimeout(1500);
        await page.keyboard.press('Escape');
        await screenshot(page, '付款创建结果');

        // ==================== 完成 ====================
        log('\n【完成】返回首页');

        await navigate(page, '首页', null);
        await screenshot(page, '最终首页');

        log('\n========================================');
        log('测试完成！');
        log(`截图数量: ${ssNum}`);
        log(`截图目录: ${ssDir}`);
        log('========================================');

    } catch (error) {
        log(`错误: ${error.message}`);
        await screenshot(page, '错误状态');
    } finally {
        await browser.close();
        log('浏览器已关闭');
    }
}

main().catch(console.error);